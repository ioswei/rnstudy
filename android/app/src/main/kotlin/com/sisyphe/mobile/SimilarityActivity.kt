@file:Suppress("DEPRECATION")

package com.sisyphe.mobile

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.AccelerateInterpolator
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.pocket.doraemon.screenHeight
import com.sisyphe.blur.algorithm.BlurAlgorithm2QuirksBlur
import com.sisyphe.blur.algorithm.BlurAlgorithm2REBlur
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.FileUtil
import com.sisyphe.framework.utils.onBackPressed
import com.sisyphe.framework.view.blur.Blur.blur
import com.sisyphe.gaea.pojo.request.ProductsSimilarityRequest
import com.sisyphe.mobile.adapter.SimilarityAdapter
import com.sisyphe.mobile.databinding.LayoutSimilarityBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.roundToInt


@Suppress("SameParameterValue")
@Route(path = Router.ActivityScope.similarityActivity, name = "找相似")
@AndroidEntryPoint
class SimilarityActivity : AppCompatActivity() {
    private lateinit var binding: LayoutSimilarityBinding

    private val productViewModel: ProductViewModel by viewModels()

    //用于请求相似图书的spuCode
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_WITH_SPU_CODE)
    @JvmField
    var spuCode: String = ""

    //用于请求相似图书的spuCode
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_WITH_SPU_NAME)
    @JvmField
    var spuName: String = ""

    //用于展示图书封面转场动画书封
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_WITH_IMAGE_URL)
    @JvmField
    var coverImageUrl: String = ""

    //相似图片列表适配器
    private var productAdapter: SimilarityAdapter? = null

    //控制抽屉的behavior
    private var bottomSheetBehavior: BottomSheetBehavior<View>? = null

    //用于毛玻璃的底层堆栈窗口内容图片
    private var bitmap: Bitmap? = null

    /**
     * 104.roundPx():全屏展开时，顶部吸顶内容部分的高度
     * peekHeight高度最大到顶部距离Margin
     */
    private val topMargin = 104.roundPx()

    //全屏展开时，展开内容的高度，peekHeight高度
    private var contentStickyHeight = 0

    //计算中间书封图片距离左侧到margin
    private var leftMargin = 0

    private val peekHeight = screenHeight * 0.7f
    private var oldOffset = 0f
    private var bookPld = R.mipmap.lib_framework_ic_book_right_angle_default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LayoutSimilarityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ARouter.getInstance().inject(this)

        //实现沉浸式页面
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        onBackPressed {
            finishActivity()
        }

        binding.activitySimilarityScreenContentTopTitle.text = spuName
        //转场动画使用
        ViewCompat.setTransitionName(
            binding.activitySimilarityScreenStickySlideBookCoverImage, "shareImage"
        )
        binding.activitySimilarityScreenStickySlideBookCoverImageShadow.postDelayed({
            //带阴影的书封，这里需要先隐藏只在半屏显示时展示
            binding.activitySimilarityScreenStickySlideBookCoverImageShadow.visibility = View.VISIBLE
        }, 200)

        binding.activitySimilarityScreenStickySlideBookCoverImage.setRepeatClickListener {
            jumpGoodsDetails(spuCode = spuCode)
        }

        //读取上层页面截图（改图在跳转到该Activity时保持在本地，用于当前页面做高斯背景）
        bitmap = FileUtil.readImage(this)

        initView()
        stickyConfig()
        requestFindProduct()

        binding.activitySimilarityScreenBlurBg.setOnClickListener {
            finishActivity()
        }

        binding.activitySimilarityScreenCoordinatorLayout
    }

    override fun onPostResume() {
        super.onPostResume()
        //上层页面截图，高斯处理做页面背景加载
        binding.activitySimilarityScreenBlurBg.background = BitmapDrawable(
            bitmap?.blur(
                radius = 25, sampling = 10, context = this
            )
        )
    }

    private fun finishActivity() {
        //带阴影的书封，这里需要先隐藏只在半屏显示时展示
        binding.activitySimilarityScreenStickySlideBookCoverImageShadow.visibility = View.GONE
        //共享元素，要展示才能实现动画连贯性
        binding.activitySimilarityScreenStickySlideBookCoverImage.visibility = View.VISIBLE
        finishAfterTransition()
    }

    private fun initView() {
        //默认加载状态显示参数
        binding.activitySimilarityScreenStickySlideContentLoading.apply {
            val params = layoutParams as LayoutParams
            params.topMargin = ((screenHeight * 0.5) / 2).roundToInt()
            layoutParams = params
        }
        //默认空页面隐藏
        binding.activitySimilarityScreenStickySlideContentEmptyView.visibility = View.INVISIBLE
        //加载中间书封

        binding.activitySimilarityScreenStickySlideBookCoverImage.loadSrcImage(
            url = coverImageUrl,
            placeResource = bookPld,
            errorResource = bookPld
        )
        //加载全屏展开时，顶部固定（吸顶）内容的书封
        binding.activitySimilarityScreenContentTopImage.loadSrcImage(
            url = coverImageUrl,
            placeResource = bookPld,
            errorResource = bookPld
        )
        binding.activitySimilarityScreenStickySlideBookCoverImageSeat.loadSrcImage(
            url = coverImageUrl,
            placeResource = bookPld,
            errorResource = bookPld
        )

        //抽屉中未吸顶时展示的关闭按钮事件
        binding.activitySimilarityScreenStickySlideClose.apply {
            setOnClickListener {
                finishActivity()
            }
        }
        //全屏展开时，顶部固定（吸顶）内容的关闭按钮事件
        binding.activitySimilarityScreenContentTopClose.apply {
            setOnClickListener {
                // 设置抽屉折叠状态
//                bottomSheetBehavior?.state = STATE_COLLAPSED
                finishActivity()
            }
        }

        //图书列表初始化
        binding.activitySimilarityScreenStickySlideContentRecyclerView.apply {
            //设置RecyclerView高度
            /*
            val mLayoutParams = (layoutParams as LayoutParams)
            mLayoutParams.height = screenHeight - 104.roundPx()
            this.layoutParams = mLayoutParams
             */
            layoutManager = GridLayoutManager(context, 3)
            addItemDecoration(
                GridSpaceItemDecoration(3, 0F, 12.px())
            )

            //初始化图书列表适配器
            productAdapter = SimilarityAdapter()
            productAdapter?.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
                override fun onChanged() {
                    super.onChanged()
                    // 数据加载完成后的操作
                    loadingAnim(block = {
                        //数据少时，需显示底部提示文案，限制在6本以下显示
                        if ((adapter?.itemCount ?: 0) < 6) {
                            binding.activitySimilarityScreenSmall.visibility = View.VISIBLE
                        }
                        binding.activitySimilarityScreenStickySlideContentRecyclerView.apply {
                            postDelayed({
                                visibility = View.VISIBLE
                                scheduleLayoutAnimation()
                            }, 100)
                        }
                    })
                }
            })
            adapter = productAdapter

            //设置加载动画
            layoutAnimation = AnimationUtils.loadLayoutAnimation(
                context,
                R.anim.layout_animation_alpha_scale
            )
        }

        //全屏展开时，顶部固定（吸顶）内容对列表滑动做高斯穿透
        binding.activitySimilarityScreenStickySlideTopBlur.apply {
            //高斯加载器（高斯核心算法部分选择）
            val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                BlurAlgorithm2REBlur()
            } else {
                BlurAlgorithm2QuirksBlur(context)
            }
            /**
             * 高斯加载器，内容毛玻璃渲染
             * 1、binding.activitySimilarityScreenStickySlideContainer:需要渲染的控件
             * 2、setBlurEnabled是否启用渲染：默认开启
             * 3、setBlurRadius高斯虚化值
             */
            setupWith(binding.activitySimilarityScreenStickySlideContainer, algorithm)
                //?.setFrameClearDrawable(window?.decorView?.background)
                ?.setBlurEnabled(true)
                ?.setBlurRadius(15f)
        }
    }

    private fun stickyConfig() {
        bottomSheetBehavior = BottomSheetBehavior.from(binding.activitySimilarityScreenStickySlide)
        binding.root.viewTreeObserver.addOnPreDrawListener(object :
            ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                //全屏展开时，展开内容的高度，peekHeight高度，需要页面绘制完成才可测量
                contentStickyHeight = binding.root.height - topMargin
                //contentContainerHeight = binding.root.height - topMargin// - 86.roundPx()
                //上拉到离顶部多少时停止
                if (binding.root.height > 0) {
                    binding.root.viewTreeObserver.removeOnPreDrawListener(this)
                    /*
                    binding.activitySimilarityScreenStickySlide.apply {
                        val mLayoutParams = layoutParams
                        mLayoutParams.height = contentStickyHeight
                        layoutParams = mLayoutParams
                    }
                     */
                }

                //抽屉背景（白色顶部左右8dp圆角背景）参数设置，主要设置高度
                binding.activitySimilarityScreenStickySlideContainerBg.apply {
                    //动态计算，放置底部出现高斯背景裸露（xml中配置-12dp，这里会处理掉这部分数据）
                    val topMargin = (layoutParams as LayoutParams).topMargin
                    val mLayoutParams = layoutParams
                    // 抽屉部分高度计算，防止出行底部高度问题
                    mLayoutParams.height = contentStickyHeight - topMargin
                    layoutParams = mLayoutParams
                }
                //计算中间书封图片距离左侧到margin
                binding.activitySimilarityScreenStickySlideBookCoverImage.apply {
                    val location = IntArray(2)
                    this.getLocationOnScreen(location)
                    leftMargin = location[0]
                }
                return false
            }
        })
        //设置默认的peekHeight高度（默认半展开时，高度为屏幕的70%）
        bottomSheetBehavior?.peekHeight = peekHeight.roundToInt()
        //设置默认的抽屉高度，与peekHeight高度一致，为屏幕高度的70%
        binding.activitySimilarityScreenStickySlideContainer.apply {
            val mLayoutParams = layoutParams
            mLayoutParams.height = peekHeight.roundToInt()
            layoutParams = mLayoutParams
        }


        //主要交互控制逻辑（监听Behavior的回调内容）
        bottomSheetBehavior?.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {

            //处理STATE_EXPANDED：展开（吸顶）、STATE_COLLAPSED：收起、STATE_HIDDEN：隐藏、STATE_DRAGGING：拖拽状态时，各View的参数
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                Log.i("onStateChanged", "newState:$newState")

                when (newState) {
                    // 折叠状态,就是peekHeight 设置的窥视高度
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        //顶部固定内容-隐藏
                        //binding.activitySimilarityScreenContentTopContainer.visibility =
                        //    View.INVISIBLE
                    }
                    // 完全展开
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        expandedSlide()
                    }

                    // 拖动中
                    BottomSheetBehavior.STATE_DRAGGING -> {
                        //顶部固定（吸顶）内容-显示
                        binding.activitySimilarityScreenContentTopContainer.visibility =
                            View.VISIBLE
                    }

                    BottomSheetBehavior.STATE_HIDDEN -> {
                        //由于是activity，所以隐藏需要关闭activity
                        finishActivity()
                    }
                }

                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    binding.activitySimilarityScreenStickySlideBookCoverImageShadow.visibility = View.VISIBLE
                } else {
                    binding.activitySimilarityScreenStickySlideBookCoverImageShadow.visibility = View.GONE
                }
            }

            //处理滑动是各控件的交互参数
            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                //粗略判断滑动方向
                val isDirection2Up = oldOffset < slideOffset || slideOffset == 1.0f
                /*
                val direction = if (isDirection2Up) {
                    "向上滑动"
                } else {
                    "向下滑动"
                }
                Log.i(
                    "onSlide",
                    "slideOffset:$slideOffset ${bottomSheetBehavior?.calculateSlideOffset()} oldOffset:$oldOffset $direction"
                )
                 */
                oldOffset = slideOffset

                //当下拉至快到屏幕底部时，关闭页面
                if (slideOffset < -0.85f) {
                    finishActivity()
                }
                //顶部吸顶内容（默认在屏外，通过上滑慢慢从屏幕外部向下展示），从上到下的平移（由偏移量：slideOffset控制）
                if (slideOffset > 0f && slideOffset < 0.1f) {
                    binding.activitySimilarityScreenContentTopContainer.apply {
                        val mLayoutParams = (layoutParams as LayoutParams)
                        mLayoutParams.topMargin = (-104).roundPx()
                        this.layoutParams = mLayoutParams
                    }
                } else if (slideOffset > 0.95f && slideOffset <= 1f) {
                    binding.activitySimilarityScreenContentTopContainer.apply {
                        val mLayoutParams = (layoutParams as LayoutParams)
                        mLayoutParams.topMargin = 0
                        this.layoutParams = mLayoutParams
                    }
                } else if (slideOffset > 0f && slideOffset <= 1f) {
                    val marginTop = 104.roundPx() * slideOffset
                    val diff = (-104).roundPx() + marginTop.toInt()
                    binding.activitySimilarityScreenContentTopContainer.apply {
                        val mLayoutParams = (layoutParams as LayoutParams)
                        mLayoutParams.topMargin = diff
                        this.layoutParams = mLayoutParams
                    }
                }
                //抽屉关闭按钮交互控制，上滑抽屉慢慢隐藏，通过偏移量slideOffset改变按钮控件的alpha值
                if (slideOffset > 0f && slideOffset <= 1f) {
                    val offsetY = if (slideOffset < 0.1) {
                        1f
                    } else {
                        val diff = 1f - slideOffset
                        if (diff > 0.9f) {
                            0f
                        } else {
                            diff
                        }
                    }
                    binding.activitySimilarityScreenStickySlideClose.apply {
                        alpha = offsetY
                    }
                }


                //抽屉中书封和书封下描述文字控制
                if (slideOffset > 0f && slideOffset <= 1f) {
                    /**
                     * 书封控制（主要：大小、平移控制）：
                     * 1、书封大小控制，主要表现在宽度和高度通过偏移量slideOffset控制；
                     * 2、书封顶部平移的margin值变化，通过slideOffset控制；
                     * 3、书封右向左的平移marginLeft值变化，通过slideOffset控制
                     */
                    val imageWidth = 100.px() - ((100 - 32).px() * slideOffset)
                    val imageHeight = 150.px() - ((150 - 48).px() * slideOffset)
                    val marginTop = 52.px() * slideOffset//(52 - 6).roundPx() * slideOffset
                    val imageLeftMarginMax = leftMargin - 24.px()
                    val imageLeftMargin =
                        imageLeftMarginMax + (100.px() / 4) - (imageLeftMarginMax * slideOffset)

                    binding.activitySimilarityScreenStickySlideBookCoverImage.apply {
                        val mLayoutParams = layoutParams as LayoutParams
                        mLayoutParams.leftToLeft = LayoutParams.PARENT_ID
                        mLayoutParams.rightToRight = LayoutParams.UNSET
                        mLayoutParams.width = imageWidth.toInt()
                        mLayoutParams.height = imageHeight.toInt()
                        mLayoutParams.leftMargin = imageLeftMargin.toInt()
                        mLayoutParams.topMargin = marginTop.roundToInt()
                        layoutParams = mLayoutParams
                    }

                    /**
                     * 书封下的标题文字 （主要：alpha和平移）
                     * 1、抽屉上滑过程中实时控制向上平移，通过偏移量slideOffset控制
                     * 2、抽屉上滑过程中实时控制alpha，通过偏移量slideOffset控制
                     */
                    val offset = 1f - slideOffset
                    val titleMarginTop = 86.px() * offset
                    binding.activitySimilarityScreenStickySlideTitle.apply {
                        alpha = offset
                        val mLayoutParams = layoutParams as LayoutParams
                        mLayoutParams.topMargin = titleMarginTop.roundToInt()
                        layoutParams = mLayoutParams
                    }
                }

                //专用处理下滑关闭动画效果
                if (!isDirection2Up && slideOffset < 0.99f) {
                    //抽屉内容显示和隐藏：抽屉封面、标题、关闭按钮
                    binding.activitySimilarityScreenStickySlide.apply {
                        setBackgroundColor(Color.TRANSPARENT)
                        elevation = 5f
                    }
                    binding.activitySimilarityScreenStickySlideTopContainerFrame.apply {
                        setBackgroundColor(Color.TRANSPARENT)
                    }
                    binding.activitySimilarityScreenStickySlideBookCoverImage.visibility = View.VISIBLE
                    binding.activitySimilarityScreenStickySlideClose.visibility = View.VISIBLE
                    binding.activitySimilarityScreenStickySlideTitle.visibility = View.VISIBLE


                    //顶部吸顶内容显示和隐藏
                    //撤销全屏展开时，吸顶内容下沉到抽屉层之下，并显示内容
                    binding.activitySimilarityScreenContentTopContainerContent.apply {
                        elevation = 0f
                        visibility =
                            View.VISIBLE
                    }
                    //撤销全屏展开时，，顶部吸顶内容，高斯模糊控件隐藏
                    binding.activitySimilarityScreenStickySlideTopBlur.visibility = View.INVISIBLE
                    //撤销全屏展开时，，顶部吸顶内容，关闭按钮隐藏
                    binding.activitySimilarityScreenContentTopClose.visibility = View.INVISIBLE
                    //撤销全屏展开时，，顶部吸顶内容，书封隐藏
                    binding.activitySimilarityScreenContentTopImage.visibility = View.INVISIBLE
                    //撤销全屏展开时，，顶部吸顶内容，白色背景显示（这样才能让顶部内容背景显示白色）
                    binding.activitySimilarityScreenContentTopBg.visibility = View.VISIBLE
                }
            }

        })
    }

    //专用处理展开吸顶内容和抽屉内容显示与隐藏
    private fun expandedSlide() {
        //全屏展开（吸顶）时，禁止下拉
        //bottomSheetBehavior?.peekHeight = binding.root.height
        //bottomSheetBehavior?.isHideable = false
        //禁用半屏折叠
        bottomSheetBehavior?.isHideable = true
        bottomSheetBehavior?.skipCollapsed = false
        //全屏展开（吸顶）时，隐藏高斯背景
        //binding.activitySimilarityScreenBlurBg.visibility = View.INVISIBLE
        //全屏展开（吸顶）时，抽屉全白色并且无圆角
        binding.activitySimilarityScreenStickySlide.setBackgroundColor(Color.WHITE)
        //全屏展开（吸顶）时，隐藏抽屉中的标题、书封以及关闭按钮
        binding.activitySimilarityScreenStickySlideTitle.visibility = View.INVISIBLE
        binding.activitySimilarityScreenStickySlideBookCoverImage.visibility = View.INVISIBLE
        binding.activitySimilarityScreenStickySlideClose.visibility = View.INVISIBLE
        //全屏展开（吸顶）时，抽屉内容需要在顶部吸顶内容之下
        binding.activitySimilarityScreenStickySlide.apply {
            setBackgroundColor(Color.TRANSPARENT)
            elevation = 0f
        }
        //全屏展开（吸顶）时，抽屉占位部分背景设置为白色（用于高斯，否则会导致高斯无法和列表书封融合）
        binding.activitySimilarityScreenStickySlideTopContainerFrame.apply {
            setBackgroundColor(Color.WHITE)
        }
        //全屏展开（吸顶）时，顶部吸顶内容展示在页面最前面，用于实时高斯穿透列表内容
        binding.activitySimilarityScreenContentTopContainerContent.apply {
            elevation = 5f
            visibility =
                View.VISIBLE
        }
        //全屏展开（吸顶）时，顶部吸顶内容，关闭按钮展示
        binding.activitySimilarityScreenContentTopClose.visibility =
            View.VISIBLE
        //全屏展开（吸顶）时，顶部吸顶内容，书封展示
        binding.activitySimilarityScreenContentTopImage.visibility =
            View.VISIBLE
        //全屏展开（吸顶）时，顶部吸顶内容，白色背景隐藏展示（这样才能展示出高斯内容）
        binding.activitySimilarityScreenContentTopBg.visibility = View.GONE
        //全屏展开（吸顶）时，顶部吸顶内容，高斯模糊控件
        binding.activitySimilarityScreenStickySlideTopBlur.visibility = View.VISIBLE

        //展示顶部实际书封
        //binding.activitySimilarityScreenStickySlideTopCoverImage.visibility =
        //    View.VISIBLE
    }

    /**
     * 相似图书列表数据请求
     */
    private fun requestFindProduct() {
        similarityRequestTrack(spuCode = spuCode)
        productViewModel.findSimilarity(ProductsSimilarityRequest(spuCode = spuCode))
            .observe(this@SimilarityActivity) {
                if (it.response != null) {
                    val list = it.response?.data ?: mutableListOf()
                    if (list.size > 0) {
                        productAdapter?.setData(it.response?.data ?: mutableListOf())
//                        loadingAnim(block = {
//                            //数据少时，需显示底部提示文案
//                            if (list.size < 4) {
//                                binding.activitySimilarityScreenSmall.visibility = View.VISIBLE
//                            }
//
//                            binding.activitySimilarityScreenStickySlideContentRecyclerView.apply {
//                                postDelayed({
//                                    visibility = View.VISIBLE
//                                    scheduleLayoutAnimation()
//                                }, 400)
//                            }
//                        })
                    } else {
                        binding.activitySimilarityScreenStickySlideTitle.text = ""
                        loadEmptyView("没有找到相似图书，先看看别的吧～")
                    }
                } else if (it.errorResponse != null) {
                    binding.activitySimilarityScreenStickySlideTitle.text = ""
                    loadEmptyView("出了一点小问题，请稍后再试")
                }
            }
    }

    //加载空页面
    private fun loadEmptyView(emptyDesc: String) {
        //隐藏标题
        binding.activitySimilarityScreenStickySlideTitle.visibility =
            View.INVISIBLE
        //隐藏加载页面
        binding.activitySimilarityScreenStickySlideContentLoading.visibility =
            View.INVISIBLE
        binding.activitySimilarityScreenStickySlideContentLoadingDesc.visibility =
            View.INVISIBLE
        //显示空页面
        binding.activitySimilarityScreenStickySlideContentEmptyView.visibility =
            View.VISIBLE
        binding.activitySimilarityScreenStickySlideContentEmptyDesc.text = emptyDesc
    }

    /**
     * 加载动画
     */
    private fun loadingAnim(block: () -> Unit) {
//        translateScaleAnim2LoadingView(
//            binding.activitySimilarityScreenStickySlideContentLoading,
//            binding.activitySimilarityScreenStickySlideTitle,
//            200
//        )
        binding.activitySimilarityScreenStickySlideContentLoading.visibility = View.INVISIBLE
        translateScaleAnim2Textview(
            binding.activitySimilarityScreenStickySlideContentLoadingDesc,
            binding.activitySimilarityScreenStickySlideTitle,
            300,
            block
        )
    }

    //加载文案到图书标题之间的动画
    private fun translateScaleAnim2Textview(
        current: TextView,
        target: View,
        duration: Long,
        block: () -> Unit
    ) {
        val animatorSet = AnimatorSet()
        //平移动画
        val translationX = ObjectAnimator.ofFloat(current, "translationX", 0f, target.x - current.x)
        val translationY = ObjectAnimator.ofFloat(current, "translationY", 0f, target.y - current.y)

        //缩放动画
        val scaleX = ObjectAnimator.ofFloat(
            current,
            "scaleX",
            1.0f,
            target.width * 1.0f / current.width
        )
        val scaleY = ObjectAnimator.ofFloat(
            current,
            "scaleY",
            1.0f,
            target.height * 1.0f / current.height
        )

        //设置控件缩放中心为控件左上角0，0
        current.pivotX = 0f
        current.pivotY = 0f
        //设置多个ObjectAnimator
        animatorSet.playTogether(translationX, translationY, scaleX, scaleY)
        //设置插值器
        animatorSet.interpolator = AccelerateInterpolator()
        //设置动画时长
        animatorSet.setDuration(duration)
        animatorSet.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
//                current.text = "以下是为你找到的相似图书"
            }

            override fun onAnimationEnd(animation: Animator) {
                target.visibility = View.VISIBLE
                current.visibility = View.GONE
                block.invoke()
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }

        })
        //执行动画
        animatorSet.start()
    }

    //加载图标消失动画
    private fun translateScaleAnim2LoadingView(current: View, target: View, duration: Long) {
        val animatorSet = AnimatorSet()
        //平移动画
        val translationX =
            ObjectAnimator.ofFloat(current, "translationX", 0f, 0f)//target.x - current.x
        val translationY =
            ObjectAnimator.ofFloat(current, "translationY", 0f, target.y - current.y)

        //缩放动画
        val scaleX = ObjectAnimator.ofFloat(
            current,
            "scaleX",
            1.0f,
            1.0f//target.width * 1.0f / current.width
        )
        val scaleY = ObjectAnimator.ofFloat(
            current,
            "scaleY",
            1.0f,
            1.0f//target.height * 1.0f / current.height
        )
        //渐变透明动画
        val alpha = ObjectAnimator.ofFloat(current, "alpha", 1f, 0f)
        //设置控件缩放中心为控件左上角0，0
        current.pivotX = 0f
        current.pivotY = 0f
        //设置多个ObjectAnimator
        animatorSet.playTogether(translationX, translationY, scaleX, scaleY, alpha)
        //设置插值器
        animatorSet.interpolator = AccelerateInterpolator()
        //设置动画时长
        animatorSet.setDuration(duration)
        animatorSet.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                current.visibility = View.GONE
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }

        })
        //执行动画
        animatorSet.start()
    }

    /**
     * 图书列表item间距处理
     */
    inner class GridSpaceItemDecoration(
        private val spaceCount: Int, private val rowSpace: Float, private val columnSpacing: Float
    ) : RecyclerView.ItemDecoration() {

        override fun getItemOffsets(
            outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
        ) {
            // 获取view 在adapter中的位置
            val position = parent.getChildAdapterPosition(view)

            // view 所在的列
            val column = position % spaceCount

            // column * (列间距 * (1f / 列数))
            outRect.left =
                (column * columnSpacing / spaceCount).toInt()

            // 列间距 - (column + 1) * (列间距 * (1f /列数))
            outRect.right =
                (columnSpacing - (column + 1) * columnSpacing / spaceCount).toInt()

            // 如果position > 行数，说明不是在第一行，则不指定行高，其他行的上间距为 top=rowSpace
            if (position >= spaceCount) {
                // item top
                outRect.top = rowSpace.toInt()
            }
        }
    }

    /**
     * 埋点上报
     * 商品找相似请求
     * 用户在任意位置触发商品找相似功能时上报
     */
    private fun similarityRequestTrack(spuCode: String) {
        trackLambda("GoodsSimilarityRequest") {
            buildJsonObject {
                put("GoodsSpuCode", spuCode)
            }
        }
    }

}

