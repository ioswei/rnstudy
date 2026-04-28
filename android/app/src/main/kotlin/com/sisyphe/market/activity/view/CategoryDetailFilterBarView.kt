package com.sisyphe.market.activity.view

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.realScreenHeight
import com.pocket.doraemon.screenWidth
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.FilterCodeEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutCategoryDetailFilterBarBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarMorePopwindowBinding
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表筛选过滤工具栏
 */
@AndroidEntryPoint
class CategoryDetailFilterBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {
    private var parentActivity: Activity? = null
    private lateinit var commitBlock: (
        /**
         * 普通筛选值（默认、最新、畅销）
         */
        String?,
        /**
         * 区间价格
         */
        MutableList<String?>,
        /**
         * 固定标签
         */
        MutableList<FilterCodeEntity>,
        /**
         * 布局方式（Linear,Grid）
         */
        String
    ) -> Unit

    /**
     * 固定筛选（标签）-接口请求原始值
     */
    private var fixedFilterBeans: MutableList<FilterCodeEntity> = mutableListOf()

    /**
     * 固定筛选（标签）-处理后set到弹窗（popwindow）筛选页的数据
     */
    private var filterBeans: MutableList<FilterCodeEntity> = mutableListOf()

    /**
     * 页面跳转回显数据使用，由另一个页面传值过来
     */
    private var filterCode: String? = null


    /**
     * 普通筛选值
     */
    private var currentNormalFilter: String? = null

    /**
     * 区间价格
     */
    private var currentPrice = mutableListOf<String?>()

    /**
     * 筛选固定标签
     */
    private var currentFilterCode = mutableListOf<FilterCodeEntity>()

    /**
     * 布局方式
     */
    private var currentLayoutType = "Linear"

    private var mPopupWindow2More: PopupWindow? = null

    private var mWindowMoreBinding: LibMarketLayoutProductCommonFilterBarMorePopwindowBinding? = null


    private val binding =
        LibMarketLayoutCategoryDetailFilterBarBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    init {
        requestFilterCodes()
    }

    /**
     * 设置并绑定
     */
    fun setFilterBar(
        activity: Activity,
        filterCode: String?,
        block: (
            /**
             * 普通筛选值（默认、最新、畅销）
             */
            String?,
            /**
             * 区间价格
             */
            MutableList<String?>,
            /**
             * 固定标签
             */
            MutableList<FilterCodeEntity>,
            /**
             * 布局方式（Linear,Grid）
             */
            String
        ) -> Unit
    ) {
        this.parentActivity = activity
        this.commitBlock = block
        this.filterCode = filterCode

        dealEchoFilter(filterCode)


        binding.libMarketLayoutCategoryDetailFilterBarSortDefault.setRepeatClickListener {
            //默认
            dealNormalFilter(0)
        }
        binding.libMarketLayoutCategoryDetailFilterBarSortNew.setRepeatClickListener {
            //最新
            dealNormalFilter(1)
        }
        binding.libMarketLayoutCategoryDetailFilterBarSortBestselling.setRepeatClickListener {
            //畅销
            dealNormalFilter(2)
        }

        binding.libMarketLayoutCategoryDetailFilterBarMore.setRepeatClickListener {
            //更多筛选-右侧抽屉滑出
            showMorePopWindow(this)
        }
        binding.libMarketLayoutCategoryDetailFilterBarLayoutType.setRepeatClickListener {
            //布局变换
            if (currentLayoutType == "Linear") {
                //竖直->九宫格(竖直变九宫格)
                binding.libMarketLayoutCategoryDetailFilterBarLayoutType.setImageResource(R.drawable.lib_market_svg_list_icon)
                currentLayoutType = "Grid"
            } else if (currentLayoutType == "Grid") {
                //九宫格->竖直(九宫格变竖直)
                binding.libMarketLayoutCategoryDetailFilterBarLayoutType.setImageResource(R.drawable.lib_market_svg_grid_icon)
                currentLayoutType = "Linear"
            }

            commitBlock.invoke(
                currentNormalFilter,
                currentPrice,
                currentFilterCode,
                currentLayoutType
            )
        }
    }

    /**
     * 重置数据
     */
    fun updateReset(isReset: Boolean) {
        if (isReset) {
            reset()
        }

        requestLayout()
    }

    /**
     * 布局数据
     */
    private fun reset() {
        /**
         * 区间价格
         */
        currentPrice = mutableListOf()

        /**
         * 筛选固定标签
         */
        currentFilterCode = mutableListOf()

        //重置更多筛选
        mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.reset()
        binding.libMarketLayoutCategoryDetailFilterBarMore.setTextColor(Color.parseColor("#7A7A7A"))
    }

    /**
     * 普通筛选（默认、最新、畅销）
     */
    private fun dealNormalFilter(filterType: Int, isOnlyShow: Boolean = false) {
        binding.libMarketLayoutCategoryDetailFilterBarSortDefault.setTextColor(Color.parseColor("#7A7A7A"))
        binding.libMarketLayoutCategoryDetailFilterBarSortNew.setTextColor(Color.parseColor("#7A7A7A"))
        binding.libMarketLayoutCategoryDetailFilterBarSortBestselling.setTextColor(Color.parseColor("#7A7A7A"))

        when (filterType) {
            0 -> {
                binding.libMarketLayoutCategoryDetailFilterBarSortDefault.setTextColor(Color.parseColor("#D7A462"))

                currentNormalFilter = null
            }

            1 -> {
                binding.libMarketLayoutCategoryDetailFilterBarSortNew.setTextColor(Color.parseColor("#D7A462"))

                currentNormalFilter = "LATEST"
            }

            2 -> {
                binding.libMarketLayoutCategoryDetailFilterBarSortBestselling.setTextColor(Color.parseColor("#D7A462"))

                currentNormalFilter = "SELL"
            }
        }

        if (!isOnlyShow) {
            commitBlock.invoke(
                currentNormalFilter,
                currentPrice,
                currentFilterCode,
                currentLayoutType
            )
        }
    }


    /**
     * 更多筛选菜单
     */
    private fun showMorePopWindow(view: View) {
        if (mPopupWindow2More == null) {
            if (mWindowMoreBinding == null) {
                mWindowMoreBinding =
                    LibMarketLayoutProductCommonFilterBarMorePopwindowBinding.inflate(
                        LayoutInflater.from(parentActivity),
                        null,
                        false
                    )
            }

            mPopupWindow2More = PopupWindow(
                screenWidth,
                context.realScreenHeight()
            )

            mPopupWindow2More?.apply {
                animationStyle = R.style.lib_market_AnimationLeftFade
                isClippingEnabled = false
                isFocusable = true
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                setOnDismissListener { setBackgroundAlpha(1f) }
                contentView = mWindowMoreBinding?.root
                isOutsideTouchable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                mWindowMoreBinding?.root?.measure(w, h)
                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerReset?.setRepeatClickListener {
                    //重置
                    mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.reset()
                }
                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerCommit?.setRepeatClickListener {
                    //提交筛选
                    dealFixedShowData(mWindowMoreBinding!!)
                }

                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowLeftEmpty?.setRepeatClickListener {
                    //相当于确认事件
                    dealFixedShowData(mWindowMoreBinding!!)
                }
            }
            mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.setFixedFilterData(
                filterBeans
            )
        }

        mPopupWindow2More?.showAtLocation(view, Gravity.TOP, 0, 0)
        setBackgroundAlpha(0.4f)
    }

    private fun dealFixedShowData(mWindowBinding: LibMarketLayoutProductCommonFilterBarMorePopwindowBinding) {
        //提交筛选
        val price =
            mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.getPrice()
        val filterCodeBeans =
            mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.getFilter()

        if ((price.filterNotNull().isNotEmpty()) || filterCodeBeans.size > 0) {
            binding.libMarketLayoutCategoryDetailFilterBarMore.setTextColor(Color.parseColor("#D7A462"))
        } else {
            binding.libMarketLayoutCategoryDetailFilterBarMore.setTextColor(Color.parseColor("#7A7A7A"))
        }

        //校正金额显示
        mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.checkPriceShow()

        currentPrice = price
        currentFilterCode = filterCodeBeans

        // 价格和筛选请求
        commitBlock.invoke(
            currentNormalFilter,
            currentPrice,
            currentFilterCode,
            currentLayoutType
        )
        mPopupWindow2More?.dismiss()
    }


    /**
     * 设置页面的透明度
     * @param bgAlpha 1表示不透明
     */
    private fun setBackgroundAlpha(bgAlpha: Float) {
        val lp = parentActivity?.window?.attributes
        lp?.alpha = bgAlpha
        if (bgAlpha == 1f) {
            //不移除该Flag的话,在有视频的页面上的视频会出现黑屏
            parentActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        } else {
            //主要解决在华为手机上半透明效果无效
            parentActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
        parentActivity?.window?.attributes = lp
    }

    /**
     * 请求查询商品筛选码表
     */
    private fun requestFilterCodes() {
        marketHomeViewmodel.queryProductFilterCodes().observeForever {
            this.fixedFilterBeans = it.response?.data ?: mutableListOf()
            this.filterBeans.addAll(this.fixedFilterBeans)

            dealEchoFilter(filterCode)
        }
    }

    /**
     * 处理回显数据及UI展示
     */
    private fun dealEchoFilter(filterCode: String?) {
        if (filterCode == null) {
            return
        }
        when (filterCode) {
            CategoryDetailFilter.Normal.type -> {
                //默认
                dealNormalFilter(filterType = 0, isOnlyShow = true)
            }

            CategoryDetailFilter.BestSell.type -> {
                //畅销
                dealNormalFilter(filterType = 2, isOnlyShow = true)
            }

            else -> {
                //当前控件数据更新
                currentFilterCode.forEach { bean ->
                    bean.isSelect = bean.code == filterCode
                }
                //筛选页面数据更新
                this.filterBeans.forEach { bean ->
                    if (bean.code == filterCode) {
                        bean.isSelect = true
                        binding.libMarketLayoutCategoryDetailFilterBarMore.setTextColor(Color.parseColor("#D7A462"))
                    } else {
                        bean.isSelect = false
                    }
                }
            }
        }
    }

    enum class CategoryDetailFilter(val type: String, val alias: String) {
        Normal("NORMAL", "全部"),
        BestSell("SELL", "畅销"),
        NewGoods("NEW_GOODS", "新品"),
        OnSale("ONSALE", "优惠"),
    }
}