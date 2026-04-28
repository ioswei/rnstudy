@file:JvmName("Rubik")
@file:JvmMultifileClass

package com.sisyphe.toolkit

/**
 * MutableList 转换 ArrayList
 */
fun <T> MutableList<T>.convert(): ArrayList<T> {
    val arrayList = arrayListOf<T>()
    forEach {
        arrayList.add(it)
    }
    return arrayList
}