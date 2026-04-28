package com.sisyphe.market.activity.view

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
import com.sisyphe.gaea.pojo.topic.TopicMainEntity
import com.sisyphe.market.activity.adapter.TopicListCateAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutTopicSelectorBinding
import com.sisyphe.toolkit.roundPx

/**
 * 主题列表-主题筛选框
 */
class TopicSelectorView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    private var binding = LibMarketLayoutTopicSelectorBinding.inflate(LayoutInflater.from(context), this, true)
    private var animatorSet: AnimatorSet? = null
    private var mViewObj: ViewObj? = null
    var topicClickBlock: ((name: String, code: String) -> Unit)? = null

    private val oneAdapter by lazy { TopicListCateAdapter(false) }
    private val twoAdapter by lazy { TopicListCateAdapter(false) }
    private val threeAdapter by lazy { TopicListCateAdapter(true) }
    private var levelIndex1 = -1
    private var levelIndex2 = -1
    private var levelIndex3 = -1

    init {
        binding.libMarketViewCategoryOne.apply {
            layoutParams.width = 92f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = oneAdapter
        }
        binding.libMarketViewCategoryTwo.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = twoAdapter
        }
        binding.libMarketViewCategoryThree.apply {
            layoutParams.width = screenWidth - 184f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = threeAdapter
        }

        oneAdapter.clickBlock = { entity, position ->
            binding.libMarketViewCategoryOne.post {
                binding.libMarketViewCategoryOne.smoothScrollToPosition(position)
            }
            binding.libMarketViewCategoryThree.visibility = View.GONE
            if (entity.children.size <= 0) {
                topicClickBlock?.invoke(entity.categoryName, entity.categoryCode)
                binding.libMarketViewCategoryTwo.visibility = View.GONE
            } else {
                binding.libMarketViewCategoryTwo.visibility = View.VISIBLE
                binding.libMarketViewCategoryTwo.post {
                    twoAdapter.insertData(entity.children, levelIndex2)
                    levelIndex2 = -1
                }
            }
        }
        twoAdapter.clickBlock = { entity, position ->
            binding.libMarketViewCategoryTwo.post {
                binding.libMarketViewCategoryTwo.smoothScrollToPosition(position)
            }
            if (entity.children.size <= 0) {
                topicClickBlock?.invoke(
                    "${oneAdapter.getSelectData().categoryName}/${entity.categoryName}",
                    entity.categoryCode
                )
                binding.libMarketViewCategoryThree.post {
                    binding.libMarketViewCategoryThree.visibility = View.GONE
                }
            } else {
                binding.libMarketViewCategoryThree.visibility = View.VISIBLE
                binding.libMarketViewCategoryThree.post {
                    threeAdapter.insertData(entity.children, levelIndex3)
                    levelIndex3 = -1
                }
            }
        }
        threeAdapter.clickBlock = { entity, position ->
            binding.libMarketViewCategoryThree.post {
                binding.libMarketViewCategoryThree.smoothScrollToPosition(position)
            }
            topicClickBlock?.invoke(
                "${oneAdapter.getSelectData().categoryName}/" +
                        "${twoAdapter.getSelectData().categoryName}/${entity.categoryName}",
                entity.categoryCode
            )
        }
    }

    fun insertData(data: MutableList<TopicMainEntity>, chooseCode: String) {
        data.forEachIndexed { index1, data1 ->
            if (data1.children.size > 0) {
                // 后端不返回全部选项,由前端构造上一级树的全部选项
                data1.children.add(0, TopicMainEntity(categoryCode = data1.categoryCode, categoryName = "全部"))
            }
            if (data1.categoryCode == chooseCode) {
                // 传进来的code为一级树
                levelIndex1 = index1
            }
            data1.children.forEachIndexed { index2, data2 ->
                if (data2.children.size > 0) {
                    // 后端不返回全部选项,由前端构造上一级树的全部选项
                    data2.children.add(0, TopicMainEntity(categoryCode = data2.categoryCode, categoryName = "全部"))
                }
                if (data2.categoryCode == chooseCode) {
                    // 传进来的code为二级树
                    levelIndex2 = index2
                    levelIndex1 = index1
                }
                data2.children.forEachIndexed { index3, data3 ->
                    if (data3.categoryCode == chooseCode) {
                        levelIndex3 = index3
                        levelIndex2 = index2
                        levelIndex1 = index1
                    }
                }
            }
        }
        oneAdapter.insertData(data, levelIndex1)
    }

    @SuppressLint("ObjectAnimatorBinding")
    fun showSelector() {
        mViewObj = ViewObj(this, layoutParams as MarginLayoutParams)
        animatorSet?.cancel()
        visibility = View.VISIBLE
        animatorSet = AnimatorSet()
        val animator = ObjectAnimator.ofObject(
            mViewObj,
            "height", IntEvaluator(), 1, 250f.roundPx()
        )
        animatorSet?.play(animator)
        animatorSet?.interpolator = LinearInterpolator()
        animatorSet?.duration = 200L
        animatorSet?.start()
    }

    @SuppressLint("ObjectAnimatorBinding")
    fun hideSelector(isAnim: Boolean) {
        mViewObj = ViewObj(this, layoutParams as MarginLayoutParams)
        animatorSet?.cancel()
        animatorSet = AnimatorSet()
        val animator = ObjectAnimator.ofObject(
            mViewObj,
            "height", IntEvaluator(), 250f.roundPx(), 1
        )
        animatorSet?.play(animator)
        animatorSet?.interpolator = LinearInterpolator()
        animatorSet?.duration = if (isAnim) 200L else 30L
        animatorSet?.start()
    }
}