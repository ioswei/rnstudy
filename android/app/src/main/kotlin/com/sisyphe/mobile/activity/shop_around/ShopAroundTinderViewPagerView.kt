package com.sisyphe.mobile.activity.shop_around

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager2.widget.ViewPager2
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.ShopAroundRecommendRequest
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse
import com.sisyphe.mobile.activity.shop_around.adapter.ShopAroundTinderAdapter
import com.sisyphe.mobile.activity.shop_around.view.AddYTransformer
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel
import com.sisyphe.mobile.databinding.ActivityShopAroundViewPagerTinderBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * android 仿探探效果
 */
class ShopAroundTinderViewPagerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    val lifecycleScope: CoroutineScope,
    var stationCode: String = "",
    var list: List<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem>,
    var rcmndType: String = "",
    var isDisLike: (isDisLike: Boolean, spuCode: String, rcmndId: String, rcmndReqId: String, spucode: String) -> Unit,
    var isCollect: (isCollect: Boolean, spuCode: String, rcmndId: String, rcmndReqId: String, spucode: String) -> Unit,
    var shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel,
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private lateinit var userAdapter: ShopAroundTinderAdapter
    private var isPreRequestData = false
    private var lastRcmndId: String? = null
    private var lastRcmndReqId: String? = null
    private var hasData: Boolean = true
    private var pageNo = 2

    private var mainBinding: ActivityShopAroundViewPagerTinderBinding =
        ActivityShopAroundViewPagerTinderBinding.inflate(LayoutInflater.from(context), this, true)

    private val localList: ArrayList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem> =
        ArrayList()

    init {
        initView()
    }

    private fun initView() {
        lastRcmndId = shopAroundAiRecommendationViewModel.rcmndId
        lastRcmndReqId = shopAroundAiRecommendationViewModel.rcmndReqId
        userAdapter = ShopAroundTinderAdapter(
            context, stationCode = stationCode,
            lifecycleScope = this.lifecycleScope,
            isDisLike = { dislike, spuCode ->
                isDisLike.invoke(
                    dislike, spuCode,
                    lastRcmndId ?: "", lastRcmndReqId ?: "", spuCode
                )
                if (dislike) {
                    toJumpNextPage()
                }
            },
            isCollect = { collect, spuCode ->
                isCollect.invoke(collect, spuCode, lastRcmndId ?: "", lastRcmndReqId ?: "", spuCode)
            }
        )
        localList.addAll(list)

        //埋点曝光
        val spucodeList = list.map { it.spuCode }
        viewTrack {
            buildJsonObject {
                put("Page", "AI荐书主页")
                put("Component", "AI荐书主页-每页")
                put("pageNo", 1)
                put("rcmndId", lastRcmndId)
                put("rcmndReqId", lastRcmndReqId)
                put("spuCodeList", spucodeList.toString())
            }
        }

        mainBinding.activityShopAroundTinderViewpagerView.offscreenPageLimit = 3
        mainBinding.activityShopAroundTinderViewpagerView.setPageTransformer(AddYTransformer())
        mainBinding.activityShopAroundTinderViewpagerView.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                Log.d("onPageSelected", "position=$position hasData=$hasData")

                if (position == userAdapter.getData().size - 1 && !hasData) {
                    Toast.makeText(context, "已到底～点击【换一批】发现好书！", Toast.LENGTH_SHORT).show()
                }


                if (position == userAdapter.getData().size - 1 && hasData) {
                    Toast.makeText(context, "数据加载中...", Toast.LENGTH_SHORT).show()
                }

                //倒数第5条数据的时候，请求预加载
                if (hasData) {
                    if (position >= userAdapter.getData().size - 4) {
                        Log.d("onPageSelected", "preRequestData position==$position")
                        preRequestData()
                    }
                }


                //显示埋点数据
                if (firstSpuCode == userAdapter.getData()[position].spuCode) {
                    buildJsonObject?.let {
                        firstSpuCode = ""
                        viewTrack { it }
                    }
                }


            }
        })

        mainBinding.activityShopAroundTinderViewpagerView.adapter = userAdapter
        userAdapter.reseatData(list.toMutableList(), lastRcmndId ?: "", lastRcmndReqId ?: "", rcmndType)
    }


    fun resetState() {
        Log.d("onPageSelected", "resetState")
        mainBinding.activityShopAroundTinderViewpagerView.currentItem = 0
        isPreRequestData = false
        hasData = true
    }

    private fun toJumpNextPage() {
        val currentItem = mainBinding.activityShopAroundTinderViewpagerView.currentItem
        if (currentItem < userAdapter.getData().size - 1) {
            mainBinding.activityShopAroundTinderViewpagerView.setCurrentItem(currentItem + 1, true)
        }
    }

    private fun preRequestData() {
        if (!isPreRequestData) {
            isPreRequestData = true
            requestData(pageNo)
            pageNo += 1
        } else {
            Log.d("ShopAroundTinderViewPagerView", "还在请求中,中断此次请求")
        }
    }

    private var firstSpuCode = ""
    private var buildJsonObject: JsonObject? = null
    private fun requestData(pageNo: Int) {
        shopAroundAiRecommendationViewModel.getBookRecommend(
            ShopAroundRecommendRequest(
                stationCode = shopAroundAiRecommendationViewModel.stationCode,
                rcmndId = lastRcmndId,
                rcmndReqId = lastRcmndReqId,
                rcmndType = rcmndType
            )
        ).observeForever {
            it.response?.let { response ->
                isPreRequestData = false
                lastRcmndReqId = response.data.rcmndReqId
                lastRcmndId = response.data.rcmndId
                val list = if (rcmndType == "CHILDREN") {
                    response.data.childrenRcmndResult.rcmndBookList
                } else {
                    response.data.curatedRcmndResult.rcmndBookList
                }

                hasData = if (rcmndType == "CHILDREN") {
                    !response.data.childrenRcmndResult.lastRequest
                } else {
                    !response.data.curatedRcmndResult.lastRequest
                }

                val spucodeList = list.map { it.spuCode }
                if (spucodeList.isNotEmpty()) {
                    firstSpuCode = spucodeList[0]
                    buildJsonObject = buildJsonObject {
                        put("Page", "AI荐书主页")
                        put("Component", "AI荐书主页-每页")
                        put("pageNo", pageNo)
                        put("rcmndId", lastRcmndId)
                        put("rcmndReqId", lastRcmndReqId)
                        put("spuCodeList", spucodeList.toString())
                    }
                }
                userAdapter.insetData(list, lastRcmndId ?: "", lastRcmndReqId ?: "", rcmndType)
            }
        }
    }
}