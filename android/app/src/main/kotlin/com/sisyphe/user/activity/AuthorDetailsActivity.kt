package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AuthorViewModel
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.scwang.smart.refresh.layout.listener.ScrollBoundaryDecider
import com.sisyphe.framework.BitmapUtil

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.ShareImageView
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.pojo.author.request.AuthorArticleRequest
import com.sisyphe.gaea.pojo.author.request.AuthorGoodsRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil.formatDataToFormatData
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.adapter.AuthorDetailsAdapter
import com.sisyphe.mobile.databinding.LibAccountActivityAuthorDetailsBinding
import com.sisyphe.user.widget.AuthorScrollBehavior
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.authorDetail, name = "作者详情页")
class AuthorDetailsActivity : AppCompatActivity() {

    private lateinit var binding: LibAccountActivityAuthorDetailsBinding

    private val authorViewModel: AuthorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.AUTHOR_CODE)
    @JvmField
    var authorCode: String? = null

    /**
     * 作者信息
     */
    private var authorEntity: AuthorBean? = null

    private val mAdapter by lazy { AuthorDetailsAdapter(this, supportFragmentManager, productViewModel, shoppingCartViewModel) }
    private val mLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
    private var scrollBehavior: AuthorScrollBehavior? = null

    /**
     * 作者信息是否滚动到顶部
     */
    private var topViewIsScrollTop = true

    /**
     * 是否需要折叠
     */
    private var isNeedFold = true

    private val mData = mutableListOf<Any>()
    private var pageIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = LibAccountActivityAuthorDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        getAuthorComment()
    }

    private fun initView() {
        binding.libAccountAuthorDetailsTitle.apply {
            setStateBarVisible(View.VISIBLE)
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> finish()
                    NormalTitleView.CLICK_RIGHT -> {
                        authorEntity?.let {
                            ShareNaviBarDialog(shareDataConverter(), true, this@AuthorDetailsActivity) { }.apply {
                                isPosterShow = false
                                open()
                            }
                        }
                    }
                }
            }
        }
        binding.libAccountAuthorDetailsRecyclerView.apply {
            layoutManager = mLayoutManager
            adapter = mAdapter
        }
        binding.libAccountAuthorDetailsRefreshView.apply {
            setEnableRefresh(false)
            setOnLoadMoreListener {
                getArticleListData()
            }
            setScrollBoundaryDecider(object : ScrollBoundaryDecider {
                override fun canRefresh(content: View?): Boolean {
                    if (binding.libAccountAuthorDetailsRecyclerView.computeVerticalScrollOffset() == 0) {
                        return true
                    }
                    return false
                }

                override fun canLoadMore(content: View?): Boolean {
                    val scrollRange = binding.libAccountAuthorDetailsRecyclerView.computeVerticalScrollRange()
                    val scrollOffSet = binding.libAccountAuthorDetailsRecyclerView.computeVerticalScrollOffset()
                    val scrollExtent = binding.libAccountAuthorDetailsRecyclerView.computeVerticalScrollExtent()
                    val height = binding.libAccountAuthorDetailsRecyclerView.height
                    if (height > scrollRange) {
                        return false
                    }
                    if (scrollRange <= (scrollOffSet + scrollExtent)) {
                        return true
                    }
                    return false
                }
            })
        }
        binding.libAccountAuthorDetailsTop.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            topViewIsScrollTop = scrollY == 0
        }

        scrollBehavior = AuthorScrollBehavior.from(binding.libAccountAuthorDetailsRecyclerView)
        // 点击折叠按钮，设置折叠和展开
        binding.libAccountAuthorDetailsFold.apply {
            isSelected = true
            setRepeatClickListener {
                binding.libAccountAuthorDetailsFold.apply {
                    isSelected = !isSelected
                    scrollBehavior?.setFoldState(isSelected)
                }
            }
        }
        scrollBehavior?.apply {
            // 通过监听折叠状态修改折叠按钮样式
            setFoldBlock { isFold, isOutWindow ->
                isFold?.let {
                    binding.libAccountAuthorDetailsFold.isSelected = it
                    if (it) {
                        binding.libAccountAuthorDetailsTopAlias.maxLines = 1
                        binding.libAccountAuthorDetailsFold.setImageDrawable(ResourcesCompat.getDrawable(resources, R.mipmap.lib_account_ic_no_fold, null))
                    } else {
                        binding.libAccountAuthorDetailsTopAlias.maxLines = 100
                        binding.libAccountAuthorDetailsFold.setImageDrawable(ResourcesCompat.getDrawable(resources, R.mipmap.lib_account_ic_is_fold, null))
                    }
                }
                if (!topViewIsScrollTop) {
                    binding.libAccountAuthorDetailsTop.fullScroll(NestedScrollView.FOCUS_UP)
                }
                isOutWindow?.let {

                }
            }
            // 通过监听快滚动到顶部，修改标题、内容、折叠按钮的透明度
            setScrollBlock {
                if (!topViewIsScrollTop) {
                    binding.libAccountAuthorDetailsTop.fullScroll(NestedScrollView.FOCUS_UP)
                }
                // 越大越不透明
                val alphaValue = (it / (AuthorScrollBehavior.IS_FOLD_HEIGHT - 112f.roundPx())).let { it1 ->
                    when {
                        it1 > 1 -> {
                            1f
                        }

                        it1 < 0 -> {
                            0f
                        }

                        else -> {
                            it1
                        }
                    }
                }
                binding.libAccountAuthorDetailsCommentNum.alpha = alphaValue
                binding.libAccountAuthorDetailsTop.alpha = alphaValue
                binding.libAccountAuthorDetailsFold.alpha = alphaValue
                binding.libAccountAuthorDetailsTitle.setTitleContentAlpha(1 - alphaValue)
                if (alphaValue == 0f) {
                    binding.libAccountAuthorDetailsCommentNum.visibility = View.GONE
                    binding.libAccountAuthorDetailsTop.visibility = View.GONE
                    if (isNeedFold) {
                        binding.libAccountAuthorDetailsFold.visibility = View.GONE
                    }
                } else {
                    binding.libAccountAuthorDetailsCommentNum.visibility = View.VISIBLE
                    binding.libAccountAuthorDetailsTop.visibility = View.VISIBLE
                    if (isNeedFold) {
                        binding.libAccountAuthorDetailsFold.visibility = View.VISIBLE
                    }
                }
            }
        }

    }

    private fun initData() {
        getAuthorDetails()
        initFailed()
    }

    /**
     * 获取作者信息
     */
    private fun getAuthorDetails() {
        authorViewModel.getAuthorDetails(authorCode ?: "").observe(this) {
            it.response?.let { response ->
                if (response.data.authorStatus == 1) {
                    /*作者停用*/
                    onFailed(FailedView.V2_OTHER)
                } else {
                    authorEntity = response.data
                    mAdapter.authorInfo = authorEntity
                    setAuthorInfo()
                    onFailed(FailedView.FAILED_NORMAL)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
            setAuthorPrize(authorEntity?.awardRecord)
        }
    }

    /**
     * 获取详情显示评论内容
     */
    @SuppressLint("SetTextI18n")
    private fun getAuthorComment() {
        focusCardViewViewModel.getAppMainCommentCount(var0 = 6, var1 = authorCode ?: "").observe(this) {
            var commentNum = ""
            it.response?.let { response ->
                commentNum = when {
                    response.data > 999 -> {
                        "留言  999+"
                    }

                    response.data > 0 -> {
                        "留言  ${response.data}"
                    }

                    else -> {
                        "留言  0"
                    }
                }
            } ?: it.errorResponse?.let {
                commentNum = "留言  0"
            }
            val msp = SpannableString(commentNum)
            msp.setSpan(ForegroundColorSpan(Color.parseColor("#C8C8C8")), 0, 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            binding.libAccountAuthorDetailsCommentNum.text = msp
        }
    }

    /**
     * 设置作者信息
     */
    private fun setAuthorInfo() {
        authorEntity?.apply {
            this@AuthorDetailsActivity.statusBarDarkModeFullScreen()
            var mAuthorName = ""
            val name = authorNames.filter { nameEntity -> 0 == nameEntity.authorNameType }
            if (name.isNotEmpty()) {
                mAuthorName = name[0].authorName
            }
            binding.libAccountAuthorDetailsTitle.apply {
                setTitleLeft(1)
                titleShareView(true, ShareImageView.ParamsType.COLOR_WHITE)
                setBgColor(Color.parseColor("#00000000"))
                setTitleContent(contentStr = mAuthorName, contentColor = Color.parseColor("#FFFFFFFF"), fontSize = 18f)
                setTitleContentAlpha(0f)
            }
            if (coverImgAddress.isNotEmpty()) {
                ResourcesCompat.getDrawable(resources, R.mipmap.lib_account_author_top_bg, null)?.let {
                    binding.libAccountAuthorDetailsTopBg.loadSrcImage(
                        url = coverImgAddress,
                        placeDrawable = it,
                        errorDrawable = it,
                    )
                }
            }
            binding.libAccountAuthorDetailsTopName.text = authorName

            authorNames.find { 3 == it.authorNameType }?.authorName?.apply {
                binding.libAccountAuthorDetailsTopNameEn.text = String.format("%s", this)
            }

            authorNames.find { 1 == it.authorNameType }?.authorName?.apply {
                binding.libAccountAuthorDetailsTopAlias.text = String.format("%s", this)
            }

            val nameAlias = authorNames.filter { nameEntity -> 1 == nameEntity.authorNameType }
            if (nameAlias.isNotEmpty()) {
                binding.libAccountAuthorDetailsTopAlias.visibility = View.VISIBLE
                val contentStr = "别名/曾用名：${nameAlias[0].authorName}"
                binding.libAccountAuthorDetailsTopAlias.text = contentStr
            } else {
                binding.libAccountAuthorDetailsTopAlias.visibility = View.GONE
            }

            when (countryRes.configCountryType) {
                "COUNTRY" -> {
                    binding.libAccountAuthorDetailsTopInternational.visibility = View.VISIBLE
                    binding.libAccountAuthorDetailsTopInternational.text = String.format("国籍：%s", countryRes.configCountryName)
                }

                "DYNASTY" -> {
                    binding.libAccountAuthorDetailsTopInternational.visibility = View.VISIBLE
                    binding.libAccountAuthorDetailsTopInternational.text = String.format("国籍：%s", countryRes.configCountryName)
                }

                else -> {
                    binding.libAccountAuthorDetailsTopInternational.visibility = View.GONE
                }
            }

            if (birthDate.isNotEmpty()) {
                binding.libAccountAuthorDetailsTopBirthday.visibility = View.VISIBLE
                binding.libAccountAuthorDetailsTopBirthday.text = if (birthDate.contains("-") && birthDate.length == 10) {
                    "出生日期：${formatDataToFormatData(birthDate, "yyyy-MM-dd", "yyyy年MM月dd日")}"
                } else if (birthDate.contains("-") && birthDate.length == 7) {
                    "出生日期：${formatDataToFormatData(birthDate, "yyyy-MM", "yyyy年MM月")}"
                } else if (birthDate.length == 4) {
                    "出生日期：${formatDataToFormatData(birthDate, "yyyy", "yyyy年")}"
                } else {
                    "出生日期：$birthDate"
                }
            } else {
                binding.libAccountAuthorDetailsTopBirthday.visibility = View.GONE
            }
            if (deathDate.isNotEmpty()) {
                binding.libAccountAuthorDetailsTopDeathDay.visibility = View.VISIBLE
                binding.libAccountAuthorDetailsTopDeathDay.text = if (deathDate.contains("-") && deathDate.length == 10) {
                    "逝世日期：${formatDataToFormatData(deathDate, "yyyy-MM-dd", "yyyy年MM月dd日")}"
                } else if (deathDate.contains("-") && deathDate.length == 7) {
                    "逝世日期：${formatDataToFormatData(deathDate, "yyyy-MM", "yyyy年MM月")}"
                } else if (deathDate.length == 4) {
                    "逝世日期：${formatDataToFormatData(deathDate, "yyyy", "yyyy年")}"
                } else {
                    "逝世日期：$deathDate"
                }
            } else {
                binding.libAccountAuthorDetailsTopDeathDay.visibility = View.GONE
            }
            if (authorBrief.isNotEmpty()) {
                binding.libAccountAuthorDetailsTopIntroduce.text = authorBrief
            }

            // 设置折叠按钮是否显示
            val vto = binding.libAccountAuthorDetailsTopContent.viewTreeObserver
            vto.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    binding.libAccountAuthorDetailsTopContent.viewTreeObserver?.removeOnGlobalLayoutListener(this)
                    val mHeight = (binding.libAccountAuthorDetailsTopContent.measuredHeight - 48f.roundPx())
                    val foldHeight = (AuthorScrollBehavior.IS_FOLD_HEIGHT - 43f.roundPx())
                    if (mHeight < foldHeight) {
                        binding.libAccountAuthorDetailsFold.visibility = View.GONE
                        binding.libAccountAuthorDetailsTop.setPadding(0, 0, 0, 0)
                        isNeedFold = false
                    } else {
                        binding.libAccountAuthorDetailsTopAlias.maxLines = 1
                    }
                }
            })

            binding.libAccountAuthorDetailsCommentNum.apply {
                setRepeatClickListener {
                    goCommentDetail()
                }
            }
        }
    }

    private var getPrizeListOk = false

    /**
     * 设置获奖记录
     */
    private fun setAuthorPrize(prize: String? = null) {
        if (!prize.isNullOrEmpty()) {
            val prizeTag = AuthorDetailsAdapter.AuthorDetailsTagEntity(title = "获奖记录")
            if (mData.size > 0) {
                mData.add(0, prizeTag)
            } else {
                mData.add(prizeTag)
            }
            val prizeEntity = AuthorDetailsAdapter.AuthorPrizeEntity(content = prize)
            if (mData.size > 1) {
                mData.add(1, prizeEntity)
            } else {
                mData.add(prizeEntity)
            }
        }
        getPrizeListOk = true
        getInitDataOk()
        getGoodsListData()
    }

    /**
     * 进入评论详情
     */
    private fun goCommentDetail() {
        ARouter.getInstance().build(Router.ActivityScope.allCommentsX)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, authorEntity?.authorCode)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 6)
            .navigation()
    }

    private var getGoodsListOk = false

    /**
     * 获取商品列表数据
     */
    private fun getGoodsListData() {
        val request = AuthorGoodsRequest(
            authorCode = authorCode ?: "",
            pageNum = 1,
            pageSize = 10,
        )
        authorViewModel.getAuthorGoodsTwo(request).observe(this) {
            it.response?.let { response ->
                if (response.data.records.size > 0) {
                    val goodsListTag = AuthorDetailsAdapter.AuthorDetailsTagEntity(
                        title = "图书",
                        describe = if (response.data.total > 1) {
                            "全部图书·${response.data.total}"
                        } else {
                            ""
                        }
                    )
                    if (mData.size > 2) {
                        mData.add(2, goodsListTag)
                    } else {
                        mData.add(goodsListTag)
                    }
                    if (mData.size > 3) {
                        mData.add(3, response.data.records)
                    } else {
                        mData.add(response.data.records)
                    }
                }
            } ?: it.errorResponse?.let { errorResponse ->
//                toast(errorResponse.errorMessage)
            }
            getGoodsListOk = true
            getInitDataOk()
            getArticleListData(true)
        }
    }

    private var getArticleListOk = false

    /**
     * 获取文章列表数据
     */
    private fun getArticleListData(isFirstPage: Boolean = false) {
        pageIndex = if (isFirstPage) {
            binding.libAccountAuthorDetailsRefreshView.setEnableLoadMore(true)
            mAdapter.isNoMoreData = false
            1
        } else {
            pageIndex + 1
        }
        val request = AuthorArticleRequest(
            authorCode = authorCode ?: "",
            pageNum = pageIndex,
            pageSize = 10
        )
        authorViewModel.getAuthorArticle(request).observe(this) {
            it.response?.let { response ->
                if (response.data.pages <= pageIndex) {
                    binding.libAccountAuthorDetailsRefreshView.setEnableLoadMore(false)
                    mAdapter.isNoMoreData = true
                }
                if (pageIndex == 1) {
                    if (response.data.records.size > 0) {
                        val goodsListTag = AuthorDetailsAdapter.AuthorDetailsTagEntity(title = "相关文章")
                        if (mData.size > 4) {
                            mData.add(4, goodsListTag)
                        } else {
                            mData.add(goodsListTag)
                        }
                        if (mData.size > 5) {
                            mData.addAll(5, response.data.records)
                        } else {
                            mData.addAll(response.data.records)
                        }
                    }
                } else {
                    val mArticleList = mutableListOf<Any>()
                    mArticleList.addAll(response.data.records)
                    mAdapter.addData(mArticleList)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            if (pageIndex == 1) {
                getArticleListOk = true
                getInitDataOk()
            }
            binding.libAccountAuthorDetailsRefreshView.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    /**
     * 第一次获取数据成功
     */
    private fun getInitDataOk() {
        if (getArticleListOk && getGoodsListOk && getPrizeListOk) {
            mAdapter.setData(mData)
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        // 处理分享链接
        val linkObject = ShareObject.LinkObject(
            wechatTitle = authorEntity?.authorName ?: "",
            momentsTitle = authorEntity?.authorName ?: "",
            weiboTitle = authorEntity?.authorName ?: "",
            desc = if ((authorEntity?.authorBrief?.length ?: 0) > 30) {
                authorEntity?.authorBrief?.substring(0, 30)
            } else {
                authorEntity?.authorBrief ?: ""
            },
            linkUrl = authorEntity?.h5Url ?: "",
            coverUrl = authorEntity?.coverImgAddress ?: "",
            coverBt = BitmapUtil.drawable2Bitmap(ResourcesCompat.getDrawable(resources, R.mipmap.lib_account_ic_author_cover, null))
        )

        val authorObject = ShareObject.AuthorObject(
            authorCode = authorEntity?.authorCode ?: "",
            authorName = authorEntity?.authorName ?: "",
            authorBrief = authorEntity?.authorBrief ?: "",
            avatarUrl = authorEntity?.coverImgAddress ?: ""
        )
        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.Author,
            authorObject = authorObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.AUTHOR_DETAILS,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    private fun initFailed() {
        binding.libAccountAuthorDetailsEmptyView.setRefreshShow(true)
        binding.libAccountAuthorDetailsEmptyView.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libAccountAuthorDetailsEmptyView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                initData()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (authorEntity == null) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding.libAccountAuthorDetailsEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_OTHER -> {
                        /*作者停用*/
                        binding.libAccountAuthorDetailsEmptyView.apply {
                            setFailedDataTips("暂无此作者信息")
                            setFailedType(FailedView.V2_NO_DATA)
                        }
                    }

                    else -> {
                        binding.libAccountAuthorDetailsEmptyView.setFailedType(FailedView.V2_NO_DATA)
                    }
                }
            } else {
                binding.libAccountAuthorDetailsEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (authorEntity == null) {
                binding.libAccountAuthorDetailsEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}