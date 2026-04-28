package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mirror.fragment.WinWillIndexFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorAdapterWinWillFeatureBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class WinWillFeatureAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    private val arrayList: MutableList<WinWillIndexFragment.FeatureDataBean> = mutableListOf()

    var stationCode: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterWinWillFeatureBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val featureBean = arrayList[position]
        if (holder is Holder) {
            featureBean.list?.let {
                when (it.size) {
                    1 -> {
                        holder.binding.container1.visibility = View.VISIBLE
                        holder.binding.container2.visibility = View.GONE
                        holder.binding.container3.visibility = View.GONE
                        setContainer1(holder.binding, it[0], position, featureBean)
                    }

                    2 -> {
                        holder.binding.container1.visibility = View.VISIBLE
                        holder.binding.container2.visibility = View.VISIBLE
                        holder.binding.container3.visibility = View.GONE
                        setContainer1(holder.binding, it[0], position, featureBean)
                        setContainer2(holder.binding, it[1], position, featureBean)
                    }

                    3 -> {
                        holder.binding.container1.visibility = View.VISIBLE
                        holder.binding.container2.visibility = View.VISIBLE
                        holder.binding.container3.visibility = View.VISIBLE
                        setContainer1(holder.binding, it[0], position, featureBean)
                        setContainer2(holder.binding, it[1], position, featureBean)
                        setContainer3(holder.binding, it[2], position, featureBean)
                    }

                    else -> {
                        holder.binding.container1.visibility = View.GONE
                        holder.binding.container2.visibility = View.GONE
                        holder.binding.container3.visibility = View.GONE
                    }
                }
            }
            holder.binding.libMirrorWinWillFeatureTitle.text = featureBean.title
            holder.binding.viewBg.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillFeature)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "0")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, featureBean.title)
                    .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, featureBean.refCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                    .navigation()
            }
            holder.binding.libMirrorWinWillFeatureMore.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillFeature)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "0")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, featureBean.title)
                    .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, featureBean.refCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                    .navigation()
            }
        }
    }

    private fun setContainer1(binding: LibMirrorAdapterWinWillFeatureBinding, data: GoodsEntity, position: Int, featureBean: WinWillIndexFragment.FeatureDataBean) {
        binding.imageView1.setImageUrl(data.appImgUrl, R.mipmap.lib_framework_new_book_pld, 1)
        val authorNames = data.authorAdapter.appendAuthorName()
        binding.textBrief1.text = if (authorNames.isEmpty()) {
            binding.textBrief1.visibility = View.GONE
            ""
        } else {
            binding.textBrief1.visibility = View.VISIBLE
            authorNames
        }
        binding.textName1.text = data.appShowName
        binding.container1.setRepeatClickListener {
            clickItem(data)
            clickGoodsItemStatistics(0, data, position, featureBean)
        }
    }

    private fun setContainer2(binding: LibMirrorAdapterWinWillFeatureBinding, data: GoodsEntity, position: Int, featureBean: WinWillIndexFragment.FeatureDataBean) {
        binding.imageView2.setImageUrl(data.appImgUrl, R.mipmap.lib_framework_new_book_pld, 1)
        val authorNames = data.authorAdapter.appendAuthorName()
        binding.textBrief2.text = if (authorNames.isEmpty()) {
            binding.textBrief2.visibility = View.GONE
            ""
        } else {
            binding.textBrief2.visibility = View.VISIBLE
            authorNames
        }
        binding.textName2.text = data.appShowName
        binding.container2.setRepeatClickListener {
            clickItem(data)
            clickGoodsItemStatistics(1, data, position, featureBean)
        }
    }

    private fun setContainer3(binding: LibMirrorAdapterWinWillFeatureBinding, data: GoodsEntity, position: Int, featureBean: WinWillIndexFragment.FeatureDataBean) {
        binding.imageView3.setImageUrl(data.appImgUrl, R.mipmap.lib_framework_new_book_pld, 1)
        val authorNames = data.authorAdapter.appendAuthorName()
        binding.textBrief3.text = if (authorNames.isEmpty()) {
            binding.textBrief3.visibility = View.GONE
            ""
        } else {
            binding.textBrief3.visibility = View.VISIBLE
            authorNames
        }
        binding.textName3.text = data.appShowName
        binding.container3.setRepeatClickListener {
            clickItem(data)
            clickGoodsItemStatistics(2, data, position, featureBean)
        }
    }

    private fun clickGoodsItemStatistics(goodsPosition: Int, goodsEntity: GoodsEntity, position: Int, featureBean: WinWillIndexFragment.FeatureDataBean) {

    }

    private fun clickItem(data: GoodsEntity) {
        jumpGoodsDetails(
            spuCode = data.spuCode,
            storeCode = stationCode,
            sourceFrom = sourceName,
            isGift = 1 == data.openSearch
        )
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<WinWillIndexFragment.FeatureDataBean>) {
        this.arrayList.also { it.clear() }.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMirrorAdapterWinWillFeatureBinding) : RecyclerView.ViewHolder(binding.root)
}