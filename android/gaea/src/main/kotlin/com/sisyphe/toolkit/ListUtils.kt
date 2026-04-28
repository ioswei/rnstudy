package com.sisyphe.toolkit

/**
 * 按固定长度划分数组
 * @param size 划分出的子数组长度
 * @param padding 最后一组不足时的填充
 */
fun <T> MutableList<T>.slice(size: Int, padding: T? = null): MutableList<MutableList<T>> {
    val complexArray = mutableListOf<MutableList<T>>()
    val count = this.size
    val group = count / size
    val remainder = count % size
    if (0 == remainder) {
        for (i in 0 until group) {
            complexArray.add(i, this.subList(size * i, size * (i + 1)))
        }
    } else {
        for (i in 0..group) {
            if (group == i) {
                val childArray = this.subList(size * i, count)
                complexArray.add(i, childArray)
            } else {
                complexArray.add(i, this.subList(size * i, size * (i + 1)))
            }
        }
    }
    return complexArray
}

/**
 * 按指定长度截取数组，初始下标从 0 开始，不足则截取最长
 *
 * @param limit 限制的长度
 * @param append 不足是否填充
 */
fun <T> MutableList<T>.limit(limit: UInt, append: Boolean = false, appendData: T? = null): MutableList<T> {
    val list = mutableListOf<T>()
    this.forEachIndexed { index, t ->
        if (limit > index.toUInt()) {
            list.add(t)
        }
    }
    val size = list.size
    if (append && size.toUInt() < limit) {
        repeat(limit.toInt() - size) {
            if (null != appendData) {
                list.add(appendData)
            } else {
                throw NullPointerException("当append为true时，appendData不能为空")
            }
        }
    }
    return list
}

/**
 * 按指定长度截取数组，初始下标从 0 开始，不足则截取最长
 *
 * @param limit 限制的长度
 * @param append 不足是否填充
 */
fun <T> ArrayList<T>.limit(limit: UInt, append: Boolean = false, appendData: T? = null): ArrayList<T> {
    val list = arrayListOf<T>()
    this.forEachIndexed { index, t ->
        if (limit > index.toUInt()) {
            list.add(t)
        }
    }
    val size = list.size
    if (append && size.toUInt() < limit) {
        repeat(limit.toInt() - size) {
            if (null != appendData) {
                list.add(appendData)
            } else {
                throw NullPointerException("当append为true时，appendData不能为空")
            }
        }
    }
    return list
}

/**
 * 从数组中挑选某个字段组成新的数组
 */
inline fun <T, R> List<T>.pick(filter: (T) -> R): ArrayList<R> {
    val elementList = arrayListOf<R>()
    this.forEach {
        elementList.add(filter.invoke(it))
    }
    return elementList
}

/**
 * 从数组中挑选字符串（使用拼接符）拼接成新的字符串
 *
 * @param connectorSymbol 拼接符
 */
inline fun <T> List<T>.pickTo(connectorSymbol: Char = ' ', filter: (T) -> String): String {
    val stringBuffer = StringBuffer()
    this.pick(filter).forEach {
        stringBuffer.append(it).append(connectorSymbol)
    }
    return stringBuffer.trimEnd(connectorSymbol).toString()
}

/**
 * 向数组每间隔一个插入指定数据
 */
fun <T> ArrayList<T>.insert(data: T) {
    val elementList = arrayListOf<T>()
    this.forEach {
        elementList.add(it)
        elementList.add(data)
    }
    if (elementList.isNotEmpty()) {
        elementList.removeLast()
    }
    this.clear()
    this.addAll(elementList)
}

/**
 * 按指定长度截取数组，初始下标从 0 开始，不足则截取最长
 *
 * @param limit 限制的长度
 * @param append 不足是否填充
 */
fun <T> List<T>.limit(limit: UInt, append: Boolean = false, appendData: T? = null): ArrayList<T> {
    val list = arrayListOf<T>()
    this.forEachIndexed { index, t ->
        if (limit > index.toUInt()) {
            list.add(t)
        }
    }
    val size = list.size
    if (append && size.toUInt() < limit) {
        repeat(limit.toInt() - size) {
            if (null != appendData) {
                list.add(appendData)
            } else {
                throw NullPointerException("当append为true时，appendData不能为空")
            }
        }
    }
    return list
}
