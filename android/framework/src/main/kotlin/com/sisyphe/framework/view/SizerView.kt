package com.sisyphe.framework.view

import android.animation.AnimatorSet
import android.animation.IntEvaluator
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.adapter.SizerAdapter
import com.sisyphe.framework.databinding.LibFrameworkLayoutSizerViewBinding
import com.sisyphe.framework.utils.ViewObj
import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo
import com.sisyphe.toolkit.roundPx

class SizerView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {
    private var binding = LibFrameworkLayoutSizerViewBinding.inflate(LayoutInflater.from(context), this, true)
    private var animatorSet: AnimatorSet? = null
    private var mViewObj: ViewObj? = null
    var sizerClickBlock: ((clickEntity: ArticleBooksCategoryInfo, parentEntity: ArticleBooksCategoryInfo) -> Unit)? = null

    private val oneAdapter by lazy { SizerAdapter(false) }
    private val twoAdapter by lazy { SizerAdapter(false) }
    private val threeAdapter by lazy { SizerAdapter(true) }
    private var levelIndex1 = -1
    private var levelIndex2 = -1
    private var levelIndex3 = -1

    init {
        binding.libFrameworkViewCategoryOne.apply {
            layoutParams.width = 92f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = oneAdapter
        }
        binding.libFrameworkViewCategoryTwo.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = twoAdapter
        }
        binding.libFrameworkViewCategoryThree.apply {
            layoutParams.width = screenWidth - 184f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = threeAdapter
        }

        oneAdapter.clickBlock = { entity, position ->
            binding.libFrameworkViewCategoryOne.post {
                binding.libFrameworkViewCategoryOne.smoothScrollToPosition(position)
            }
            binding.libFrameworkViewCategoryThree.visibility = View.GONE
            if (entity.childNodes.size <= 0) {
                clickItem(entity.categoryName, entity)
                binding.libFrameworkViewCategoryTwo.visibility = View.GONE
            } else {
                binding.libFrameworkViewCategoryTwo.visibility = View.VISIBLE
                binding.libFrameworkViewCategoryTwo.post {
                    twoAdapter.insertData(entity.childNodes, levelIndex2)
                    levelIndex2 = -1
                }
            }
        }
        twoAdapter.clickBlock = { entity, position ->
            binding.libFrameworkViewCategoryTwo.post {
                binding.libFrameworkViewCategoryTwo.smoothScrollToPosition(position)
            }
            if (entity.childNodes.size <= 0) {
                clickItem(
                    "${oneAdapter.getSelectData().categoryName}/${entity.categoryName}",
                    entity
                )
                binding.libFrameworkViewCategoryThree.post {
                    binding.libFrameworkViewCategoryThree.visibility = View.GONE
                }
            } else {
                binding.libFrameworkViewCategoryThree.visibility = View.VISIBLE
                binding.libFrameworkViewCategoryThree.post {
                    threeAdapter.insertData(entity.childNodes, levelIndex3)
                    levelIndex3 = -1
                }
            }
        }
        threeAdapter.clickBlock = { entity, position ->
            binding.libFrameworkViewCategoryThree.post {
                binding.libFrameworkViewCategoryThree.smoothScrollToPosition(position)
            }
            clickItem(
                "${oneAdapter.getSelectData().categoryName}/" +
                        "${twoAdapter.getSelectData().categoryName}/${entity.categoryName}",
                entity
            )
        }
        binding.libFrameworkSizerListTvCol.setOnClickListener {
            collapsing(!binding.libFrameworkSizerListTvCol.isSelected)
        }
        binding.libFrameworkSizerListTvCol.isSelected = true
    }

    fun insertData(data: MutableList<ArticleBooksCategoryInfo>, chooseCode: String): ArticleBooksCategoryInfo? {
        var firstEntity: ArticleBooksCategoryInfo? = null
        data.forEachIndexed { index1, data1 ->
            if (data1.childNodes.size > 0) {
                // 后端不返回全部选项,由前端构造上一级树的全部选项
                data1.childNodes.add(0, ArticleBooksCategoryInfo(categoryId = data1.categoryId, categoryName = "全部"))
            }
            if (data1.categoryId.toString() == chooseCode) {
                // 传进来的code为一级树
                levelIndex1 = index1
                firstEntity = data1
            }
            data1.childNodes.forEachIndexed { index2, data2 ->
                if (data2.childNodes.size > 0) {
                    // 后端不返回全部选项,由前端构造上一级树的全部选项
                    data2.childNodes.add(0, ArticleBooksCategoryInfo(categoryId = data2.categoryId, categoryName = "全部"))
                }
                if (data2.categoryId.toString() == chooseCode) {
                    // 传进来的code为二级树
                    levelIndex2 = index2
                    levelIndex1 = index1
                    firstEntity = data1
                }
                data2.childNodes.forEachIndexed { index3, data3 ->
                    if (data3.categoryId.toString() == chooseCode) {
                        levelIndex3 = index3
                        levelIndex2 = index2
                        levelIndex1 = index1
                        firstEntity = data1
                    }
                }
            }
        }
        oneAdapter.insertData(data, levelIndex1)
        return firstEntity
    }

    private fun clickItem(name: String, entity: ArticleBooksCategoryInfo) {
        sizerClickBlock?.invoke(entity, oneAdapter.getSelectData())
        binding.libFrameworkSizerListTvChoose.text = name
    }

    fun collapsing(isOpen: Boolean) {
        if (binding.libFrameworkSizerListTvCol.isSelected) {
            if (isOpen) return
        } else {
            if (!isOpen) return
        }
        if (isOpen) showSelector()
        else hideSelector(true)
    }

    @SuppressLint("ObjectAnimatorBinding")
    fun showSelector() {
        binding.libFrameworkSizerListTvCol.isSelected = true
        binding.libFrameworkSizerListTvCol.text = "收起"
        mViewObj = ViewObj(this, layoutParams as MarginLayoutParams)
        animatorSet?.cancel()
        visibility = View.VISIBLE
        animatorSet = AnimatorSet()
        val animator = ObjectAnimator.ofObject(
            mViewObj,
            "height", IntEvaluator(), 31f.roundPx(), 280f.roundPx()
        )
        animatorSet?.play(animator)
        animatorSet?.interpolator = LinearInterpolator()
        animatorSet?.duration = 200L
        animatorSet?.start()
    }

    @SuppressLint("ObjectAnimatorBinding")
    fun hideSelector(isAnim: Boolean) {
        binding.libFrameworkSizerListTvCol.isSelected = false
        binding.libFrameworkSizerListTvCol.text = "展开"
        mViewObj = ViewObj(this, layoutParams as MarginLayoutParams)
        animatorSet?.cancel()
        animatorSet = AnimatorSet()
        val animator = ObjectAnimator.ofObject(
            mViewObj,
            "height", IntEvaluator(), 280f.roundPx(), 31f.roundPx()
        )
        animatorSet?.play(animator)
        animatorSet?.interpolator = LinearInterpolator()
        animatorSet?.duration = if (isAnim) 200L else 31L
        animatorSet?.start()
    }
}