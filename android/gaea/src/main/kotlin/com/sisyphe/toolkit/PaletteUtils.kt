@file:JvmName("PaletteUtils")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

/**
 * 提取在线图片主色调并转换成模板
 */
@Deprecated(
    message = "已废弃，该方法存在内存泄漏的风险",
    replaceWith = ReplaceWith("getThemeColorTemplate()", "com.sisyphe.toolkit.getThemeColorTemplate"),
    level = DeprecationLevel.WARNING
)
fun String?.getThemeColorTemplate(block: (PaletteEnum) -> Unit) {
    if (null != this && (this.startsWith("http://") || this.startsWith("https://"))) {
        GlobalScope.launch(Dispatchers.IO) {
            val bitmap = this@getThemeColorTemplate.convertToBitmap()
            if (null != bitmap) {
                val palette = Palette.from(bitmap).generate()
                val hslColor = palette.dominantSwatch?.hsl
                if (null != hslColor && 3 == hslColor.size) {
                    val hue = hslColor[0]
                    val saturation = hslColor[1]
                    val lightness = hslColor[2]
                    when (hue) {
                        in 0.0..15.0, in 331.0..360.0 -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.RED)
                            }
                        }

                        in 16.0..55.0 -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.YELLOW)
                            }
                        }

                        in 56.0..170.0 -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.GREEN)
                            }
                        }

                        in 171.0..225.0 -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.BLUE)
                            }
                        }

                        in 226.0..330.0 -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.PURPLE)
                            }
                        }

                        else -> {
                            withContext(Dispatchers.Main) {
                                block.invoke(PaletteEnum.DEFAULT)
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        block.invoke(PaletteEnum.DEFAULT)
                    }
                }
            } else {
                block.invoke(PaletteEnum.DEFAULT)
            }
        }
    } else {
        block.invoke(PaletteEnum.DEFAULT)
    }
}

suspend fun String?.getThemeColorTemplate(): PaletteEnum {
    val paletteEnum: PaletteEnum
    if (null != this && (this.startsWith("http://") || this.startsWith("https://"))) {
        withContext(Dispatchers.IO) {
            val bitmap = this@getThemeColorTemplate.convertToBitmap()
            if (null != bitmap) {
                val palette = Palette.from(bitmap).generate()
                val hslColor = palette.dominantSwatch?.hsl
                if (null != hslColor && 3 == hslColor.size) {
                    val hue = hslColor[0]
                    val saturation = hslColor[1]
                    val lightness = hslColor[2]

                    val condition = saturation > .1f && lightness > .2f
                    when {
                        (hue in 0.0..15.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.RED
                            }
                        }

                        (hue in 330.0..360.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.RED
                            }
                        }

                        (hue in 16.0..55.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.YELLOW
                            }
                        }

                        (hue in 56.0..170.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.GREEN
                            }
                        }

                        (hue in 171.0..225.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.BLUE
                            }
                        }

                        (hue in 226.0..329.0) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.PURPLE
                            }
                        }

                        else -> {
                            withContext(Dispatchers.Main) {
                                paletteEnum = PaletteEnum.DEFAULT
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        paletteEnum = PaletteEnum.DEFAULT
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    paletteEnum = PaletteEnum.DEFAULT
                }
            }
        }
    } else {
        withContext(Dispatchers.Main) {
            paletteEnum = PaletteEnum.DEFAULT
        }
    }
    return paletteEnum
}

/**
 * 动态改变颜色透明度
 * @param baseColor 基础颜色
 * @param alpha 透明度 0.0 ~ 1.0
 */
fun alphaColor(@ColorInt baseColor: Int, alpha: Double): Int {
    return if (alpha in 0.0..1.0) {
        val color = 255.0.coerceAtMost(0.0.coerceAtLeast(alpha * 255)).toInt() shl 24
        val rgb = 0x00ffffff and baseColor
        color + rgb
    } else {
        baseColor
    }
}

fun String.convertToBitmap(): Bitmap? {
    return try {
        val url = URL(this@convertToBitmap)
        val iStream = url.openStream()
        val bitmap = BitmapFactory.decodeStream(iStream)
        iStream.close()
        bitmap
    } catch (e: Exception) {
        null
    }
}

fun String.color(@ColorInt default: Int = Color.WHITE): Int {
    return try {
        Color.parseColor(this)
    } catch (e: IllegalArgumentException) {
        default
    }
}