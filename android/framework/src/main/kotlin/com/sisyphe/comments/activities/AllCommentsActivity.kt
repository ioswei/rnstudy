package com.sisyphe.comments.activities

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsActivityAllCommentsXBinding
import com.sisyphe.framework.event.CommentCountEvent
import com.sisyphe.framework.event.FinishAllCommentsActivityEvent
import com.sisyphe.framework.event.ShareCountEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.NormalTitleView.Companion.CLICK_LEFT
import com.sisyphe.framework.view.NormalTitleView.Companion.CLICK_RIGHT
import com.sisyphe.framework.view.ShareImageView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.getCommentRefType
import com.sisyphe.framework.networkAvailable
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@Route(path = Router.ActivityScope.allCommentsX, name = "所有评论页面")
@AndroidEntryPoint
class AllCommentsActivity : BaseCommentActivity(), CoroutineScope by MainScope() {

    //关联ID
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_ID)
    @JvmField
    var refId: String? = ""

    /**
     * 是否拉起键盘
     */
    @Autowired(name = CommonConstant.BundleKey.IS_KEYBOARD)
    @JvmField
    var isKeyboard: Boolean? = false

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情
    @Autowired(name = CommonConstant.BundleKey.COMMENT_REFTYPE)
    @JvmField
    var refType = 1

    lateinit var binding: LibCommentsActivityAllCommentsXBinding

    // 界面是否显示
    private var isShow: Boolean = false

    // 主题样式 0白色主题 1黑色主题
    private var themeType: Int = 0

    // 是否第一次打开该页面
    private var isFirstOpen = true

    // 禁止输入弹框内容
    private var prohibitStr = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding = LibCommentsActivityAllCommentsXBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initTheme()
        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {//判断登录
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isFocusableInTouchMode = false
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.setRepeatClickListener { LoginJumpUtils.oneKeyLogin(this) }
        } else {
            if (!isFirstOpen && !binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isFocusableInTouchMode) {
                initData()
            }
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isFocusableInTouchMode = true
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.setRepeatClickListener {}
        }
        isShow = true
        isFirstOpen = false
    }

    /**
     * 初始化主题
     */
    @SuppressLint("SetTextI18n")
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
            binding.root.setBackgroundColor(Color.parseColor("#FF101010"))
            binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentContent.setTextColor(Color.parseColor("#FFDFD3C3"))
            binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentRoot.setBackgroundColor(Color.parseColor("#FF101010"))
            binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentIcon.setImageResource(R.drawable.lib_comments_ic_comment_bg_icon_two)
            binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentTitle.setTextColor(Color.parseColor("#FFDFD3C3"))
            val drawableTop = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_data_two, null)
            drawableTop?.setBounds(0, 0, drawableTop.minimumWidth, drawableTop.minimumHeight)
            binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentContent.setCompoundDrawables(null, drawableTop, null, null)

            binding.libCommentsActivityAllCommentInput.root.setBackgroundColor(Color.parseColor("#262626"))
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContentHint.apply {
                setDrawable(
                    leftDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_comments_activity_all_comments_icon_edit_two, null)
                )
                setTextColor(Color.parseColor("#80FFF8DD"))
                setHintTextColor(Color.parseColor("#80FFF8DD"))
            }
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputCommit.setBackgroundResource(R.drawable.lib_comments_bg_activity_all_comments_sure_yellow)
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.setTextColor(Color.parseColor("#80FFF8DD"))
        }
        binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentTitle.apply {
            text = "全部${getShowCommentStr(refType)}"
        }
        binding.libCommentsActivityAllCommentNoComment.libCommentsIncludeNoCommentContent.apply {
            text = "还没有${getShowCommentStr(refType)}，写下你想说的吧"
        }
        updateTitle()
    }

    private fun initView() {
        updateTitle()
        refId?.let { refType.getCommentRefType()?.let { it1 -> initViewData(objectId = it, objectType = it1) } }
        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isFocusableInTouchMode = false
        binding.libCommentsActivityAllCommentTitle.apply {
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    when (type) {
                        CLICK_LEFT -> {
                            onBackPressed()
                        }

                        CLICK_RIGHT -> {
                            if (true == mAdapter?.allCommentItems?.isNotEmpty() && true == mAdapter?.commentObject?.isNotEmpty()) {
                                if (true == mAdapter?.allCommentItems?.any { it.auditStatus == 2 }) {
                                    sharePoster(mAdapter?.commentObject?.get(0) as CommentObjEntity?)
                                } else {
                                    toast("评论审核中，暂时无法分享")
                                }
                            }
                        }
                    }
                }
            }
        }
        binding.libCommentsActivityAllCommentContent.apply {
            layoutManager = LinearLayoutManager(this@AllCommentsActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            (itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
            itemAnimator = null
        }
        binding.libCommentsActivityAllCommentRefresh.apply {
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
                    LoginJumpUtils.oneKeyLogin(this@AllCommentsActivity)
                    binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isCursorVisible = false
                } else {
                    binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.isCursorVisible = true
                }
            }

            override fun keyBoardHide(height: Int) {
                inputCommentHintContent()
            }
        })

        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.apply {
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable) {
                    val keyWord = s.toString()
                    if (!TextUtils.isEmpty(keyWord)) {
                        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContentHint.visibility = View.GONE
                        if (keyWord.length > 800) {
                            toast("你的输入已超过800个字，请修改后发送")
                            text = s.subSequence(0, 800) as Editable?
                            setSelection(800)//将光标移至文字末尾
                        }
                    } else {
                        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContentHint.visibility = View.VISIBLE
                    }
                }
            })
        }

        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputCommit.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                val commentContent = binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.text.toString().trim()
                isWriteOk(commentContent, refType)?.let {
                    //---------------------
                    refId?.let { it1 -> requestReply(it1, refType, it, nowCommentEntity) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputProhibit.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                toast(prohibitStr)
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        initFailedView()
    }

    // 是否是刷新数据
    private var isRefreshData = false

    private fun initData() {
        isRefreshData = true
        refId?.let { refType.getCommentRefType()?.let { it1 -> getData(it, it1) } }
    }

    private fun updateTitle() {
        val titleStr = if (commentTotalNum > 0) {
            "${getShowCommentStr(refType)}  $commentTotalNum"
        } else {
            getShowCommentStr(refType)
        }
        binding.libCommentsActivityAllCommentTitle.apply {
            setTitleContent(contentStr = titleStr, fontSize = 18f)
            if (themeType == 1) {
                setBgColor(Color.parseColor("#FF000000"))
                setTitleLeft(R.drawable.lib_framework_ic_back_yellow_white)
                setTitleContent(contentStr = titleStr, contentColor = Color.parseColor("#FFFBE9D8"), fontSize = 18f)
            }
        }
        if ((mAdapter?.allCommentItems?.size ?: 0) > 0 && ((mAdapter?.commentObject?.size ?: 0) > 0 && mAdapter?.commentObject?.get(0) != null)) {
            if (themeType == 1) {
                binding.libCommentsActivityAllCommentTitle.titleShareView(
                    true,
                    ShareImageView.ParamsType.CUSTOM,
                    Color.parseColor("#FFFFEDDC")
                )
            } else {
                binding.libCommentsActivityAllCommentTitle.titleShareView(true)
            }
        } else {
            binding.libCommentsActivityAllCommentTitle.titleShareView(
                true,
                ShareImageView.ParamsType.CUSTOM,
                Color.parseColor("#9F9FA0")
            )
        }
    }

    override fun getInputView(): EditText {
        return binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent
    }

    override fun getRefId(): String? {
        return refId
    }

    override fun getCommitProhibitOk(isProhibit: Boolean, prohibitStr: String) {
        if (isProhibit) {
            this@AllCommentsActivity.prohibitStr = prohibitStr
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputProhibit.visibility = View.VISIBLE
        } else {
            binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputProhibit.visibility = View.GONE
        }
    }

    override fun getObjectDataOk(objEntity: Any?) {
        mAdapter?.commentObject?.apply {
            clear()
            add(objEntity)
        }
        binding.libCommentsActivityAllCommentEmpty.visibility = View.GONE
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun getListDataOk(allComments: MutableList<CommentEntity>, oneLevelCommentTotalNum: Int, hasNextPage: Boolean?) {
        mAdapter?.organizeCommentData(allComments, oneLevelCommentTotalNum)
        mAdapter?.notifyDataSetChanged()
        binding.libCommentsActivityAllCommentRefresh.apply {
            finishRefresh()
            finishLoadMore()
        }
        binding.libCommentsActivityAllCommentRefresh.setEnableLoadMore(hasNextPage == true)
        if (isRefreshData) {
            isRefreshData = false
            binding.libCommentsActivityAllCommentContent.scrollToPosition(0)
        }
        onFailed(FailedView.FAILED_NORMAL)
        updateTitle()
        if (isKeyboard == true && LoginJumpUtils.isLoginJump(this, true)) {
            showKeyboard()
        }
    }

    override fun getObjectCommentCount(commentCount: Int) {
        this@AllCommentsActivity.commentTotalNum = commentCount
        updateTitle()
    }

    override fun requestFabulousOk(position: Int) {
        mAdapter?.notifyItemChanged(position)
    }

    override fun setInputContentStr(contentStr: String) {
        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.setText(contentStr)
    }

    override fun setInputContentHint(hintStr: String) {
        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContentHint.hint = hintStr
    }

    private fun showKeyboard() {
        binding.libCommentsActivityAllCommentInput.libCommentsIncludeInputContent.apply {
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
            val imeManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imeManager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
            isCursorVisible = true
        }
    }

    //分享海报（组装好的评论图片）
    private fun sharePoster(objEntity: CommentObjEntity?) {
        val mShareCommentsAllDialog = objEntity?.let { entity ->
            var url = ""
            when (objEntity.refType) {
                7 -> {
                    url = objEntity.articleShowImgDTO?.homeImg ?: ""
                }

                2, 3, 5, 6 -> {
                    url = objEntity.goodsImg ?: url
                }

                else -> {
                    entity.articleShowImgDTO?.listImg?.let { img ->
                        val imgList = img.split(",")
                        if (imgList.isNotEmpty()) {
                            url = imgList[0]
                        }
                    }
                }
            }
            val commentedObject = ShareObject.CommentObject.CommentedObject(
                entity.calendarDate,
                refType,
                entity.title,
                url,
                entity.refId,
                commentTotalNum,
            )
            val commentObject = ShareObject.CommentObject(commentedObject)
            val data = ShareObject(
                stype = ShareEnum.SourceType.COMMENT,
                qrUrl = entity.shareUrl,
                null,
                null,
                commentObject = commentObject
            )
            BasePosterShareDialog(
                pagePosterType = PagePosterType.PAGE_TYPE_POSTER_COMMENT_ALL,
                data = data,
                shareListener = null,
                activity = this
            ) {}
        }
        mShareCommentsAllDialog?.open(supportFragmentManager)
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

    override fun onPause() {
        super.onPause()
        isShow = false
    }

    override fun onDestroy() {
        EventBus.getDefault().post(CommentCountEvent(commentTotalNum.toString()))
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun initFailedView() {
        binding.libCommentsActivityAllCommentFailed.setFailedDataTips("还没有${getShowCommentStr(refType)}，写下你想说的吧")
        binding.libCommentsActivityAllCommentFailed.setRefreshShow(true)
        if (themeType == 1) {
            binding.libCommentsActivityAllCommentFailed.setContentTextColor(Color.parseColor("#FFDFD3C3"))
        }
        binding.libCommentsActivityAllCommentFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libCommentsActivityAllCommentRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.V2_DEFAULT_LOADING)
    }

    override fun onFailed(failType: Int) {
        binding.libCommentsActivityAllCommentRefresh.finishLoadMore()
        binding.libCommentsActivityAllCommentRefresh.finishRefresh()
        setFailedViewPosition()

        if (this.networkAvailable()) {
            if (FailedView.V2_DEFAULT_LOADING == failType) {
                binding.libCommentsActivityAllCommentFailed.setFailedType(FailedView.V2_DEFAULT_LOADING)
            } else if ((mAdapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libCommentsActivityAllCommentFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libCommentsActivityAllCommentFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libCommentsActivityAllCommentFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mAdapter?.itemCount == 0) {
                binding.libCommentsActivityAllCommentFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }

    /**
     * 设置无数据提示内容位置
     */
    private fun setFailedViewPosition() {
        if (mAdapter?.itemCount == 1) {
            binding.libCommentsActivityAllCommentNoComment.root.visibility = View.VISIBLE
        } else {
            binding.libCommentsActivityAllCommentNoComment.root.visibility = View.GONE
        }
        var oneHeight = 0
        if ((mAdapter?.commentObject?.size ?: 0) > 0) {
            oneHeight = 122F.roundPx()
        }
        val lp: ConstraintLayout.LayoutParams = binding.libCommentsActivityAllCommentNoComment.root.layoutParams as ConstraintLayout.LayoutParams
        val contentHeight = binding.libCommentsActivityAllCommentContent.measuredHeight
        lp.height = (contentHeight - oneHeight)
        lp.topMargin = oneHeight
        binding.libCommentsActivityAllCommentNoComment.root.layoutParams = lp
    }

}