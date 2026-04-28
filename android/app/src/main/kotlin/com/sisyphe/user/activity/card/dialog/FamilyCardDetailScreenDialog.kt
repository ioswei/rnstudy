package com.sisyphe.user.activity.card.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.mobile.databinding.LibUserDialogFamilyCardDetailScreenBinding
import com.sisyphe.mobile.databinding.LibUserWindowValueCardScreenItemBinding


/**
 * 亲情卡详情筛选弹窗
 */
class FamilyCardDetailScreenDialog(
    private val familyCardList: MutableList<StoredValueCardEntity>,
    private val block: (MutableList<StoredValueCardEntity>, StoredValueCardEntity, String) -> Unit
) : DialogFragment() {

    private lateinit var binding: LibUserDialogFamilyCardDetailScreenBinding
    private val mValueCardAdapter by lazy { ValueCardAdapter() }


    override fun onStart() {
        super.onStart()

        //禁用点空白处关闭
        dialog?.setCancelable(false)
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // 设置动画
        //window?.setWindowAnimations(R.style.bottomDialog)

        val params: WindowManager.LayoutParams? = dialog?.window?.attributes
        params?.gravity = Gravity.BOTTOM
        params?.width = resources.displayMetrics.widthPixels
        dialog?.window?.attributes = params
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibUserDialogFamilyCardDetailScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.libUserDialogFamilyCardDetailScreenRecyclerView.apply {
            layoutManager = LinearLayoutManager(binding.libUserDialogFamilyCardDetailScreenRecyclerView.context, RecyclerView.VERTICAL, false)
            adapter = mValueCardAdapter
        }

        mValueCardAdapter.setData(familyCardList, block = { list, item ->
            familyCardList.clear()
            familyCardList.addAll(list)

            val subAccountRealName = item.subAccountRealName
            val certificateCode = item.certificateCode
            val accountLevel = item.accountLevel


            val showName = if (item.isAll) {
                "全部"
            } else if (accountLevel == "PRIMARY_ACCOUNT") {
                //当前阅读卡（主卡）
                "当前阅读卡"
            } else if (subAccountRealName == "") {
                if ((certificateCode?.length ?: 0) > 0) {
                    val i = (certificateCode?.length ?: 0) - 5
                    val desc = "****${certificateCode?.substring(i, certificateCode.length - 1)}"
                    "亲情卡(${desc})"
                } else {
                    ""
                }
            } else {
                "${subAccountRealName}的亲情卡"
            }

            block.invoke(list, item, showName)
            dismiss()
        })

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
//        binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.setRepeatClickListener {
//            //关闭弹窗
//            dismiss()
//        }


    }

    class ValueCardAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private val items = mutableListOf<StoredValueCardEntity>()
        private var mBlock: (MutableList<StoredValueCardEntity>, StoredValueCardEntity) -> Unit? = { _, _ -> }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ViewHolder(LibUserWindowValueCardScreenItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int {
            return items.size
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is ViewHolder) {
                val subAccountRealName = items[position].subAccountRealName
                val certificateCode = items[position].certificateCode
                val accountLevel = items[position].accountLevel


                holder.binding.libUserWindowValueCardScreenItemDiv.apply {
                    visibility = if (position == 0) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                if (accountLevel == "PRIMARY_ACCOUNT") {
                    //当前阅读卡（主卡）
                    holder.binding.libUserWindowValueCardScreenItemTitle.text = "当前阅读卡"
                } else if (subAccountRealName == "") {
                    if ((certificateCode?.length ?: 0) > 0) {
                        val i = (certificateCode?.length ?: 0) - 5
                        val desc = "****${certificateCode?.substring(i, certificateCode.length - 1)}"
                        holder.binding.libUserWindowValueCardScreenItemTitle.text = "亲情卡(${desc})"
                    }

                } else {
                    holder.binding.libUserWindowValueCardScreenItemTitle.text = "${subAccountRealName}的亲情卡"
                }
                holder.binding.libUserWindowValueCardScreenItemSelect.apply {
                    visibility = if (items[position].isCheck) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }

                holder.itemView.setRepeatClickListener {
                    items.forEach {
                        it.isCheck = false
                    }
                    items[position].isCheck = true
                    mBlock.invoke(items, items[position])
                }

            }

        }

        fun setData(valueItems: MutableList<StoredValueCardEntity>, block: (MutableList<StoredValueCardEntity>, StoredValueCardEntity) -> Unit) {
            mBlock = block
            this.items.clear()
            this.items.addAll(valueItems)
            notifyDataSetChanged()
        }

        private class ViewHolder(val binding: LibUserWindowValueCardScreenItemBinding) : RecyclerView.ViewHolder(binding.root)

    }

}