package com.sisyphe.framework

import android.os.Parcelable
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.template.IProvider
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.response.CityListResponse
import kotlinx.parcelize.Parcelize

/**
 * 显示镜像店dialog
 */
interface IMirrorDialogGlue : IProvider {

    fun glue(dialogType: DialogType, fm: FragmentManager, configBean: ConfigBean? = null, blockBean: BlockBean? = null)

    /**
     * dialog类型
     */
    enum class DialogType {
        /**
         * 选择门店
         */
        SELECT_STORE,

        /**
         * 门店找书
         */
        STORE_SELECT_BOOK,
    }

    /**
     * 传参
     */
    @Parcelize
    data class SaveBean(
        /**
         * 店铺信息
         */
        var storeInfoEntity: StoreInfoEntity? = null,
        /**
         * 进入类型 1-镜像店 2-门店搜索 3-首页
         */
        var comeFromInfo: Int? = null,
    ) : Parcelable

    /**
     * 传参
     */
    @Parcelize
    data class ConfigBean(
        /**
         * 店铺信息
         */
        var storeInfoEntity: StoreInfoEntity? = null,
        /**
         * 城市信息
         */
        var cityBean: CityListResponse.CityBean? = null,
        /**
         * 进入类型： 1 镜像店； 2 门店搜索； 3 首页； 4 地图内页； 5 只获取选择城市； 6 获取门店
         */
        var comeFromInfo: Int? = null,
        /**
         * js页面传递过来的数据信息
         */
        var jsData: String? = ""
    ) : Parcelable

    class BlockBean(
        /**
         * 回调
         */
        val storeCallback: (BackBean) -> Unit = {},
        /**
         * 回调
         */
        var cityCallback: (ConfigBean) -> Unit = {},
    )

    /**
     * 回调
     */
    @Parcelize
    data class BackBean(
        /**
         * 店铺信息
         */
        val storeInfoEntity: StoreInfoEntity? = null,
        /**
         * 关闭
         */
        val isDismiss: Boolean? = null,
    ) : Parcelable


}