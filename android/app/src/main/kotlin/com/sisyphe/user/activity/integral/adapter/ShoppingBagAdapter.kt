package com.sisyphe.user.activity.integral.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.toMoneyFormattedString
import com.sisyphe.gaea.pojo.user.request.SetIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.databinding.LibUserShoppingBagItemBinding
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import javax.inject.Inject


/**
 *  购物袋列表
 */
class ShoppingBagAdapter @Inject constructor(
    private val changeGoodsListener: () -> Unit,
    private val deleteGoods: (ruleId: Long, productCode: String, productType: String, position: Int) -> Unit,
    private val goodsCountChange: (setIntegralProductPageRequest: SetIntegralProductPageRequest, position: Int) -> Unit,
    private val dismissCallback: () -> Unit,
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mListData = arrayListOf<UserIntegralShoppingBagListResponse.ShoppingBagListInfo>()
    private var context: Context? = null

    //有效积分
    private var myIntegralNumVal = 0.0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val itemBinding = LibUserShoppingBagItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ShoppingBagViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val shoppingBagListInfo = mListData[position]

        if (holder is ShoppingBagViewHolder) {
            holder.binding.libUserShoppingBagItemCheckBox.setOnCheckedChangeListener(null)
            holder.binding.libUserShoppingBagItemStepView.removeAllTextChangedListener()
            //封面
            if (context != null) {
                shoppingBagListInfo.productImgList.let {
                    if (it.size > 0) {
                        holder.binding.libUserShoppingBagItemCheckCover

                        val requestOptions = RequestOptions()
                            .transform(CenterCrop(), RoundedCornersTransformation(4.roundPx(), 0, RoundedCornersTransformation.CornerType.ALL)) // 设置圆角半径为20

                        Glide.with(context!!)
                            .load(it[0])
                            .apply(requestOptions)
                            .into(holder.binding.libUserShoppingBagItemCheckCover)
                    }
                }
            }

            if (shoppingBagListInfo.isLongClickState) {
                holder.binding.libUserShoppingBagItemCancel.libFrameworkCancelCollectConstraintLayout.visibility =
                    View.VISIBLE
            } else {
                holder.binding.libUserShoppingBagItemCancel.libFrameworkCancelCollectConstraintLayout.visibility =
                    View.GONE
            }


            val shelfStatus = shoppingBagListInfo.stateInfoDTO?.shelfStatus ?: ""
            val isSellOut = shoppingBagListInfo.stateInfoDTO?.isSellOut ?: false

            //是否显示已下架
            if (shelfStatus != "UP" || isSellOut) {
                if (shelfStatus != "UP") {
                    holder.binding.libUserShoppingBagItemSoldOut.text = String.format("%s", "已下架")
                } else {
                    holder.binding.libUserShoppingBagItemSoldOut.text = String.format("%s", "已抢光")
                }
                holder.binding.libUserShoppingBagItemSoldOut.visibility = View.VISIBLE
                holder.binding.libUserShoppingBagItemMask.visibility = View.VISIBLE
            } else {
                holder.binding.libUserShoppingBagItemSoldOut.visibility = View.GONE
                holder.binding.libUserShoppingBagItemMask.visibility = View.GONE
            }

            holder.binding.libUserShoppingBagItemMask.setOnClickListener {
                //事件拦截,拦截已下架的item
                if (shelfStatus == "UP") {
                    intoGoodsDetail(shoppingBagListInfo)
                }
            }

            //跳转到商品详情
            holder.binding.libUserShoppingBagItemParent.setOnClickListener {
                intoGoodsDetail(shoppingBagListInfo)
            }

            //标题
            holder.binding.libUserShoppingBagItemTitle.text = shoppingBagListInfo.productName
            holder.binding.libUserShoppingBagItemContent.text = shoppingBagListInfo.tooltipMsg

            //积分显示
            val needValue = shoppingBagListInfo.stateInfoDTO?.needValue ?: 0.0
            if (needValue <= 0) {
                holder.binding.libUserShoppingBagItemIntegral.visibility = View.INVISIBLE
            } else {
                holder.binding.libUserShoppingBagItemIntegral.visibility = View.VISIBLE
            }
            holder.binding.libUserShoppingBagItemIntegral.text =
                String.format("%s积分", needValue.toMoneyFormattedString())

            if (!isSellOut && shelfStatus == "UP") {
                //选中按钮默认状态
                holder.binding.libUserShoppingBagItemCheckBox.isChecked = shoppingBagListInfo.isChooseCheckbox
                holder.binding.libUserShoppingBagItemCheckBox.isEnabled = true
            } else {
                holder.binding.libUserShoppingBagItemCheckBox.isChecked = false
                holder.binding.libUserShoppingBagItemCheckBox.isEnabled = false
                shoppingBagListInfo.isChooseCheckbox = false
            }

            //选中按钮
            holder.binding.libUserShoppingBagItemCheckBox.setOnCheckedChangeListener { _, isChecked ->
                Log.d("test", "isChecked=$isChecked")
                shoppingBagListInfo.isChooseCheckbox = isChecked
                changeGoodsListener()
            }

            holder.binding.libUserShoppingBagItemCheckBoxBigArea.setOnClickListener {
                holder.binding.libUserShoppingBagItemCheckBox.toggle()
            }

            holder.binding.libUserShoppingBagItemMask.setOnLongClickListener {
                mListData.forEachIndexed { index, data ->
                    if (data.isLongClickState) {
                        data.isLongClickState = false
                        notifyItemChanged(index)
                        return@forEachIndexed
                    }
                }

                onLongClickListener(shoppingBagListInfo, position)
                true
            }

            //长按删除
            holder.binding.libUserShoppingBagItemParent.setOnLongClickListener {
                mListData.forEachIndexed { index, data ->
                    if (data.isLongClickState) {
                        data.isLongClickState = false
                        notifyItemChanged(index)
                        return@forEachIndexed
                    }
                }

                onLongClickListener(shoppingBagListInfo, position)
                true
            }

            //取消删除
            holder.binding.libUserShoppingBagItemCancel.libFrameworkCancelCollectConstraintLayout.setOnClickListener {
                shoppingBagListInfo.isLongClickState = false
                notifyItemChanged(position)
            }

            //确认删除
            holder.binding.libUserShoppingBagItemCancel.libFrameworkPersonalCollectionCancelCollectImageview.setOnClickListener {
                deleteGoods.invoke(
                    shoppingBagListInfo.stateInfoDTO?.ruleId ?: 0,
                    shoppingBagListInfo.productCode,
                    shoppingBagListInfo.productType,
                    position
                )
            }

            val maxNum = shoppingBagListInfo.stateInfoDTO?.userLeftAmount ?: 0
            holder.binding.libUserShoppingBagItemStepView.setMax(maxNum)
            //计量器数量
            holder.binding.libUserShoppingBagItemStepView.setOnCounterListener(
                onSub = {
                },
                onAdd = {
                },
                onActiveEdit = { count ->
                    goodsCountChange.invoke(
                        SetIntegralProductPageRequest(
                            number = count, productCode = shoppingBagListInfo.productCode,
                            ruleId = shoppingBagListInfo.stateInfoDTO?.ruleId ?: 0
                        ),
                        position
                    )
                }
            )
            holder.binding.libUserShoppingBagItemStepView.text(shoppingBagListInfo.number)
            if (position == mListData.size - 1) {
                holder.binding.libUserShoppingBagItemUnderLine.visibility = View.INVISIBLE
            } else {
                holder.binding.libUserShoppingBagItemUnderLine.visibility = View.VISIBLE
            }
        }
    }


    private fun intoGoodsDetail(shoppingBagListInfo: UserIntegralShoppingBagListResponse.ShoppingBagListInfo) {
        mListData.forEachIndexed { index, data ->
            if (data.isLongClickState) {
                data.isLongClickState = false
                notifyItemChanged(index)
            }
        }

        val code = shoppingBagListInfo.productCode
        val type = shoppingBagListInfo.productType
        val ruleId = shoppingBagListInfo.stateInfoDTO?.ruleId
        ARouter.getInstance().build(Router.ActivityScope.vipIntegralCouponDetail)
            .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_CODE, code)
            .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_NAME, shoppingBagListInfo.productName)
            .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_TYPE, type)
            .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_RULEID, ruleId.toString())
            .withDouble(CommonConstant.BundleKey.INTEGRAL_MY_VAL, myIntegralNumVal)
            .navigation()

        dismissCallback.invoke()


    }


    private fun onLongClickListener(entity: UserIntegralShoppingBagListResponse.ShoppingBagListInfo, position: Int) {
        entity.isLongClickState = true
        notifyItemChanged(position)
    }

    fun setMyIntegralNum(integralVal: Double) {
        this.myIntegralNumVal = integralVal
    }

    override fun getItemCount(): Int {
        return mListData.size
    }

    fun setContext(context: Context) {
        this.context = context
    }

    fun removeSingleData(position: Int) {
        this.mListData.removeAt(position)
        changeGoodsListener.invoke()
        notifyDataSetChanged()
    }

    fun insertData(arrayList: MutableList<UserIntegralShoppingBagListResponse.ShoppingBagListInfo>, clearOld: Boolean = false) {
        this.mListData.apply {
            if (clearOld) {
                clear()
            }
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun chooseAllShoppingBag() {
        // 遍历并修改列表中的元素
        mListData.forEach { item ->
            val shelfStatus = item.stateInfoDTO?.shelfStatus ?: ""
            val isSellOut = item.stateInfoDTO?.isSellOut ?: false
            //是否显示已下架
            if (shelfStatus != "UP" || isSellOut) {
                //全部已下架
            } else {
                if (!item.isChooseCheckbox) {
                    item.isChooseCheckbox = true
                }
            }
        }
        notifyDataSetChanged()
    }

    /**
     * 取消全选
     */
    fun cleanChooseAllShoppingBag() {
        mListData.forEach { item ->
            if (item.isChooseCheckbox) {
                item.isChooseCheckbox = false
            }
        }
        notifyDataSetChanged()
    }

    /**
     * 删除全部订单
     */
    fun deleteAllData() {
        mListData.clear()
        notifyDataSetChanged()
    }


    fun adapterNotify() {
        notifyDataSetChanged()
    }

    fun getShoppingBagData(): ArrayList<UserIntegralShoppingBagListResponse.ShoppingBagListInfo> {
        return mListData
    }

    //购物袋holder
    inner class ShoppingBagViewHolder(var binding: LibUserShoppingBagItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}