package com.sisyphe.toolkit

import java.math.BigDecimal
import java.math.RoundingMode

fun multi(a: Double, b: Double) = BigDecimal(a).multiply(BigDecimal(b)).apply { setScale(2, RoundingMode.HALF_DOWN) }.toDouble()