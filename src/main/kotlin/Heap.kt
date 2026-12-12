import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger { }

class Heap {
    private val heap = arrayListOf<Any?>()

    fun addObject(obj: Any?): Long {
        logger.trace { "ADD $obj @ ${heap.size}" }
        heap.add(obj)
        return (heap.size - 1).toLong()
    }

    fun getObject(idx: Int): Any? {
        logger.trace { ("GET $idx (${heap.getOrNull(idx)})") }
        return heap.getOrNull(idx)
    }

    inline fun <reified T> getObject(idx: Long): T? = getObject(idx.toInt()) as T?

    fun dropObject(idx: Int) {
        if (idx < 1028) {
            if (heap.size > idx) {
                logger.trace { ("NULLIFY $idx (${heap[idx]})") }
                heap[idx] = null
            }
            return
        }
        // NOTE: Not the same impl
        logger.trace { ("REMOVE $idx (${heap[idx]})") }
        heap.removeAt(idx)
    }

    fun dropObject(idx: Long) = dropObject(idx.toInt())
}

inline fun <reified T> Heap.takeObject(idx: Long): T? {
    val ret = getObject<T>(idx)
    dropObject(idx)
    return ret
}
