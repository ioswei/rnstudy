package com.sisyphe.mobile.activity.shop_around

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import com.sisyphe.mobile.repository.PaletteColorTable
import com.sisyphe.mobile.repository.paletteColorDao
import com.sisyphe.toolkit.convertToBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

class TextureShader(application: Application, var TextureShaderColorListener: (color: Color) -> Unit) {

    private val paletteColorDao by lazy { paletteColorDao(application) }

    suspend fun calculateThemeColor(imageUrl: String) {
        if (0 == paletteColorDao.count(imageUrl)) {
            val paletteColor = imageUrl.getThemeColorTemplate()
            TextureShaderColorListener.invoke(paletteColor.second)
            paletteColorDao.insert(
                PaletteColorTable(
                    remoteUrl = imageUrl,
                    paletteColorEnum = paletteColor.first
                )
            )
        } else {
            /* 如果缓存中有则直接取出来使用，不再启动图片下载，节省流量和加快时间，以空间换时间 */
            val paletteColorTable = paletteColorDao.query(imageUrl)
            TextureShaderColorListener.invoke(
                paletteColorTemplateList[paletteColorTable?.paletteColorEnum ?: PaletteColorTable.PaletteColorEnum.DEFAULT]!!
            )
            /* 更新数据库使用时间和使用次数，用于后续Lru清除 */
            if (null != paletteColorTable) {
                paletteColorDao.update(
                    paletteColorTable.copy(
                        lastUseTime = Date(),
                        useCount = paletteColorTable.useCount + 1
                    )
                )
            }
        }
    }


    /**
     * 根据远程图片链接提取图片的主题色然后映射到本地的对应色
     */
    private suspend fun String.getThemeColorTemplate(): Pair<PaletteColorTable.PaletteColorEnum, Color> {
        val paletteColor: Pair<PaletteColorTable.PaletteColorEnum, Color>
        if ((this.startsWith("http://") || this.startsWith("https://"))) {
            withContext(Dispatchers.Default) {
                val bitmap = this@getThemeColorTemplate.convertToBitmap()
                if (null != bitmap) {
                    val palette = Palette.from(bitmap).generate()
                    val hslColor = palette.dominantSwatch?.hsl
                    if (null != hslColor && 3 == hslColor.size) {
                        val hue = hslColor[0]
                        val saturation = hslColor[1]
                        val lightness = hslColor[2]

                        val condition = saturation >= 0.05f && lightness >= 0.08f
                        when {
                            (hue in 0f..18f || hue in 339f..360f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.A to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.A]!!
                                }
                            }

                            (hue in 19f..36f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.B to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.B]!!
                                }
                            }

                            (hue in 37f..58f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.C to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.C]!!
                                }
                            }

                            (hue in 59f..85f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.D to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.D]!!
                                }
                            }

                            (hue in 86f..129f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.E to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.E]!!
                                }
                            }

                            (hue in 130f..165f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.F to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.F]!!
                                }
                            }

                            (hue in 166f..190f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.G to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.G]!!
                                }
                            }

                            (hue in 191f..215f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.H to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.H]!!
                                }
                            }

                            (hue in 216f..248f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.I to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.I]!!
                                }
                            }

                            (hue in 249f..338f) && condition -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.J to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.J]!!
                                }
                            }

                            else -> {
                                withContext(Dispatchers.Main) {
                                    paletteColor =
                                        PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                                }
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            paletteColor =
                                PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        paletteColor =
                            PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                    }
                }
            }
        } else {
            withContext(Dispatchers.Main) {
                paletteColor =
                    PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
            }
        }
        return paletteColor
    }

    private val paletteColorTemplateList by lazy {
        mapOf(
            PaletteColorTable.PaletteColorEnum.A to Color(0xFFFFF1F0),
            PaletteColorTable.PaletteColorEnum.B to Color(0xFFFFF2E8),
            PaletteColorTable.PaletteColorEnum.C to Color(0xFFFFF7E6),
            PaletteColorTable.PaletteColorEnum.D to Color(0xFFFEFFE6),
            PaletteColorTable.PaletteColorEnum.E to Color(0xFFF6FFED),
            PaletteColorTable.PaletteColorEnum.F to Color(0xFFE8FFEF),
            PaletteColorTable.PaletteColorEnum.G to Color(0xFFE6FFFB),
            PaletteColorTable.PaletteColorEnum.H to Color(0xFFE6F7FF),
            PaletteColorTable.PaletteColorEnum.I to Color(0xFFF0F5FF),
            PaletteColorTable.PaletteColorEnum.J to Color(0xFFFFF0F7),
            PaletteColorTable.PaletteColorEnum.DEFAULT to Color(0xFFFAFAFA),
        )
    }


}