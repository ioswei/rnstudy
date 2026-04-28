package com.sisyphe.user.util


fun String.short(): String {
    val shortYear = try {
        this.substring(2, 4).toInt()
    } catch (ignore: Exception) {
        this.toInt()
    }
    val formatYear = when (shortYear) {
        in 0..4 -> "00后"
        in 5..9 -> "05后"
        in 10..14 -> "10后"
        in 15..19 -> "15后"
        in 20..24 -> "20后"
        in 25..29 -> "25后"
        in 30..34 -> "30后"
        in 35..39 -> "35后"
        in 40..44 -> "40后"
        in 45..49 -> "45后"
        in 50..54 -> "50后"
        in 55..59 -> "55后"
        in 60..64 -> "60后"
        in 65..69 -> "65后"
        in 70..74 -> "70后"
        in 75..79 -> "75后"
        in 80..84 -> "80后"
        in 85..89 -> "85后"
        in 90..94 -> "90后"
        in 95..99 -> "95后"
        else -> shortYear.toString()
    }
    return formatYear
}

fun String.splitShort(): String {
    val shortName = when (val name = this.trimEnd { '市' == it }) {
        "香港特别行政区" -> "香港"
        "澳门特别行政区" -> "澳门"
        "台湾省" -> "台湾"
        else -> name
    }
    return if (4 >= shortName.length) {
        shortName
    } else {
        "${shortName.substring(0, 3)}..."
    }
}