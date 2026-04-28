package com.sisyphe.market.view

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.click.click
import com.sisyphe.mobile.databinding.LibMarketViewThemeFilterBarBinding
import com.sisyphe.mobile.databinding.LibMarketViewThemeFilterBarItemBinding
import com.sisyphe.toolkit.roundPx

/**
 * 主题找书-选择列表
 */
class ThemeSearchBookFilterBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var mParentActivity: Activity? = null
    private val mBinding: LibMarketViewThemeFilterBarBinding
    private var mPopupWindowCategory: PopupWindow? = null
    private var mOnItemClickListener: OnItemClickListener? = null

    init {
        mBinding =
            LibMarketViewThemeFilterBarBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    fun initBar(
        activity: Activity,
        onItemClickListener: OnItemClickListener
    ) {
        this.mOnItemClickListener = onItemClickListener
        this.mParentActivity = activity
    }

    private fun initView() {
        mBinding.root.setOnClickListener {
            showPopWindow()
        }
    }


    private fun dismissDialog() {
        if (mPopupWindowCategory?.isShowing == true) {
            mPopupWindowCategory?.dismiss()
        }
    }

    private fun showPopWindow() {
        dismissDialog()


        if (mPopupWindowCategory == null) {
            val binding =
                LibMarketViewThemeFilterBarItemBinding.inflate(
                    LayoutInflater.from(mParentActivity),
                    null,
                    false
                )

            binding.libMarketActivityThemeBookSearchThemeListRecommendSort.setOnClickListener {
                mBinding.libMarketActivityThemeBookSearchThemeListSort.text = "推荐排序"
                selectPosition(binding, 0)
                mOnItemClickListener?.position(0)
                dismissDialog()
            }

            binding.libMarketActivityThemeBookSearchThemeListRecommendSort1.setOnClickListener {
                mBinding.libMarketActivityThemeBookSearchThemeListSort.text = "销量由高到低"
                selectPosition(binding, 1)
                mOnItemClickListener?.position(1)
                dismissDialog()
            }

            binding.libMarketActivityThemeBookSearchThemeListRecommendSort2.setOnClickListener {
                mBinding.libMarketActivityThemeBookSearchThemeListSort.text = "出版日期排序"
                selectPosition(binding, 2)
                mOnItemClickListener?.position(2)
                dismissDialog()
            }

            mPopupWindowCategory = PopupWindow(120.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT)
            mPopupWindowCategory?.apply {
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                setOnDismissListener {
                    setBackgroundAlpha(1f)
                    mBinding.libMarketActivityThemeBookSearchThemeListSortIcon.rotation = 0f
                }
                contentView = binding.root
                isOutsideTouchable = true
                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.EXACTLY)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.EXACTLY)
                binding.root.measure(w, h)
            }
        }
        mPopupWindowCategory?.showAtLocation(mBinding.libMarketViewThemeFilterBarParent, Gravity.TOP or Gravity.END, 14.roundPx(), 110.roundPx())
        mBinding.libMarketActivityThemeBookSearchThemeListSortIcon.rotation = 180f
        setBackgroundAlpha(1f)
    }

    /**
     * 设置页面的透明度
     * @param bgAlpha 1表示不透明
     */
    private fun setBackgroundAlpha(bgAlpha: Float) {
        val lp = mParentActivity?.window?.attributes
        lp?.alpha = bgAlpha
        if (bgAlpha == 1f) {
            //不移除该Flag的话,在有视频的页面上的视频会出现黑屏
            mParentActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        } else {
            //主要解决在华为手机上半透明效果无效
            mParentActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
        mParentActivity?.window?.attributes = lp
    }


    private fun selectPosition(binding: LibMarketViewThemeFilterBarItemBinding, nowChooseSortType: Int) {
        binding.libMarketActivityThemeBookSearchThemeListSortSelect0.visibility = View.GONE
        binding.libMarketActivityThemeBookSearchThemeListSortSelect1.visibility = View.GONE
        binding.libMarketActivityThemeBookSearchThemeListSortSelect2.visibility = View.GONE
        binding.libMarketActivityThemeBookSearchThemeListRecommendSort.setTextColor(Color.parseColor("#666666"))
        binding.libMarketActivityThemeBookSearchThemeListRecommendSort2.setTextColor(Color.parseColor("#666666"))
        binding.libMarketActivityThemeBookSearchThemeListRecommendSort1.setTextColor(Color.parseColor("#666666"))
        when (nowChooseSortType) {
            0 -> {
                binding.libMarketActivityThemeBookSearchThemeListSortSelect0.visibility = View.VISIBLE
                binding.libMarketActivityThemeBookSearchThemeListRecommendSort.setTextColor(Color.parseColor("#000000"))
            }

            1 -> {
                binding.libMarketActivityThemeBookSearchThemeListSortSelect1.visibility = View.VISIBLE
                binding.libMarketActivityThemeBookSearchThemeListRecommendSort1.setTextColor(Color.parseColor("#000000"))
            }

            else -> {
                binding.libMarketActivityThemeBookSearchThemeListRecommendSort2.setTextColor(Color.parseColor("#000000"))
                binding.libMarketActivityThemeBookSearchThemeListSortSelect2.visibility = View.VISIBLE
            }
        }

    }

    interface OnItemClickListener {
        fun position(position: Int)
    }

}