package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.XBannerConverter
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.toMoneyFormattedString
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralDetailItemEmptyBinding
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralDetailItemHeadBinding
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralDetailItemIntroduceBinding

/**
 * 积分兑换实物详情
 */
class PersonalIntegralDetailAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList: MutableList<Any> = mutableListOf()
    private var context: Context? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val holder = when (viewType) {
            AdapterType.HEAD._id -> {
                val itemBinding = LibUserAdapterPersonalIntegralDetailItemHeadBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                HeaderViewHolder(itemBinding)
            }

            AdapterType.ENTITY_INTRODUCE_TEXT._id -> {
                val itemBinding =
                    LibUserAdapterPersonalIntegralDetailItemIntroduceBinding.inflate(
                        LayoutInflater.from(parent.context), parent, false
                    )
                IntroduceViewHolder(itemBinding)
            }

            AdapterType.ENTITY_INTRODUCE_IMAGE._id -> {
                val itemBinding =
                    LibUserAdapterPersonalIntegralDetailItemIntroduceBinding.inflate(
                        LayoutInflater.from(parent.context), parent, false
                    )
                IntroduceViewHolder(itemBinding)
            }

            else -> {
                val itemBinding = LibUserAdapterPersonalIntegralDetailItemEmptyBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                IntroduceEmptyViewHolder(itemBinding)
            }
        }
        return holder
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                //头部banner
                val bannerEntity = if (arrayList[position] is IntegralProductBannerEntity) {
                    arrayList[position] as IntegralProductBannerEntity
                } else {
                    null
                }
                val productName = bannerEntity?.productName
                val bannerInfos = bannerEntity?.banners
                //无banner展示占位
                if (bannerInfos.isNullOrEmpty()) {
                    holder.binding.libUserPersonalIntegralDetailHeadPlaceholder.visibility =
                        View.VISIBLE
                } else {
                    holder.binding.libUserPersonalIntegralDetailHeadPlaceholder.visibility =
                        View.GONE
                }
                //大于一张支持手动无限循环，否则禁用无限循环
                if ((bannerInfos?.size ?: 0) > 1) {
                    holder.binding.libUserPersonalIntegralDetailHeadXbanner.setHandLoop(true)
                } else {
                    holder.binding.libUserPersonalIntegralDetailHeadXbanner.setHandLoop(false)
                }
                bannerInfos?.let {
                    holder.binding.libUserPersonalIntegralDetailHeadXbanner.setBannerData(
                        it
                    )
                }
                holder.binding.libUserPersonalIntegralDetailHeadXbanner.loadImage { _, model, view, _ ->
                    val imageUrl = (model as XBannerConverter.BannerInfo).xBannerUrl
                    val imageView = view as ImageView
                    imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                    imageView.loadSrcImage(
                        url = imageUrl,
                        placeResource = R.mipmap.lib_framework_square_placeholder,
                        errorResource = R.mipmap.lib_framework_square_placeholder,
                    )
                }
                holder.binding.libUserPersonalIntegralDetailHeadIntegral.text = String.format("%s积分", bannerEntity?.intergral?.toMoneyFormattedString())

                //加载名称
                holder.binding.libUserPersonalIntegralDetailHeadName.text = productName
            }

            is IntroduceViewHolder -> {
                //礼品介绍，虚拟、实物
                holder.binding.libUserPersonalIntegralEntityDetailIntroduceText.visibility = View.GONE
                holder.binding.libUserPersonalIntegralEntityDetailIntroduceImage.visibility = View.GONE
                val introduceBean = arrayList[position]
                if (introduceBean is IntegralProductTextEntity) {
                    //文案
                    holder.binding.libUserPersonalIntegralEntityDetailIntroduceText.visibility = View.VISIBLE

                    holder.binding.libUserPersonalIntegralEntityDetailIntroduceText.text = introduceBean.desc
                } else if (introduceBean is IntegralProductImageEntity) {
                    //图片
                    holder.binding.libUserPersonalIntegralEntityDetailIntroduceImage.visibility = View.VISIBLE
                    //这里是长度，用之前的压缩规则会有问题，暂时不压缩
                    context?.let {
                        Glide.with(it).asDrawable()
                            .load(introduceBean.url)
                            .into(object : CustomTarget<Drawable>() {
                                override fun onResourceReady(resource: Drawable, transition: com.bumptech.glide.request.transition.Transition<in Drawable>?) {
                                    var height = resource.intrinsicHeight
                                    var width = resource.intrinsicWidth
                                    var screenW = screenWidth
                                    var viewHeight = screenW * height / width
                                    holder.binding.libUserPersonalIntegralEntityDetailIntroduceImage.apply {
                                        // 进行设置
                                        layoutParams.width = screenW
                                        layoutParams.height = viewHeight
                                        requestLayout()
                                    }
                                    holder.binding.libUserPersonalIntegralEntityDetailIntroduceImage.setImageDrawable(resource)
                                }

                                override fun onLoadCleared(placeholder: Drawable?) {
                                }
                            })
                    }
                }
            }

            is IntroduceEmptyViewHolder -> {
                //礼品介绍，空(只做固定显示，数据无需动态设置)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {

        when (arrayList[position]) {
            is IntegralProductBannerEntity -> {
                //商品详情头部banner和名称
                return AdapterType.HEAD._id
            }

            is IntegralProductTextEntity -> {
                //实物介绍,文案
                return AdapterType.ENTITY_INTRODUCE_TEXT._id
            }

            is IntegralProductImageEntity -> {
                //实物介绍,图片
                return AdapterType.ENTITY_INTRODUCE_IMAGE._id
            }

            else -> {
                //空
                return AdapterType.EMPTY._id
            }
        }
    }

    fun clear() {
        arrayList.clear()
    }

    fun addAllData(
        mList: MutableList<Any>
    ) {
        arrayList.addAll(mList)
        if (arrayList.size == 1) {
            //无简介添加空缺省控件占位
            arrayList.add(IntegralProductEmptyEntity())
        }
        this.notifyDataSetChanged()
    }

    /**
     * 商品详情头部banner和名称
     */
    inner class HeaderViewHolder(var binding: LibUserAdapterPersonalIntegralDetailItemHeadBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * 礼品介绍,文案/图片
     */
    inner class IntroduceViewHolder(var binding: LibUserAdapterPersonalIntegralDetailItemIntroduceBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * 礼品介绍,空
     */
    inner class IntroduceEmptyViewHolder(var binding: LibUserAdapterPersonalIntegralDetailItemEmptyBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * 构建banner实体
     */
    class IntegralProductBannerEntity(
        var banners: List<XBannerConverter.BannerInfo>,
        var productName: String,
        var intergral: Double
    )

    /**
     * 构建商品描述，文案
     */
    class IntegralProductTextEntity(
        var desc: String
    )

    /**
     * 构建商品描述，文案
     */
    class IntegralProductImageEntity(
        var url: String
    )

    /**
     * 构建商品描述，空
     */
    class IntegralProductEmptyEntity

    enum class AdapterType(val _id: Int, val _desc: String) {
        EMPTY(_id = -1, _desc = "空"),
        HEAD(_id = 0, _desc = "banner"),
        ENTITY_INTRODUCE_TEXT(_id = 1, _desc = "实物礼包介绍，文案"),
        ENTITY_INTRODUCE_IMAGE(_id = 2, _desc = "实物礼包介绍，图片")
    }

}