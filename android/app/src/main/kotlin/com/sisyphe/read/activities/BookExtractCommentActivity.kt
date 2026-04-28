package com.sisyphe.read.activities

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CommentsViewModel
import com.gaea.viewModel.ReadViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.comments.activities.BaseCommentActivity
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.framework.IMarketDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsIncludeCommentInputBinding
import com.sisyphe.framework.event.CommentCountEvent
import com.sisyphe.framework.event.FinishAllCommentsActivityEvent
import com.sisyphe.framework.event.ShareCountEvent
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.framework.utils.SoftKeyBoardListener.OnSoftKeyBoardChangeListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.ThumpUpCommentCollectMoreView
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.entity.getCommentRefType
import com.sisyphe.gaea.event.FavoritesEvent
import com.sisyphe.gaea.event.FavoritesType
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedRequest
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedResponse
import com.sisyphe.gaea.pojo.request.CollectionAndThumbRequest
import com.sisyphe.gaea.pojo.request.ReviewInfoRequest
import com.sisyphe.gaea.pojo.response.ReviewInfoResponse
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityBookExtractBinding
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.ShareConverterUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject
import kotlin.math.abs

@Route(path = Router.ActivityScope.bookExtractActivity, name = "书摘、书摘、动态书单、阅读瞬间详情")
@AndroidEntryPoint
class BookExtractCommentActivity : BaseCommentActivity() {

    private lateinit var binding: LibReadActivityBookExtractBinding

    private lateinit var inputBinding: LibCommentsIncludeCommentInputBinding

    private val readViewModel: ReadViewModel by viewModels()

    private val commentViewModel: CommentsViewModel by viewModels()

    @Autowired(name = Glue.medalDetailDialogGlue)
    lateinit var medalDetailDialog: IMarketDialogGlue

    /**
     * 关联ID
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_ID)
    @JvmField
    var refId: String? = ""

    /**
     * 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情,8书评,9书摘,10动态书单,11阅读瞬间
     */
    @Autowired(name = CommonConstant.BundleKey.COMMENT_REFTYPE)
    @JvmField
    var refType: Int = 8

    /**
     * 来源
     */
    @Autowired(name = CommonConstant.BundleKey.COMMENT_SOURCE_FROM)
    @JvmField
    var sourceFrom: String? = "首页"

    /**
     * 是否锚点到评论
     */
    @Autowired(name = CommonConstant.BundleKey.IS_ANCHOR_POINT)
    @JvmField
    var isAnchorPointComment: Boolean = false

    /**
     * 界面是否显示
     */
    private var isShow: Boolean = false

    /**
     * 是否第一次打开该页面
     */
    private var isFirstOpen = true

    /**
     * 禁止输入弹框内容
     */
    private var prohibitStr = ""

    private var bookExtractCommentEntity: BookExtractCommentEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityBookExtractBinding.inflate(layoutInflater)
        inputBinding = LibCommentsIncludeCommentInputBinding.bind(binding.root)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.TRANSPARENT)
        }

        SoftKeyBoardListener.setListener(this, object : OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {
                refreshHeadView()
            }

            override fun keyBoardHide(height: Int) {
                refreshHeadView()
            }
        })

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {//判断登录
            inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
            inputBinding.libCommentsIncludeInputContent.setRepeatClickListener { LoginJumpUtils.oneKeyLogin(this) }
        } else {
            if (!isFirstOpen && !inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode) {
                initData()
            }
            inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = true
            inputBinding.libCommentsIncludeInputContent.setRepeatClickListener {}
        }
        hideReplyView()
        isShow = true
        isFirstOpen = false
    }

    private fun initView() {
        refId?.let { refType.getCommentRefType()?.let { it1 -> initViewData(objectId = it, objectType = it1) } }
        inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
        binding.libReadActivityBookExtractTitle.apply {
            setTitleContent(contentStr = if (refType == 8) "书评" else if (refType == 10) "阅读动态" else if (refType == 11) "阅读瞬间" else "书摘")
            setTitleRightImg(ResourcesCompat.getDrawable(resources, R.drawable.lib_read_ic_more_black, null))
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    when (type) {
                        NormalTitleView.CLICK_LEFT -> {
                            finish()
                        }

                        NormalTitleView.CLICK_RIGHT -> {
                            if ((mAdapter?.commentObject?.size ?: 0) > 0) {
                                showTitleMore()
                            }
                        }
                    }
                }
            }
        }
        binding.libReadActivityBookExtractContent.apply {
            layoutManager = LinearLayoutManager(this@BookExtractCommentActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            (itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
            itemAnimator = null
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    refreshHeadView()
                }
            })
        }
        binding.libReadActivityBookExtractRefresh.apply {
            setOnRefreshListener {
                initData()
            }
            setOnLoadMoreListener {
                refId?.let { it1 -> refType.getCommentRefType()?.let { it2 -> getCommentList(objectId = it1, objectType = it2) } }
            }
        }

        SoftKeyBoardListener.setListener(this, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {
                //弹出软键盘
                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
                if (token.isEmpty()) {//判断登录
                    LoginJumpUtils.oneKeyLogin(this@BookExtractCommentActivity)
                    inputBinding.libCommentsIncludeInputContent.isCursorVisible = false
                } else {
                    inputBinding.libCommentsIncludeInputContent.isCursorVisible = true
                }
            }

            override fun keyBoardHide(height: Int) {
                hideReplyView()
            }
        })

        binding.libReadActivityBookExtractBottomContent.setRepeatClickListener {
            showReplyView(null)
        }

        inputBinding.libCommentsIncludeInputContent.apply {
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable) {
                    val keyWord = s.toString()
                    if (!TextUtils.isEmpty(keyWord)) {
                        inputBinding.libCommentsIncludeInputContentHint.visibility = View.GONE
                        if (keyWord.length > 800) {
                            toast("你的输入已超过800个字，请修改后发送")
                            text = s.subSequence(0, 800) as Editable?
                            setSelection(800)//将光标移至文字末尾
                        }
                    } else {
                        inputBinding.libCommentsIncludeInputContentHint.visibility = View.VISIBLE
                    }
                }
            })
        }

        inputBinding.libCommentsIncludeInputCommit.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                val commentContent = inputBinding.libCommentsIncludeInputContent.text.toString().trim()
                isWriteOk(commentContent, refType)?.let {
                    refId?.let { it1 -> requestReply(it1, refType, it, nowCommentEntity) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        inputBinding.libCommentsIncludeInputProhibit.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                toast(prohibitStr)
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        binding.libReadActivityBookExtractOperate.apply {
            bindClickBlock {
                when (it) {
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_COLLECT_SELECT,
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_COLLECT_UNSELECT -> {
                        bookExtractCommentEntity?.getId()?.let { it1 -> requestCollection(it1) }
                    }

                    ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_SELECT,
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_UNSELECT -> {
                        bookExtractCommentEntity?.getId()?.let { it1 -> requestThumbs(it1) }
                    }

                    ThumpUpCommentCollectMoreView.ClickType.CLICK_COMMENT -> {
                        if ((mAdapter?.itemCount ?: 0) > 1) {
                            val layoutManager: LinearLayoutManager = binding.libReadActivityBookExtractContent.layoutManager as LinearLayoutManager
                            val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()
                            if (lastVisiblePosition < 1) {
                                val scrollHeight = layoutManager.getChildAt(0)?.measuredHeight
                                binding.libReadActivityBookExtractContent.smoothScrollBy(0, (scrollHeight ?: 0))
                            } else {
                                showReplyView(null)
                            }
                        } else {
                            showReplyView(null)
                        }
                    }

                    ThumpUpCommentCollectMoreView.ClickType.CLICK_SHARE -> {
                        if (mAdapter?.commentObject?.isNotEmpty() == true) {
                            shareBookExtract(mAdapter?.commentObject?.get(0) as BookExtractCommentEntity)
                        }
                    }

                    else -> {}
                }
            }
            bindDataView(
                isShowComment = true,
                isShowCollect = !(refType == 10 || refType == 11),
                isShowThumpUp = true
            )
            bindAnimationTheme(ThumpUpCommentCollectMoreView.AnimationThemeType.THEME_TWO)
        }

        initFailedView()
    }

    /**
     * 是否是刷新数据
     */
    private var isRefreshData = false

    private fun initData() {
        isRefreshData = true
        refId?.let { refType.getCommentRefType()?.let { it1 -> getData(it, it1) } }
    }

    /**
     * 设置界面数据
     */
    private fun setViewData(entity: BookExtractCommentEntity) {
        entity.reviewUser?.let {
            binding.libReadActivityBookExtractUser.apply {
                if (entity.reviewType == 4 || entity.reviewType == 5) {
                    setDescribeParams(
                        describeShowType = 2,
                        describeContent = "发布了${entity.getReviewTypeStr()}"
                    )
                }
                bindData(
                    it
                ) { type, entity ->
                    if (type == 0) {
                        clickFallow(entity)
                    }
                }
            }
        }
        binding.libReadActivityBookExtractOperate.apply {
            bindDataView(
                isShowShare = ((refType == 10 || refType == 11) && bookExtractCommentEntity?.examineState == 1),
                isShowComment = true,
                isShowCollect = !(refType == 10 || refType == 11),
                isShowThumpUp = true
            )
            bindThumbUpData(
                (entity.reviewToolDTO?.thumbsCount ?: 0),
                (entity.reviewToolDTO?.thumbsSelf == true),
                !(refType == 10 || refType == 11)
            )
            bindCommentNum(
                (entity.reviewToolDTO?.commentCount ?: 0),
                !(refType == 10 || refType == 11)
            )
            bindCollectData(
                (entity.reviewToolDTO?.collectCount ?: 0),
                (entity.reviewToolDTO?.collectSelf == true),
                !(refType == 10 || refType == 11)
            )
        }

        binding.libReadActivityBookExtractTitle.apply {
            setTitleContent(
                contentStr = entity.getReviewTypeStr()
            )
        }

        entity.userBadge?.let {
            showMedalDetailDialog(it)
        }

    }

    override fun getInputView(): EditText {
        return inputBinding.libCommentsIncludeInputContent
    }

    /**
     * 隐藏输入框
     */
    private fun hideReplyView() {
        binding.libReadActivityBookExtractBottomBg.visibility = View.VISIBLE
        binding.libReadActivityBookExtractInput.root.visibility = View.GONE
        inputCommentHintContent()
    }

    /**
     * 刷新头部显示
     */
    private fun refreshHeadView() {
        val firstView = binding.libReadActivityBookExtractContent.layoutManager?.findViewByPosition(0)
        if (abs(firstView?.top ?: 50f.roundPx()) <= 50f.roundPx()) {
            val mAlpha = abs(firstView?.top ?: 50f.roundPx()).toFloat() / 50f.roundPx().toFloat()
            binding.libReadActivityBookExtractUser.alpha = mAlpha
            binding.libReadActivityBookExtractShadow.alpha = mAlpha
            if (mAlpha > 0) {
                binding.libReadActivityBookExtractUser.visibility = View.VISIBLE
                binding.libReadActivityBookExtractShadow.visibility = View.VISIBLE
            } else {
                binding.libReadActivityBookExtractUser.visibility = View.GONE
                binding.libReadActivityBookExtractShadow.visibility = View.GONE
            }
        } else {
            binding.libReadActivityBookExtractUser.alpha = 1f
            binding.libReadActivityBookExtractShadow.alpha = 1f
            binding.libReadActivityBookExtractUser.visibility = View.VISIBLE
            binding.libReadActivityBookExtractShadow.visibility = View.VISIBLE
        }
    }

    override fun showReplyView(entity: CommentEntity?) {
        if (LoginJumpUtils.isLoginJump(this, true)) {
            if (bookExtractCommentEntity?.examineState == 1) {
                binding.libReadActivityBookExtractBottomBg.visibility = View.GONE
                binding.libReadActivityBookExtractInput.root.visibility = View.VISIBLE
                super.showReplyView(entity)
            } else {
                toast("内容审核中，暂不支持评论")
            }
        }
    }

    override fun getCommitProhibitOk(isProhibit: Boolean, prohibitStr: String) {
        if (isProhibit) {
            this@BookExtractCommentActivity.prohibitStr = prohibitStr
            inputBinding.libCommentsIncludeInputProhibit.visibility = View.VISIBLE
        } else {
            inputBinding.libCommentsIncludeInputProhibit.visibility = View.GONE
        }
    }

    override fun getRefId(): String? {
        return refId
    }

    override fun getCommentObject(objectId: String, objectType: CommentRefType) {
        getObjectOk = false
        getCommentListOk = false

        val params = ReviewInfoRequest(reviewId = objectId)
        if (refType == 10 || refType == 11) {
            readViewModel.getReviewActivityInfo(params).observe(this) { it1 ->
                getCommentObjectOk(response = it1)
            }
        } else {
            requestData(objectId = objectId)
        }
    }

    private fun requestData(objectId: String) {
        val deferred = lifecycleScope.async(Dispatchers.IO) { readViewModel.getReviewInfoWithoutSchedule(ReviewInfoRequest(reviewId = objectId)) }
        val deferred1 = lifecycleScope.async(Dispatchers.IO) { commentViewModel.getBookCommentAndBookExtractRelatedWithoutSchedule(BookCommentAndBookExtractRelatedRequest(reviewId = objectId)) }
        lifecycleScope.launch(Dispatchers.Main) {
            val response = deferred.await()
            val relatedEntity = deferred1.await().response

            getCommentObjectOk(response = response, relatedEntity = relatedEntity)
        }
    }

    private fun getCommentObjectOk(response: RemoteWrapResponse<ReviewInfoResponse>?, relatedEntity: BookCommentAndBookExtractRelatedResponse? = null) {
        response?.let { wrapResponse ->
            wrapResponse.response?.let {
                it.data?.bookCommentAndBookExtractRelatedResponse = relatedEntity?.data
                getObjectDataOk(it.data)
                getObjectOk = true
                getDataOk()
            } ?: wrapResponse.errorResponse?.let {
                when (it.errorType) {
                    100018 -> {
                        /* 资源已被删除 */
                        binding.libReadActivityBookExtractFailed.apply {
                            setFailedDataTips("该动态已被删除")
                        }
                        onFailed(FailedView.V2_DELETE)
                    }

                    100019 -> {
                        /* 资源已被屏蔽 */
                        binding.libReadActivityBookExtractFailed.apply {
                            setFailedDataTips("该动态已被屏蔽")
                        }
                        onFailed(FailedView.V2_DELETE)
                    }

                    else -> {
                        onFailed(FailedView.V2_FAILED_FAIL)
                    }
                }
            }
            binding.libReadActivityBookExtractEmpty.visibility = View.GONE
        }
    }

    override fun getObjectDataOk(objEntity: Any?) {
        if (objEntity is BookExtractCommentEntity) {
            if (bookExtractCommentEntity?.getId() != objEntity.getId()) {
                bookExtractCommentEntity = objEntity
                showStatistics()
            } else {
                bookExtractCommentEntity = objEntity
            }
            setViewData(objEntity)
        }
        mAdapter?.commentObject?.apply {
            clear()
            add(objEntity)
        }
        mAdapter?.notifyItemChanged(0, "1")
        getAllDataOk()
    }

    /**
     * 曝光埋点
     */
    private fun showStatistics() {
        if (bookExtractCommentEntity != null) {
            var mSpuCode = ""
            var mSpuCodeType = ""
            var mGoodsName = ""
            var mAuthorName = ""
            bookExtractCommentEntity?.readTrendsInfo?.goodsInfo?.apply {
                mSpuCode = spuCode
                mSpuCodeType = "商品组合"
                mGoodsName = appShowName ?: ""
                mAuthorName = authorName ?: ""
            } ?: run {
                bookExtractCommentEntity?.readBookInfo?.goodsInfos?.forEach { goodsEntity ->
                    mSpuCode += "|${goodsEntity.spuCode}"
                    mSpuCodeType += "|商品组合"
                    mGoodsName += "|${goodsEntity.appShowName}"
                    mAuthorName += "|${goodsEntity.authorName}"
                }
                if (mSpuCode.isNotEmpty()) {
                    mSpuCode = mSpuCode.substring(1)
                }
                if (mSpuCodeType.isNotEmpty()) {
                    mSpuCodeType = mSpuCodeType.substring(1)
                }
                if (mGoodsName.isNotEmpty()) {
                    mGoodsName = mGoodsName.substring(1)
                }
                if (mAuthorName.isNotEmpty()) {
                    mAuthorName = mAuthorName.substring(1)
                }
            }
        }
    }

    override fun getListDataOk(allComments: MutableList<CommentEntity>, oneLevelCommentTotalNum: Int, hasNextPage: Boolean?) {
        setCommentNumView(commentTotalNum)
        if (allComments.isNotEmpty()) {
            allComments[0].appCommentMainDTO = CommentObjEntity(commentNum = commentTotalNum)
        }
        mAdapter?.organizeCommentData(allComments, oneLevelCommentTotalNum)
        mAdapter?.notifyDataSetChanged()
        binding.libReadActivityBookExtractRefresh.apply {
            finishRefresh()
            finishLoadMore()
        }
        hasNextPage?.let {
            binding.libReadActivityBookExtractRefresh.apply {
                setEnableLoadMore(it)
            }
        }
        if (isRefreshData) {
            isRefreshData = false
            binding.libReadActivityBookExtractContent.scrollToPosition(0)
        }
        onFailed(FailedView.FAILED_NORMAL)
        getAllDataOk()
    }

    override fun getObjectCommentCount(commentCount: Int) {
        this@BookExtractCommentActivity.commentTotalNum = commentCount
        getDataOk()
    }

    override fun requestFabulousOk(position: Int) {
        mAdapter?.notifyItemChanged(position)
    }

    override fun setInputContentStr(contentStr: String) {
        inputBinding.libCommentsIncludeInputContent.setText(contentStr)
    }

    override fun setInputContentHint(hintStr: String) {
        inputBinding.libCommentsIncludeInputContentHint.hint = hintStr
    }

    override fun clickFallow(entity: UserEntity) {
        when (entity.focusStatus) {
            // 1+关注,2已关注,3互相关注
            2, 3 -> {
            }

            else -> {
            }
        }
    }

    @Inject
    lateinit var moreTitleDialog: CommentMoreDialog

    /**
     * 获取全部数据成功
     */
    private fun getAllDataOk() {
        if ((mAdapter?.commentObject?.size ?: 0) > 0 && (mAdapter?.itemCount ?: 0) > 1 && isAnchorPointComment) {
            Handler(Looper.getMainLooper()).postDelayed(
                {
                    val layoutManager: LinearLayoutManager = binding.libReadActivityBookExtractContent.layoutManager as LinearLayoutManager
                    val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()
                    if (lastVisiblePosition < 1) {
                        val scrollHeight = layoutManager.getChildAt(0)?.measuredHeight
                        binding.libReadActivityBookExtractContent.smoothScrollBy(0, (scrollHeight ?: 0))
                    }
                    isAnchorPointComment = false
                },
                1000
            )
        }
    }

    private fun showTitleMore() {
        if (mAdapter?.commentObject?.isNotEmpty() == true) {
            val data = Bundle()
            data.putParcelable("bookExtractCommentEntity", mAdapter?.commentObject?.get(0) as BookExtractCommentEntity)
            moreTitleDialog.arguments = data
            moreTitleDialog.setClickBlock { clickType, entity ->
                if (clickType == CommentMoreDialog.ClickType.CLICK_SHARE) {
                    if (entity is BookExtractCommentEntity) {
                        moreTitleDialog.dismiss()
                        shareBookExtract(entity)
                    }
                } else if (clickType == CommentMoreDialog.ClickType.CLICK_DELETE) {
                    finish()
                }
            }
            moreTitleDialog.show(supportFragmentManager, "CommentMoreDialog")
        }
    }

    /**
     * 分享书摘（书评）
     */
    private fun shareBookExtract(objEntity: BookExtractCommentEntity) {
        if (objEntity.reviewType == 1) {
            // 书评分享
            ShareNaviBarDialog(
                shareObject = ShareConverterUtil.bookCommentDataConverter(dataEntity = objEntity),
                isCanceledOnTouchOutside = true,
                activity = this@BookExtractCommentActivity
            ) {
            }.open()
        } else if (objEntity.reviewType == 2) {
            // 书摘分享
            ShareNaviBarDialog(
                shareObject = ShareConverterUtil.bookDigestDataConverter(dataEntity = objEntity),
                isCanceledOnTouchOutside = true,
                activity = this@BookExtractCommentActivity
            ) {
            }.open()
        } else if (objEntity.reviewType == 4) {
            // 动态书单
            BasePosterShareDialog(
                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_BOOKS, ShareConverterUtil.activityBooksDataConverter(dataEntity = objEntity),
                null, this
            ).open(fragmentManager = supportFragmentManager)

            val spuCode = StringBuffer()
            objEntity.readBookInfo?.goodsInfos?.let {
                for (i in it.indices) {
                    spuCode.append(it[i].spuCode)
                    if (i != it.size - 1) {
                        spuCode.append("|")
                    }
                }
            }
        } else if (objEntity.reviewType == 5) {
            // 阅读瞬间
            BasePosterShareDialog(
                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_READ_DYNAMIC, ShareConverterUtil.activityReadDynamicDataConverter(dataEntity = objEntity),
                null, this
            ).open(fragmentManager = supportFragmentManager)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is FinishAllCommentsActivityEvent -> {
                finish()
            }

            is ShareCountEvent -> {
                toast(event.msg)
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().post(CommentCountEvent(commentTotalNum.toString()))
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    //获取点赞/取消点赞
    private fun requestThumbs(id: String) {
        readViewModel.thumbsReviewTool(CollectionAndThumbRequest(reviewId = id)).observe(this) {
            it.response?.let {
                bookExtractCommentEntity?.reviewToolDTO?.thumbsSelf = bookExtractCommentEntity?.reviewToolDTO?.thumbsSelf != true
                dealThumbs(bookExtractCommentEntity?.reviewToolDTO?.thumbsSelf == true, true)
                if (bookExtractCommentEntity?.reviewToolDTO?.thumbsSelf == true) {
                    bookExtractCommentEntity?.reviewToolDTO?.thumbsCount = 1 + (bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0)
                    setThumbsUpNumView(bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0, true)
                } else if ((bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0) > 0) {
                    bookExtractCommentEntity?.reviewToolDTO?.thumbsCount = (bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0) - 1
                    setThumbsUpNumView(bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0, false)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                setThumbsUpNumView(
                    bookExtractCommentEntity?.reviewToolDTO?.thumbsCount ?: 0,
                    bookExtractCommentEntity?.reviewToolDTO?.thumbsSelf == true
                )
                toast(errorResponse.errorMessage)
            }
        }
    }

    //获取收藏/取消收藏
    private fun requestCollection(id: String) {
        readViewModel.collectReviewTool(CollectionAndThumbRequest(reviewId = id)).observe(this) {
            it.response?.let {
                bookExtractCommentEntity?.reviewToolDTO?.collectSelf = bookExtractCommentEntity?.reviewToolDTO?.collectSelf != true
                dealCollection(bookExtractCommentEntity?.reviewToolDTO?.collectSelf == true, true)
                if (bookExtractCommentEntity?.reviewToolDTO?.collectSelf == true) {
                    EventBus.getDefault().post(FavoritesEvent(FavoritesType.DYNAMIC, id, true))
                    bookExtractCommentEntity?.reviewToolDTO?.collectCount = (bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0) + 1
                    setCollectionNumView(bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0, true)
                } else if ((bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0) > 0) {
                    EventBus.getDefault().post(FavoritesEvent(FavoritesType.DYNAMIC, id, false))
                    bookExtractCommentEntity?.reviewToolDTO?.collectCount = (bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0) - 1
                    setCollectionNumView(bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0, false)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                setCollectionNumView(
                    bookExtractCommentEntity?.reviewToolDTO?.collectCount ?: 0,
                    bookExtractCommentEntity?.reviewToolDTO?.collectSelf == true
                )
                toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 设置界面点赞数
     */
    private fun setThumbsUpNumView(thumbsCount: Int, isSelect: Boolean) {
        binding.libReadActivityBookExtractOperate.apply {
            bindThumbUpData(thumbsCount, isSelect, !(refType == 10 || refType == 11))
        }
    }

    /**
     * 设置收藏数量
     */
    private fun setCollectionNumView(collectionNum: Int, isSelect: Boolean) {
        binding.libReadActivityBookExtractOperate.apply {
            bindCollectData(collectionNum, isSelect, !(refType == 10 || refType == 11))
        }
    }

    /**
     * 设置评论数量
     */
    private fun setCommentNumView(commentNum: Int) {
        binding.libReadActivityBookExtractOperate.apply {
            bindCommentNum(commentNum, !(refType == 10 || refType == 11))
        }
    }

    //处理当前用户是否点赞该文章
    private fun dealThumbs(isThumbs: Boolean, isAnimation: Boolean) {

    }

    //处理当前用户是否收藏该文章
    private fun dealCollection(isCollection: Boolean, isAnimation: Boolean) {
        if (!isCollection || !isAnimation) {
            if (isCollection) {
            } else {
                EventBus.getDefault().post(FavoritesEvent(FavoritesType.ARTICLE, bookExtractCommentEntity?.getId(), true))
            }
        }
        if (isCollection) {
            EventBus.getDefault().post(FavoritesEvent(FavoritesType.ARTICLE, bookExtractCommentEntity?.getId(), false))
        }
    }

    /**
     * 显示勋章
     */
    private fun showMedalDetailDialog(userMedalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity) {
        medalDetailDialog.glue(userMedalEntity, supportFragmentManager) {
            BasePosterShareDialog(
                PagePosterType.PAGE_TYPE_POSTER_MEDAL,
                shareDataConverter(userMedalEntity),
                null,
                this
            ).open(supportFragmentManager)
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity): ShareObject {
        val normalObject = ShareObject.NormalObject(
            title = medalEntity.badgeName,
            desc = medalEntity.badgeRemark,
            coverUrl = medalEntity.badgeImage,
            authorPress = medalEntity.getTime.toString(),
            shareText = medalEntity.sharText
        )
        return ShareObject(
            stype = ShareEnum.SourceType.USER_MEDAL,
            qrUrl = medalEntity.sharUrl,
            null,
            normalObject = normalObject
        )
    }

    private fun initFailedView() {
        binding.libReadActivityBookExtractFailed.setFailedDataTips("还没有${getShowCommentStr(refType)}，写下你想说的吧")
        binding.libReadActivityBookExtractFailed.setRefreshShow(true)
        binding.libReadActivityBookExtractFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libReadActivityBookExtractRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.V2_DEFAULT_LOADING)
    }

    override fun onFailed(failedState: Int) {
        binding.libReadActivityBookExtractRefresh.finishLoadMore()
        binding.libReadActivityBookExtractRefresh.finishRefresh()
        if (!this.networkAvailable()) {
            /*没有网络*/
            if (mAdapter?.itemCount == 0) {
                binding.libReadActivityBookExtractFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (FailedView.V2_DEFAULT_LOADING == failedState) {
                binding.libReadActivityBookExtractFailed.setFailedType(FailedView.V2_DEFAULT_LOADING)
            } else if (FailedView.V2_DELETE == failedState) {
                binding.libReadActivityBookExtractFailed.setFailedType(FailedView.V2_DELETE)
            } else if ((mAdapter?.itemCount ?: 0) <= 0) {
                if (failedState == FailedView.V2_FAILED_FAIL) {
                    binding.libReadActivityBookExtractFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libReadActivityBookExtractFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libReadActivityBookExtractFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }


}