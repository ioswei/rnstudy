package com.sisyphe.market.view.themebook

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.forEach
import androidx.core.view.get
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewThemeBookAnimBookHeadViewBinding
import com.sisyphe.mobile.databinding.LibMarketViewThemeBookAnimHeadLastItemViewBinding
import com.sisyphe.market.view.themebook.anim.AnimConfig
import com.sisyphe.market.view.themebook.anim.ShowCloseAnim
import com.sisyphe.market.view.themebook.utils.ClickUtil
import com.sisyphe.market.view.themebook.utils.ColorUtil
import com.sisyphe.market.view.themebook.utils.HeadViewSize.InstanceHelper.sSingle
import com.sisyphe.market.view.themebook.utils.RandomClickUtil
import com.sisyphe.toolkit.roundPx


/**
 * 主题找书ui页面
 */
class BookHeadView(
    private val context: Context,
    private val mLayoutPoints: FrameLayout,
    private val callback: BookHeadViewClickCallback?
) {
    private lateinit var mRoundedImageView: RoundedImageView
    private lateinit var mRandomCallback: RandomStateListener

    /**
     * 中心按钮样式及数据
     */
    fun showCenterView(
        startX: Int,
        startY: Int,
        drawViewStateCallback: DrawViewStateCallback?
    ) {
        mRoundedImageView = RoundedImageView(context)
        val leoParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        leoParams.leftMargin = startX
        leoParams.topMargin = startY
        val viewSize = sSingle.getCenterViewSize()
        leoParams.width = viewSize
        leoParams.height = viewSize

        if (Cache.userInfo != null) {
            mRoundedImageView.loadSrcImage(
                url = Cache.userInfo?.avatarUrl ?: "",
                placeResource = R.drawable.lib_framework_man,
                errorResource = R.drawable.lib_framework_man,
                isCircleCrop = true
            )
        } else {
            mRoundedImageView.setImageResource(R.drawable.lib_framework_man)
        }

        mRoundedImageView.tag = "center"
        mLayoutPoints.addView(mRoundedImageView, leoParams)
        mRoundedImageView.setRepeatClickListener {
            if (!ClickUtil.getInstance().isAbleToClick()) {
                return@setRepeatClickListener
            }
        }
        drawViewStateCallback?.done(mRoundedImageView)
    }


    /**
     * 第一层外圈的item
     */
    fun showFirstCenterItemView(
        startX: Int,
        startY: Int,
        itemBean: TopicAnimEntity,
        drawViewStateCallback: DrawViewStateCallback?
    ) {
        val binding = LibMarketViewThemeBookAnimBookHeadViewBinding.inflate(LayoutInflater.from(context))
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.text = itemBean.categoryName
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageCount.text = String.format("%s本", itemBean.amount)
        val colorIndex = ColorUtil.getInstance().getColorIndex(itemBean.categoryCode)
        itemBean.bgColorIndex = colorIndex
        val color = ColorUtil.getInstance().colorList[itemBean.bgColorIndex]
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.setImageResource(color)
        val frameParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        frameParams.leftMargin = startX
        frameParams.topMargin = startY
        val id = if (itemBean.hasCopyItem) {
            itemBean.parentCategoryCode
        } else {
            itemBean.categoryCode
        }

        binding.root.setRepeatClickListener {
            if (!itemBean.isOpen) {
                itemBean.nowChooseBg = ColorUtil.getInstance().getColorFromCode(id)
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.background = createViewBorder(itemBean.nowChooseBg)
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 0.7f
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.alpha = 0.7f
                showDelayedFrame(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, binding.libMarketViewThemeBookAnimBookHeadViewWriteBg)
            } else {
                binding.libMarketViewThemeBookAnimBookHeadViewWriteBg.visibility = View.INVISIBLE
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.visibility = View.INVISIBLE
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 1f
            }
            callback?.onClick(itemBean, binding.root)
        }
        binding.root.tag = itemBean.categoryCode
        mLayoutPoints.addView(binding.root, frameParams)
        drawViewStateCallback?.done(binding.root)
    }


    /**
     * copy按钮
     * 出来的按钮样式
     */
    fun showCopyCenterView(
        startX: Int,
        startY: Int,
        itemBean: TopicAnimEntity,
        drawViewStateCallback: DrawViewStateCallback?
    ) {
        val binding = LibMarketViewThemeBookAnimBookHeadViewBinding.inflate(LayoutInflater.from(context))
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.text = setMaxCharsSize(itemBean.categoryName)
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageCount.text = String.format("%s本", itemBean.amount)
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.setImageResource(itemBean.nowChooseBg)

        val frameParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        frameParams.leftMargin = startX
        frameParams.topMargin = startY
        binding.root.setRepeatClickListener {
            if (!itemBean.isOpen) {
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.background = createViewBorder(itemBean.nowChooseBg)
                showDelayedFrame(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, binding.libMarketViewThemeBookAnimBookHeadViewWriteBg)
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 0.7f
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.alpha = 0.7f
            } else {
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.visibility = View.INVISIBLE
                binding.libMarketViewThemeBookAnimBookHeadViewWriteBg.visibility = View.INVISIBLE
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 1f
            }
            callback?.onClick(itemBean, binding.root)
        }

        if (itemBean.categoryName.length < 5) {
            binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 16f
        } else if (itemBean.categoryName.length < 6) {
            binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 15f
        } else {
            binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 14f
        }

        binding.root.tag = itemBean.categoryCode
        mLayoutPoints.addView(binding.root, frameParams)
        parentViewToFront(itemBean.parentId)
        drawViewStateCallback?.done(binding.root)
    }


    /**
     * 非第一圈外圈按钮样式
     * 不同主题，颜色也不同
     * 不同数量书籍，item大小不同，字体大小不同
     */
    fun showBesidesFirstCenterItemView(
        startX: Int,
        startY: Int,
        itemBean: TopicAnimEntity,
        drawViewStateCallback: DrawViewStateCallback?
    ) {
        val binding = LibMarketViewThemeBookAnimBookHeadViewBinding.inflate(LayoutInflater.from(context))
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.text = setMaxCharsSize(itemBean.categoryName)
        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageCount.text = String.format("%s本", itemBean.amount)

        val color: Int
        if (itemBean.realLeve >= 5) {
            color = ColorUtil.getInstance().getOutLayerColorFromCode(itemBean.firstParentCategoryCode, itemBean.bgColorIndex)
        } else {
            val colorIndex = ColorUtil.getInstance().getColorItemIndex()
            itemBean.bgColorIndex = colorIndex
            //以第一圈5个大圆的id作为判断的标识
            color = ColorUtil.getInstance().getColorFromCodeAndIndex(itemBean.firstParentCategoryCode, itemBean.bgColorIndex)
        }

        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.setImageResource(color)
        itemBean.nowChooseBg = color

        //不同圆圈大小以及对应文字大小
        if (!itemBean.isCenterView) {
            when (itemBean.topicType) {
                "3" -> {
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg, 96.roundPx(), 96.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, 106.roundPx(), 106.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewWriteBg, 105.roundPx(), 105.roundPx())
                    if (itemBean.categoryName.length < 5) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 16f
                    } else if (itemBean.categoryName.length < 6) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 15f
                    } else {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 14f
                    }
                }

                "2" -> {
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg, 88.roundPx(), 88.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, 98.roundPx(), 98.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewWriteBg, 97.roundPx(), 97.roundPx())
                    if (itemBean.categoryName.length < 5) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 16f
                    }
                    if (itemBean.categoryName.length < 6) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 14f
                    } else {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 13f
                    }
                }

                else -> {
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg, 72.roundPx(), 72.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, 82.roundPx(), 82.roundPx())
                    setViewSize(binding.libMarketViewThemeBookAnimBookHeadViewWriteBg, 81.roundPx(), 81.roundPx())
                    if (itemBean.categoryName.length < 5) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 13f
                    } else if (itemBean.categoryName.length < 6) {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 12f
                    } else {
                        binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageTitle.textSize = 11f
                    }
                }
            }
        }

        val frameParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        frameParams.leftMargin = startX
        frameParams.topMargin = startY
        binding.root.setRepeatClickListener {
            if (!itemBean.isOpen) {
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.background = createViewBorder(itemBean.nowChooseBg)
                showDelayedFrame(binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder, binding.libMarketViewThemeBookAnimBookHeadViewWriteBg)
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 0.7f
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.alpha = 0.7f
            } else {
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBorder.visibility = View.INVISIBLE
                binding.libMarketViewThemeBookAnimBookHeadViewRoundedImageBg.alpha = 1f
                binding.libMarketViewThemeBookAnimBookHeadViewWriteBg.visibility = View.INVISIBLE
            }
            callback?.onClick(itemBean, binding.root)
        }
        binding.root.tag = itemBean.categoryCode
        mLayoutPoints.addView(binding.root, frameParams)
        parentViewToFront(itemBean.parentId)
        drawViewStateCallback?.done(binding.root)
    }

    /**
     * 最后一级 书本样式
     * 数据样式
     */
    fun showLastItemView(
        startX: Int,
        startY: Int,
        itemBean: TopicAnimEntity,
        drawViewStateCallback: DrawViewStateCallback?
    ) {
        val binding = LibMarketViewThemeBookAnimHeadLastItemViewBinding.inflate(LayoutInflater.from(context))
        binding.root.tag = itemBean.categoryCode
        binding.root.setRepeatClickListener { callback?.onClick(itemBean, binding.root) }

        val frameParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        //动态设置view宽度，如果字体大于12个，及宽度增加
        if (itemBean.categoryName.length >= 12) {
            binding.libMarketViewThemeBookAnimHeadLastItemViewShadow.apply {
                layoutParams.width = 123.roundPx()
                layoutParams.height = ConstraintLayout.LayoutParams.WRAP_CONTENT
            }
        }

        binding.libMarketViewThemeBookAnimHeadLastItemViewTitle.text = itemBean.categoryName
        binding.libMarketViewThemeBookAnimHeadLastItemViewCount.text = String.format("%s本 >", itemBean.amount)

        if (itemBean.appImgUrl.size >= 1 && itemBean.appImgUrl[0].isNotEmpty()) {
            binding.libMarketViewThemeBookAnimHeadLastItemViewRank1Bg.loadSrcImage(
                url = itemBean.appImgUrl[0],
                placeResource = R.mipmap.lib_framework_new_book_pld,
            )
        }


        if (itemBean.appImgUrl.size >= 2 && itemBean.appImgUrl[1].isNotEmpty()) {
            binding.libMarketViewThemeBookAnimHeadLastItemViewRank2Bg.loadSrcImage(
                url = itemBean.appImgUrl[1],
                placeResource = R.mipmap.lib_framework_new_book_pld,
            )
        }

        if (itemBean.appImgUrl.size >= 3 && itemBean.appImgUrl[2].isNotEmpty()) {
            binding.libMarketViewThemeBookAnimHeadLastItemViewRank3Bg.loadSrcImage(
                url = itemBean.appImgUrl[2],
                placeResource = R.mipmap.lib_framework_new_book_pld,
            )
        }

        frameParams.leftMargin = startX
        frameParams.topMargin = startY
        mLayoutPoints.addView(binding.root, frameParams)
        parentViewToFront(itemBean.parentId)
        drawViewStateCallback?.done(binding.root)
    }


    /**
     * 动态生成shape
     * 圆圈点击的按钮效果
     */
    private fun createViewBorder(color: Int): Drawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.OVAL
        val resourcesColor = context.resources.getColor(color, context.resources.newTheme())
        drawable.setStroke(2.roundPx(), resourcesColor)
        drawable.setColor(Color.parseColor("#ffffff"))
        return drawable
    }


    /**
     *设置Textview每行文字最大显示个数
     */
    private fun setMaxCharsSize(title: String): StringBuilder {
        val sb = StringBuilder()
        if (title.length > 6) {
            if (title.length < 12) {
                val halfLength = title.length / 2
                val line1 = title.substring(0, halfLength)
                sb.append(line1).append("\n")
                val line2 = title.substring(halfLength, title.length)
                sb.append(line2)
            } else {
                val line1 = title.substring(0, 6)
                sb.append(line1).append("\n")
                val line2 = title.substring(6, title.length)
                sb.append(line2)
            }
        } else {
            if (title.length > 3) {
                val halfLength = title.length / 2
                val line1 = title.substring(0, halfLength)
                sb.append(line1).append("\n")
                val line2 = title.substring(halfLength, title.length)
                sb.append(line2)
            } else {
                sb.append(title)
            }
        }
        return sb
    }


    /**
     * 父类永远置于顶端
     */
    private fun parentViewToFront(parentId: String) {
        val parentView = getViewById(parentId)
        parentView?.bringToFront()
    }


    /***
     * 通过id得到view
     */
    private fun getViewById(tag: String): View? {
        mLayoutPoints.forEach {
            if (it.tag == tag) {
                return it
            }
        }
        return null
    }


    private fun setViewSize(view: View, width: Int, height: Int) {
        view.layoutParams.width = width
        view.layoutParams.height = height
    }


    /***
     * 关闭某个item 下面的全部数据
     * 1 得到需要移除关的view以及画线集合
     * 2 一个一个添加对应返回动画
     * 3 动画完成后移除
     * 4 重复点计算也需要移除
     * reactPoint :删除当个重复点击位置记录
     * reactGroupPoint ：删除整组重复点击位置记录
     */
    fun closeItemView(
        itemBean: TopicAnimEntity,
        lineImageView: LineImageView,
        reactSinglePoint: ArrayList<TopicAnimEntity.RectPoint>,
        reactGroupPoint: ArrayList<TopicAnimEntity.RectPoint>,
        viewStateChange: BookAnimView.ViewStateChange,
        closeAnimListener: ShowCloseAnim.CloseAnimListener
    ) {
        if (itemBean.children.size <= 0) {
            closeAnimListener.isDone()
            return
        }

        //直接隐藏层
        val hideOtherItemCodeList = mutableListOf<String>()
        //需要执行动画层
        val closeItemCodeList = mutableListOf<String>()

        itemBean.children.forEach {
            closeItemCodeList.add(it.categoryCode)
            if (it.children.size > 0 && it.isOpen) {
                //添加复制出来的item 数据
                hideOtherItemCodeList.add(it.categoryCode + "_copy")
                getHideViewId(it, hideOtherItemCodeList as ArrayList<String>)
            }
        }

        //添加复制出来的item 数据
        if (itemBean.categoryCode.contains("_copy")) {
            //点击的是复制出来的中心
            closeItemCodeList.add(0, itemBean.categoryCode)
            //也需要动态修改原按钮的状态及效果
            restoreHeadViewStata(itemBean)
        } else {
            //点击的是没复制的中心
            closeItemCodeList.add(0, itemBean.categoryCode + "_copy")
        }

        //开始收回动画
        backAnim(
            lineImageView,
            closeItemCodeList as ArrayList<String>,
            hideOtherItemCodeList as ArrayList<String>,
            viewStateChange,
            closeAnimListener
        )

        //删除之前的重复位置判断
        cleanRectPoint(reactSinglePoint, reactGroupPoint, closeItemCodeList, hideOtherItemCodeList)
    }


    /***
     * 计算得到需要隐藏层的view id 集合
     */
    private fun getHideViewId(topicAnimEntityItem: TopicAnimEntity, closeOtherItemCodeList: ArrayList<String>) {
        closeOtherItemCodeList.add(topicAnimEntityItem.categoryCode + "_copy")
        topicAnimEntityItem.children.forEach { childrenItem ->
            closeOtherItemCodeList.add(childrenItem.categoryCode)
            if (childrenItem.children.size > 0) {
                getHideViewId(childrenItem, closeOtherItemCodeList)
            }
        }
    }

    /**
     * 加延迟的原因是因为需要动画显示完成后再显示边框效果
     */
    private fun showDelayedFrame(view: View, viewBg: View?) {
        Handler(Looper.getMainLooper()).postDelayed({
            view.visibility = View.VISIBLE
            viewBg?.visibility = View.VISIBLE
        }, AnimConfig.CLICK_VIEW_ANIM_SPEED)
    }


    /**
     * 点击复制出来的item 后
     * 对应的原item 状态特效也对应的修改
     */
    private fun restoreHeadViewStata(bean: TopicAnimEntity) {
        var convertId = bean.categoryCode
        if (convertId.contains("_copy")) {
            val end = convertId.indexOf("_copy")
            convertId = convertId.substring(0, end)
        }
        val count = mLayoutPoints.childCount
        for (i in 0 until count) {
            val view = mLayoutPoints[i]
            val tag = view.tag
            if (convertId == tag) {
                val textView = view.findViewById<TextView>(R.id.lib_market_view_theme_book_anim_book_head_view_rounded_image_border)
                textView?.visibility = View.INVISIBLE

                val roundedWriteImageView = view.findViewById<RoundedImageView>(R.id.lib_market_view_theme_book_anim_book_head_view_write_bg)
                roundedWriteImageView?.visibility = View.INVISIBLE

                val roundedImageView = view.findViewById<RoundedImageView>(R.id.lib_market_view_theme_book_anim_book_head_view_rounded_image_bg)
                roundedImageView?.alpha = 1f

            }
        }
    }


    /**
     * 清理位置计算模型
     */
    private fun cleanRectPoint(
        reactSinglePoint: ArrayList<TopicAnimEntity.RectPoint>,
        reactGroupPoint: ArrayList<TopicAnimEntity.RectPoint>,
        mCloseItemCodeList: ArrayList<String>,
        closeOtherItemCodeList: ArrayList<String>,
    ) {
        val closeItemCodeList = mutableListOf<TopicAnimEntity.RectPoint>()
        reactSinglePoint.forEach { point ->
            mCloseItemCodeList.forEach {
                if (point.id == it) {
                    closeItemCodeList.add(point)
                }
            }

            closeOtherItemCodeList.forEach {
                if (point.id == it) {
                    closeItemCodeList.add(point)
                }
            }
        }
        //单个item位置确认
        closeItemCodeList.forEach {
            reactSinglePoint.remove(it)
        }

        //整组位置确认
        val closeGroupItemCodeList = mutableListOf<TopicAnimEntity.RectPoint>()
        reactGroupPoint.forEach { point ->
            mCloseItemCodeList.forEach {
                if (point.id == it) {
                    closeGroupItemCodeList.add(point)
                }
            }
            closeOtherItemCodeList.forEach {
                if (point.id == it) {
                    closeGroupItemCodeList.add(point)
                }
            }
        }
        //单个item位置确认
        closeGroupItemCodeList.forEach {
            reactGroupPoint.remove(it)
        }

    }

    /**
     * 收回动画总共分为3步
     * 删除不执行动画的view和线
     * 1：子中心抖动
     * 2：item 向子中心收回
     * 3：子中心回到主中心
     */
    private fun backAnim(
        mLineImageView: LineImageView,
        closeItemCodeList: ArrayList<String>,
        closeOtherItemCodeList: ArrayList<String>,
        viewStateChange: BookAnimView.ViewStateChange,
        closeAnimListener: ShowCloseAnim.CloseAnimListener
    ) {
        val showCloseAnim = ShowCloseAnim(
            mLayoutPoints,
            mLineImageView,
            closeItemCodeList,
            closeOtherItemCodeList,
        )
        showCloseAnim.start(viewStateChange, closeAnimListener)
    }


    fun setSimulateClickListener(randomCallback: RandomStateListener) {
        mRandomCallback = randomCallback
    }

    /**
     * 模拟用户点击
     */
    fun simulateClick() {

        Log.d("simulateClick", "--" + ClickUtil.getInstance().isAbleToClick())
        //如果正在随机中就不能再次触发随机
        if (!ClickUtil.getInstance().isAbleToClick()) {
            return
        }

        mRandomCallback.randomStart()
        ClickUtil.getInstance().mHasShowRandom = true
        val randomClickUtil = RandomClickUtil(mLayoutPoints)
        randomClickUtil.start(context, object : RandomClickUtil.RandomListener {
            override fun randomDone() {
                ClickUtil.getInstance().mHasShowRandom = false
                mRandomCallback.randomDone()
            }
        })
    }

    /**
     * 绘制完成回调
     */
    interface DrawViewStateCallback {
        fun done(view: View?)
    }


    /**
     * 随便看看回调
     */
    interface RandomStateListener {
        fun randomDone()
        fun randomStart()
        fun clickAnimStart()
        fun clickAnimEnd()

    }


    /**
     * 点击事件回调
     */

    interface BookHeadViewClickCallback {
        fun onClick(bean: TopicAnimEntity, view: View?)
    }
}