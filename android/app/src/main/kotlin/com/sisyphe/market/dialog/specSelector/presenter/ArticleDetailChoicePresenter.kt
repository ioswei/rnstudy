package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.SkuPropertiesEntity
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.toolkit.pick

/**
 * 文章详情-切换规格
 */
class ArticleDetailChoicePresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    // 设置底部按钮样式回调
    private var formatButtonStyleBlock: ((contentStr: String?) -> Boolean)? = null

    // 购物车列表-切换规格Presenter
    private var shoppingCartChoicePresenter = ShoppingCartChoicePresenter(mView)

    private fun initView() {
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setAddShoppingCartButtonVisible(View.GONE)
        mView?.setComboAddShoppingAndBuyButtonVisible(View.GONE)
        mView?.setBuyNowButtonStyle(textStr = "确定")
    }

    /**********************************View交互*****************************************/
    override fun initData(
        data: MutableMap<String, Any>,
        property: ComProperty?,
        isNotRequestData: Boolean?
    ) {
        super.initData(data = data, property = property, isNotRequestData = isNotRequestData)
        comProperty = if (property != null) {
            property
        } else {
            initView()
            PresenterFunctionTools.getComProperty(
                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
                data = data
            )
        }
        shoppingCartChoicePresenter.apply {
            initData(data, comProperty)
            setFormatButtonStyleBlock { contentStr ->
                formatButtonStyle(contentStr)
                false
            }
            setCurrentSkuInfoBlockBlock {
                setCurrentSkuInfoNew()
                false
            }
        }
    }

    override fun propertiesSelectCallBack(
        selectTip: String,
        skuState: String,
        priceRange: String,
        inventory: Int,
        skuEntity: SkuEntity?
    ) {
        shoppingCartChoicePresenter.propertiesSelectCallBack(
            selectTip,
            skuState,
            priceRange,
            inventory,
            skuEntity
        )
    }

    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        shoppingCartChoicePresenter.productCounterCallBack(count, isActionEditor)
    }

    override fun clickBuyNowButtonCallBack() {
        shoppingCartChoicePresenter.clickBuyNowButtonCallBack()
    }

    /**********************************Model交互*****************************************/

    /**********************************Presenter业务*****************************************/

    /**
     * 设置当前Sku部分信息
     */
    private fun setCurrentSkuInfoNew() {
        comProperty.currentSkuCode = comProperty.currentSkuCode.ifEmpty {
            if (!comProperty.config?.skuCode.isNullOrEmpty()) {
                comProperty.config?.skuCode ?: ""
            } else {
                comProperty.goodsEntity?.displaySkuCode ?: ""
            }
        }
        if (comProperty.currentSkuCode != comProperty.currentSkuEntity?.skuCode) {
            comProperty.currentSkuEntity =
                (getAggSkuList() ?: comProperty.goodsEntity?.skus)?.find {
                    it.skuCode == comProperty.currentSkuCode
                } ?: run {
                    /* 如果返回的默认sku没有在列表中找到，就默认取第一个sku */
                    getAggSkuList()?.ifEmpty {
                        comProperty.goodsEntity?.skus
                    }?.first()?.apply {
                        comProperty.currentSkuCode = this.skuCode
                    }
                }
        }
    }

    /**
     * 获取组合商品SkuList
     */
    private fun getAggSkuList(): List<SkuEntity>? {
        return if (!comProperty.goodsEntity?.goodsAggList.isNullOrEmpty()) {
            /* 聚合商品 */
            val filteredSkuList =
                comProperty.goodsEntity?.goodsAggList?.filter { it.spuCode == comProperty.currentSpuCode }
            /* 当从文章详情点击聚合商品进入后，此处用于渲染规格选择器的字段变得不可信，需要前端自己拼接数据 */
            val skuValues = filteredSkuList?.pick { it.aggregateName }
            comProperty.goodsEntity?.skuPrimaryProperty = arrayListOf(
                SkuPropertiesEntity(
                    propertyName = "规格",
                    propertyValues = skuValues?.toMutableList()
                )
            )
            filteredSkuList
        } else {
            null
        }
    }

    override fun resetBottomStyle() {
        formatButtonStyle()
    }

    /**
     * 设置底部按钮样式
     */
    private fun formatButtonStyle(contentStr: String? = null) {
        if (formatButtonStyleBlock?.invoke(contentStr) != false) {
            ButtonStyleTools.getSoppingCartChoiceSureButtonStyle(
                comProperty.currentSkuEntity, comProperty.presaleEntity
            ) { contentStr1, textColor, backGroundColor, isEnabled ->
                mView?.setBuyNowButtonStyle(
                    textStr = contentStr1,
                    textColor = textColor,
                    backGroundColor = backGroundColor,
                    isEnabled = isEnabled,
                )
            }
        }
    }

}