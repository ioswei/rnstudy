package com.sisyphe.share

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.get
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.fragment.app.DialogFragment
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareFrameworkNaviBarBinding
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.ShareUtils

/**
 * 分享导航弹窗（分享链接，可导航到海报分享）
 */
class ShareNaviBarDialog @JvmOverloads constructor(
    private val shareObject: ShareObject?,
    private val isCanceledOnTouchOutside: Boolean = true,
    private val activity: AppCompatActivity,
    private var block: (ShareEnum.DestType) -> Unit = {},
) : BottomSheetDialogFragment() {

    private var mainBinding: LibShareLayoutSisypheShareFrameworkNaviBarBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        //设置背景透明，才能显示出layout中诸如圆角的布局，否则会有白色底（框）
        setStyle(DialogFragment.STYLE_NORMAL, R.style.lib_share_dialog)
    }

    /**
     * 是否显示海报
     */
    var isPosterShow: Boolean = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mainBinding = LibShareLayoutSisypheShareFrameworkNaviBarBinding.inflate(layoutInflater, container, false)
        mainBinding?.libFrameworkShareNaviPoster?.visibility = View.VISIBLE
        mainBinding?.libFrameworkShareNaviDownload?.visibility = View.GONE

        if (isPosterShow) {
            mainBinding?.libFrameworkShareNaviPoster?.visibility = View.VISIBLE
        } else {
            mainBinding?.libFrameworkShareNaviPoster?.visibility = View.GONE
        }

        equally()

        return mainBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.setCanceledOnTouchOutside(isCanceledOnTouchOutside)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setGravity(Gravity.BOTTOM)
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        dialog?.window?.setWindowAnimations(R.style.lib_share_animation)

        setShareClickListener()
    }

    fun open() {
        show(activity.supportFragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }

    /**
     * 均分4等分效果（少于5个的时候）
     */
    private fun equally() {
        val childCount = mainBinding?.libFrameworkShareNaviLayout?.childCount ?: 0
        var validCount = 0
        var ratoMargin = 0
        val items: MutableList<ConstraintLayout> = mutableListOf() //TextView
        for (index in 0 until childCount) {
            val item = mainBinding?.libFrameworkShareNaviLayout?.get(index) as ConstraintLayout //TextView
            if (item.visibility == View.VISIBLE) {
                ++validCount
                ratoMargin += item.marginLeft + item.marginRight
                items.add(item)
            }
        }
        //小于5则均分，否则滚动
        if (validCount < 5) {
            val width = (screenWidth - ratoMargin) / validCount
            for (index in 0 until items.size) {
                items[index].layoutParams.width = width
            }
        }
    }

    private fun setShareClickListener() {
        mainBinding?.libFrameworkShareNaviWx?.setRepeatClickListener {
            //微信好友链接分享
            if (shareObject?.stype != ShareEnum.SourceType.BOOKLIST
                && shareObject?.stype != ShareEnum.SourceType.PRODUCT
                && shareObject?.stype != ShareEnum.SourceType.PERSONAL
                && shareObject?.stype != ShareEnum.SourceType.MIRROR
                && shareObject?.stype != ShareEnum.SourceType.EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MONTH_BRAND_LIST
                && shareObject?.stype != ShareEnum.SourceType.SPEAK_SUBJECT
                && shareObject?.stype != ShareEnum.SourceType.MARKET_EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MARKETING
                && shareObject?.stype != ShareEnum.SourceType.CULTURE_DETAIL
                && shareObject?.stype != ShareEnum.SourceType.AUTHOR_DETAILS
                && shareObject?.stype != ShareEnum.SourceType.CITY_CULTURE_LIST
                && shareObject?.stype != ShareEnum.SourceType.INTEGRAL_LUCKY_DRAW
                && shareObject?.stype != ShareEnum.SourceType.VIDEO
                && shareObject?.stype != ShareEnum.SourceType.MARKETING_TOOL
                //1.9.0需求
                && shareObject?.stype != ShareEnum.SourceType.SINGLE_BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_COMMENT
                //独家定制
                && shareObject?.stype != ShareEnum.SourceType.EXCLUSIVE_CUSTOMIZATION
                //1.10.0 新品（书）速递
                && shareObject?.stype != ShareEnum.SourceType.NEW_BOOK
                //文创榜
                && shareObject?.stype != ShareEnum.SourceType.BRAND_CULTURAL
            ) {
                return@setRepeatClickListener
            }
            block.invoke(ShareEnum.DestType.LINK_WECHAT)
            linkShare(ShareEnum.DestType.LINK_WECHAT)
            dismiss()
        }
        mainBinding?.libFrameworkShareNaviFr?.setRepeatClickListener {
            //微信朋友圈链接分享
            if (shareObject?.stype != ShareEnum.SourceType.BOOKLIST
                && shareObject?.stype != ShareEnum.SourceType.PRODUCT
                && shareObject?.stype != ShareEnum.SourceType.PERSONAL
                && shareObject?.stype != ShareEnum.SourceType.MIRROR
                && shareObject?.stype != ShareEnum.SourceType.EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MONTH_BRAND_LIST
                && shareObject?.stype != ShareEnum.SourceType.SPEAK_SUBJECT
                && shareObject?.stype != ShareEnum.SourceType.MARKET_EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MARKETING
                && shareObject?.stype != ShareEnum.SourceType.CULTURE_DETAIL
                && shareObject?.stype != ShareEnum.SourceType.AUTHOR_DETAILS
                && shareObject?.stype != ShareEnum.SourceType.CITY_CULTURE_LIST
                && shareObject?.stype != ShareEnum.SourceType.INTEGRAL_LUCKY_DRAW
                && shareObject?.stype != ShareEnum.SourceType.VIDEO
                && shareObject?.stype != ShareEnum.SourceType.MARKETING_TOOL
                //1.9.0需求
                && shareObject?.stype != ShareEnum.SourceType.SINGLE_BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_COMMENT
                //独家定制
                && shareObject?.stype != ShareEnum.SourceType.EXCLUSIVE_CUSTOMIZATION
                //1.10.0 新品（书）速递
                && shareObject?.stype != ShareEnum.SourceType.NEW_BOOK
                //文创榜
                && shareObject?.stype != ShareEnum.SourceType.BRAND_CULTURAL
            ) {
                return@setRepeatClickListener
            }
            block.invoke(ShareEnum.DestType.LINK_MOMENTS)
            linkShare(ShareEnum.DestType.LINK_MOMENTS)
            dismiss()
        }
        mainBinding?.libFrameworkShareNaviWb?.setRepeatClickListener {
            //新浪微博链接分享
            if (shareObject?.stype != ShareEnum.SourceType.BOOKLIST
                && shareObject?.stype != ShareEnum.SourceType.PRODUCT
                && shareObject?.stype != ShareEnum.SourceType.PERSONAL
                && shareObject?.stype != ShareEnum.SourceType.MIRROR
                && shareObject?.stype != ShareEnum.SourceType.EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MONTH_BRAND_LIST
                && shareObject?.stype != ShareEnum.SourceType.SPEAK_SUBJECT
                && shareObject?.stype != ShareEnum.SourceType.MARKET_EXAMPLE_LIST
                && shareObject?.stype != ShareEnum.SourceType.MARKETING
                && shareObject?.stype != ShareEnum.SourceType.CULTURE_DETAIL
                && shareObject?.stype != ShareEnum.SourceType.AUTHOR_DETAILS
                && shareObject?.stype != ShareEnum.SourceType.CITY_CULTURE_LIST
                && shareObject?.stype != ShareEnum.SourceType.INTEGRAL_LUCKY_DRAW
                && shareObject?.stype != ShareEnum.SourceType.VIDEO
                && shareObject?.stype != ShareEnum.SourceType.MARKETING_TOOL
                //1.9.0需求
                && shareObject?.stype != ShareEnum.SourceType.SINGLE_BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_DIGEST
                && shareObject?.stype != ShareEnum.SourceType.BOOK_COMMENT
                //独家定制
                && shareObject?.stype != ShareEnum.SourceType.EXCLUSIVE_CUSTOMIZATION
                //1.10.0 新品（书）速递
                && shareObject?.stype != ShareEnum.SourceType.NEW_BOOK
                //文创榜
                && shareObject?.stype != ShareEnum.SourceType.BRAND_CULTURAL
            ) {
                return@setRepeatClickListener
            }
            block.invoke(ShareEnum.DestType.LINK_WEIBO)
            linkShare(ShareEnum.DestType.LINK_WEIBO)
            dismiss()
        }

        mainBinding?.libFrameworkShareNaviPoster?.setRepeatClickListener {
            //生成海报
            block.invoke(ShareEnum.DestType.POSTER)
            linkShare(ShareEnum.DestType.POSTER)
            dismiss()
        }
    }

    /**
     * 链接分享
     */
    private fun linkShare(shareType: ShareEnum.DestType) {
        var coverBt: Bitmap? = null
        if (shareObject?.linkObject?.coverUrl.isNullOrEmpty() && shareObject?.linkObject?.coverBt == null) {
            coverBt = BitmapUtil.drawable2Bitmap(activity, R.mipmap.lib_framework_pld_share)
        }
        when (shareType) {
            ShareEnum.DestType.LINK_WECHAT -> {
                ShareUtils.shareTarget(
                    context = activity,
                    type = ShareUtils.SHARE_WX,
                    shareUrl = shareObject?.linkObject?.linkUrl,
                    title = shareObject?.linkObject?.wechatTitle,
                    desc = shareObject?.linkObject?.desc,
                    sharePicUrl = shareObject?.linkObject?.coverUrl,
                    sharePicBt = shareObject?.linkObject?.coverBt ?: coverBt
                )
            }

            ShareEnum.DestType.LINK_MOMENTS -> {
                ShareUtils.shareTarget(
                    context = activity,
                    type = ShareUtils.SHARE_FR,
                    shareUrl = shareObject?.linkObject?.linkUrl,
                    title = shareObject?.linkObject?.momentsTitle,
                    desc = shareObject?.linkObject?.desc,
                    sharePicUrl = shareObject?.linkObject?.coverUrl,
                    sharePicBt = shareObject?.linkObject?.coverBt ?: coverBt
                )
            }

            ShareEnum.DestType.LINK_WEIBO -> {
                ShareUtils.shareTarget(
                    context = activity,
                    type = ShareUtils.SHARE_WB,
                    shareUrl = shareObject?.linkObject?.linkUrl,
                    title = shareObject?.linkObject?.weiboTitle,
                    desc = shareObject?.linkObject?.desc,
                    sharePicUrl = shareObject?.linkObject?.coverUrl,
                    sharePicBt = shareObject?.linkObject?.coverBt ?: coverBt
                )
            }

            ShareEnum.DestType.POSTER -> {
                val boBottom = shareObject?.noBottom ?: false

                when (shareObject?.normalObject?.posterType) {
                    ShareEnum.PosterType.BOOKS -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOKS,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.ACTIVITY_BOOKS -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOKS_ACTIVITY_TYPE,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.MULTI_BOOKS -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_MULTI_BOOKS,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.UNBOOKS -> {
                        ShareThemeUnBookDialog(shareObject, null, activity, block = block).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.HEAVY -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOKS_HEAVY,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.BOOK -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_GOOD, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.BOOK_SINGLE -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.STATIONERY -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_STATIONERY, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.STATIONERY_SINGLE -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.GIFT -> {
                        ShareProductGiftDialog(data = shareObject, picType = null, shareListener = null, activity = activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.PERSONAL -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_USER, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.MIRROR -> {
                        ShareMirrorShopDialog(shareObject, null, activity, block = block).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.WINWILL -> {
                        ShareWinWillShopDialog(shareObject, null, activity, block = block).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.TRAVEL -> {
                        ShareTravelShopDialog(shareObject, null, activity, block = block).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.MARKETING -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_ACTIVITY, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.VIDEO -> {
                        BasePosterShareDialog(if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_VIDEO, shareObject, null, activity, block = block)
                            .open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.BOOK_DIGEST -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_DETAIL,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block,
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.SINGLE_BOOK_DIGEST -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_LIST,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block,
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.BOOK_COMMENT -> {
                        BasePosterShareDialog(
                            pagePosterType = if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_DETAIL,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block,
                        ).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.CHILDREN_HALL_READING_PLAN -> {
                        ShareChildrenReadPlanDialog(shareObject, null, activity, block = block).open(activity.supportFragmentManager)
                    }

                    ShareEnum.PosterType.ACTIVITY_LINK -> {
                        BasePosterShareDialog(
                            if (boBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_DYNAMIC_H5,
                            data = shareObject,
                            shareListener = null,
                            activity = activity,
                            block = block,
                        ).open(activity.supportFragmentManager)
                    }

                    else -> Unit
                }
            }

            else -> Unit
        }
    }

}