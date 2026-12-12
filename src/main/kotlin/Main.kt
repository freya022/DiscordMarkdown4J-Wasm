import com.dylibso.chicory.runtime.Store
import com.dylibso.chicory.wasm.Parser
import com.dylibso.chicory.wasm.types.FunctionImport
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration
import java.nio.charset.StandardCharsets
import kotlin.io.path.Path
import kotlin.streams.asSequence

val heap = Heap()
val hostFunctions = HostFunctions(heap)

fun main(args: Array<out String>) {
    require(args.size >= 2) {
        "The program accepts at least two arguments, the path to the WASM file (no SIMD), and the strings to parse"
    }

    KotlinLoggingConfiguration.logStartupMessage = false

    val store = Store()
        .registerFunctions(hostFunctions)
    val module = Parser.parse(Path(args[0]))
    val instance = store.instantiate("discord", module)
    val exports = Exports(instance)

    fun passStringToWasm0(arg: String): Pair<Long, Long> {
        val len = arg.encodeToByteArray().size.toLong()
        val ptr = exports.malloc(len, align = 1)

        instance.memory().writeString(ptr.toInt(), arg, StandardCharsets.UTF_8)
        return ptr to len
    }

    fun parse(data: String, flags: Int, fuel: Int): List<Map<Long, Any>> {
        val retPtr = exports.addToStackPointer(-16)
        try {
            val [ptr0, len0] = passStringToWasm0(data)
            exports.parse(retPtr, ptr0, len0, flags, fuel)
            val r0 = instance.memory().readI32((retPtr + 4 * 0).toInt())
            val r1 = instance.memory().readI32((retPtr + 4 * 1).toInt())
            val r2 = instance.memory().readI32((retPtr + 4 * 2).toInt())

            if (r2 != 0L) {
                throw heap.takeObject<Throwable>(r1)!!
            }
            return heap.takeObject(r0)!!
        } finally {
            exports.addToStackPointer(16)
        }
    }

    val tree = parse(args.drop(1).joinToString(" "), 0, 1000)

    println(tree)
}
