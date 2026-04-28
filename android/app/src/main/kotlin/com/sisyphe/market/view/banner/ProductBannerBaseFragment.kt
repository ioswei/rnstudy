package com.sisyphe.market.view.banner

import androidx.fragment.app.Fragment
import com.sisyphe.gaea.entity.BannerMediaEntity

open abstract class ProductBannerBaseFragment: Fragment() {

    /**
     * Banner放大样式回调
     */
    protected var mShowBigBlock: ((Int, BannerMediaEntity?) -> Unit)? = null

    /**
     * Banner默认样式回调
     */
    protected var mShowNormalBlock: ((Int, BannerMediaEntity?) -> Unit)? = null

    /**
     * 指示器显示回调
     */
    protected var mShowIndicatorBlock: ((Boolean) -> Unit)? = null

    fun setShowBigBlock(showBigBlock: ((Int, BannerMediaEntity?) -> Unit)) {
        mShowBigBlock = showBigBlock
    }

    fun setShowNormalBlock(showNormalBlock: ((Int, BannerMediaEntity?) -> Unit)) {
        mShowNormalBlock = showNormalBlock
    }

    fun setShowIndicatorBlock(showIndicatorBlock: ((Boolean) -> Unit)) {
        mShowIndicatorBlock = showIndicatorBlock
    }

    /**
     * 显示放大样式
     */
    abstract fun showBigStyle(position: Int, entity: BannerMediaEntity? = null)

    /**
     * 显示正常样式
     */
    abstract fun showNormalStyle(position: Int, entity: BannerMediaEntity? = null)

    abstract fun onVisibleChange(isVisible: Boolean)

}