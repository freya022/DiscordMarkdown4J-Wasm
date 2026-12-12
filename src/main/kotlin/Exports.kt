@file:Suppress("PrivatePropertyName", "PLATFORM_CLASS_MAPPED_TO_KOTLIN")

import com.dylibso.chicory.runtime.Instance
import java.lang.Double as JavaDouble
import kotlin.collections.single

class Exports(
    instance: Instance,
) {
    /** (I32,I32,I32,F64,F64) -> nil */
    private val parse = instance.export("parse")

    /** (I32,I32) -> (I32) */
    private val __wbindgen_export = instance.export("__wbindgen_export")

//    /** (I32,I32,I32,I32) -> (I32) */
//    private val __wbindgen_export2 = instance.export("__wbindgen_export2")

    /** (I32) -> (I32) */
    private val __wbindgen_add_to_stack_pointer = instance.export("__wbindgen_add_to_stack_pointer")

    fun parse(retPtr: Long, dataPtr: Long, dataLen: Long, flags: Int, fuel: Int) {
        parse.apply(
            retPtr,
            dataPtr,
            dataLen,
            JavaDouble.doubleToLongBits(flags.toDouble()),
            JavaDouble.doubleToLongBits(fuel.toDouble()),
        )
    }

    fun malloc(len: Long, align: Long): Long {
        return __wbindgen_export.apply(len, align).single()
    }

    fun addToStackPointer(len: Long): Long {
        return __wbindgen_add_to_stack_pointer.apply(len).single()
    }
}
