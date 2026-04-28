package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.QuestionEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorItemWinWillQuestionViewBinding

class WinWillQuestionAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var mContext: Context? = null
    private val arrayList: MutableList<QuestionEntity> by lazy { mutableListOf() }
    private var clickBlock: ((Int, QuestionEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorItemWinWillQuestionViewBinding.inflate(LayoutInflater.from(mContext), parent, false)
        binding.libMirrorQuestionCardView.layoutParams.width = (screenWidth * 0.8f).toInt()
        binding.libMirrorQuestionCardView.layoutParams.height = (screenWidth * 1.226f).toInt()
        return QuestionHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is QuestionHolder) {
            if (bean.image.isEmpty()) {
                holder.binding.libMirrorItemWinWillImageContainer.visibility = View.GONE
            } else {
                holder.binding.libMirrorItemWinWillImageContainer.visibility = View.VISIBLE

                holder.binding.libMirrorItemWinWillImage.loadSrcImage(
                    url = bean.image,
                    placeResource = R.mipmap.lib_framework_pld_question_card,
                    errorResource = R.mipmap.lib_framework_pld_question_card,
                )
            }

            holder.binding.libMirrorItemWinWillQuestionNumber.setNumber(bean.code.toInt())
            holder.binding.libMirrorItemWinWillQuestionName.setAdaptText(bean.content)
            when {
                bean.commentNum > 999 -> {
                    holder.binding.libMirrorItemWinWillQuestionComment.text = "999+"
                }

                bean.commentNum < 0 -> {
                    holder.binding.libMirrorItemWinWillQuestionComment.text = "0"
                }

                else -> {
                    holder.binding.libMirrorItemWinWillQuestionComment.text = bean.commentNum.toString()
                }
            }
            holder.binding.libMirrorItemWinWillQuestionComment.setRepeatClickListener {
                clickBlock?.invoke(position, bean)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    private class QuestionHolder(var binding: LibMirrorItemWinWillQuestionViewBinding) : RecyclerView.ViewHolder(binding.root)

    fun insertData(arrayList: MutableList<QuestionEntity>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun getDataList(): MutableList<QuestionEntity> {
        return arrayList
    }

    fun addData(arrayList: MutableList<QuestionEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: (Int, QuestionEntity) -> Unit) {
        this.clickBlock = clickBlock
    }
}