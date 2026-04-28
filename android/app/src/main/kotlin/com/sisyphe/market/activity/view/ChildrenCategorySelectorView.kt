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
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.gaea.entity.childrens.ThemeSubTag2ChildrenCategoryEntity
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeTagRequest
import com.sisyphe.market.activity.adapter.ChildrenCategorySelectorItemAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutChildrenCategorySelectorBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 少儿馆分类商品内部-分类筛选框
 */
@AndroidEntryPoint
class ChildrenCategorySelectorView(context: Context, attrs: AttributeSet?) :
    ConstraintLayout(context, attrs), CoroutineScope by MainScope(),
    ViewModelAccessor by ViewModelInjector(context) {
    private var binding = LibMarketLayoutChildrenCategorySelectorBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )
    private var animatorSet: AnimatorSet? = null
    private var mViewObj: ViewObj? = null
    var topicClickBlock: ((name: String, code: String) -> Unit)? = null

    //数据展示适配器
    private val oneAdapter by lazy { ChildrenCategorySelectorItemAdapter(false, isTopCategory = true) }
    private val twoAdapter by lazy { ChildrenCategorySelectorItemAdapter(false, isTopCategory = false) }
    private val threeAdapter by lazy { ChildrenCategorySelectorItemAdapter(false, isTopCategory = false) }

    //保存当前选中数据对象
    private var currentAgeTagCode: String? = null
    private var currentThemeCategoryBean: ThemeCategory2ChildrenCategoryEntity? = null
    private var currentThemeSubCategoryBean: ThemeCategory2ChildrenCategoryEntity? = null
    private var currentThemeSubCategoryTagBean: ThemeSubTag2ChildrenCategoryEntity? = null

    init {
        binding.libMarketLayoutChildrenCategorySelectorCategoryOne.apply {
            layoutParams.width = 92f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = oneAdapter
        }
        binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = twoAdapter
        }
        binding.libMarketLayoutChildrenCategorySelectorCategoryThree.apply {
            layoutParams.width = screenWidth - 184f.roundPx()
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = threeAdapter
        }

        //一级分类选择回调
        oneAdapter.clickBlock = { entity, position, _ ->
            currentThemeCategoryBean = entity as ThemeCategory2ChildrenCategoryEntity
            binding.libMarketLayoutChildrenCategorySelectorCategoryOne.post {
                binding.libMarketLayoutChildrenCategorySelectorCategoryOne.smoothScrollToPosition(
                    position
                )
            }
            binding.libMarketLayoutChildrenCategorySelectorCategoryThree.visibility = View.GONE

            //选择后请求二级数据
            getThemeSubCategoryTag(entity = currentThemeCategoryBean, ageTagCode = currentAgeTagCode ?: "", themeCategoryCode = currentThemeCategoryBean?.categoryCode ?: "")
        }
        //二级分类选择回调
        twoAdapter.clickBlock = { entity, position, _ ->
            currentThemeSubCategoryBean = entity as ThemeCategory2ChildrenCategoryEntity
            binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.post {
                binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.smoothScrollToPosition(
                    position
                )
            }
            if ((currentThemeSubCategoryBean?.tags?.size ?: 0) <= 0) {
                topicClickBlock?.invoke(
                    "${currentThemeCategoryBean?.categoryName}/${entity.categoryName}",
                    entity.categoryCode
                )
                binding.libMarketLayoutChildrenCategorySelectorCategoryThree.post {
                    binding.libMarketLayoutChildrenCategorySelectorCategoryThree.visibility =
                        View.GONE
                }
            } else {
                binding.libMarketLayoutChildrenCategorySelectorCategoryThree.visibility =
                    View.VISIBLE
                binding.libMarketLayoutChildrenCategorySelectorCategoryThree.post {
                    threeAdapter.insertData2Tag(entity.tags, position)
                }
            }
        }
        threeAdapter.clickBlock = { entity, position, subCategoryIndex ->
            currentThemeSubCategoryTagBean = entity as ThemeSubTag2ChildrenCategoryEntity
            binding.libMarketLayoutChildrenCategorySelectorCategoryThree.post {
                binding.libMarketLayoutChildrenCategorySelectorCategoryThree.smoothScrollToPosition(
                    position
                )
            }
            topicClickBlock?.invoke(
                "${currentThemeCategoryBean?.categoryName}/" +
                        "${currentThemeSubCategoryBean?.categoryName}/${entity.tagName}",
                entity.tagCode
            )
            //选中重置二级标签下之前选中的状态值
            twoAdapter.resetAppointSubCategorySelected(index = subCategoryIndex)
        }
    }

    fun insertData(ageTagCode: String, themeCategoryBeans: MutableList<ThemeCategory2ChildrenCategoryEntity>, themeCategoryTagBeans: MutableList<ThemeCategory2ChildrenCategoryEntity>) {
        //当前年龄
        currentAgeTagCode = ageTagCode
        //当前一级分类
        themeCategoryBeans.forEachIndexed { index, themeCategoryBean ->
            if (themeCategoryBean.isSelect) {
                currentThemeCategoryBean = themeCategoryBean
                binding.libMarketLayoutChildrenCategorySelectorCategoryOne.post {
                    binding.libMarketLayoutChildrenCategorySelectorCategoryOne.smoothScrollToPosition(
                        index
                    )
                }
            }
        }

        oneAdapter.insertData2Category(themeCategoryBeans)

        themeCategoryTagBeans.let { subCategoryBeans ->
            var subCategoryTags = mutableListOf<ThemeSubTag2ChildrenCategoryEntity>()
            var position = -1
            subCategoryBeans.forEachIndexed { subCategoryIndex, subCategory ->
                if (subCategory.isSelect) {
                    //当前二级分类
                    binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.post {
                        binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.smoothScrollToPosition(
                            subCategoryIndex
                        )
                    }
                    binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.visibility =
                        View.VISIBLE

                    position = subCategoryIndex
                    currentThemeSubCategoryBean = subCategory
                    subCategoryTags = subCategory.tags
                    subCategoryTags.forEachIndexed { tagIndex, subCategoryTag ->
                        if (subCategoryTag.isSelect) {
                            //当前三级分类
                            binding.libMarketLayoutChildrenCategorySelectorCategoryThree.post {
                                binding.libMarketLayoutChildrenCategorySelectorCategoryThree.smoothScrollToPosition(
                                    tagIndex
                                )
                            }
                            binding.libMarketLayoutChildrenCategorySelectorCategoryThree.visibility =
                                View.VISIBLE

                            currentThemeSubCategoryTagBean = subCategoryTag
                        }
                    }
                }
            }
            twoAdapter.insertData2Category(subCategoryBeans)
            threeAdapter.insertData2Tag(subCategoryTags, position)
        }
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

    /**
     * 获取分类标签（二级、三级）
     */
    private fun getThemeSubCategoryTag(
        entity: ThemeCategory2ChildrenCategoryEntity?,
        ageTagCode: String,
        themeCategoryCode: String
    ) {
        childrenHallViewModel.getChildrenCategoryThemeTag(
            ChildrenCategoryThemeTagRequest(
                ageTagCode = ageTagCode,
                childTopicCategoryCode = themeCategoryCode
            )
        ).observe(activity) { response ->
            val themeCategoryBeans = response.response?.data ?: mutableListOf()

            binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.visibility = View.VISIBLE
            binding.libMarketLayoutChildrenCategorySelectorCategoryTwo.post {
                dealAddAllItemData(themeCategoryBeans, themeCategoryCode)
                twoAdapter.insertData2Category(themeCategoryBeans)
            }
        }
    }

    /**
     * 处理每个大分类中添加全部item
     */
    private fun dealAddAllItemData(themeSubCategoryBeans: MutableList<ThemeCategory2ChildrenCategoryEntity>, themeCategoryCode: String) {

        themeSubCategoryBeans.forEach { themeSubCategory ->
            //添加上级数据
            themeSubCategory.tags.add(0, ThemeSubTag2ChildrenCategoryEntity(tagCode = themeSubCategory.categoryCode, tagName = "全部"))
        }
        //添加上级数据
        themeSubCategoryBeans.add(0, ThemeCategory2ChildrenCategoryEntity(categoryCode = themeCategoryCode, categoryName = "全部"))
    }
}