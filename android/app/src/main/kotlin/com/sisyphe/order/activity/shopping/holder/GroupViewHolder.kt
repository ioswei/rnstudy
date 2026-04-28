package com.sisyphe.order.activity.shopping.holder

import android.annotation.SuppressLint
import android.view.View
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemGroupBinding
import com.sisyphe.order.activity.shopping.ActionStatusType
import com.sisyphe.order.activity.shopping.ActionType
import com.sisyphe.order.activity.shopping.bean.GroupGoodsEntity
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener

class GroupViewHolder(val binding: LibOrderShoppingCartFragmentItemGroupBinding) :
    CartViewHolder(binding.root, binding.libOrderFragmentShoppingCartGroupCheckbox.id) {

    private var itemListener: SimpleToShoppingCartItemListener? = null

    private var groupGoodsEntity: GroupGoodsEntity? = null

    init {
        binding.libOrderFragmentShoppingCartGroupCheckbox.apply {
            visibility = View.VISIBLE
            setRepeatClickListener {
                itemListener?.onCheckStatus(
                    isCheck = isChecked,
                    groupGoodsEntity = groupGoodsEntity
                )
            }
        }
    }

    @SuppressLint("SetTextI18n")
    fun refreshData(groupGoodsEntity: GroupGoodsEntity, listener: SimpleToShoppingCartItemListener?) {
        this.groupGoodsEntity = groupGoodsEntity
        this.itemListener = listener
        val actionStatusType: String
        if (groupGoodsEntity.isAction) {
            binding.libOrderFragmentShoppingCartGroupContent.visibility = View.VISIBLE
            binding.libOrderFragmentShoppingCartGroupType.text = groupGoodsEntity.activityCategoryName
            val showName = groupGoodsEntity.appShowName
            if (groupGoodsEntity.activityStatus == ActionStatusType.TYPE_SELECTABLE.type) {
                binding.libOrderFragmentShoppingCartGroupName.text = showName
            } else {
                binding.libOrderFragmentShoppingCartGroupName.text = "已享：$showName"
            }

            val moreContentStr: String
            when (groupGoodsEntity.conditionActivityType) {
                ActionType.TYPE_SWAP.type -> {
                    //换购（去凑单，去换购）
                    if (groupGoodsEntity.activityStatus == ActionStatusType.TYPE_SELECTABLE.type) {
                        moreContentStr = "去凑单"
                        actionStatusType = ActionStatusType.TYPE_SELECTABLE.type
                    } else if (!groupGoodsEntity.isRedeem) {
                        moreContentStr = "去换购"
                        //isRequest = true
                        actionStatusType = ActionStatusType.TYPE_USABLE_SWAP_DO.type
                    } else {
                        moreContentStr = "重新换购"
                        //isRequest = true
                        actionStatusType = ActionStatusType.TYPE_USABLE_SWAP_AGAIN.type
                    }
                }

                ActionType.TYPE_GIFT.type -> {
                    //满赠（去凑单，选满赠商品）
                    if (groupGoodsEntity.activityStatus == ActionStatusType.TYPE_SELECTABLE.type) {
                        moreContentStr = "去凑单"
                        actionStatusType = ActionStatusType.TYPE_SELECTABLE.type
                    } else {
                        moreContentStr = when (groupGoodsEntity.giftStatus) {
                            1 -> {
                                "更换赠品"
                            }

                            0 -> {
                                "领取赠品"
                            }

                            else -> {
                                "赠品已领完"
                            }
                        }
                        actionStatusType = ActionStatusType.TYPE_USABLE_GIFT.type
                    }
                }

                ActionType.TYPE_EACH_GIFT.type -> {
                    if (groupGoodsEntity.activityStatus == ActionStatusType.TYPE_SELECTABLE.type) {
                        moreContentStr = "去凑单"
                        actionStatusType = ActionStatusType.TYPE_SELECTABLE.type
                    } else {
                        moreContentStr = when (groupGoodsEntity.giftStatus) {
                            1 -> {
                                "查看赠品"
                            }

                            0 -> {
                                "领取赠品"
                            }

                            else -> {
                                "赠品已领完"
                            }
                        }
                        actionStatusType = ActionStatusType.TYPE_USABLE_GIFT.type
                    }
                }

                else -> {
                    /* 每满、满减满折、N元N件、等*/
                    if (groupGoodsEntity.activityStatus == ActionStatusType.TYPE_SELECTABLE.type) {
                        moreContentStr = "去凑单"
                        actionStatusType = ActionStatusType.TYPE_SELECTABLE.type
                    } else {
                        moreContentStr = "再逛逛"
                        actionStatusType = ActionStatusType.TYPE_USABLE_OTHER.type
                    }
                }
            }
            // 更多按钮
            binding.libOrderFragmentShoppingCartGroupMore.apply {
                text = moreContentStr
                setRepeatClickListener {
                    itemListener?.onActionProductSelect(
                        groupGoodsEntity,
                        bindingAdapterPosition,
                        true,
                        actionStatusType
                    )
                }
            }
            //显示选中状态(0否 1是)
            binding.libOrderFragmentShoppingCartGroupCheckbox.apply {
                isChecked = groupGoodsEntity.chooseStatus != 0
            }
        } else {
            binding.libOrderFragmentShoppingCartGroupContent.visibility = View.GONE
        }
    }
}