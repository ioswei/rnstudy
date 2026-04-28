package com.sisyphe.read.activities

import android.animation.Animator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.FinishAllCommentsActivityEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.read.entity.VideoDetailEntity
import com.sisyphe.gaea.pojo.read.request.VideoBrowseRequest
import com.sisyphe.gaea.pojo.read.request.VideoDetailCollectionThumbsRequest
import com.sisyphe.gaea.pojo.read.request.VideoDetailRequest
import com.sisyphe.gaea.pojo.request.GetVideoContentPushUserByIdRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnCancelListener
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnSwitchPropertiesListener
import com.sisyphe.read.adapter.VideoDetailAdapter
import com.sisyphe.mobile.databinding.LibReadActivityFocusVideoDetailBinding
import com.sisyphe.read.event.JumpSelectSkuEvent
import com.sisyphe.read.event.SelectSkuEvent
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.covertStandPlayTime
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 视频详情
 */
@Route(path = Router.ActivityScope.videoDetail, name = "视频详情")
@AndroidEntryPoint
class VideoDetailActivity : AppCompatActivity() {

    private val readViewModel: ReadViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    lateinit var binding: LibReadActivityFocusVideoDetailBinding

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue

    @Autowired(name = CommonConstant.BundleKey.VIDEO_ID)
    @JvmField
    var mVideoId: String? = ""

    @Autowired(name = Glue.productDetailDialog)
    lateinit var productDetailDialogGlue: IProductDetailDialogGlue

    //页面是否已完成初始化
    private var isInitResume = false

    //暂存所有数据
    private var mVideoDetailEntity: VideoDetailEntity? = null

    //是否收藏
    private var isCollection = false

    //是否点赞
    private var isThumbs = false

    //收藏数
    private var collectionNum = 0

    //评论数
    private var commentNum = 0

    //点赞数
    private var thumbsNum = 0

    private val mAdapter by lazy {
        VideoDetailAdapter { videoJump, product ->
            when (videoJump) {
                VideoDetailAdapter.VideoJump.TYPE_ONEKEY_SHOPPING -> {
                    //一键加购
                    oneKeyAddShoppingCart()
                }

                VideoDetailAdapter.VideoJump.TYPE_ADD_SHOPPING -> {
                    //加入购物车
                    product?.let { addShoppingCart(it) }
                }

                VideoDetailAdapter.VideoJump.TYPE_ALL_COMMENT -> {
                    //全部评论
                    jumpComment()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityFocusVideoDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarColor(Color.BLACK)
            navigationBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
        }

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        ARouter.getInstance().inject(this)

        initTitleView()

        setFail()
        onFail()

        mAdapter.setAuthorClickBlock {
        }
        binding.libReadActivityFocusVideoDetailRecyclerView.apply {
            this.layoutManager = LinearLayoutManager(context)
            this.adapter = mAdapter
        }

        requestVideoDetail()
    }

    override fun onResume() {
        if (isInitResume) {
            val videoBeans = mVideoDetailEntity?.moreVideoBaseFrontDTOS
            val ids = mutableListOf<String>()
            videoBeans?.forEach {
                ids.add(it.videoId)
            }
            requestVideoBrowse(ids)
            getAuthorInfo()
        } else {
            isInitResume = true
        }
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.libReadActivityFocusVideoDetailVideoPlayer.pause()
    }

    override fun onDestroy() {
        binding.libReadActivityFocusVideoDetailVideoPlayer.release()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    private fun initTitleView() {
        binding.libReadActivityFocusVideoDetailTitleBarBack.setRepeatClickListener {
            finish()
        }
        binding.libReadActivityFocusVideoDetailTitleBarShare.setRepeatClickListener {
            // 分享
            showShareDialog()
        }
    }

    /**
     * 分享
     */
    private fun showShareDialog() {
        ShareNaviBarDialog(
            shareDataConverter(),
            isCanceledOnTouchOutside = true,
            activity = this
        ) {
            when (it) {
                ShareEnum.DestType.POSTER -> binding.libReadActivityFocusVideoDetailVideoPlayer.pause()
                else -> {
                }
            }
        }.open()
    }

    /**
     * 处理分享数据
     */
    private fun shareDataConverter(): ShareObject {
        // 数据转换
        val normalObject = ShareObject.NormalObject(
            title = mVideoDetailEntity?.videoBaseFrontDTO?.videoTitle,
            desc = mVideoDetailEntity?.videoBaseFrontDTO?.videoDescribe,
            coverUrl = mVideoDetailEntity?.videoBaseFrontDTO?.videoImgUrl,
            posterType = ShareEnum.PosterType.VIDEO
        )

        val linkObject = ShareObject.LinkObject(
            wechatTitle = mVideoDetailEntity?.videoBaseFrontDTO?.videoTitle,
            momentsTitle = mVideoDetailEntity?.videoBaseFrontDTO?.videoTitle,
            weiboTitle = mVideoDetailEntity?.videoBaseFrontDTO?.videoTitle,
            desc = mVideoDetailEntity?.videoBaseFrontDTO?.videoDescribe,
            linkUrl = mVideoDetailEntity?.shareUrl,
            coverUrl = mVideoDetailEntity?.videoBaseFrontDTO?.videoImgUrl,
            coverBt = null
        )

        val duration =
            covertStandPlayTime(mVideoDetailEntity?.videoBaseFrontDTO?.videoDuration ?: 0L)
        val videoObject = ShareObject.VideoObject(
            videoId = mVideoId,
            coverImageUrl = mVideoDetailEntity?.videoBaseFrontDTO?.videoImgUrl,
            title = mVideoDetailEntity?.videoBaseFrontDTO?.videoTitle,
            desc = mVideoDetailEntity?.videoBaseFrontDTO?.videoDescribe,
            duration = duration
        )

        val personalLetterObject =
            ShareObject.PersonalLetterObject(
                type = ShareObject.MessageType.Video,
                videoObject = videoObject
            )

        return ShareObject(
            stype = ShareEnum.SourceType.VIDEO,
            qrUrl = mVideoDetailEntity?.shareUrl,
            linkUrl = null,
            normalObject = normalObject,
            calendarObject = null,
            marketingObject = null,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    /**
     * 获取视频作者信息
     */
    private fun getAuthorInfo() {
        readViewModel.getVideoContentPushUserById(
            GetVideoContentPushUserByIdRequest(videoId = mVideoId)
        ).observe(this) {
            it.response?.let { response ->
                response.data?.let { it1 -> mAdapter.updateAuthorInfo(it1) }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 一键加入购物车
     */
    private fun oneKeyAddShoppingCart() {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            val products = mVideoDetailEntity?.goodsSearchResponseDTO
            val productIds = arrayListOf<String>()
            products?.forEach {
                it.spuCode
                productIds.add(it.spuCode)
            }
            if (productIds.size > 0) {
                oneClickAddCartDialogGlue.open(
                    fm = supportFragmentManager,
                    productSpuCodeList = productIds,
                    comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.VIDEO_PAGE
                )
//                ArticleDetailOneKeyPurchaseDialog(productSpuCodeList = productIds).open(supportFragmentManager)
//                ProductBottomSheetDialog(productIds, "").showNow(supportFragmentManager, "ProductBottomSheetDialog")
            }
        } else {
            LoginJumpUtils.oneKeyLogin(this)
        }
    }

    /**
     * 添加购物车
     */
    private fun addShoppingCart(product: GoodsEntity) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
//            productDetailDialogGlue.glue(
//                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                spuCode = product.spuCode,
//                sourceName = "视频详情页",
//                fm = supportFragmentManager
//            ) {
//                setProductViewModel(productViewModel)
//                setShoppingCartViewModel(shoppingCartViewModel)
//                setOnAddShoppingCartListener { aBoolean, count ->
//                    if (aBoolean) {
//                        toast("已加入购物车")
//                    } else {
//                        toast("加入购物车失败")
//                    }
//                }
//            }
            GaugeSelectorDialog().open(
                supportFragmentManager,
                spuCode = product.spuCode,
                usageChannel = "CART",
                onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                    override fun onAddShoppingCartListener(
                        isSuccess: Boolean,
                        count: Int
                    ) {
                        if (isSuccess) {
                            toast("已加入购物车")
                        } else {
                            toast("加入购物车失败")
                        }
                    }
                }
            )


        } else {
            LoginJumpUtils.oneKeyLogin(this)
        }
    }

    //处理显示视频
    private fun dealShowVideo(coverImageUrl: String, videoUrl: String) {
        //这里处理视频播放
        val mediaEntity = PlayerView.MediaEntity(videoUrl, 1, coverImageUrl = coverImageUrl)
        binding.libReadActivityFocusVideoDetailVideoPlayer.setVideoView(
            entity = mediaEntity,
            isTopMargin = false,
            customController = null,
            isAutoPlay = true
        )
        binding.libReadActivityFocusVideoDetailVideoPlayer.playStateBlock = {
            //播放状态回调 0未开始 1播放 2暂停 3播放完成
            if (it == 3) {
                binding.libReadActivityFocusVideoDetailVideoPlayer.setVideoCover(mediaEntity.coverImageUrl)
            }
        }
    }

    /**
     * 处理视频详情数据
     */
    private fun dealVideoDetail(entity: VideoDetailEntity): MutableList<Any> {
        mVideoDetailEntity = entity
        //获取数据节点
        val videoBean = entity.videoBaseFrontDTO
        val authorEntity = entity.pushUser
        val personBeans = entity.videoRelatedPersonFrontDTO
        val goodsBeans = entity.goodsSearchResponseDTO
        val commentBeans = entity.appCommentListV2DTOS
        val moreVideoBeans = entity.moreVideoBaseFrontDTOS
        val moreArticleBeans = entity.moreArticleRecommends

        //视频播放封面和视频源，提供给UI展示播放
        dealShowVideo(
            coverImageUrl = videoBean?.videoImgUrl ?: "",
            videoUrl = videoBean?.videoUrl ?: ""
        )

        val commentBean = VideoDetailAdapter.CommentBean(commentEntities = commentBeans)
        moreVideoBeans.forEach { it.isRecommend = true }

        //处理后的数据列表封装，提供给UI列表展示
        val beans = mutableListOf<Any>()
        videoBean?.let { beans.add(it) }
        authorEntity?.let { beans.add(it) }
        if (personBeans.size > 0) {
            beans.addAll(personBeans)
        }
        if (goodsBeans.size > 0) {
            beans.addAll(goodsBeans)
        }
        beans.add(commentBean)
        if (moreVideoBeans.size > 0) {
            beans.addAll(moreVideoBeans)
        }
        if (moreArticleBeans.size > 0) {
            beans.addAll(moreArticleBeans)
        }
        return beans
    }

    private fun dealBottomBtnShow(detailEntity: VideoDetailEntity) {
        isCollection = detailEntity.isCollection
        isThumbs = detailEntity.isThumbsUp
        collectionNum = detailEntity.collectionNum
        commentNum = detailEntity.commentNum
        thumbsNum = detailEntity.thumbsUpNum
        val videoProducts = detailEntity.goodsSearchResponseDTO

        //1、处理当前用户是否收藏该文章、当前用户是否点赞该文章
        dealCollection(isCollection, false)
        dealThumbs(isThumbs, false)
        //2、处理显示收藏、评论和点赞数量
        setCollectionNumView(collectionNum)
        setCommentNumView(commentNum)
        setThumbsUpNumView(thumbsNum)
        dealOneKeyShopping(videoProducts)
        dealBottomClick()
    }

    /**
     * 处理底部按钮事件
     */
    private fun dealBottomClick() {
        //一键购买
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadClBuy.setRepeatClickListener {
            oneKeyAddShoppingCart()
        }
        //收藏或者取消收藏
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadClCollection.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                //1收藏 2取消收藏
                if (!isCollection) {
                    //收藏
                    mVideoId?.let { requestVideoCollection(videoId = it, oprType = 1) }
                } else {
                    //取消
                    mVideoId?.let { requestVideoCollection(videoId = it, oprType = 2) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }
        //评论
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvComment.setRepeatClickListener {
            jumpComment()
        }
        //点赞或取消点赞
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadClLike.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                //1点赞 2取消点赞
                if (!isThumbs) {
                    //点赞
                    mVideoId?.let { requestVideoThumbs(videoId = it, oprType = 1) }
                } else {
                    //取消
                    mVideoId?.let { requestVideoThumbs(videoId = it, oprType = 2) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }
    }

    /**
     *  跳转所有评论
     */
    private fun jumpComment() {
        EventBus.getDefault().post(FinishAllCommentsActivityEvent())
        // 跳转评论页
        ARouter.getInstance().build(Router.ActivityScope.allCommentsX)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, mVideoId)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 7)
            .navigation()
    }

    //处理当前用户是否收藏该视频
    private fun dealCollection(isCollection: Boolean, isAnimation: Boolean) {
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvCollectionNum
            .setTextColor(if (isCollection) Color.parseColor("#C50000") else Color.parseColor("#000000"))

        if (!isCollection || !isAnimation) {
            if (isCollection) {
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieCollection.progress =
                    1.0f
            } else {
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieCollection.cancelAnimation() // 取消动画执行
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieCollection.progress =
                    0f // 将动画重置到第一帧
            }
        } else if (isCollection) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieCollection.playAnimation()
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieCollection.addAnimatorListener(
                object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {}

                    override fun onAnimationEnd(animation: Animator) {
                    }

                    override fun onAnimationCancel(animation: Animator) {}

                    override fun onAnimationRepeat(animation: Animator) {}
                })
        }
    }

    //处理当前用户是否点赞该文章
    private fun dealThumbs(isThumbs: Boolean, isAnimation: Boolean) {
        binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvLikeNum
            .setTextColor(if (isThumbs) Color.parseColor("#C50000") else Color.parseColor("#000000"))

        if (!isThumbs || !isAnimation) {
            if (isThumbs) {
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieThumbs.progress =
                    1.0f
            } else {
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieThumbs.cancelAnimation() // 取消动画执行
                binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieThumbs.progress =
                    0f // 将动画重置到第一帧
            }
        } else if (isThumbs) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieThumbs.playAnimation()
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadLottieThumbs.addAnimatorListener(
                object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {}

                    override fun onAnimationEnd(animation: Animator) {
                    }

                    override fun onAnimationCancel(animation: Animator) {}

                    override fun onAnimationRepeat(animation: Animator) {}
                })
        }
    }

    /**
     * 设置收藏数量
     */
    private fun setCollectionNumView(num: Int) {
        if (0 == num) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvCollectionNum.text =
                ""
        } else {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvCollectionNum.text =
                if (num > 999) "999+" else "$num"
        }
    }

    /**
     * 设置界面评论数
     */
    private fun setCommentNumView(num: Int) {
        if (0 == num) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvCommentNum.text = ""
        } else {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvCommentNum.text =
                if (num > 999) "999+" else "$num"
        }
    }

    /**
     * 一键购买显隐
     */
    private fun dealOneKeyShopping(products: MutableList<GoodsEntity>) {
        if (products.size > 0) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadClBuy.visibility =
                View.VISIBLE
        } else {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadClBuy.visibility =
                View.GONE
        }
    }

    /**
     * 设置界面点赞数
     */
    private fun setThumbsUpNumView(num: Int) {
        if (num > 0) {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvLikeNum.text =
                if (num > 999) "999+" else "$num"
        } else {
            binding.libReadActivityFocusVideoDetailBottomInteraction.libReadTvLikeNum.text = ""
        }
    }

    /**
     * 视频详情接口请求
     */
    private fun requestVideoDetail() {
        readViewModel.videoDetail(VideoDetailRequest(videoId = mVideoId)).observe(this) {
            if (it.response != null) {
                val detailEntity = it.response?.data
                //1下架、2删除、3请求失败
                //状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已下架 6 已删除
                val status = detailEntity?.videoBaseFrontDTO?.status
                if (detailEntity == null) {
                    setFail(VideoStatus.Empty.status)
                } else if (detailEntity.videoBaseFrontDTO?.status == 5) {
                    setFail(VideoStatus.Off.status)
                } else if (status == 6) {
                    setFail(VideoStatus.Del.status)
                } else {
                    //视频接口请求成功
                    val videoDetailBeans = dealVideoDetail(detailEntity)
                    dealBottomBtnShow(detailEntity)

                    videoDetailBeans.let { beans ->
                        mAdapter.setData(
                            beans,
                            detailEntity.commentNum
                        )
                    }

                    binding.libReadActivityFocusVideoDetailTitleBarShare.visibility = View.VISIBLE
                }
            } else if (it.errorResponse != null) {
                // 视频接口请求失败
                setFail(VideoStatus.Fail.status)
            }
        }
    }


    /**
     * 视频浏览记录接口请求
     */
    private fun requestVideoBrowse(videoIds: MutableList<String>) {
        readViewModel.videoBrowse(VideoBrowseRequest(videoIds)).observe(this) {
            if (it.response != null) {
                val videoBeans = it.response?.data
                videoBeans?.let { videoBrowseBeans -> mAdapter.updateVideoBrowse(videoBrowseBeans) }
            }
        }
    }

    /**
     * 收藏/取消收藏
     */
    private fun requestVideoCollection(videoId: String, oprType: Int) {
        readViewModel.videoDetailCollection(
            VideoDetailCollectionThumbsRequest(
                videoId = videoId,
                oprType = oprType
            )
        ).observe(this) {
            if (it != null) {
                dealCollection(!isCollection, true)
                if (!isCollection) {
                    setCollectionNumView(++collectionNum)
                } else if (collectionNum > 0) {
                    setCollectionNumView(--collectionNum)
                }
                isCollection = !isCollection
            }
        }
    }

    /**
     * 点赞/取消点赞
     */
    private fun requestVideoThumbs(videoId: String, oprType: Int) {
        readViewModel.videoDetailThumbs(
            VideoDetailCollectionThumbsRequest(
                videoId = videoId,
                oprType = oprType
            )
        ).observe(this) {
            if (it != null) {
                dealThumbs(!isThumbs, true)
                if (!isThumbs) {
                    setThumbsUpNumView(++thumbsNum)
                } else if (thumbsNum > 0) {
                    setThumbsUpNumView(--thumbsNum)
                }
                isThumbs = !isThumbs
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is JumpSelectSkuEvent -> {
//                productDetailDialogGlue.glue(
//                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
//                    spuCode = event.spuCode,
//                    sourceName = "视频详情页",
//                    fm = supportFragmentManager
//                ) {
//                    setCount(event.count.toUInt())
//                    setSkuCode(event.skuCode ?: "")
//                    setProductViewModel(productViewModel)
//                    setShoppingCartViewModel(shoppingCartViewModel)
//                    setOnSwitchPropertiesListener { skuEntity, _, _ ->
//                        EventBus.getDefault().post(SelectSkuEvent(skuEntity, event.position))
//                    }
//                }

                GaugeSelectorDialog().open(
                    supportFragmentManager,
                    spuCode = event.spuCode,
                    usageChannel = "CART_CHANGE_SPEC",
                    onSwitchPropertiesListener = object : OnSwitchPropertiesListener {
                        override fun setOnSwitchPropertiesListener(
                            skuEntity: SkuEntity,
                            currentCount: Int,
                            comboEntity: ProductGroupResponse.ProductGroupEntity?
                        ) {
                        EventBus.getDefault().post(SelectSkuEvent(skuEntity, event.position))
                        }
                    },
                )

            }
        }
    }

    /**
     * 设置缺省类型
     * 1下架、2删除、3请求失败
     */
    private fun setFail(type: Int? = 0) {
        when (type) {
            VideoStatus.Off.status -> {
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedDataTips("该视频已被下架，先看看别的吧")
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.V2_DELETE)
                binding.libReadActivityFocusVideoDetailTitleBarShare.visibility = View.INVISIBLE
            }

            VideoStatus.Del.status -> {
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedDataTips("该视频已被删除，先看看别的吧")
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.V2_DELETE)
                binding.libReadActivityFocusVideoDetailTitleBarShare.visibility = View.INVISIBLE
            }

            VideoStatus.Fail.status -> {
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.V2_FAILED_FAIL)
                binding.libReadActivityFocusVideoDetailTitleBarShare.visibility = View.INVISIBLE
            }

            else -> {
                binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.V2_NO_DATA)
                binding.libReadActivityFocusVideoDetailTitleBarShare.visibility = View.INVISIBLE
            }
        }
    }

    private fun onFail() {
        binding.libReadActivityFocusVideoDetailBottomFail.setRefreshShow(true)

        binding.libReadActivityFocusVideoDetailBottomFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                if (!this@VideoDetailActivity.networkAvailable()) {
                    Toast.makeText(applicationContext, "请检查网络", Toast.LENGTH_SHORT).show()
                } else {
                    requestVideoDetail()

                    binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.FAILED_NORMAL)
                    binding.libReadActivityFocusVideoDetailBottomInteraction.root.visibility =
                        View.VISIBLE
                }
            }
        })
        if (!this.networkAvailable()) {
            // 没有网络
            binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.V2_NET_FAIL)
            binding.libReadActivityFocusVideoDetailBottomInteraction.root.visibility = View.GONE
        } else {
            binding.libReadActivityFocusVideoDetailBottomFail.setFailedType(FailedView.FAILED_NORMAL)
            binding.libReadActivityFocusVideoDetailBottomInteraction.root.visibility = View.VISIBLE
        }
    }

    enum class VideoStatus(var status: Int, var alias: String) {
        //1下架、2删除、3请求失败
        Empty(0, "没数据"),
        Off(1, "下架"),
        Del(2, "删除"),
        Fail(3, "请求失败")
    }
}