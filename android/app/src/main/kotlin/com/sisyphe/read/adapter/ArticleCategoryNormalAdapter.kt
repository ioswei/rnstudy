package com.sisyphe.read.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityArticleCategoryHeaderItemBinding
import com.sisyphe.mobile.databinding.LibReadActivityArticleCategoryNormalItemBinding
import com.sisyphe.mobile.databinding.LibReadActivityCategoryFlowTagItemBinding
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import javax.inject.Inject

/**
 * 子分类
 */
class ArticleCategoryNormalAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var block: (parentCategoryCode: String, categoryCode: String, parentPosition: Int, tagPosition: Int) -> Unit = { _, _, _, _ -> }

    var clickMillis = 0L

    private var onScrollByBlock: ((Int) -> Unit)? = null

    private var selectedParentPosition = -1

    private var selectedTagPosition = -1

    private var isFirstBindView = true

    val arrayList: MutableList<ArticleBooksCategoryInfo> = mutableListOf()

    fun setOnItemClickListener(block: (parentCategoryCode: String, categoryCode: String, parentPosition: Int, tagPosition: Int) -> Unit) {
        this.block = block
    }

    companion object {
        private const val ITEM_HEADER = 0
        private const val ITEM_NORMAL = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (arrayList[position].isParent) {
            ITEM_HEADER
        } else {
            ITEM_NORMAL
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_HEADER -> {
                HeaderHolder(LibReadActivityArticleCategoryHeaderItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_NORMAL -> {
                Holder(LibReadActivityArticleCategoryNormalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                Holder(LibReadActivityArticleCategoryNormalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is HeaderHolder) {
            holder.binding.libReadActivityArticleCategoryItemTitle.text = String.format("%s", bean.categoryName)
            holder.binding.libReadActivityArticleCategoryItemSubTitle.text = String.format("%s", bean.description)
        } else if (holder is Holder) {
            val quantity = bean.updateQuantity
            if (0L == quantity) {
                holder.binding.libReadActivityArticleCategoryItemCount.visibility = View.GONE
            } else {
                holder.binding.libReadActivityArticleCategoryItemCount.visibility = View.VISIBLE
            }

            holder.binding.libReadActivityArticleCategoryItemTitle.text = String.format("%s", bean.categoryName)
            holder.binding.libReadActivityArticleCategoryItemCount.text = String.format("（%d）", quantity)


            val childArrayList = bean.childNodes
            if (childArrayList.isNotEmpty()) {
                holder.binding.libReadActivityArticleCategoryItemSavgFlowTag.visibility = View.VISIBLE
                with(holder.binding.libReadActivityArticleCategoryItemSavgFlowTag) {
                    adapter = object : TagAdapter<ArticleBooksCategoryInfo>(childArrayList) {

                        override fun getView(parent: FlowLayout?, _position: Int, category: ArticleBooksCategoryInfo): View {
                            val binding = LibReadActivityCategoryFlowTagItemBinding.inflate(LayoutInflater.from(context), parent, false)

                            if (category.categoryId == -1L) {
                                binding.libReadFlowTag.text = "全部"
                            } else {
                                binding.libReadFlowTag.text = category.categoryName
                            }
                            if (category.isSelected) {
                                binding.libReadFlowTag.viewTreeObserver.addOnGlobalLayoutListener {
                                    val location = IntArray(2)
                                    binding.libReadFlowTag.getLocationOnScreen(location)
                                    // view距离 屏幕顶边的距离（即y轴方向）
                                    val y = location[1]

                                    if (y != 0 && isFirstBindView) {
                                        onScrollByBlock?.invoke(y)
                                    } else if (y != 0) {
                                        //过滤干扰
                                        onScrollByBlock?.invoke(y)
                                    }
                                    isFirstBindView = false
                                }
                                binding.libReadFlowTag.setTextColor(ResourcesCompat.getColor(context.resources, R.color.lib_framework_tag_button_green, null))
                                binding.libReadFlowTag.setBackgroundResource(R.drawable.lib_read_fragment_home_card_bg_green)
                            } else {
                                binding.libReadFlowTag.setTextColor(Color.parseColor("#A3000000"))
                                binding.libReadFlowTag.setBackgroundResource(R.drawable.lib_read_fragment_home_card_bg_gray)
                            }
                            return binding.root
                        }

                    }
                    setOnTagClickListener { _, _position, _ ->
                        if (invalidToClick()) {
                            val categoryInfo = childArrayList[_position]
                            var categoryName = categoryInfo.categoryName
                            var categoryId = categoryInfo.categoryId
                            val categoryPath = categoryInfo.categoryPath
                            var isAllCategory = false
                            if (-1L == categoryId) {
                                categoryName = categoryInfo.categoryName
                                categoryId = categoryInfo.parentCategoryId
                                isAllCategory = true
                            }
                            block.invoke("${bean.parentCategoryId}", "$categoryId", position, _position)
                        }
                        true
                    }
                }
            } else {
                holder.binding.libReadActivityArticleCategoryItemSavgFlowTag.visibility = View.GONE
            }
        }
    }

    fun addAllData(arrayList: MutableList<ArticleBooksCategoryInfo>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun updateCategorySelected(categoryCode: String) {
        this.arrayList.forEach { category ->
            val childCategories = category.childNodes
            childCategories.forEach { childCategory ->
                val childCategoryCode = childCategory.categoryId.toString()
                val parentCategoryCode = childCategory.parentCategoryId.toString()
                if (categoryCode == parentCategoryCode && childCategoryCode == "-1") {
                    childCategory.isSelected = true
                } else childCategory.isSelected = childCategoryCode == categoryCode
            }
        }
        notifyDataSetChanged()
    }

    /**
     * 处理重复点击，返回点击事件是否有效
     */
    private fun invalidToClick(): Boolean {
        val currentClickMillis = System.currentTimeMillis()
        if (currentClickMillis - clickMillis < 500) {
            return false
        }
        clickMillis = currentClickMillis
        return true
    }

    fun setSelectedPosition(parentPosition: Int, tagPosition: Int) {
        selectedParentPosition = parentPosition
        selectedTagPosition = tagPosition
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }

    inner class HeaderHolder(val binding: LibReadActivityArticleCategoryHeaderItemBinding) : RecyclerView.ViewHolder(binding.root)

    inner class Holder(val binding: LibReadActivityArticleCategoryNormalItemBinding) : RecyclerView.ViewHolder(binding.root)
}