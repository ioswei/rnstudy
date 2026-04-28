package com.sisyphe.read.adapter

import android.annotation.SuppressLint
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.ShoppingCartImageView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookAdapterItemBinding
import com.sisyphe.read.utils.ColorUtils
import com.sisyphe.read.view.NewBookTabView
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

/**
 * 新书速递适配器
 */
class NewBookWaterfallAdapter @Inject constructor(
    private val pageTabPositionVal: Int, private val addCartBlock: ((GoodsEntity) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    var sourceName: String = "新品速递"

    private val mItems = mutableListOf<GoodsEntity>()

    private var currentCategoryCode = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibReadActivityFocusNewBookAdapterItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        if (holder is ViewHolder) {
            val item = mItems[position]

            val ivProductCover = holder.binding.libReadActivityFocusNewBookAdapterItemProductCover
            val ivProductCulturalCover =
                holder.binding.libReadActivityFocusNewBookAdapterItemCulturalProductCover

            ivProductCover.visibility = View.GONE
            ivProductCulturalCover.visibility =
                View.GONE
            if (pageTabPositionVal == NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position) {
                ivProductCulturalCover.visibility = View.VISIBLE

                ivProductCulturalCover.loadSrcImage(
                    url = item.appImgUrl,
                    placeResource = com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two,
                    errorResource = com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two
                )
            } else {
                ivProductCover.visibility = View.VISIBLE
            }
            ivProductCover.apply {
                val params = (layoutParams as LayoutParams)
                when (pageTabPositionVal) {

                    NewBookTabView.NewBookTab.NEWBOOK_CHILD.position -> {
                        setWeight(widthWeight = 109.px(), heightWeight = 129.px())
                        setShadow(
                            cornerRadius = null,
                            shadowLimit = null,
                            shadowColor = null,
                            shadowOffX = 3.px(),
                            shadowOffY = 3.px(),
                            showTopShadow = false
                        )
                        setShadowCoverRadius(8.px())
                        setBookCoverRadius(8.px())
                        params.setMargins(0, 12.roundPx(), 0, 12.roundPx())
                    }

                    else -> {
                        setWeight(widthWeight = 92.px(), heightWeight = 138.px())
                        setShadow(
                            cornerRadius = null,
                            shadowLimit = null,
                            shadowColor = null,
                            shadowOffX = 3.px(),
                            shadowOffY = 3.px(),
                            showTopShadow = false
                        )
                        params.setMargins(0, 12.roundPx(), 0, 12.roundPx())
                    }
                }
            }

            //处理分类标签
            if (currentCategoryCode == "") {
                holder.binding.libReadActivityFocusNewBookAdapterItemMark.apply {
                    visibility = if (pageTabPositionVal == NewBookTabView.NewBookTab.NEWBOOK_BOOK.position) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }

                val categoryList = item.frontCategory
                if (categoryList.isNotEmpty()) {
                    if (categoryList.firstOrNull {
                            it.categoryCode.uppercase(
                                Locale.CHINA
                            ).startsWith("HDQB0101")
                        } != null) {
                        //儿童（以HDQB0101开头的为：童心宇宙）-仅限问闻
                        holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                            R.mipmap.lib_read_ic_store_category_child
                        )
                    } else {
                        val marketCategoryEntity = categoryList.firstOrNull {
                            !it.categoryCode.uppercase(
                                Locale.CHINA
                            ).startsWith("HDQ")
                        }
                        if (null != marketCategoryEntity) {
                            when (marketCategoryEntity.categoryCode.substring(0 until 2)) {
                                //少儿（以A1开头的为：童心宇宙）-仅限标准店
                                "A1" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_child
                                    )
                                }

                                "A2" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_literature
                                    )
                                }

                                "A3" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_life
                                    )
                                }

                                "A4" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_art
                                    )

                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.apply {
                                        (layoutParams as LayoutParams).leftMargin =
                                            (-2.8).roundPx()
                                    }
                                }

                                "A5" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_design
                                    )
                                }

                                "A6" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_society
                                    )
                                }

                                "A7" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_technology
                                    )
                                }

                                "A8" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_economy
                                    )
                                }

                                "A9" -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_soul
                                    )
                                }

                                "BR", "WW" -> {
                                    //不二生活
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_cultural
                                    )
                                }

                                "B6" -> {
                                    //漫画
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.setImageResource(
                                        R.mipmap.lib_read_ic_store_category_comic
                                    )
                                }

                                else -> {
                                    holder.binding.libReadActivityFocusNewBookAdapterItemMark.visibility =
                                        View.GONE
                                }
                            }
                        }
                    }
                }
            } else {
                holder.binding.libReadActivityFocusNewBookAdapterItemMark.visibility = View.GONE
            }

            val imageUrl = item.appImgUrl
            val spuType = if (pageTabPositionVal == NewBookTabView.NewBookTab.NEWBOOK_CHILD.position) {
                4
            } else {
                item.spuType //0书1非书
            }

            val tag = if (ivProductCover.tag == null) "" else (ivProductCover.tag as String)
            if (tag != imageUrl || imageUrl == "") {
                ivProductCover.tag = imageUrl
                //设置图片
                ivProductCover.setImageUrl(
                    url = imageUrl,
                    local = null,
                    spuType = spuType,
                    from = when (pageTabPositionVal) {
                        NewBookTabView.NewBookTab.NEWBOOK_CHILD.position -> {
                            4
                        }

                        NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position -> {
                            3
                        }

                        else -> {
                            1
                        }
                    }
                )
            }

            launch(Dispatchers.IO) {
                //通过封面吸取主题色（用于内容背景和背景框）
                val colorRid = imageUrl.let { url -> ColorUtils.getCoverImageColor(url = url) }
                withContext(Dispatchers.Main) {
                    holder.binding.libReadActivityFocusNewBookAdapterItemProductCoverBg.apply {
                        setBackgroundResource(colorRid)
                    }
                }
            }
            ivProductCover.setShowPresale(false)

            holder.binding.libReadActivityFocusNewBookAdapterItemProductContentSmall.apply {
                isShowNewTime(true)
                isShowAddCart(true)
                isShowPresace(true)
                isShowCulturePriceInterval(pageTabPositionVal == NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position)
                setMaxLines2Title(2)
                setShoppingCartSize(ShoppingCartImageView.ParamsType.SIZE_MEDIUM)
                setTitleSize(unit = TypedValue.COMPLEX_UNIT_DIP, size = 12f)
                update(goodsEntity = item) { _, _ ->
                    addCartBlock?.invoke(item)
                }
            }

            jumpPage(holder = holder, item = item)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setCurrentCategoryCode(categoryCode: String) {
        currentCategoryCode = categoryCode
    }

    private fun jumpPage(holder: ViewHolder, item: GoodsEntity) {
        val spuCode = item.spuCode
        holder.binding.root.setOnClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                sourceFrom = sourceName,
                isGift = 1 == item.openSearch
            )
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<GoodsEntity>?) {
        if (items != null) {
            mItems.clear()
            mItems.addAll(items)
            notifyDataSetChanged()
        }
    }

    fun addData(list: MutableList<GoodsEntity>) {
        mItems.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: LibReadActivityFocusNewBookAdapterItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}