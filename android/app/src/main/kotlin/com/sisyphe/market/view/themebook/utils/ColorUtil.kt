package com.sisyphe.market.view.themebook.utils

import com.sisyphe.mobile.R


class ColorUtil {
    private var nowColorIndex: Int = 0

    /**
     * 第一层大圈颜色
     */
    var colorList = arrayOf(
        R.color.theme_anim_color_green,
        R.color.theme_anim_color_red,
        R.color.theme_anim_color_yellow,
        R.color.theme_anim_color_canary,
        R.color.theme_anim_color_blue,
        R.color.theme_anim_color_gray,
    )

    /**
     * 主题找书生活与休闲颜色集合
     */
    private var colorListItem01 = arrayOf(
        R.color.theme_anim_color_literature_and_imagination_0,
        R.color.theme_anim_color_literature_and_imagination_1,
        R.color.theme_anim_color_literature_and_imagination_2,
    )
    private var colorListItemOutLayer01 = arrayOf(
        R.color.theme_anim_color_literature_and_imagination_outLayer_0,
        R.color.theme_anim_color_literature_and_imagination_outLayer_1,
        R.color.theme_anim_color_literature_and_imagination_outLayer_2,
    )


    /**
     * 主题找书探索与思考颜色集合
     */
    private var colorListItem06 = arrayOf(
        R.color.theme_anim_color_exploration_and_thinking_0,
        R.color.theme_anim_color_exploration_and_thinking_1,
        R.color.theme_anim_color_exploration_and_thinking_2,
    )
    private var colorListItemOutLayer06 = arrayOf(
        R.color.theme_anim_color_exploration_and_thinking_outLayer_0,
        R.color.theme_anim_color_exploration_and_thinking_outLayer_1,
        R.color.theme_anim_color_exploration_and_thinking_outLayer_2,
    )


    /**
     * 主题找书职业与发展颜色集合
     */
    private var colorListItem02 = arrayOf(
        R.color.theme_anim_color_career_and_development_0,
        R.color.theme_anim_color_career_and_development_1,
        R.color.theme_anim_color_career_and_development_2,
    )
    private var colorListItemOutLayer02 = arrayOf(
        R.color.theme_anim_color_career_and_development_outLayer_0,
        R.color.theme_anim_color_career_and_development_outLayer_1,
        R.color.theme_anim_color_career_and_development_outLayer_2,
    )


    /**
     * 主题找书恋爱与家庭颜色集合
     */
    private var colorListItem03 = arrayOf(
        R.color.theme_anim_color_life_and_leisure_0,
        R.color.theme_anim_color_life_and_leisure_1,
        R.color.theme_anim_color_life_and_leisure_2,
    )

    private var colorListItemOutLayer03 = arrayOf(
        R.color.theme_anim_color_life_and_leisure_outLayer_0,
        R.color.theme_anim_color_life_and_leisure_outLayer_1,
        R.color.theme_anim_color_life_and_leisure_outLayer_2,
    )


    /**
     *
     * 主题找书恋爱与家庭颜色集合
     */
    private var colorListItem04 = arrayOf(
        R.color.theme_anim_color_love_and_family_0,
        R.color.theme_anim_color_love_and_family_1,
        R.color.theme_anim_color_love_and_family_2,
    )
    private var colorListItemOutLayer04 = arrayOf(
        R.color.theme_anim_color_love_and_family_outLayer_0,
        R.color.theme_anim_color_love_and_family_outLayer_1,
        R.color.theme_anim_color_love_and_family_outLayer_2,
    )


    /**
     * 文学与想象
     */
    private var colorListItem05 = arrayOf(
        R.color.theme_anim_color_companionship_and_nurturing_0,
        R.color.theme_anim_color_companionship_and_nurturing_1,
        R.color.theme_anim_color_companionship_and_nurturing_2,
    )

    private var colorListItemOutLayer05 = arrayOf(
        R.color.theme_anim_color_companionship_and_nurturing_outLayer_0,
        R.color.theme_anim_color_companionship_and_nurturing_outLayer_1,
        R.color.theme_anim_color_companionship_and_nurturing_outLayer_2,
    )


    fun getColorIndex(categoryCode: String): Int {
        var nowChooseIndex = 0
        when (categoryCode) {
            "TC00000900" -> {
                //陪伴与养育
                nowChooseIndex = 0
            }

            "TC00000369" -> {
                //探索与思考
                nowChooseIndex = 5
            }

            "TC00000115" -> {
                //文学与想象
                nowChooseIndex = 3
            }

            "TC00000188" -> {
                //恋爱与家庭
                nowChooseIndex = 1
            }

            "TC00000208" -> {
                //生活与休闲
                nowChooseIndex = 2
            }

            "TC00000312" -> {
                //职业与发展"
                nowChooseIndex = 4
            }
        }
        return nowChooseIndex
    }


    fun getColorFromCode(categoryCode: String): Int {
        val nowChooseColor = when (categoryCode) {
            "TC00000900" -> {
                //陪伴与养育
                R.color.theme_anim_color_green
            }

            "TC00000369" -> {
                //探索与思考
                R.color.theme_anim_color_gray
            }

            "TC00000115" -> {
                //文学与想象
                R.color.theme_anim_color_canary
            }

            "TC00000188" -> {
                //恋爱与家庭
                R.color.theme_anim_color_red
            }

            "TC00000208" -> {
                //生活与休闲
                R.color.theme_anim_color_yellow
            }

            "TC00000312" -> {
                //职业与发展"
                R.color.theme_anim_color_blue
            }

            else ->
                R.color.theme_anim_color_blue

        }
        return nowChooseColor
    }


    fun getColorFromCodeAndIndex(categoryCode: String, bgColorIndex: Int): Int {
        val nowChooseColor = when (categoryCode) {
            "TC00000900" -> {
                //陪伴与养育
                colorListItem05[bgColorIndex]
            }

            "TC00000369" -> {
                //探索与思考
                colorListItem06[bgColorIndex]
            }

            "TC00000115" -> {
                //文学与想象
                colorListItem01[bgColorIndex]
            }

            "TC00000188" -> {
                //恋爱与家庭
                colorListItem04[bgColorIndex]
            }

            "TC00000208" -> {
                //生活与休闲
                colorListItem03[bgColorIndex]
            }

            "TC00000312" -> {
                //职业与发展
                colorListItem02[bgColorIndex]
            }

            else ->
                colorListItem02[bgColorIndex]
        }
        return nowChooseColor
    }


    fun getOutLayerColorFromCode(categoryCode: String, bgColorIndex: Int): Int {
        val nowChooseColor = when (categoryCode) {
            "TC00000900" -> {
                //陪伴与养育
                colorListItemOutLayer05[bgColorIndex]
            }

            "TC00000369" -> {
                //探索与思考
                colorListItemOutLayer06[bgColorIndex]
            }

            "TC00000115" -> {
                //文学与想象
                colorListItemOutLayer01[bgColorIndex]
            }

            "TC00000188" -> {
                //恋爱与家庭
                colorListItemOutLayer04[bgColorIndex]
            }

            "TC00000208" -> {
                //生活与休闲
                colorListItemOutLayer03[bgColorIndex]
            }

            "TC00000312" -> {
                //职业与发展
                colorListItemOutLayer02[bgColorIndex]
            }

            else ->
                colorListItemOutLayer02[bgColorIndex]
        }
        return nowChooseColor
    }


    /**
     * 依次得到显示颜色
     */
    fun getColorItemIndex(): Int {
        val nowChooseIndex = nowColorIndex
        nowColorIndex += 1
        if (nowColorIndex > 2) {
            nowColorIndex = 0
        }
        return nowChooseIndex
    }


    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }

    object InstanceHelper {
        val sSingle = ColorUtil()
    }
}