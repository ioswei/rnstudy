package com.sisyphe.share.view.poster

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.R
import com.sisyphe.framework.toChineseMouth
import com.sisyphe.framework.utils.getGreenCalendarDayPic
import com.sisyphe.framework.utils.getOrangeCalendarDayPic
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.framework.share.Type
import com.sisyphe.share.adapter.ShareCommentAllAdapter
import com.sisyphe.mobile.databinding.LibShareLayoutCalendarAnimCommentBinding
import com.sisyphe.share.entity.poster.CalendarAnimShareEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.toast
import com.totoro.annotation.CornerSize
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayOverrideTracker
import com.totoro.tracker.PosterViewCornerTracker
import com.totoro.tracker.PosterViewRenderTracker
import java.text.SimpleDateFormat
import java.util.Locale

@PosterViewScanner(posterType = Type.PosterType.CALENDAR_ANIM, posterPriority = 2u, posterOverlayType = PosterOverlayType.OVERLAY_OVERRIDE)
class CalendarAnimCommentView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    PosterViewRenderTracker<CalendarAnimShareEntity>, PosterOverlayOverrideTracker, PosterViewCornerTracker, ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibShareLayoutCalendarAnimCommentBinding.inflate(LayoutInflater.from(context), this)

    private val commentList = mutableListOf<CommentEntity>()

    private val commentAdapter by lazy { ShareCommentAllAdapter(mutableListOf(), context) }

    private val mLayoutManager by lazy { LinearLayoutManager(context, RecyclerView.VERTICAL, false) }

    // 评论主题ID
    private var refId: String = ""

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情
    private var refType: CommentRefType = CommentRefType.REF_EXPERIENCE

    private var calendarEntity: CalendarListResponse.CalendarEntity? = null
    private var posterShareTracker: CalendarAnimShareEntity? = null

    private val mMouthSdf by lazy { SimpleDateFormat("M", Locale.CHINA) }
    private val mDaySdf by lazy { SimpleDateFormat("d", Locale.CHINA) }
    private val mWeekSdf by lazy { SimpleDateFormat("EEEE", Locale.CHINA) }

    init {
        commentAdapter.themeType = 0
        binding.libFrameworkViewShareCommentAllRvComment.apply {
            layoutManager = mLayoutManager
            adapter = commentAdapter
        }
    }

    override fun getOverlayViewDeclaration(): Class<out View> {
        return if (posterShareTracker?.calendarType == 2) {
            BgView::class.java
        } else {
            BgViewTwo::class.java
        }
    }

    override fun render(posterShareTracker: CalendarAnimShareEntity) {
        this.posterShareTracker = posterShareTracker
        calendarEntity = posterShareTracker.calendarEntity
        bindData(posterShareTracker.calendarEntity.id, CommentRefType.REF_EXPERIENCE)
    }

    private fun bindData(
        refId: String,
        refType: CommentRefType,
    ) {
        this.refId = refId
        this.refType = refType
        initView()
        getData()
    }

    private fun initView() {
        binding.libReadViewCalendarAnimCommentTopTitleViewBookContent.text = calendarEntity?.ask
        binding.libReadViewCalendarAnimCommentTopTitleViewBookMouth.text = String.format(
            "${calendarEntity?.calendarDate?.let { mMouthSdf.format(it).toChineseMouth() }}月"
        )
        binding.libReadViewCalendarAnimCommentTopTitleViewBookDay.apply {
            val date = mDaySdf.format(calendarEntity?.calendarDate)
            val index = date.toInt() - 1
            setImageResource(
                if (posterShareTracker?.calendarType == 2) {
                    index.toUInt().getOrangeCalendarDayPic()
                } else {
                    index.toUInt().getGreenCalendarDayPic()
                }
            )
        }

        calendarEntity?.calendarDate?.let {
            val week = mWeekSdf.format(it)
            val specialDay = calendarEntity?.specialDay ?: ""
            //特殊日字体变红
            if (week == "星期六" || week == "星期日" || specialDay.isNotEmpty()) {
                val specialColor = Color.parseColor("#B93A21")
                binding.libReadViewCalendarAnimCommentTopTitleViewBookDay.setColorFilter(specialColor)
            } else {
                binding.libReadViewCalendarAnimCommentTopTitleViewBookDay.clearColorFilter()
            }
        }

        binding.libFrameworkViewShareCommentAllRoot.apply {
            setBackgroundColor(
                if (posterShareTracker?.calendarType == 2) {
                    Color.parseColor("#2C2F2D")
                } else {
                    Color.parseColor("#046626")
                }
            )
        }
        binding.libShareLayoutCalendarAnimCommentBgBottom.apply {
            visibility = if (posterShareTracker?.calendarType == 2) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        binding.libShareLayoutActivityPosterBottomView.apply {
            setRqcode(qrUrl = posterShareTracker?.shareUrl ?: "", descrip = "参与惜福阅历问答")
//            setTheme(PosterFooterView.Theme.WHITE)
//            setUrl(posterShareTracker?.shareUrl ?: "")
//            setDescription("查看更多主题")
        }
    }

    /**
     * 获取分享全部评论
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getData() {
        val request = GetOneLevelCommentPageRequest()
        request.pageNum = 1
        request.pageSize = 10
        request.refId = refId
        request.refType = refType.type
        request.type = "1"

        commentsViewModel.getOneLevelCommentPageNew(request).observeForever {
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
                binding.libFrameworkViewShareCommentAllTvCommentNum.apply {
                    text = String.format("(${response.data.total})")
                }
                commentAdapter.organizeCommentData(commentList, response.data.total)
                commentAdapter.notifyDataSetChanged()
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
        }
    }

    override fun getCornerSize(): CornerSize {
        return CornerSize.of(8.px())
    }

}

class BgView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    init {
        setBackgroundColor(Color.parseColor("#000000"))
    }

}

class BgViewTwo @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    init {
        addView(View(context).apply {
            setBackgroundColor(Color.parseColor("#4D000000"))
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
            topToTop = LayoutParams.PARENT_ID
            startToStart = LayoutParams.PARENT_ID
        })
//        setBackgroundResource(R.mipmap.lib_framework_calendar_bg)
        setBackgroundResource(R.mipmap.lib_share_user_homepage_bg_two)
    }

}