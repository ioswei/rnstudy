package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.ProductGroupResponse.ProductGroupEntity.ComboProductStatus
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.toolkit.CommonConstant
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class ProductGroupResponse(var data: ArrayList<ProductGroupEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class ProductGroupEntity(
        /**
         * 组合套餐编码
         */
        var comboCode: String = "",
        /**
         * 组合名称
         */
        var comboName: String = "",
        /**
         * 套餐类型（0:商品套餐,1:券包）
         */
        var comboType: Int = 0,
        /**
         * 组合商品总数量
         */
        var comboAmount: Int = 0,
        /**
         * 业务范围： 0 券； 1 图书； 2 轻餐饮； 3 不二； 4混合（套餐）
         */
        var businessScope: Int = 0,
        /**
         * 组合套餐简称
         */
        var comboAbbreviateName: String = "",
        /**
         * 定价
         */
        var comboPrice: Double = 0.0,
        /**
         * 备注
         */
        var memo: String = "",
        /**
         * 商品中心状态（0:正常 1:已停用 2:编辑中 3:待审核 4:审核未通过）
         */
        var comboStatus: Int = 0,
        /**
         * 券包用途
         */
        var comboPurpose: String = "",
        /**
         * 图片地址
         */
        var imgUrl: String = "",
        /**
         * App发布状态（-1：已下架且未上过架 0：已下架且上过架 1.上架中）
         */
        var publishStatus: Int = 1,
        /**
         * 是否预售（0：非预售 1.预售）
         */
        var presaleStatus: Int = 0,
        /**
         * 优惠金额
         */
        var discountAmount: Double = 0.0,
        /**
         * 0 未售罄； 1 已售罄
         */
        var soldOut: Int = 0,
        /**
         * 库存数量
         */
        var stockAmount: Int = 0,
        /**
         * 组合组件列表
         */
        var comboGroupList: ArrayList<ProductGroupComponentEntity> = arrayListOf(),
        /**
         * 组合商品按钮状态
         * （[ComboProductStatus.PRESALE] 预售； [ComboProductStatus.ADD_COMBO] 加入购物车；
         *  [ComboProductStatus.STOCK_NOT_ENOUGH] 库存不足； [ComboProductStatus.ADVANCE_NOT_STARTED] 预售未开始）
         */
        var comboPreSaleControl: ComboProductStatus = ComboProductStatus.ADD_COMBO,
        /**
         * 预售Id
         */
        var presaleId: String = "",

        @Transient
        var productList: ArrayList<ProductGroupGoodsEntity> = arrayListOf(),

        /**
         * 0 组合Item； 1 footItem
         */
        @Transient
        val type: Int = 0,

        @Transient
        var isSelected: Boolean = false,
    ) : Parcelable {

        enum class ComboProductStatus {
            /**
             * 组合预售功能已经下掉了（测试同步），该类型在后端已经没有使用（和后端同事确认过）
             */
            PRESALE,
            ADD_COMBO,
            STOCK_NOT_ENOUGH,
            ADVANCE_NOT_STARTED,
        }

        @Serializable
        @Parcelize
        data class ProductGroupComponentEntity(
            /**
             * 编码
             */
            var comboGroupCode: String = "",
            /**
             * 套餐 Code
             */
            var comboCode: String = "",
            /**
             * 名称
             */
            var comboGroupName: String = "",
            /**
             * 可选数量
             */
            var optionalNum: Int = 0,
            /**
             * 组件明细集合
             */
            var comboGroupDetails: ArrayList<ProductGroupGoodsEntity> = arrayListOf(),
            /**
             * 0 商品Item； 1 加号； 2 foot 商品数量
             */
            @Transient
            var type: Int = 0,
        ) : Parcelable

        @Serializable
        @Parcelize
        data class ProductGroupGoodsEntity(
            /**
             * 套餐编码
             */
            var comboCode: String = "",
            /**
             * 套餐组件编码
             */
            var comboGroupCode: String = "",
            /**
             * spu 编码
             */
            var spuCode: String = "",
            /**
             * sku 编码
             */
            var skuCode: String = "",
            /**
             * 浮动价格
             */
            var priceFloat: Double = 0.0,

            /**
             * 是否预售： 0 否； 1 是
             */
            var advanceSale: Int = 1,
            /**
             * 销售价格
             */
            var salePrice: Double = 0.0,
            /**
             * 排序
             */
            var sort: Int = 0,
            /**
             * 上架状态, 2：已上架 1：上架中 0： 下架 前端设置:上架状态, 2：立即上架 1：定时上架 0：下架
             */
            var publishStatus: Int = 0,
            /**
             * 0 未售罄； 1 已售罄
             */
            var soldOut: Int = 0,
            /**
             * sku 主图
             */
            var imgUrl: String = "",
            /**
             * 作者信息
             */
            var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
            /**
             * 出版社信息
             */
            var pressInfo: PressEntity = PressEntity(),
            /**
             * 属性列表
             */
            var properties: ArrayList<GoodsPropertyEntity> = arrayListOf(),
            /**
             * 主属性拼接
             */
            var primaryProperty: String = "",
            /**
             * 前端展示名
             */
            var appShowName: String = "",
            /**
             * spu 类型
             */
            var skuType: Int = CommonConstant.TYPE_BOOK,
            /**
             * 商品库存
             */
            var stockAmount: Int = 0,

            @Transient
            var isCheck: Boolean = false,
        ) : Parcelable
    }
}