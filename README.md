# DiscordMarkdown4J - WASM (Experimental)

An experimental project designed to bring a Markdown parser to the JVM that achieves 100% parity with Discord's official rendering engine.

Discord does not provide a C API or an open-source library for their specific Markdown flavor.
This forces developers to write custom parsers, which often fail to match Discord's unique styling and behavior.

Instead, we can use Discord's official JavaScript package, [`@discord/markdown-wasm`](https://www.npmjs.com/package/@discord/markdown-wasm), it's a Rust library compiled to WASM.
We can run it using [Chicory](https://github.com/dylibso/chicory), a JVM-native WASM runtime!

## Why?

Because it was fun, of course!

## Getting started

### Setup
- JDK 25
- Download the WASM binary: https://registry.npmjs.org/@discord/markdown-wasm/-/markdown-wasm-0.17.1.tgz

### Running

Run the following command in this project's directory:

```bash
./gradlew run --args "<path/to/discord_markdown_wasm_bg.nosimd.wasm> <input_string>"
```

*Note: If the input contains double quotes, ensure they are escaped.*

## How?

*This section retraces how I got there, it is not intended to be a easy-to-follow tutorial, even if it may look like one.*

Doing this was not as hard as I expected, but it does take some time to understand what's going on, I'll try to explain this the best I can.

### 1. Host functions

First, you need to define "host functions", they are functions that the WASM code expects, you can also call them "imports". These functions are defined in the host (this project), and in our case, they're useful to manage the heap, create/delete objects, and manipulate them.

When I started the project, the first error I got was that those functions were missing. How are they defined? Arguments? Return value? What do they do?

Don't panic, everything is in Discord's own library. `lib/discord_markdown_wasm.js` contains all the glue code, and all host functions are defined in `__wbg_get_imports`.

Now, each function has arguments and return values, how do you know what the expected data types are? JS doesn't have types!
Fortunately, you can either place a log point in Chicory's code, or, look at the imports section and find back the function type, like so:

```kt
val namesToTypes = module.importSection()
    .stream().asSequence()
    .filterIsInstance<FunctionImport>()
    .map { it.name() + " : " + module.typeSection().getType(it.typeIndex()) }

println(namesToTypes.joinToString("\n"))
```

For example, `__wbg_Error_30c8987f7c2ed4e2 : (I32,I32) -> (I32)` accepts two 32-bit integers and return a single one. You can infer from the JS that the arguments are WASM memory pointers, while the returned value is a host heap pointer.

Oh, by the way, when Chicory's `HostFunction` asks for a module name, it's `./discord_markdown_wasm_bg.js`, and the other names are the function names.

Now that we've declared our host functions with placeholder implementation, our WASM module instance should load!

### 2. Using the exported functions

Next, we'll prepare to call exported functions, meaning, the functions provided by the module. All of them are defined in `lib/discord_markdown_wasm_bg.wasm.d.ts`, and we even got types!

We'll try to call the `parse` function, you can see in the JS code that it also depends on other exported functions:
- `__wbindgen_add_to_stack_pointer`: Reserves stack space for the return values
- `__wbindgen_export`: Memory allocation, we'll call it `malloc`
- `__wbindgen_export2`: Memory reallocation (we won't need that)

You'll notice the first step is to pass the string to WASM's memory. You can ignore the JS implementation of `passStringToWasm0`, we can do much simpler than that.

We'll reserve WASM memory using `malloc`, giving it the size and the 2nd argument (alignment) set to 1, this will return us a pointer.

Now with the pointer we can tell Chicory to write the string to the location! `instance.memory().writeString(ptr, string, StandardCharsets.UTF_8)`

Finally, keep the pointer and the string size, so we can pass it to the `parse` function. Much simpler than the JS glue, isn't it?

<details>
<summary>Finished helper</summary>

```kt
fun passStringToWasm0(arg: String): Pair<Long, Long> {
    val len = arg.encodeToByteArray().size.toLong()
    val ptr = exports.malloc(len, align = 1)

    instance.memory().writeString(ptr.toInt(), arg, StandardCharsets.UTF_8)
    return ptr to len
}
```
</details>

### 3. WASM memory & heap management

As seen above, the WASM module provides a `malloc` function, Chicory provides us a way to write into the allocated memory, but we also need a way to put stuff in the JVM's heap!

There's a few host functions we need to implement for that, we can create an `ArrayList` and add the objects sequentially, but we must conform to some of the JS behavior:
- Retrieving objects must not check bounds, if a requested heap pointer is invalid, it must return `null`
- Removing objects: The first 1028 items cannot be *removed*, but we can *nullify* them

### 4. Calling the parse function

Now that our host functions are able to manipulate the WASM memory and JVM heap, we can call `parse`, let's check what needs to be done:
1. Reserve 16 bytes on the stack for the return values
2. Write the input string (and its length) to the WASM memory
3. Call the function
4. Read the result
5. Restore the stack

It's only a matter of assembling things together at this point:

```kt
fun parse(data: String, flags: Int, fuel: Int): List<Map<Long, Any>> {
    val retPtr = exports.addToStackPointer(-16)
    try {
        val [ptr0, len0] = passStringToWasm0(data)
        exports.parse(retPtr, ptr0, len0, flags, fuel)
        
        // Read result
    } finally {
        exports.addToStackPointer(16)
    }
}
```

However, when I naively passed the "fuel" to the function, it didn't matter which value I put, I would always get an error saying it "ran out of fuel".

After tracing which instructions used my fuel's specific value,
it turned out that their code considers the fuel as a 64-bit float, 
and converts it to a 32-bit integer using the `I32_TRUNC_SAT_F64_U` instruction.

![Debugging I32_TRUNC_SAT_F64_U](assets/I32_TRUNC_SAT_F64_U_debug.webp)

Here's how it goes:
1. Reads the fuel from the stack (the value we passed when calling the function)
2. Reinterprets the bits to a `double`, meaning the binary representation stays the same
3. Chicory's implementation of `I32_TRUNC_SAT_F64_U` gets called, which in normal cases casts the `double` to a `long` then a `int`.

As you can see in the picture above, the value is... a number near zero. The parser kept thinking I gave it no fuel!

We can fix this by effectively cancelling the `double` bits reinterpretation at step 2, by using `Double.doubleToLongBits` on our `fuel`. Both calls will cancel each other out.

With this out, do the same for `flags`, and that's it.

### 5. Reading the result

The `parse` function writes three 32-bit integers via the stack, which is why we allocated 16 bytes (aligned from 12 bytes) as our first step.

The return values represent:
1. The parsed tree structure
2. An exception object (if any).
3. An integer indicating if an exception occurred. If the flag is non-zero, we throw the exception; otherwise, we return the tree.

### 6. Cleanup

Finally, we can restore the stack and give back the 16 bytes we reserved for the return value.

---

*Enjoy your Discord Markdown tree!*
