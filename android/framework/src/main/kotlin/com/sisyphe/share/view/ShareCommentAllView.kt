package com.sisyphe.share.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.text.Html
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareCommentAllBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.share.adapter.ShareCommentAllAdapter
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.share.viewModel.ShareViewModel
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 单条书评
 */
@AndroidEntryPoint
class ShareCommentAllView(
    context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit
) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkViewShareCommentAllBinding? = null

    @Inject
    lateinit var viewModel: ShareViewModel

    private val commentList = mutableListOf<CommentEntity>()

    private val commentAdapter by lazy { ShareCommentAllAdapter(mutableListOf(), context) }

    private val mLayoutManager by lazy { LinearLayoutManager(context, RecyclerView.VERTICAL, false) }

    init {
        ARouter.getInstance().inject(this)

        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareCommentAllBinding.inflate(LayoutInflater.from(context))
        getData(data) {
            contentBinding?.libFrameworkViewShareCommentAllRvComment?.isNestedScrollingEnabled = false
            contentBinding?.libFrameworkViewShareCommentAllRvComment?.fitsSystemWindows = false

            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeTwo?.visibility = View.GONE
            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTime?.visibility = View.GONE

            if (TextUtils.isEmpty(data?.commentObject?.commentedObject?.id)) {
                contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareClSubject?.visibility = View.GONE
                contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareClNoSubject?.visibility = View.VISIBLE
            } else {
                contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareClSubject?.visibility = View.VISIBLE
                contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareClNoSubject?.visibility = View.GONE
            }
            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCoverShadow?.visibility = View.VISIBLE
            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeCl?.visibility = View.GONE
            when (data?.commentObject?.commentedObject?.type) {
                1 -> { // 文章
                    var mDrawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_ic_default_one, null)
                    val coverUrl = data.commentObject.commentedObject.coverUrl ?: ""
                    if (coverUrl == "-1") {
                        mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_ic_sx_cover, null)

                        mDrawable?.let {
                            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                                url = "",
                                placeDrawable = it,
                                errorDrawable = it,
                                radius = 4
                            )
                        }
                    } else {
                        mDrawable?.let {
                            contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                                url = coverUrl,
                                placeDrawable = it,
                                errorDrawable = it,
                                radius = 4
                            )
                        }
                    }

                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content

                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "文章"
                        setTextColor(Color.parseColor("#FFD7A462"))
                        background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                    }
                }

                2 -> { // 阅历
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeCl?.visibility = View.VISIBLE
                    val time = data.commentObject.commentedObject.time ?: 0
                    val mDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.drawable.lib_share_ic_subject_cover_calendar, null) }
                    val coverUrl = data.commentObject.commentedObject.coverUrl
                    mDrawable?.let {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                            url = coverUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeTwo?.visibility = View.VISIBLE

                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTime?.visibility = View.VISIBLE
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTime?.text = TimeUtil.getYMD(time, 3)
                    val month = TimeUtil.getShareDateTwo(time, 2)
                    val week = TimeUtil.getWeekEnglish(time)
                    if (TimeUtil.isWeekend(time)) {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeTwo?.text =
                            Html.fromHtml(String.format("<font color=\"#FFFFFFFF\">$month</font>/ <font color=\"#FFFFFFFF\">$week</font>"))
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTime?.setTextColor(Color.parseColor("#FFFFFFFF"))
                    } else {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTimeTwo?.text =
                            Html.fromHtml(String.format("<font color=\"#FFFFFFFF\">$month</font>/ <font color=\"#FFFFFFFF\">$week</font>"))
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.tvCommentsTvSubjectTime?.setTextColor(Color.parseColor("#FFFFFFFF"))
                    }

                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "阅历"
                        setTextColor(Color.parseColor("#046626"))
                        background = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_share_shape_comment_subject_type_one, null)
                    }
                }

                3 -> { // 商品
                    val mDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_ic_default_one, null) }
                    val coverUrl = data.commentObject.commentedObject.coverUrl
                    mDrawable?.let {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                            url = coverUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "商品"
                        setTextColor(Color.parseColor("#FFC50000"))
                        background = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_share_shape_comment_subject_type_three, null)
                    }
                }

                4 -> {
                    // 天地千问
                    contentBinding?.libFrameworkViewShareCommentAllCardBg?.setRepeatDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.mipmap.lib_share_ic_comment_card_bg,
                            null
                        )
                    )
                    contentBinding?.libFrameworkViewShareCommentAllBgView?.setBackgroundResource(R.drawable.lib_share_shape_gradient_orange_transparent)
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.setImageResource(R.drawable.lib_share_ic_subject_cover_listen_ask)
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareClSubject?.setBackgroundResource(R.drawable.lib_framework_share_shape_yellow_line_bg)
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "天地千问"
                        setTextColor(Color.parseColor("#FFDFA450"))
                        background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_four, null)
                    }
                    contentBinding?.libFrameworkViewShareCommentAllRvComment?.setBackgroundColor(Color.parseColor("#00000000"))
                    contentBinding?.libFrameworkViewShareCommentAllTvCommentNum?.setBackgroundColor(Color.parseColor("#00000000"))
                    contentBinding?.libFrameworkViewShareCommentAllCardTopBg?.visibility = View.VISIBLE
                }

                5 -> { // 文化活动
                    val mDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_ic_default_one, null) }
                    val coverUrl = data.commentObject.commentedObject.coverUrl
                    mDrawable?.let {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                            url = coverUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "文化活动"
                        setTextColor(Color.parseColor("#FFE1A953"))
                        background = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                    }
                }

                6 -> { // 作家详情
                    val mDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_ic_default_one, null) }
                    val coverUrl = data.commentObject.commentedObject.coverUrl
                    mDrawable?.let {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                            url = coverUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCoverShadow?.visibility = View.INVISIBLE
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        text = "作者"
                        setTextColor(Color.parseColor("#FFE1A953"))
                        background = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                    }
                }

                7 -> { // 视频详情
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCoverVideo?.visibility = View.VISIBLE
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCoverShadow?.visibility = View.GONE
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectType?.apply {
                        background = ResourcesCompat.getDrawable(resources, R.drawable.lib_comments_shape_object_tag_bg_green, null)
                        setTextColor(Color.parseColor("#046626"))
                        text = "视频"
                    }
                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.apply {
                        layoutParams.height = 68.roundPx()
                        layoutParams.width = 121.roundPx()
                        (layoutParams as LayoutParams).leftMargin = 10.roundPx()
                        (layoutParams as LayoutParams).topMargin = 8.roundPx()
                        (layoutParams as LayoutParams).bottomMargin = 8.roundPx()
                    }

                    contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareTvSubjectContent?.text = data.commentObject.commentedObject.content

                    val mDrawable = context?.let { ResourcesCompat.getDrawable(it.resources, R.drawable.lib_comments_video_comment_pld, null) }
                    val coverUrl = data.commentObject.commentedObject.coverUrl
                    mDrawable?.let {
                        contentBinding?.libFrameworkViewShareCommentAllClSubjectAll?.libShareIvSubjectCover?.loadSrcImage(
                            url = coverUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                }
            }

            contentBinding?.libFrameworkViewShareCommentAllTvCommentNum?.text = String.format("共${data?.commentObject?.commentedObject?.totalCount}条精彩评论")

            commentAdapter.let {
                it.themeType = data?.commentObject?.commentedObject?.type ?: 0
                contentBinding?.libFrameworkViewShareCommentAllRvComment?.adapter = it
            }
            contentBinding?.libFrameworkViewShareCommentAllRvComment?.layoutManager = mLayoutManager
            commentAdapter.notifyDataSetChanged()



            rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareCommentAllQr?.setRqcode(it, "看更多精彩评论") }

            contentBinding?.apply {
                val posterView = root
                setRatio(posterView)
                postDelayedView(posterView)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

    /**
     * 获取分享全部评论
     */
    private fun getData(data: ShareObject?, block: (() -> Unit)? = null) {
        val request = GetOneLevelCommentPageRequest()
        request.pageNum = 1
        request.pageSize = 10
        request.refId = data?.commentObject?.commentedObject?.id
        request.refType = data?.commentObject?.commentedObject?.type ?: 0
        request.type = "1"

        viewModel.getOneLevelCommentPage(request).observeForever {
            it.response?.let { response ->
                val commentEntityList = response.data.records

                /* 过滤掉未审核通过的数据 */
                commentEntityList.removeIf { commentEntity ->
                    2 != commentEntity.auditStatus
                }
                commentEntityList.forEach { commentEntity ->
                    commentEntity.childComments?.removeIf { childCommentEntity -> 2 != childCommentEntity.auditStatus }
                }

                commentList.clear()
                commentList.addAll(commentEntityList)
//                commentAdapter.organizeCommentData(commentList, commentEntityList.size)
                commentAdapter.organizeCommentData(commentList, response.data.total)
                commentAdapter.notifyDataSetChanged()
                launch(Dispatchers.IO) {
                    delay(500)
                    withContext(Dispatchers.Main) {
                        block?.invoke()
                    }
                }
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancel()
    }

}