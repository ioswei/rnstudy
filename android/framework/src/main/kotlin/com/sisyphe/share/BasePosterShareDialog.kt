package com.sisyphe.share

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogSharePosterBaseLayoutBinding
import com.sisyphe.share.adapter.SharePosterStyleAdapter
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint


/**
 * 海报分享base-弹窗
 */
@AndroidEntryPoint
class BasePosterShareDialog @JvmOverloads constructor(
    private val pagePosterType: PagePosterType,
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog("#4D000000", shareListener, activity, block) {

    /**
     * 今日每日一图图片地址
     */
    private var todayImageUrl: String? = null

    /**
     * 海报集合
     */
    private val bitmapArrList = ArrayList<PosterBitmapEntity>()

    private var posterBinding: LibFrameworkDialogSharePosterBaseLayoutBinding? = null

    private val mAdapter: SharePosterStyleAdapter by lazy {
        //海报样式的个数
        val styleCount = when (pagePosterType) {
            PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM -> 1

            PagePosterType.PAGE_TYPE_POSTER_GOOD,
            PagePosterType.PAGE_TYPE_POSTER_STATIONERY -> 2

            PagePosterType.PAGE_TYPE_POSTER_CALENDAR -> 3

            else -> 1
        }
        val qrCodeColor = if (PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL == pagePosterType || PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MATERIAL_MEDAL == pagePosterType) {
            "#817466"
        } else {
            "#004F23"
        }
        val isShowQrBackground = !(PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL == pagePosterType || PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MATERIAL_MEDAL == pagePosterType)
        SharePosterStyleAdapter(
            context,
            pagePosterType,
            styleCount = styleCount,
            data = data,
            qrcodeBitmap = createQR(false, data?.qrUrl ?: "", isShowBackground = isShowQrBackground, color = qrCodeColor)
        ) {
            if (posterBmp == null) {
                posterBmp = it.bitmap
            }
            val cur = bitmapArrList.filter { cur -> cur.type.type == it.type.type }
            if (cur.isNotEmpty()) {
                cur[0].bitmap = it.bitmap
            } else {
                bitmapArrList.add(it)
            }
        }
    }

    override fun getCustomView(): View? {
        posterBinding = LibFrameworkDialogSharePosterBaseLayoutBinding.inflate(LayoutInflater.from(context), null, false)

        initPosterView()
        if (pagePosterType == PagePosterType.PAGE_TYPE_POSTER_CALENDAR) {
            todayImageUrl = if (data?.calendarObject?.url?.isNotEmpty() == true) {
                data.calendarObject.url
            } else {
                Poseidon.getString(CommonConstant.Config.FOCUS_IMAGE)
            }
            mAdapter.setTodayImageUrl(todayImageUrl)
        }
        return posterBinding?.root
    }

    private fun initPosterView() {
        delBackground(0)

        posterBinding?.apply {
            libShareDialogPosterMainTitleBar.apply {
                layoutParams = (layoutParams as LayoutParams).apply {
                    setMargins(0, statusBarHeight(), 0, 0)
                }
            }
            libShareDialogPosterMainClose.setRepeatClickListener {
                dismiss()
            }

            libShareDialogPosterStyleRv.apply {
                layoutManager = LinearLayoutManager(context).apply {
                    orientation = LinearLayoutManager.HORIZONTAL
                    isAutoMeasureEnabled = true
                }
                adapter = mAdapter
                addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        outRect.right = 16f.roundPx()
                    }
                })
                val pagerSnapHelper = object : PagerSnapHelper() {
                    override fun findTargetSnapPosition(layoutManager: RecyclerView.LayoutManager?, velocityX: Int, velocityY: Int): Int {
                        val targetPos = super.findTargetSnapPosition(layoutManager, velocityX, velocityY)
                        delBackground(targetPos)
                        return targetPos
                    }
                }
                pagerSnapHelper.attachToRecyclerView(this)
            }
        }
    }


    override fun shareChannel(channel: String) {
    }


    /**
     * 处理背景
     */
    private fun delBackground(targetPos: Int) {
        posterBmp = if (bitmapArrList.any { targetPos == it.type.type }) {
            bitmapArrList.filter { targetPos == it.type.type }[0].bitmap
        } else {
            null
        }
        when (pagePosterType) {
            PagePosterType.PAGE_TYPE_POSTER_CALENDAR -> when (targetPos) {
                0 -> data?.let { shareObject ->
                    val festival = shareObject.calendarObject?.festival
                    festival?.let {
                        setCalenderOneBackground(it)
                    }
                }

                1 -> {
                    if (!todayImageUrl.isNullOrEmpty()) {
                        setCustomBackground(isBlur = true, coverUrl = todayImageUrl)
                    }
                }

                2 -> data?.let { shareObject ->
                    val festival = shareObject.calendarObject?.festival
                    festival?.let {
                        setCalenderBackground(it)
                    }
                }
            }

            PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM,
            PagePosterType.PAGE_TYPE_POSTER_GOOD,
            PagePosterType.PAGE_TYPE_POSTER_STATIONERY -> {
                data?.normalObject?.coverUrl?.let {
                    setCustomBackground(
                        isShowMantle = false,
                        mantleColor = "#4D000000",
                        isBlur = true,
                        coverUrl = it,
                        pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                    )
                }
            }

            PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_BOOK_PARK_PUBLISH -> {
                posterBinding?.libShareDialogPosterStyleTexture?.visibility = View.GONE
                setCustomBackground(
                    isShowMantle = true,
                    mantleColor = "#BF9A6B",
                    isBlur = false,
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_VIDEO,
            PagePosterType.PAGE_TYPE_POSTER_ACTIVITY -> {
                data?.normalObject?.coverUrl?.let {
                    setCustomBackground(
                        isBlur = true,
                        coverUrl = it,
                        pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                    )
                }
            }

            PagePosterType.PAGE_TYPE_POSTER_MULTI_BOOKS -> {
                setCustomBackground(
                    isBlur = true,
                    coverUrl = data?.normalObject?.majorImageUrl,
                    pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_BOOKS_HEAVY -> {
                setCustomBackground(
                    isBlur = true,
                    coverUrl = data?.normalObject?.coverUrl,
                    pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_BOOKS_ACTIVITY_TYPE -> {
                setCustomBackground(
                    isBlur = true,
                    coverUrl = data?.normalObject?.majorImageUrl,
                    pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_BOOKS -> {
                setCustomBackground(
                    isBlur = true,
                    coverUrl = data?.normalObject?.majorImageUrl,
                    pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_BOOK_DIGEST_SINGLE,
            PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_SINGLE -> {
                setCustomBackground(
                    isBlur = true,
                    local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_calendar_bg, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_DETAIL,
            PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_DETAIL,
            PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_LIST -> {
                setCustomBackground(
                    isBlur = true,
                    coverUrl = data?.bookDigestObject?.coverImageUrl,
                    pld = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_new_book_pld, null)
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_COMMENT_SINGLE -> {
                when (data?.commentObject?.commentedObject?.type) {
                    2 -> {
                        /* 阅历 */
                        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_calendar_bg, null))
                    }

                    4 -> {
                        /* 天地千问 */
                        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_share_shape_comment_bg, null))
                    }

                    1, 3, 5, 6, 7 -> {
                        /* 文章，商品，文化活动，作家详情，视频详情 */
                        val coverUrl = data.commentObject.commentedObject.coverUrl
                        val bgDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_calendar_bg, null) }
                        setCustomBackground(isBlur = !coverUrl.isNullOrEmpty(), coverUrl = coverUrl, pld = bgDrawable)
                    }

                    else -> {
                        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_calendar_bg, null))
                    }
                }
            }

            PagePosterType.PAGE_TYPE_POSTER_COMMENT_ALL -> {
                when (data?.commentObject?.commentedObject?.type) {
                    1, 3, 5, 6 -> {
                        /* 文章，商品，文化活动，作家详情 */
                        val coverUrl = data.commentObject.commentedObject.coverUrl ?: ""
                        val bgDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_calendar_bg, null) }
                        setCustomBackground(isBlur = coverUrl.isNotEmpty(), coverUrl = coverUrl, pld = bgDrawable)
                    }

                    2, 7 -> {
                        /* 阅历，视频详情 */
                        setCustomBackground(local = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_calendar_bg, null) })
                    }

                    4 -> {
                        /* 天地千问 */
                        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_share_shape_comment_bg, null))
                    }
                }
            }

            PagePosterType.PAGE_TYPE_POSTER_USER -> {
                setCustomBackground(local = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_share_user_homepage_bg_two, null) })
            }

            PagePosterType.PAGE_TYPE_POSTER_MEDAL -> {
                //纹理
                posterBinding?.libShareDialogPosterStyleTexture?.visibility = View.VISIBLE
                setCustomBackground(
                    isShowMantle = true,
                    mantleColor = "#046626",
                    isBlur = false
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL,
            PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MATERIAL_MEDAL -> {
                posterBinding?.libShareDialogPosterStyleTexture?.visibility = View.GONE
                setCustomBackground(
                    isShowMantle = true,
                    mantleColor = "#27282E",
                    isBlur = false
                )
            }

            PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_BOOKS,
            PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_DYNAMIC_H5,
            PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_READ_DYNAMIC -> {
                setCustomBackground(
                    isShowMantle = true,
                    mantleColor = "#817756",
                    isBlur = false
                )
            }
        }
    }

    /**
     * 设置弹窗的背景颜色
     */
    private fun setCalenderOneBackground(holiday: String) {
        when (holiday) {
            //除夕、春节、元宵
            //"1-31", "2-1", "2-15" -> {
            "除夕", "春节", "元宵" -> {
                //除夕、春节或者元宵
                setCustomBackground(isShowMantle = true, mantleColor = "#B90008")
            }

            "清明" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#40a978")
            }

            "端午" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#44653b")
            }

            "中秋" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#162333")
            }

            "七夕" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#6f2558")
            }

            "国庆" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#91000d")
            }

            "重阳" -> {
                setCustomBackground(isShowMantle = true, mantleColor = "#f9a673")
            }

            else -> {
                //普通日常
                context?.let {
                    setCustomBackground(local = ContextCompat.getDrawable(it, R.mipmap.lib_share_ic_cover_bg_normal))
                }
            }
        }
    }

    /**
     * 设置弹窗的背景颜色
     */
    private fun setCalenderBackground(holiday: String) {
        when (holiday) {
            //除夕、春节、元宵
            "除夕", "春节", "元宵" -> {
                //除夕、春节或者元宵
                context?.let {
                    setCustomBackground(local = ContextCompat.getDrawable(it, R.mipmap.lib_share_ic_cover_bg_spring))
                }
            }
            //清明、端午、中秋、七夕、国庆、重阳
            "清明", "端午", "中秋", "七夕", "国庆", "重阳" -> {
                //普通节假日
                context?.let {
                    setCustomBackground(local = ContextCompat.getDrawable(it, R.mipmap.lib_share_ic_cover_bg_holiday))
                }
            }

            else -> {
                //普通日常
                context?.let {
                    setCustomBackground(local = ContextCompat.getDrawable(it, R.mipmap.lib_share_ic_cover_bg_normal))
                }
            }
        }
    }


}