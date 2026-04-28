package com.sisyphe.user.activity.adapter

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.CenterAlignImageSpan
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterAddressMangeItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import jakarta.inject.Inject

class AddressMangeAdapterX @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mDatas: MutableList<UserAddressListResponseX.DataBean> = mutableListOf()

    private var isSimpleSelect = false

    private var isAddressManager: Boolean = false

    private var mClickListener: OnClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibUserAdapterAddressMangeItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mDatas[position]
        if (holder is MyViewHolder) {
            if (position == mDatas.size - 1) {
                holder.binding.viewLine.visibility = View.GONE
            } else {
                holder.binding.viewLine.visibility = View.VISIBLE
            }

            holder.binding.libUserAdapterAddressMangeItemLayout.setOnClickListener {
                mClickListener?.onClickByView(it, position)
            }

            holder.binding.rlItem.setOnClickListener { mClickListener?.onClickByView(it, position) }

            holder.binding.imgCheck.setOnClickListener {
                mClickListener?.onClickByView(it, position)
            }

            holder.binding.libUserAdapterAddressMangeItemMoreIc.apply {
                if (isAddressManager) {
                    setImageResource(R.drawable.lib_user_svg_editor_ico)
                } else {
                    setImageResource(R.drawable.lib_fragment_personal_ic_more_gray)
                }

                setRepeatClickListener {
                    mClickListener?.onClickByView(this, position)
                }
            }
            holder.binding.delete.setOnClickListener { mClickListener?.onClickByView(it, position) }

            holder.binding.tvName.text = item.addressee
            val length: Int = item.telephone.length
            if (item.telephone.length > 10) {
                val areaCodeVal = PhoneNumUtils.switchAreaCode(item.areaCode)
                holder.binding.tvPhone.text = String.format("%s %s****%s", areaCodeVal, item.telephone.substring(0, 3), item.telephone.substring(7, length))
            }

            if (isSimpleSelect) {
                holder.binding.imgCheck.visibility = View.VISIBLE
            } else {
                holder.binding.imgCheck.visibility = View.GONE
            }

            if (item.isSelected) {
                holder.binding.imgCheck.setBackgroundResource(R.drawable.lib_user_ic_selected_green)
            } else {
                holder.binding.imgCheck.setBackgroundResource(R.drawable.lib_user_ic_selected_normal)
            }
            if (item.isDefault == 1) {
                holder.binding.tvAddress.text = ""
                val defaultAddress =
                    item.provinceName + item.cityName + item.areaName + item.address
                val spanText = SpannableString("# $defaultAddress").apply {
                    context.resources?.let {
                        ResourcesCompat.getDrawable(
                            it,
                            R.drawable.lib_framework_default_green,
                            null
                        )?.apply {
                            setBounds(0, 0, intrinsicWidth, intrinsicHeight)
                        }?.let { drawable ->
                            val defalutDrawable = BitmapUtil.drawable2Bitmap(drawable)
                            setSpan(CenterAlignImageSpan(context, defalutDrawable), 0, 1, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
                        }
                    }
                }
                holder.binding.tvAddress.append(spanText)
            } else {
                holder.binding.tvAddress.setCompoundDrawablesWithIntrinsicBounds(
                    null,
                    null,
                    null,
                    null
                )
                holder.binding.tvAddress.compoundDrawablePadding = 0
                val str = item.provinceName + item.cityName + item.areaName + item.address
                holder.binding.tvAddress.text = str
            }
        }

    }

    override fun getItemCount(): Int {
        return mDatas.size
    }

    fun setOnClickListener(clickListener: OnClickListener) {
        mClickListener = clickListener
    }

    fun setSimpleSelect(simpleSelect: Boolean) {
        isSimpleSelect = simpleSelect
    }

    /**
     * 设置地址数据
     */
    fun setDatas(datas: MutableList<UserAddressListResponseX.DataBean>) {
        mDatas.clear()
        mDatas.addAll(datas)
        if (mDatas.size == 1) {
            mDatas[0].isSelected = true
        }
    }

    fun getAddress(): List<UserAddressListResponseX.DataBean> {
        return mDatas
    }

    /**
     * 获取选中的地址
     */
    fun getSelectAddress(): UserAddressListResponseX.DataBean? {
        var addressBean: UserAddressListResponseX.DataBean? = null
        for (i in mDatas.indices) {
            if (mDatas[i].isSelected) {
                addressBean = mDatas[i]
                break
            }
        }
        return addressBean
    }

    /**
     * 是否积分抽奖地址管理
     */
    fun setAddressManager(isAddressManager: Boolean) {
        this.isAddressManager = isAddressManager
    }

    inner class MyViewHolder(var binding: LibUserAdapterAddressMangeItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnClickListener {
        fun onClickByView(view: View?, position: Int)
    }

}
