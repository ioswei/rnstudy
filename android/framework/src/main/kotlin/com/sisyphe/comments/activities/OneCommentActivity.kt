package com.sisyphe.comments.activities

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.UserBehaviorUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsActivityOneCommentXBinding
import com.sisyphe.framework.databinding.LibCommentsIncludeCommentInputBinding
import com.sisyphe.framework.event.ShareCountEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.getCommentRefType
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetTwoLevelCommentByParentCodeRequest
import com.sisyphe.gaea.pojo.response.GetTwoLevelCommentByParentCodeResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.ActivityScope.oneCommentX, name = "单条评论详情页面")
@AndroidEntryPoint
class OneCommentActivity : AppCompatActivity(), CoroutineScope by MainScope() {

    //关联ID
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_ID)
    @JvmField
    var refId: String? = ""

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情,8书评9书摘
    @Autowired(name = CommonConstant.BundleKey.COMMENT_REFTYPE)
    @JvmField
    var refType = 1

    @Autowired(name = CommonConstant.BundleKey.COMMENT_ID)
    @JvmField
    var commentCode: String = "0"

    @Inject
    lateinit var viewModel: CommentViewModel

    lateinit var binding: LibCommentsActivityOneCommentXBinding

    lateinit var inputBinding: LibCommentsIncludeCommentInputBinding

    // 传入的评论id是否是一级评论
    private var isOneLevelCommentCode = false

    private val mAdapter by lazy {
        AllCommentAdapterX(
            styleType = AllCommentAdapterX.ShowStyle.COMMENT_DETAILS,
            themeType = if (refType.getCommentRefType() == CommentRefType.REF_ASKED) {
                AllCommentAdapterX.ShowTheme.THEME_BLACK
            } else {
                AllCommentAdapterX.ShowTheme.THEME_WHITE
            },
            objectType = refType.getCommentRefType() ?: CommentRefType.REF_EMPTY,
            sourceName = "评论详情页",
            refId = refId
        )
    }

    // 当前操作的评论
    private var nowUseCommentEntity: CommentEntity? = null

    // 当前评论的评论
    private var nowCommentEntity: CommentEntity? = null

    // 是否要滚动到最新评论的第一条
    private var isScrollNewFirst = false

    // 评论总条数
    private var commentTotalNum = 0

    private var isShow: Boolean = false

    // 主题样式 0白色主题 1黑色主题
    private var themeType: Int = 0

    // 是否第一次打开该页面
    private var isFirstOpen = true

    // 是否需要高亮传入的评论
    private var isLightComment = true

    // 一级评论code
    private var oneLevelCommentCode: String = "0"

    // 是否是刷新数据
    private var isRefreshData = false

    // 禁止输入弹框内容
    private var prohibitStr = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding = LibCommentsActivityOneCommentXBinding.inflate(this.layoutInflater)
        inputBinding = LibCommentsIncludeCommentInputBinding.bind(binding.root)
        setContentView(binding.root)

        initTheme()
        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {
            //判断登录
            inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
            inputBinding.libCommentsIncludeInputContent.setRepeatClickListener { LoginJumpUtils.oneKeyLogin(this) }
        } else {
            if (!isFirstOpen && !inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode) {
                isRefreshData = true
                getByComments()
            }
            inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = true
            inputBinding.libCommentsIncludeInputContent.setRepeatClickListener { }
        }
        isShow = true
        isFirstOpen = false
    }

    /**
     * 初始化主题
     */
    private fun initTheme() {
        themeType = if (refType == 4) {
            1
        } else {
            0
        }
        if (themeType == 1) {
            setStatusBarColor(R.color.lib_framework_black_two)
            statusBarDarkModeFullScreen()
            window.navigationBarColor = Color.parseColor("#262626")
        } else {
            setStatusBarColor(android.R.color.white)
            statusBarLightModeFullScreen()
        }
        if (themeType == 1) {
            binding.root.setBackgroundColor(Color.parseColor("#FF1C1C1E"))
            binding.libCommentsActivityOneCommentInput.root.setBackgroundColor(Color.parseColor("#262626"))
            inputBinding.libCommentsIncludeInputContentHint.apply {
                setDrawable(
                    leftDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_comments_activity_all_comments_icon_edit_two, null)
                )
                setTextColor(Color.parseColor("#80FFF8DD"))
                setHintTextColor(Color.parseColor("#80FFF8DD"))
            }
            inputBinding.libCommentsIncludeInputCommit.setBackgroundResource(R.drawable.lib_comments_bg_activity_all_comments_sure_yellow)
            inputBinding.libCommentsIncludeInputContent.setTextColor(Color.parseColor("#80FFF8DD"))
        } else {
            binding.root.setBackgroundColor(Color.parseColor("#FFFAFAFA"))
        }
        binding.libCommentsActivityOneCommentTitle.apply {
            if (themeType == 1) {
                setBgColor(Color.parseColor("#FF000000"))
                setTitleLeft(R.drawable.lib_framework_ic_back_yellow_white)
                setTitleContent(contentStr = "${getShowCommentStr()}详情", contentColor = Color.parseColor("#FFFBE9D8"), fontSize = 18f)
            } else {
                setBgColor(Color.parseColor("#FFFFFFFF"))
                setTitleLeft(0)
                setTitleContent(contentStr = "${getShowCommentStr()}详情", contentColor = 0, fontSize = 18f)
            }
        }

        initFailedView()
    }

    private fun initView() {
        binding.libCommentsActivityOneCommentTitle.setTitleContent(contentStr = "${getShowCommentStr()}详情", fontSize = 18f)
        inputBinding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
        binding.libCommentsActivityOneCommentTitle.apply {
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    when (type) {
                        NormalTitleView.CLICK_LEFT -> {
                            hideIME(inputBinding.libCommentsIncludeInputContent)
                            onBackPressed()
                        }

                        NormalTitleView.CLICK_RIGHT -> {
                            if ((mAdapter.singleCommentTwoFoldTopItems.size + mAdapter.singleCommentTwoFoldBottomItems.size) > 0) {
                                if (mAdapter.commentObject.size > 0) {
                                    sharePoster(mAdapter.commentObject[0] as CommentObjEntity?)
                                }
                            }
                        }
                    }
                }
            }
        }

        mAdapter.styleType = AllCommentAdapterX.ShowStyle.COMMENT_DETAILS
        mAdapter.setClickBlock { type, entity, position ->
            if (entity is CommentEntity) {
                nowUseCommentEntity = entity
            }
            when (type) {
                AllCommentAdapterX.COMMENT_ADD_FABULOUS, AllCommentAdapterX.COMMENT_DEL_FABULOUS -> {
                    /*点赞*/ /*取消点赞*/
                    if (entity is CommentEntity) {
                        requestFabulous(entity, position)
                    }
                }

                AllCommentAdapterX.COMMENT_REPLY -> {
                    /*回复*/
                    if (entity is CommentEntity) {
                        showReplyView(entity)
                    }
                }

                AllCommentAdapterX.COMMENT_SHOW_MORE -> {
                    /*显示更多弹框*/
                    if (entity is CommentEntity) {
                        if (mAdapter.commentObject.size > 0) {
                            showMore(mAdapter.commentObject[0] as CommentObjEntity?, entity, position)
                        } else {
                            showMore(null, entity, position)
                        }
                    }
                }

                AllCommentAdapterX.COMMENT_LOAD_MORE -> {
                    /*展开更多*/
                    val mCommentCode = mAdapter.singleCommentTwoFoldBottomItems.first().commentCode ?: ""
                    getAllCommentsType(6, mCommentCode, 5)
                }
            }
        }
        binding.libCommentsActivityOneCommentContent.apply {
            layoutManager = LinearLayoutManager(this@OneCommentActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            itemAnimator?.changeDuration = 0
        }
        binding.libCommentsActivityOneCommentRefresh.apply {
            setOnRefreshListener {
                isRefreshData = true
                getByComments()
            }
            setOnLoadMoreListener {
                val nowCommentCode = if (mAdapter.singleCommentTwoFoldBottomItems.isNullOrEmpty()) {
                    ""
                } else {
                    mAdapter.singleCommentTwoFoldBottomItems.last().commentCode
                }
                if (isOneLevelCommentCode) {
                    getAllCommentsType(2, nowCommentCode, 10)
                } else {
                    getAllCommentsType(5, nowCommentCode, 10)
                }
            }
        }

        SoftKeyBoardListener.setListener(this, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {
                //弹出软键盘
                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
                if (token.isEmpty()) {//判断登录
                    LoginJumpUtils.oneKeyLogin(this@OneCommentActivity)
                    inputBinding.libCommentsIncludeInputContent.isCursorVisible = false
                } else {
                    inputBinding.libCommentsIncludeInputContent.isCursorVisible = true
                }
            }

            override fun keyBoardHide(height: Int) {
                inputCommentHintContent()
            }
        })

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
                isWriteOk()?.let {
                    requestReply(it, nowCommentEntity)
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
    }

    private fun initData() {
        // 判断是否是一级评论
        isOneLevelCommentCode = !commentCode.contains("-")
        // 如果是一级评论则不高亮
        isLightComment = !isOneLevelCommentCode
        getCommitProhibit()
        getByComments()
    }

    /**
     * 获取发布评论是否被管控
     */
    private fun getCommitProhibit() {
        viewModel.getCommitProhibit("1").observe(this) { it1 ->
            it1.response?.let { response ->
                if (response.data?.toggle != "1") {
                    inputBinding.libCommentsIncludeInputProhibit.visibility = View.GONE
                } else {
                    prohibitStr = response.data?.toast ?: ""
                    inputBinding.libCommentsIncludeInputProhibit.visibility = View.VISIBLE
                }
            } ?: it1.errorResponse?.let {
                inputBinding.libCommentsIncludeInputProhibit.visibility = View.GONE
            }
        }
    }

    // 获取被评论成功
    private var getByOk = false

    // 获取全部评论中折叠顶部数据成功
    private var getTopOk = false

    // 获取全部评论中折叠底部数据上半部分成功
    private var getBottomUpOk = false

    // 获取全部评论中折叠底部数据下半部分成功
    private var getBottomDownOk = false

    // 是否没有更多数据
    private var isNotMoreData = false

    /**
     * 获取被评论的评论
     */
    private fun getByComments(isOnlyRequest: Boolean = false) {
        oneLevelCommentCode = commentCode.split("-")[0]
        oneLevelCommentCode.let { oneLevelCommentCode ->
            viewModel.commentOneDetailListGet(oneLevelCommentCode).observe(this) {
                it.response?.let { response ->
                    refId = response.data?.refId
                    refType = response.data?.refType ?: refType
                    initTheme()
                    commentTotalNum = response.data?.allReply ?: 0
                    response.data?.let { mComment ->
                        mAdapter.objectType = mComment.refType?.getCommentRefType() ?: refType.getCommentRefType() ?: CommentRefType.REF_EMPTY
                        mAdapter.commentObject.apply {
                            clear()
                            add(response.data?.appCommentMainDTO)
                        }
                        mAdapter.singleCommentOneItems.apply {
                            clear()
                            add(mComment)
                        }
                    }
                    inputCommentHintContent()
                    getByOk = true
                    getDataOk()
                    if (!isOnlyRequest) {
                        getAllCommentsType(1, commentCode, 11)
                    }
                } ?: it.errorResponse?.let {
                    onFailed(FailedView.V2_FAILED_FAIL)
                }
            }
        }
    }

    /**
     * 获取评论列表，组织参数
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllCommentsType(requestType: Int, mCommentCode: String? = null, pageSize: Int = 10) {
        val request = GetTwoLevelCommentByParentCodeRequest()
        when (requestType) {
            1 -> if (isOneLevelCommentCode) {
                getAllCommentsType(2, pageSize = 10)
                return
            } else {
                request.apply {
                    contains = true
                    parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                        mAdapter.singleCommentOneItems[0].commentCode ?: ""
                    } else ""
                    stepLength = 11
                }
            }

            2 -> request.apply {
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].commentCode ?: ""
                } else ""
                stepLength = pageSize
            }

            3 -> request.apply {
                parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].commentCode ?: ""
                } else ""
                stepLength = 2
            }

            4 -> request.apply {
                contains = true
                direction = "UP"
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].commentCode ?: ""
                } else ""
                stepLength = pageSize
            }

            5 -> request.apply {
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].commentCode ?: ""
                } else ""
                stepLength = pageSize
            }

            6 -> request.apply {
                direction = "UP"
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].commentCode ?: ""
                } else ""
                stepLength = pageSize

                val topIds = mutableListOf<String>()
                mAdapter.singleCommentTwoFoldTopItems.forEach {
                    it.id?.let { it1 -> topIds.add(it1) }
                }
                ids = topIds
            }
        }
        getAllComments(requestType, request)
    }

    /**
     * 获取评论列表，请求数据
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllComments(requestType: Int, request: GetTwoLevelCommentByParentCodeRequest) {
        viewModel.getTwoLevelCommentByParentCode(request).observe(this) {
            it.response?.let { response ->
                getAllCommentsOk(requestType, response, request)
            } ?: it.errorResponse?.let { response ->
                val errorMsg = response.errorMessage ?: "获取${getShowCommentStr()}列表失败"
                toast(errorMsg)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 获取评论列表，处理数据
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllCommentsOk(requestType: Int, response: GetTwoLevelCommentByParentCodeResponse, request: GetTwoLevelCommentByParentCodeRequest) {
        when (requestType) {
            // 1：判断是否折叠
            1 -> {
                binding.libCommentsActivityOneCommentRefresh.setEnableLoadMore(true)
                setShowFold()
                when {
                    commentTotalNum <= 10 || (commentTotalNum > 10 &&
                            response.data?.filterIndexed { index, _ -> index < 8 }?.any { entity -> entity.commentCode == commentCode } == true) -> {
                        /*二级评论数≤10时*/
                        /*若二级评论数>10，且目标评论在第1-7时*/
                        val iterator = response.data?.iterator()
                        var index = 0
                        while (iterator?.hasNext() == true) {
                            iterator.next()
                            if (index >= 10) {
                                iterator.remove()
                            }
                            index += 1
                        }
                        request.apply {
                            stepLength = 10
                            commentCode = ""
                        }
                        getAllCommentsOk(2, response, request)
                    }

                    else -> {
                        val iterator = response.data?.iterator()
                        var index = 0
                        while (iterator?.hasNext() == true) {
                            iterator.next()
                            if (index >= 3) {
                                iterator.remove()
                            }
                            index += 1
                        }
                        request.apply {
                            stepLength = 2
                            commentCode = ""
                        }
                        getAllCommentsOk(3, response, request)
                        getAllCommentsType(4, mCommentCode = commentCode, pageSize = 6)
                        getAllCommentsType(5, mCommentCode = commentCode, pageSize = 5)
                    }
                }
            }
            // 2：不需要折叠，从第一条开始向下取数据
            2 -> {
                mAdapter.singleCommentTwoFoldTopItems.clear()
                mAdapter.singleCommentFoldItems.clear()
                mAdapter.singleCommentTwoFoldBottomItems.apply {
                    if (request.commentCode.isNullOrEmpty()) {
                        /*如果请求的评论id为空，说明请求的第一页*/
                        clear()
                    }
                    response.data?.let { it1 ->
                        if (it1.isNotEmpty()) {
                            addAll(it1)
                        }
                        if (it1.isEmpty() || it1.size < request.stepLength ?: 0) {
                            binding.libCommentsActivityOneCommentRefresh.setEnableLoadMore(false)
                        }
                    }
                    getTopOk = true
                    getBottomUpOk = true
                    getBottomDownOk = true
                }
            }
            // 3：需要折叠，从第一条取n数据
            3 -> {
                mAdapter.singleCommentTwoFoldTopItems.apply {
                    clear()
                    response.data?.let { it1 -> addAll(it1.filterIndexed { index, _ -> index < 2 }) }
                    getTopOk = true
                }
            }
            // 4：需要折叠，从给定id向上去n条数据（包含自己）
            4 -> {
                mAdapter.singleCommentTwoFoldBottomItems.apply {
                    response.data?.let { it1 -> addAll(0, it1) }
                    setShowFold(true)
                    getBottomUpOk = true
                }
            }
            // 5：需要折叠，从给定id向下去n条数据（不包含自己）
            5 -> {
                mAdapter.singleCommentTwoFoldBottomItems.apply {
                    response.data?.let { it1 ->
                        if (it1.isNotEmpty()) {
                            addAll(it1)
                        }
                        if (it1.isEmpty() || it1.size < request.stepLength ?: 0) {
                            binding.libCommentsActivityOneCommentRefresh.setEnableLoadMore(false)
                        }
                    }
                    getBottomDownOk = true
                }
            }
            // 6：需要折叠，从给定id向上去n条数据（不包含自己）
            6 -> {
                mAdapter.singleCommentTwoFoldBottomItems.apply {
                    response.data?.let { it1 ->
                        if (it1.isNotEmpty()) {
                            addAll(0, it1)
                        }
                        if (it1.isEmpty() || it1.size < request.stepLength ?: 0) {
                            setShowFold()
                        } else {
                            setShowFold(true)
                        }
                    }
                    getBottomUpOk = true
                }
            }
        }
        getDataOk()
    }

    /**
     * 根据数据设置折叠是否显示
     */
    private fun setShowFold(isShow: Boolean = false) {
        if (isShow) {
            mAdapter.singleCommentFoldItems.apply {
                clear()
                add(CommentEntity())
            }
        } else {
            mAdapter.singleCommentFoldItems.clear()
        }
    }

    /**
     * 获取数据成功
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getDataOk() {
        if (getByOk || (getTopOk && getBottomUpOk && getBottomDownOk)) {
            mAdapter.itemCount
            var lightPosition: Int? = null
            if (getByOk && getTopOk && getBottomUpOk && getBottomDownOk) {
                // 如果传入的评论需要高亮，则计算出高亮位置，并传入到adapter内部。否则将高亮位置设置为null。
                lightPosition = mAdapter.calculationLightLocation(isLightComment, commentCode)
                if (isLightComment) {
                    isLightComment = false
                }
            }
            mAdapter.notifyDataSetChanged()
            lightPosition?.let {
                binding.libCommentsActivityOneCommentContent.scrollToPosition(it)
            }
            binding.libCommentsActivityOneCommentRefresh.apply {
                finishRefresh()
                finishLoadMore()
            }
            if (isScrollNewFirst) {
                isScrollNewFirst = false
                binding.libCommentsActivityOneCommentContent.scrollToPosition(mAdapter.commentObject.size + mAdapter.singleCommentOneItems.size)
            }
            if (isRefreshData) {
                isRefreshData = false
                binding.libCommentsActivityOneCommentContent.scrollToPosition(0)
            }
            onFailed(FailedView.FAILED_NORMAL)
        }
    }

    /**
     * 请求点赞操作
     */
    private fun requestFabulous(entity: CommentEntity, position: Int) {
        val params = CommentThumbUpRequest(
            entity.commentCode ?: "",
            if (entity.hasThumbsUp == 0) "2" else "1"
        )
        viewModel.thumbUpComment(params).observe(this) { it1 ->
            val response = it1.response
            if (response != null) {
                entity.hasThumbsUp = if (entity.hasThumbsUp == 0) 1 else 0
                if (entity.hasThumbsUp == 0) {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it + 1
                    }
                } else {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it - 1
                    }
                }
                mAdapter.notifyItemChanged(position)
            } else {
                val errorMessage = it1.errorResponse?.errorMessage ?: "点赞失败"
                toast(errorMessage)
            }
        }
    }

    /**
     * 提交回复内容
     */
    private fun requestReply(replyContent: String, entity: CommentEntity?) {
        //发表评论
        val request = AddCommentRequest()
        request.content = replyContent.replace("\n+".toRegex(), "\n")
        request.parentCode = entity?.commentCode ?: oneLevelCommentCode
        request.refId = if (entity == null) {
            refId ?: ""
        } else {
            entity.refId ?: ""
        }
        request.refType = if (entity == null) {
            refType
        } else {
            entity.refType ?: 1
        }
        viewModel.addComment(request).observe(this) {
            it.response?.let { response ->
                toast("${getShowCommentStr()}成功")
                inputCommentHintContent(isCommentSuccess = true)
                hideIME(inputBinding.libCommentsIncludeInputContent)

                response.data?.let { backComment ->
                    mAdapter.singleCommentTwoFoldTopItems.add(0, backComment)
                }
                if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                    mAdapter.singleCommentOneItems[0].allReply = (mAdapter.singleCommentOneItems[0].allReply ?: 0) + 1
                }
                getDataOk()
            } ?: it.errorResponse?.let { response ->
                val errorMsg = response.errorMessage
                toast(errorMsg)
                inputContentFocus()
            }
        }
    }

    /**
     * 判断评论输入完成否
     */
    private fun isWriteOk(): String? {
        val commentContent = inputBinding.libCommentsIncludeInputContent.text.toString().trim()
        if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
            UserBehaviorUtil.showCenterBlackToast("当前帐号已被禁用${getShowCommentStr()}功能", this)
            return null
        }
        if ("" == commentContent) {
            toast("${getShowCommentStr()}内容不能为空")
            inputContentFocus()
            return null
        } else {
            if (commentContent.length > 800) {
                toast("你的输入已超过800个字，请修改后发送")
                inputContentFocus()
                return null
            }
            if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
                UserBehaviorUtil.showCenterBlackToast("当前帐户已被禁用${getShowCommentStr()}功能", this)
                return null
            }
        }
        return commentContent
    }

    private fun showReplyView(entity: CommentEntity?) {
        //回复某人
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {//判断登录
            if (isSHowKeyboard()) {//软键盘弹出，关闭软键盘
                hideIME(inputBinding.libCommentsIncludeInputContent)
            } else {
                inputCommentHintContent(entity)
                //弹出软键盘
                showInput()
            }

            inputBinding.libCommentsIncludeInputContent.isCursorVisible = true
        } else {
            inputBinding.libCommentsIncludeInputContent.isCursorVisible = false
            LoginJumpUtils.oneKeyLogin(this)
        }
    }

    /**
     * 评论输入框获取焦点
     */
    private fun inputContentFocus() {
        inputBinding.libCommentsIncludeInputContent.let {
            if (!it.hasFocus()) {
                it.requestFocus()
            }
        }
    }

    /**
     * 评论输入框设置内容
     */
    private fun inputCommentHintContent(entity: CommentEntity? = null, isCommentSuccess: Boolean? = false) {
        if (isCommentSuccess == true) {
            inputBinding.libCommentsIncludeInputContent.setText("")
        }
        // 如果评论对象为空并且输入框有内容不为空，不重置评论对象
        if (entity == null && inputBinding.libCommentsIncludeInputContent.text.toString().isNotEmpty()) {
            return
        }
        nowCommentEntity = entity
        if (nowCommentEntity?.name.isNullOrEmpty()) {
            nowUseCommentEntity = null
            if (mAdapter.singleCommentOneItems.size > 0) {
                nowUseCommentEntity = mAdapter.singleCommentOneItems[0]
            }
            inputBinding.libCommentsIncludeInputContentHint.hint = "说点什么吧"
        } else {
            var userName = nowCommentEntity?.name
            if (nowCommentEntity?.status == "WRITE_OFF") {
                userName = nowCommentEntity?.userCode
            }
            inputBinding.libCommentsIncludeInputContentHint.hint = "回复${userName}:"
        }
    }

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    /**
     * 显示更多弹框
     */
    private fun showMore(objEntity: CommentObjEntity?, entity: CommentEntity, position: Int) {
        val commentBean: CommentEntity = entity
        commentBean.appCommentMainDTO = objEntity
        val data = Bundle()
        data.putParcelable("commentEntity", commentBean)
        moreDialog.backOff = object : BaseDialog.BackOff {
            override fun callback(data: Bundle?) {
                when (data?.getString("index")) {
                    "3" -> {
                        // 删除成功
                        if (mAdapter.singleCommentOneItems.isNotEmpty()) {
                            if ((mAdapter.singleCommentOneItems[0].allReply ?: 0) > 0) {
                                mAdapter.singleCommentOneItems[0].allReply = (mAdapter.singleCommentOneItems[0].allReply ?: 0) - 1
                            }
                        }
                        if ((entity.commentLevel ?: "1") != "1") {
                            if (mAdapter.singleCommentTwoFoldTopItems.any { topComment -> topComment.commentCode == entity.commentCode }) {
                                /*如果删除的是折叠的顶部，删除后，直接移除显示，不补新的进行展示*/
                                mAdapter.singleCommentTwoFoldTopItems.removeIf { topComment -> topComment.commentCode == entity.commentCode }
                                getDataOk()
                            } else {
                                /*如果删除的是折叠的底部，删除后，此列表不足10条时，则往下面加载5条新内容*/
                                mAdapter.singleCommentTwoFoldBottomItems.removeIf { topComment -> topComment.commentCode == entity.commentCode }
                                if (mAdapter.singleCommentTwoFoldBottomItems.size < 10 && !isNotMoreData) {
                                    val nowCommentCode = if (mAdapter.singleCommentTwoFoldBottomItems.isEmpty()) {
                                        ""
                                    } else {
                                        mAdapter.singleCommentTwoFoldBottomItems.last().commentCode
                                    }
                                    if (isOneLevelCommentCode) {
                                        getAllCommentsType(2, nowCommentCode, 5)
                                    } else {
                                        getAllCommentsType(5, nowCommentCode, 5)
                                    }
                                } else {
                                    getDataOk()
                                }
                            }
                        } else if (mAdapter.singleCommentOneItems.isNotEmpty() && mAdapter.singleCommentOneItems[0].commentCode == entity.commentCode) {
                            getByComments(true)
                        }
                        onFailed(FailedView.FAILED_NORMAL)
                    }
                }
            }
        }
        moreDialog.arguments = data
        moreDialog.show(supportFragmentManager, "CommentMoreDialog")
    }

    //分享海报（组装好的评论图片）
    private fun sharePoster(objEntity: CommentObjEntity?) {
        val mShareCommentsAllDialog = objEntity?.let { entity ->
            var url = ""
            entity.articleShowImgDTO?.listImg?.let { img ->
                val imgList = img.split(",")
                if (imgList.isNotEmpty()) {
                    url = imgList[0]
                }
            }
            val commentedObject = ShareObject.CommentObject.CommentedObject(
                entity.calendarDate,
                refType,
                entity.title,
                url,
                entity.refId,
                commentTotalNum
            )
            val commentObject = ShareObject.CommentObject(commentedObject)
            val data = ShareObject(stype = ShareEnum.SourceType.COMMENT, qrUrl = entity.shareUrl, null, null, commentObject = commentObject)

            BasePosterShareDialog(
                pagePosterType = PagePosterType.PAGE_TYPE_POSTER_COMMENT_ALL,
                data = data,
                shareListener = null,
                activity = this
            ) {}
        }
        mShareCommentsAllDialog?.open(supportFragmentManager)
    }

    private fun getShowCommentStr(): String {
        return if (refType == 6) {
            "留言"
        } else {
            "评论"
        }
    }

    /**
     * 显示键盘
     * @param
     */
    private fun showInput() {
        inputContentFocus()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS)
    }

    /**
     * 判断软键盘是否弹出
     */
    private fun isSHowKeyboard(): Boolean {
        //获取当前屏幕内容的高度
        val screenHeight = window.decorView.height
        //获取View可见区域的bottom
        val rect = Rect()
        //DecorView即为activity的顶级view
        window.decorView.getWindowVisibleDisplayFrame(rect)
        //考虑到虚拟导航栏的情况（虚拟导航栏情况下：screenHeight = rect.bottom + 虚拟导航栏高度）
        //选取screenHeight*2/3进行判断
        return screenHeight * 2 / 3 > rect.bottom
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is ShareCountEvent -> {
                toast(event.msg)
            }
        }
    }

//    override fun onBackPressed() {
//        Poseidon.putString(CommonConstant.SpKey.COMMENT_INPUT_CONTENT, inputBinding.libCommentsIncludeInputContent.text.toString())
//        super.onBackPressed()
//    }

    override fun onPause() {
        super.onPause()
        isShow = false
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    private fun initFailedView() {
        binding.libCommentsActivityOneCommentFailed.setFailedDataTips("还没有${getShowCommentStr()}，写下你想说的吧")
        binding.libCommentsActivityOneCommentFailed.setRefreshShow(true)
        if (themeType == 1) {
            binding.libCommentsActivityOneCommentFailed.setContentTextColor(Color.parseColor("#FFDFD3C3"))
        }
        binding.libCommentsActivityOneCommentFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libCommentsActivityOneCommentRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.V2_DEFAULT_LOADING)
    }

    private fun onFailed(failType: Int) {
        binding.libCommentsActivityOneCommentRefresh.finishLoadMore()
        binding.libCommentsActivityOneCommentRefresh.finishRefresh()

        if (this.networkAvailable()) {
            if (FailedView.V2_DEFAULT_LOADING == failType) {
                binding.libCommentsActivityOneCommentFailed.setFailedType(FailedView.V2_DEFAULT_LOADING)
            } else if (mAdapter.itemCount <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libCommentsActivityOneCommentFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libCommentsActivityOneCommentFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libCommentsActivityOneCommentFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mAdapter.itemCount == 0) {
                binding.libCommentsActivityOneCommentFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}