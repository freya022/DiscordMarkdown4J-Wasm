@file:Suppress("FunctionName")

import com.dylibso.chicory.runtime.*
import com.dylibso.chicory.wasm.types.FunctionType
import com.dylibso.chicory.wasm.types.ValType
import io.github.oshai.kotlinlogging.KotlinLogging
import java.nio.charset.StandardCharsets
import kotlin.reflect.KFunction

private val logger = KotlinLogging.logger { }

class HostFunctions(private val heap: Heap) {

    fun registerFunctions(store: Store): Store = store.apply {
        registerUnsupportedFunction(
            name = "__wbindgen_object_drop_ref",
            paramTypes = listOf(ValType.I32),
            returnTypes = listOf(),
        )

        registerFunction(
            func = ::__wbg_set_bea140a88be9b277,
            paramTypes = listOf(ValType.I32, ValType.I32, ValType.I32),
            returnTypes = listOf(),
        )

        registerUnsupportedFunction(
            name = "__wbg_set_6ae97e73113c4f0b",
            paramTypes = listOf(ValType.I32, ValType.I32, ValType.I32),
            returnTypes = listOf(ValType.I32),
        )

        registerFunction(
            func = ::__wbindgen_object_clone_ref,
            paramTypes = listOf(ValType.I32),
            returnTypes = listOf(ValType.I32),
        )

        registerFunction(
            func = ::__wbg_set_6be42768c690e380,
            paramTypes = listOf(ValType.I32, ValType.I32, ValType.I32),
            returnTypes = listOf(),
        )

        registerUnsupportedFunction(
            name = "__wbg_String_8564e559799eccda",
            paramTypes = listOf(ValType.I32, ValType.I32),
            returnTypes = listOf(),
        )

        registerUnsupportedFunction(
            name = "__wbg_String_8564e559799eccda",
            paramTypes = listOf(ValType.I32, ValType.I32),
            returnTypes = listOf(),
        )

        registerFunction(
            func = ::__wbg_new_617a8cdb8bb1130e,
            paramTypes = listOf(),
            returnTypes = listOf(ValType.I32),
        )

        registerFunction(
            func = ::__wbg_new_ee2291f50781bf1d,
            paramTypes = listOf(),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbg_new_28744009d011f847",
            paramTypes = listOf(),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbg___wbindgen_throw_41e9ee4f547fc59a",
            paramTypes = listOf(ValType.I32, ValType.I32),
            returnTypes = listOf(),
        )

        registerFunction(
            func = ::__wbg_Error_30c8987f7c2ed4e2,
            paramTypes = listOf(ValType.I32, ValType.I32),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbg___wbindgen_is_string_90b56bc79aad6f6c",
            paramTypes = listOf(ValType.I32),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbindgen_generic_0000000000000001",
            paramTypes = listOf(ValType.F64),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbindgen_generic_0000000000000002",
            paramTypes = listOf(ValType.I64),
            returnTypes = listOf(ValType.I32),
        )

        registerFunction(
            func = ::__wbindgen_generic_0000000000000003,
            paramTypes = listOf(ValType.I32, ValType.I32),
            returnTypes = listOf(ValType.I32),
        )

        registerUnsupportedFunction(
            name = "__wbindgen_generic_0000000000000004",
            paramTypes = listOf(ValType.I64),
            returnTypes = listOf(ValType.I32),
        )
    }

    context(store: Store)
    private fun <T> registerFunction(
        func: T,
        paramTypes: List<ValType>,
        returnTypes: List<ValType>,
    ) where T : (Instance, LongArray) -> LongArray,
            T : KFunction<LongArray> {
        store.addDiscordFunction(name = func.name, paramTypes, returnTypes, handle = func)
    }

    context(store: Store)
    private fun registerUnsupportedFunction(name: String, paramTypes: List<ValType>, returnTypes: List<ValType>) {
        store.addDiscordFunction(name, paramTypes, returnTypes) { _, _ ->
            throw UnsupportedOperationException(name)
        }
    }

    private fun Store.addDiscordFunction(
        name: String,
        paramTypes: List<ValType>,
        returnTypes: List<ValType>,
        handle: WasmFunctionHandle,
    ) = addFunction(HostFunction("./discord_markdown_wasm_bg.js", name, FunctionType.of(paramTypes, returnTypes), handle))
    
    private fun __wbg_Error_30c8987f7c2ed4e2(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbg_Error_30c8987f7c2ed4e2" }
        val ex = Exception(instance.memory().readString(args[0].toInt(), args[1].toInt(), StandardCharsets.UTF_8))
        return longArrayOf(heap.addObject(ex))
    }

    @Suppress("UNUSED_PARAMETER")
    private fun __wbg_new_ee2291f50781bf1d(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbg_new_ee2291f50781bf1d" }
        val ret = arrayListOf<Any>()
        return longArrayOf(heap.addObject(ret))
    }

    // new Object()
    @Suppress("UNUSED_PARAMETER")
    private fun __wbg_new_617a8cdb8bb1130e(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbg_new_617a8cdb8bb1130e" }
        val ret = hashMapOf<Any, Any>()
        return longArrayOf(heap.addObject(ret))
    }

    private fun __wbindgen_generic_0000000000000003(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbindgen_generic_0000000000000003" }
        val ret = instance.memory().readString(args[0].toInt(), args[1].toInt(), StandardCharsets.UTF_8)
        return longArrayOf(heap.addObject(ret))
    }

    @Suppress("UNUSED_PARAMETER")
    private fun __wbindgen_object_clone_ref(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbindgen_object_clone_ref" }
        val ret = heap.getObject<Any?>(args[0])
        return longArrayOf(heap.addObject(ret))
    }

    @Suppress("UNUSED_PARAMETER")
    private fun __wbg_set_6be42768c690e380(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbg_set_6be42768c690e380" }
        val map = heap.getObject<MutableMap<Any, Any?>>(args[0])!!
        map[heap.takeObject(args[1])!!] = heap.takeObject(args[2])
        return longArrayOf()
    }

    @Suppress("UNUSED_PARAMETER")
    private fun __wbg_set_bea140a88be9b277(instance: Instance, args: LongArray): LongArray {
        logger.trace { "__wbg_set_bea140a88be9b277" }
        val list = heap.getObject<MutableList<Any?>>(args[0])!!
        val idx = args[1].toInt()

        val elementToAdd = heap.takeObject<Any?>(args[2])
        if (list.size == idx) {
            list.add(elementToAdd)
        } else if (list.size < idx) {
            list[idx - 1] = elementToAdd
        } else {
            throw UnsupportedOperationException()
        }
        return longArrayOf()
    }
}

fun Store.registerFunctions(hostFunctions: HostFunctions): Store = apply {
    hostFunctions.registerFunctions(this)
}
