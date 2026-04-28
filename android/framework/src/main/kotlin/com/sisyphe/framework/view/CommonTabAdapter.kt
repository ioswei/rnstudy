package com.sisyphe.framework.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.viewpager.widget.ViewPager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import net.lucode.hackware.magicindicator.MagicIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.SimplePagerTitleView

/**
 * 使用viewpager时顶部的tabs(MagicIndicator)的adapter
 */
class CommonTabAdapter(
    var context: Context?,
    var indicator: MagicIndicator,
    var indicators: MutableList<String>,
    var viewPager: ViewPager?,
    var linePagerIndicatorMode: Int = LinePagerIndicator.MODE_MATCH_EDGE,
    var indicatorStyle: Int? = 0,
    var selectTextColor: Int = Color.parseColor("#000000"),
    var unSelectTextColor: Int = Color.parseColor("#7A7A7A"),
    var selectTextSize: Float = 16f,
    var unSelectTextSize: Float = 16f,
    var indicatorColor: Int = Color.parseColor("#048726"),
    var block: ((Int) -> Unit)?
) : CommonNavigatorAdapter() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    fun updateIndicators(mIndicators: MutableList<String>) {
//        this.indicators.clear()
//        this.indicators.addAll(mIndicators)
        indicators = mIndicators
        notifyDataSetChanged()
    }

    private var tabWidth =
        screenWidth - indicator.marginLeft - indicator.marginRight - indicator.paddingLeft - indicator.paddingRight - indicator.paddingStart - indicator.paddingEnd

    private var themeColorThree: Int? = null

    override fun getTitleView(context: Context?, index: Int): IPagerTitleView? {
        return when (indicatorStyle) {
            INDICATOR_STYLE_ONE -> {
                titleStyleOne(index)
            }

            INDICATOR_STYLE_TWO -> {
                titleStyleTwo(index)
            }

            INDICATOR_STYLE_THREE -> {
                titleStyleThree(index)
            }

            INDICATOR_STYLE_FOUR -> {
                titleStyleFour(index)
            }

            INDICATOR_STYLE_FIVE -> {
                titleStyleFive(index)
            }

            INDICATOR_STYLE_SIX -> {
                titleStyleSix(index)
            }

            INDICATOR_STYLE_SEVEN -> {
                titleStyleSeven(index)
            }

            INDICATOR_STYLE_COLOR -> {
                titleStyleCustomColor(index)
            }

            INDICATOR_STYLE_EIGHT -> {
                titleStyleEight(index)
            }

            INDICATOR_STYLE_NINE -> {
                titleStyleNine(index)
            }

            INDICATOR_STYLE_TEN -> {
                titleStyleTen(index)
            }

            INDICATOR_STYLE_ELEVEN -> {
                titleStyleEleven(index)
            }

            INDICATOR_STYLE_CUSTOM -> {
                titleStyleCustom(index)
            }

            else -> {
                null
            }
        }
    }

    override fun getCount(): Int {
        return indicators.size
    }

    override fun getIndicator(context: Context?): IPagerIndicator? {
        return when (indicatorStyle) {
            INDICATOR_STYLE_ONE -> {
                indicatorStyleOne()
            }

            INDICATOR_STYLE_TWO -> {
                indicatorStyleTwo()
            }

            INDICATOR_STYLE_SIX -> {
                indicatorStyleSix()
            }

            INDICATOR_STYLE_SEVEN -> {
                indicatorStyleSeven()
            }

            INDICATOR_STYLE_EIGHT -> {
                indicatorStyleEight()
            }

            INDICATOR_STYLE_NINE -> {
                indicatorStyleNine()
            }

            INDICATOR_STYLE_TEN -> {
                indicatorStyleTen()
            }

            INDICATOR_STYLE_ELEVEN -> {
                indicatorStyleEleven()
            }

            INDICATOR_STYLE_CUSTOM -> {
                indicatorStyleCustom()
            }

            INDICATOR_STYLE_COLOR -> {
                indicatorStyleCustomColor(linePagerIndicatorMode)
            }

            else -> {
                null
            }
        }
    }

    /**
     * 样式一
     */
    private fun titleStyleOne(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            setPadding(0, 0, 0, 0)
            context?.let {
                normalColor =
                    ResourcesCompat.getColor(context.resources, R.color.lib_framework_gray, null)
                selectedColor =
                    ResourcesCompat.getColor(context.resources, android.R.color.black, null)
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式二
     */
    private fun titleStyleTwo(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = SimplePagerTitleView(context)
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            context?.let {
                normalColor = ResourcesCompat.getColor(resources, R.color.lib_framework_gray, null)
                selectedColor = ResourcesCompat.getColor(resources, android.R.color.black, null)
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index

                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式三
     */
    private fun titleStyleThree(index: Int): CommonPagerTitleView {
        val commonPagerTitleView = CommonPagerTitleView(context)
        commonPagerTitleView.setContentView(R.layout.lib_framework_item_common_tab_three)
        val tvItem =
            commonPagerTitleView.findViewById<SongTypefaceTextView>(R.id.lib_framework_item_common_tab_three_content)
        val classifyName = indicators[index]
        val tvParams = tvItem.layoutParams
        tvParams.width = classifyName.length * 18f.roundPx() + 16f.roundPx()
        tvItem.layoutParams = tvParams
        val scale = 2.75f / (context?.resources?.displayMetrics?.scaledDensity ?: 2.75f)
        tvItem.textSize = 18f * scale
        tvItem.text = classifyName
        tvItem.isSelected = false
        themeColorThree?.let {
            tvItem.setTextColor(it)
        }
        commonPagerTitleView.setRepeatClickListener {
            //切换indicator
            indicator.onPageSelected(index)
            //切换fragment
            viewPager?.currentItem = index
            block?.invoke(index)
        }
        commonPagerTitleView.onPagerTitleChangeListener =
            object : CommonPagerTitleView.OnPagerTitleChangeListener {

                override fun onSelected(index: Int, totalCount: Int) {
                    if (!tvItem.isSelected) {
                        tvItem.isSelected = true
                        val animator = ValueAnimator.ofFloat(0f, 1f)
                        animator.duration = 200
                        animator.addUpdateListener { curValue ->
                            val enterPercent = curValue.animatedValue as Float
                            val tvParams = tvItem.layoutParams
                            tvParams.width =
                                classifyName.length * (18f + (6f * enterPercent)).roundPx() + 16f.roundPx()
                            tvItem.layoutParams = tvParams

                            val scale =
                                2.75f / (context?.resources?.displayMetrics?.scaledDensity ?: 2.75f)
                            tvItem.textSize = (18f + (6f * enterPercent)) * scale
                        }
                        animator.start()
                    }
                    trojan.debug("onSelected: $index")
                }

                override fun onDeselected(index: Int, totalCount: Int) {
                    if (tvItem.isSelected) {
                        tvItem.isSelected = false
                        val animator = ValueAnimator.ofFloat(0f, 1f)
                        animator.duration = 200
                        animator.addUpdateListener { curValue ->
                            val leavePercent = curValue.animatedValue as Float
                            val tvParams = tvItem.layoutParams
                            tvParams.width =
                                classifyName.length * (24f - (6f * leavePercent)).roundPx() + 16f.roundPx()
                            tvItem.layoutParams = tvParams

                            val scale =
                                2.75f / (context?.resources?.displayMetrics?.scaledDensity ?: 2.75f)
                            tvItem.textSize = (24f - (6f * leavePercent)) * scale
                        }
                        animator.start()
                    }
                    trojan.debug("onDeselected: $index")
                }

                override fun onLeave(
                    index: Int,
                    totalCount: Int,
                    leavePercent: Float,
                    leftToRight: Boolean
                ) {
                    trojan.debug("onLeave: $index")
                }

                override fun onEnter(
                    index: Int,
                    totalCount: Int,
                    enterPercent: Float,
                    leftToRight: Boolean
                ) {
                    trojan.debug("onEnter: $index")
                }
            }

        return commonPagerTitleView
    }

    /**
     * 样式四
     */
    private fun titleStyleFour(index: Int): CommonPagerTitleView {
        val commonPagerTitleView = CommonPagerTitleView(context)
        commonPagerTitleView.setContentView(R.layout.lib_framework_item_common_tab_four)
        val tvItem =
            commonPagerTitleView.findViewById<TextView>(R.id.lib_framework_item_common_tab_four_content)
        val params = tvItem.layoutParams
        // 小于等于6个平分展示，大于6个第七个展示一半
        if (indicators.size > 6) {
            params.width = (screenWidth - 16f.roundPx() - 4f.roundPx()) / 13 * 2 - 12f.roundPx()
        } else {
            params.width = (screenWidth - 16f.roundPx() - 4f.roundPx()) / 6 - 12f.roundPx()
        }
        val classifyName = indicators[index]
        tvItem.text = classifyName
        themeColorThree?.let {
            tvItem.setTextColor(it)
        }
        commonPagerTitleView.setRepeatClickListener {
            //切换indicator
            indicator.onPageSelected(index)
            //切换fragment
            viewPager?.currentItem = index
            block?.invoke(index)
        }
        commonPagerTitleView.onPagerTitleChangeListener =
            object : CommonPagerTitleView.OnPagerTitleChangeListener {
                override fun onSelected(index: Int, totalCount: Int) {
                    tvItem.isSelected = true
                }

                override fun onDeselected(index: Int, totalCount: Int) {
                    tvItem.isSelected = false
                }

                override fun onLeave(
                    index: Int,
                    totalCount: Int,
                    leavePercent: Float,
                    leftToRight: Boolean
                ) {
                }

                override fun onEnter(
                    index: Int,
                    totalCount: Int,
                    enterPercent: Float,
                    leftToRight: Boolean
                ) {
                }
            }

        return commonPagerTitleView
    }

    /**
     * 样式五
     */
    private fun titleStyleFive(index: Int): CommonPagerTitleView {
        val commonPagerTitleView = CommonPagerTitleView(context)
        commonPagerTitleView.setContentView(R.layout.lib_framework_item_common_tab_five)
        val tvItem =
            commonPagerTitleView.findViewById<TextView>(R.id.lib_framework_item_common_tab_five_content)
        val params = tvItem.layoutParams
        // 等于6个平分展示，其他正常展示
        if (indicators.size == 6) {
            params.width = (screenWidth - 16f.roundPx() - 4f.roundPx()) / 6 - 12f.roundPx()
            tvItem.setPadding(0, 0, 0, 0)
        } else {
            params.width = ConstraintLayout.LayoutParams.WRAP_CONTENT
        }
        val classifyName = indicators[index]
        tvItem.text = classifyName
        themeColorThree?.let {
            tvItem.setTextColor(it)
        }
        commonPagerTitleView.setRepeatClickListener {
            //切换indicator
            indicator.onPageSelected(index)
            //切换fragment
            viewPager?.currentItem = index
            block?.invoke(index)
        }
        commonPagerTitleView.onPagerTitleChangeListener =
            object : CommonPagerTitleView.OnPagerTitleChangeListener {
                override fun onSelected(index: Int, totalCount: Int) {
                    tvItem.isSelected = true
                    tvItem.typeface = Typeface.DEFAULT_BOLD
                }

                override fun onDeselected(index: Int, totalCount: Int) {
                    tvItem.isSelected = false
                    tvItem.typeface = Typeface.DEFAULT
                }

                override fun onLeave(
                    index: Int,
                    totalCount: Int,
                    leavePercent: Float,
                    leftToRight: Boolean
                ) {
                }

                override fun onEnter(
                    index: Int,
                    totalCount: Int,
                    enterPercent: Float,
                    leftToRight: Boolean
                ) {
                }
            }

        return commonPagerTitleView
    }

    /**
     * 样式六
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleSix(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = SimplePagerTitleView(context)
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            setPadding(16f.roundPx(), 0, 16f.roundPx(), 8f.roundPx())
            context?.let {
                normalColor = ResourcesCompat.getColor(resources, R.color.lib_framework_gray, null)
                selectedColor = ResourcesCompat.getColor(resources, android.R.color.black, null)
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index

                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式七
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleSeven(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            setPadding(0, 0, 0, 0)
            context?.let {
                normalColor =
                    ResourcesCompat.getColor(context.resources, R.color.lib_framework_gray, null)
                selectedColor =
                    ResourcesCompat.getColor(context.resources, android.R.color.black, null)
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }


    /**
     * 样式color
     *
     */
    private fun titleStyleCustomColor(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            }
        }
        simplePagerTitleView.apply {
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            text = indicators[index]
            context?.let {
                normalColor = ResourcesCompat.getColor(resources, R.color.lib_framework_gray, null)
                selectedColor = ResourcesCompat.getColor(resources, android.R.color.black, null)
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                indicator.onPageScrolled(index, 0.0f, 0)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式八
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleEight(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                this.requestLayout()
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                this.requestLayout()
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            letterSpacing = 0.03f
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            val textWidth =
                indicators[index].length * 14f.roundPx() + 26f.roundPx() + (indicators[index].length * textSize * letterSpacing)
            width = textWidth.toInt()
            setPadding(12f.roundPx(), 0, 12f.roundPx(), 4f.roundPx())
            context?.let {
//                // 0-黑色 1-白色
//                themeColorThree = if (Poseidon.getInt(CommonConstant.Config.FONT_COLOR, 0) == 0) {
//                    ResourcesCompat.getColor(context.resources, android.R.color.black, null)
//                } else {
//                    ResourcesCompat.getColor(context.resources, android.R.color.white, null)
//                }
//                normalColor = themeColorThree ?: ResourcesCompat.getColor(context.resources, android.R.color.black, null)
//                selectedColor = themeColorThree ?: ResourcesCompat.getColor(context.resources, android.R.color.black, null)
                normalColor = Color.parseColor("#333333")
                selectedColor = Color.parseColor("#046626")
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式九
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleNine(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                this.requestLayout()
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                this.requestLayout()
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            letterSpacing = 0.03f
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            val textStrWidth = computeTextLen(indicators[index])
            val textWidth =
                textStrWidth + 26f.roundPx() + (indicators[index].length * ((letterSpacing * 14f).roundPx()))
            width = textWidth.toInt()
            setPadding(12f.roundPx(), 0, 12f.roundPx(), 4f.roundPx())
            context?.let {
                normalColor = Color.parseColor("#7A7A7A")
                selectedColor = ResourcesCompat.getColor(
                    context.resources,
                    R.color.lib_framework_theme_color,
                    null
                )
            }
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式十
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleTen(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                // 必须重写，不然自定义颜色没用
                super.onSelected(index, totalCount)
                this.paint.isFakeBoldText = true
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, selectTextSize)
                this.requestLayout()
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                this.paint.isFakeBoldText = false
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, unSelectTextSize)
                this.requestLayout()
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, unSelectTextSize)
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            setPadding(0, 0, 0, 0)
            normalColor = unSelectTextColor
            selectedColor = selectTextColor
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }


    private fun titleStyleEleven(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                // 必须重写，不然自定义颜色没用
                super.onSelected(index, totalCount)
                // 防止重复调用，如果不做判断会无限调用
                if (!isSelected) {
                    isSelected = true
                    this.paint.isFakeBoldText = true
                    val animator = ValueAnimator.ofFloat(0f, 1f)
                    animator.duration = 200
                    animator.addUpdateListener { _ ->
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, selectTextSize)
                    }
                    animator.start()
                }
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                // 防止重复调用，如果不做判断会无限调用
                if (isSelected) {
                    isSelected = false
                    this.paint.isFakeBoldText = false
                    val animator = ValueAnimator.ofFloat(0f, 1f)
                    animator.duration = 200
                    animator.addUpdateListener { _ ->
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, unSelectTextSize)
                    }
                    animator.start()
                }
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, unSelectTextSize)
            val textStrWidth = computeTextLen(indicators[index])
            val textWidth =
                textStrWidth + 26f.roundPx() + (indicators[index].length * ((letterSpacing * 14f).roundPx()))
            width = textWidth.toInt()
            setPadding(12f.roundPx(), 20, 12f.roundPx(), 0)
            normalColor = unSelectTextColor
            selectedColor = selectTextColor
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式-自定义
     *
     * 从左到右依此展示，item左右padding设置16dp，下padding设置8dp
     */
    private fun titleStyleCustom(index: Int): SimplePagerTitleView {
        val simplePagerTitleView = object : SimplePagerTitleView(context) {
            override fun onSelected(index: Int, totalCount: Int) {
                // 必须重写，不然自定义颜色没用
                super.onSelected(index, totalCount)
                // 防止重复调用，如果不做判断会无限调用
                if (!isSelected) {
                    isSelected = true
                    this.paint.isFakeBoldText = true
                    val animator = ValueAnimator.ofFloat(0f, 1f)
                    animator.duration = 200
                    animator.addUpdateListener { curValue ->
                        val enterPercent = curValue.animatedValue as Float
                        val scale =
                            2.75f / (context?.resources?.displayMetrics?.scaledDensity ?: 2.75f)
                        val textSizeNum =
                            (unSelectTextSize + ((selectTextSize - unSelectTextSize) * enterPercent)) * scale
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSizeNum)
                    }
                    animator.start()
                }
            }

            override fun onDeselected(index: Int, totalCount: Int) {
                super.onDeselected(index, totalCount)
                // 防止重复调用，如果不做判断会无限调用
                if (isSelected) {
                    isSelected = false
                    this.paint.isFakeBoldText = false
                    val animator = ValueAnimator.ofFloat(0f, 1f)
                    animator.duration = 200
                    animator.addUpdateListener { curValue ->
                        val leavePercent = curValue.animatedValue as Float
                        val scale =
                            2.75f / (context?.resources?.displayMetrics?.scaledDensity ?: 2.75f)
                        val textSizeNum =
                            (selectTextSize - ((selectTextSize - unSelectTextSize) * leavePercent)) * scale
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSizeNum)
                    }
                    animator.start()
                }
            }
        }
        simplePagerTitleView.apply {
            text = indicators[index]
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, unSelectTextSize)
            width = when (index) {
                0 -> {
                    tabWidth / indicators.size + indicator.paddingLeft
                }

                indicators.size - 1 -> {
                    tabWidth / indicators.size + indicator.paddingRight
                }

                else -> {
                    tabWidth / indicators.size
                }
            }
            setPadding(0, 0, 0, 0)
            normalColor = unSelectTextColor
            selectedColor = selectTextColor
            setOnClickListener {
                //切换indicator
                indicator.onPageSelected(index)
                //切换fragment
                viewPager?.currentItem = index
                block?.invoke(index)
            }
        }
        return simplePagerTitleView
    }

    /**
     * 样式一
     */
    private fun indicatorStyleOne(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        LinePagerIndicator.MODE_WRAP_CONTENT
        indicator.apply {
            mode = 2
            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
                setColors(
                    ResourcesCompat.getColor(
                        context.resources,
                        R.color.lib_framework_indicator_color,
                        null
                    )
                )
            }
        }
        return indicator
    }

    /**
     * 样式二
     */
    private fun indicatorStyleTwo(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = 1
//            lineWidth = 32f.roundPx().toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
                setColors(
                    ResourcesCompat.getColor(
                        context.resources,
                        R.color.lib_framework_orange,
                        null
                    )
                )
            }
        }
        return indicator
    }

    /**
     * 样式六
     *
     * 指示器文字内容宽度，黄色，高2dp
     */
    private fun indicatorStyleSix(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = 1
//            lineWidth = 32f.roundPx().toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
                setColors(
                    ResourcesCompat.getColor(
                        context.resources,
                        R.color.lib_framework_orange,
                        null
                    )
                )
            }
        }
        return indicator
    }

    /**
     * 样式七
     * 指示器颜色为主题色
     * 如果页面大于3个，指示器的宽度与文字相同，否则平分屏幕宽度
     */
    private fun indicatorStyleSeven(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = if (indicators.size > 3) {
                1
            } else {
                2
            }
            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
                setColors(
                    ResourcesCompat.getColor(
                        context.resources,
                        R.color.lib_framework_indicator_color,
                        null
                    )
                )
            }
        }
        return indicator
    }

    /**
     * 样式八
     */
    private fun indicatorStyleEight(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = 1
            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
//                // 0-黑色 1-白色
//                themeColorThree = if (Poseidon.getInt(CommonConstant.Config.FONT_COLOR, 0) == 0) {
//                    ResourcesCompat.getColor(context.resources, android.R.color.black, null)
//                } else {
//                    ResourcesCompat.getColor(context.resources, android.R.color.white, null)
//                }
                themeColorThree = Color.parseColor("#046626")
                val bgColor = themeColorThree
                setColors(bgColor)
            }
        }
        return indicator
    }

    /**
     * 样式九
     */
    private fun indicatorStyleNine(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = LinePagerIndicator.MODE_WRAP_CONTENT
//            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            context?.let {
                themeColorThree = Color.parseColor("#046626")
                val bgColor = themeColorThree
                setColors(bgColor)
            }
        }
        return indicator
    }

    /**
     * 样式-样式十
     * 指示器颜色为主题色
     * 如果页面大于3个，指示器的宽度与文字相同，否则平分屏幕宽度
     */
    private fun indicatorStyleTen(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = if (indicators.size > 3) {
                LinePagerIndicator.MODE_WRAP_CONTENT
            } else {
                LinePagerIndicator.MODE_MATCH_EDGE
            }
//            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            setColors(indicatorColor)
        }
        return indicator
    }


    /**
     * 样式-样式十一
     */
    private fun indicatorStyleEleven(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        LinePagerIndicator.MODE_WRAP_CONTENT
        indicator.apply {
            mode = 2
            lineWidth = 13f.roundPx().toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            setColors(indicatorColor)
        }
        return indicator
    }

    /**
     * 样式-自定义
     * 指示器颜色为主题色
     * 如果页面大于3个，指示器的宽度与文字相同，否则平分屏幕宽度
     */
    private fun indicatorStyleCustom(): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = 1
//            mode = if (indicators.size > 3) {
//                1
//            } else {
//                0
//            }
//            lineWidth = (tabWidth / (if (indicators.size > 0) indicators.size else 1)).toFloat()
            lineHeight = 2f.roundPx().toFloat()
            roundRadius = 2f.roundPx().toFloat()
            setColors(indicatorColor)
        }
        return indicator
    }


    /**
     * 样式-自定义
     * 如果页面大于3个，指示器的宽度与文字相同，否则平分屏幕宽度
     */
    private fun indicatorStyleCustomColor(linePagerIndicatorMode: Int = LinePagerIndicator.MODE_MATCH_EDGE): LinePagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.apply {
            mode = linePagerIndicatorMode
            setColors(indicatorColor)
            lineHeight = 2f.px()
            roundRadius = 1f.px()
        }
        return indicator
    }

    /**
     * 设置样式三的主题颜色
     */
    fun setThreeStyleThemeColor(color: Int) {
        // Poseidon.getInt(CommonConstant.Config.FONT_COLOR, 0) // 0-黑色 1-白色
        if (themeColorThree != color) {
            themeColorThree = color
            notifyDataSetChanged()
        }
    }

    companion object {
        /**
         * 自定义
         */
        const val INDICATOR_STYLE_CUSTOM = -1

        /**
         * 自定义指示器颜色
         */
        const val INDICATOR_STYLE_COLOR = -2
        const val INDICATOR_STYLE_ONE = 0
        const val INDICATOR_STYLE_TWO = 1
        const val INDICATOR_STYLE_THREE = 2
        const val INDICATOR_STYLE_FOUR = 3
        const val INDICATOR_STYLE_FIVE = 4
        const val INDICATOR_STYLE_SIX = 5
        const val INDICATOR_STYLE_SEVEN = 6
        const val INDICATOR_STYLE_EIGHT = 7
        const val INDICATOR_STYLE_NINE = 8
        const val INDICATOR_STYLE_TEN = 9
        const val INDICATOR_STYLE_ELEVEN = 10
    }
}