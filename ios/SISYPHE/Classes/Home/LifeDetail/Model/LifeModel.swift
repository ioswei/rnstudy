//
//  BooksModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import HandyJSON
import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import let SiSYPHEBase.QWidthScreen
import UIKit

enum ActivityDisplayStyle: Int {
    case onlyVouchers = 1 // 仅券
    case onlyConditions // 仅条件
    case onlySingleConditions // 仅单个条件
    case vouchersAndConditions // 券和条件
}

/// 活动类型
enum ActivityGoodsStatus: String, HandyJSONEnum {
    case NOT_VALID
    case VALID
    case INVALID
    var displayText: String {
        switch self {
        case .NOT_VALID:
            return "未生效"
        case .VALID:
            return "已生效"
        case .INVALID:
            return "已失效"
        }
    }
}

/// 活动类型
enum ActivityType: String, HandyJSONEnum, Codable {
    /// 券活动
    case COUPON
    /// 条件活动
    case CONDITION
    /// 未知
    case UNKOWN
    
    var displayText: String {
        switch self {
        case .COUPON:
            return "券活动"
        case .CONDITION:
            return "条件活动"
        default:
            return "未知"
        }
    }
    
    /// 活动类型
    var typeRaw: String {
        switch self {
        case .COUPON:
            return "COUPON"
        default:
            return "CONDITION"
        }
    }
    
}

/// 条件活动类型
enum ActivityCategory: String, Codable, HandyJSONEnum {
    /// 满减满折
    case REACH_MINUS_REACH_DISCOUNT
    /// 每满
    case EACH_REACH
    /// 套餐共享类
    case COMBO_SHARE
    /// 划线价
    case DRAW_LINE_PRICE
    /// 换购
    case EXCHANGE_PURCHASE
    /// 满赠
    case REACH_GIFT
    /// 每满赠
    case EACH_REACH_GIFT
    /// 未知
    case UNKOWN
    /// N元N件
    case N_YUAN_N_PIECE

    var displayText: String {
        switch self {
        case .REACH_MINUS_REACH_DISCOUNT:
            return "满减满折"
        case .EACH_REACH:
            return "每满"
        case .COMBO_SHARE:
            return "套餐共享类"
        case .DRAW_LINE_PRICE:
            return "一口价"
        case .EXCHANGE_PURCHASE:
            return "换购"
        case .REACH_GIFT:
            return "满赠" // "满赠"
        case .EACH_REACH_GIFT:
            return "每满赠" // "每满赠"
        case .N_YUAN_N_PIECE:
            return "N元N件"
        default:
            return "未知"
        }
    }
}

public enum ActivityCouponCategory: String, HandyJSONEnum, Codable {
    case NORMAL_DISCOUNT /// 普通折扣券
    case FULL_PRICE_MINUS_CASH /// 满金额减现金券
    case FULL_QUANTITY_DISCOUNT /// 满数量折扣券
    case FIXED_QUANTITY_DISCOUNT /// 固定数量折扣券
    case FULL_QUANTITY_FREE /// 满免券
    case CASH_VOUCHER /// 代金券
    case EXCHANGE /// 兑换券
    case NONE /// 其他
}

class GoodsLinkModel: HandyJSON {
    var stationCode = ""
    var skuCode = ""
    var spuCode = ""
    /// 商品类型：1.书籍；3.文创；4 少儿馆
    var spuType = 1
    /// 是否初始化frame,用于生命周期,默认不需要
    var isInstanceFrame = false

    // 页面曝光埋点使用
    // 推广编码
    var campaignCode_Pvar = ""
    // 推广渠道编码
    var campaignChannelCode_Pvar = ""
    // 页面来源
    var sourcePage = ""
    // 来源组件
    var sourceComponent = ""
    // 是否显示 30周年弹窗 蒙层
    var showShareCoverTip = false

    convenience init(spuType: Int = 1, spuCode: String = "", skuCode: String = "", sourcePage: String = "", stationCode: String = "", sourceComponent: String = "") {
        self.init()
        self.spuCode = spuCode
        self.skuCode = skuCode
        self.spuType = spuType
        self.sourcePage = sourcePage
        self.stationCode = stationCode
        self.sourceComponent = sourceComponent
    }

    required init() {}
}

class KingKongLinkModel: HandyJSON {
    var shopModel: StoreInfoModel?
    var itemModel = WinWillLayoutItemModel()
    var storeStyle = StoreToolBarStyle.conventional

    required init() {}
}

extension LifeModel {
    func currentSelectSku(skuCode: String) -> LifeSkuModel? {
        return skus.first(where: { $0.skuCode == skuCode })
    }

    func currentSelectSkuUrl(skuCode: String) -> String? {
        return skus.first(where: { $0.skuCode == skuCode })?.detailUrl
    }

    func shareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.shareUrl = h5ShareSkuCodeUrl
        shareModel.title = ((spuType == 1 || spuType == 4) ? "《\(appShowName ?? "")》" : appShowName)
        shareModel.desc =
            operatorRecommend ?? (editorRecommend ?? "我在西西弗发现了\((spuType == 1 || spuType == 4) ? "一本好书" : "一件好物")，快来看看吧！")
        shareModel.coverImage = appImgUrl
        shareModel.blockbuster = false
        shareModel.shareType = 2
        shareModel.spuType = spuType
        shareModel.shareDigest = shareDigest
        shareModel.spuCode = spuCode

        if !spuShareTitle.isEmpty {
            shareModel.title = spuShareTitle
            shareModel.inAppTitle = spuShareTitle
        }
        if !spuShareSubTitle.isEmpty {
            shareModel.desc = spuShareSubTitle
            shareModel.inAppDes = spuShareSubTitle
        }
        if !spuShareImage.isEmpty {
            shareModel.thumbImageUrl = spuShareImage
        }

        if !spuPosterImage.isEmpty {
            shareModel.posterImg = spuPosterImage
            shareModel.spuOnlyPosterImage = true
        }

        if spuType == 3 {
            var priceString = "¥ \(minSalePrice.priceString)"
            if minSalePrice < maxSalePrice {
                priceString += "-\(maxSalePrice.priceString)"
            }
            shareModel.priceString = priceString
        } else {
            shareModel.priceString = "¥ \(salePrice.priceString)"
        }
        shareModel.authorNationalityStr = newJoinedAuthorName(at: showAuthor)
        shareModel.press = pressDisplayText
        shareModel.giftPictureShareUrl = giftPictureShareUrl
        shareModel.giftPictureShareUrlType = giftPictureShareUrlType

        return shareModel
    }

    func newJoinedAuthorName(at authors: [AuthorModel]) -> String {
        let arr1 = authors.filter({ $0.authorType == 1 })
        let arr2 = authors.filter({ $0.authorType == 2 })
        let arr3 = authors.filter({ $0.authorType == 3 })
        let arr4 = authors.filter({ $0.authorType == 4 })
        let arr7 = authors.filter({ $0.authorType == 7 })
        let arr8 = authors.filter({ $0.authorType == 8 })

        var contentString = ""
        if arr1.count > 0 {
            let appStr = arr1.count > 1 ? "等著" : "著"

            if let model = arr1.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if arr2.count > 0 {
            let appStr = arr2.count > 1 ? "等译" : "译"

            if let model = arr2.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if arr3.count > 0 {
            let appStr = arr3.count > 1 ? "等编" : "编"
            if let model = arr3.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if arr4.count > 0 {
            let appStr = arr4.count > 1 ? "等绘" : "绘"

            if let model = arr4.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if arr7.count > 0 {
            let appStr = arr7.count > 1 ? "等校注" : "校注"

            if let model = arr7.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if arr8.count > 0 {
            let appStr = arr8.count > 1 ? "等注" : "注"
            if let model = arr8.first {
                contentString += model.showBookAuthorName + " \(appStr) | "
            }
        }

        if contentString.count > 2 {
            contentString = String(contentString.dropLast(2))
        }

        return contentString
    }
}

class LifeModel: HandyJSON, TagPropertyProtocol, Equatable {
    static func == (lhs: LifeModel, rhs: LifeModel) -> Bool {
        return lhs.spuCode == rhs.spuCode
    }

    var contentTtype = 0 // 类型(1:图书 2:咖啡 3:文创) ,
    var goodsDescript: String? // 商品详情 ,
    var contentBrief: String? // 商品简介 //非书
    var mainPropertyName: String? // 主属性名 ,
    var spuCode = "" // spu编码 ,
    var tempStationCode = "" // 站点编码
    var authorAdapter: [AuthorModel]? // 作者 ,
    var showAuthor = [AuthorModel]() // 展示作者信息(有作者展示作者，没有作者展示译者),
    var shareAuthor = [AuthorModel]() // 展示作者信息(分享用),
    var authorDisplayText: String = ""
    var authorDisplayTitle: String = "" // 作者展示标签
    var bannerImage = [LifeBannerModel]() // banner图
    var detailImages = [LifeBannerModel]() // 详情图
    var videos = [LifeBannerModel]() // 视频列表
    var skus = [LifeSkuModel]() // sku信息 ,
    var maxSalePrice: Double = 0.0 // 最高售价
    var minSalePrice: Double = 0.0 // 最低售价
    var salePrice: Double = 0.0 // 售价

    var maxStandardPrice: Double = 0.0 // 最高标准价 ,
    var minStandardPrice: Double = 0.0 // 最低标准价 ,
    var standardPrice: Double = 0.0 // 标准价 ,划线价
    var skuLongImgUrl: String? // h5详情链接 ,(赠品详情用)
    var h5ShareSkuCodeUrl: String = "" // 商品详情分享链接 ,
    var operatorRecommend: String? // 品管推荐
    var editorRecommend: String? // 编辑推荐
    var primaryPropertySkuMap: [String: String] = [:]
    var skuPrimaryProperty = [LifeSkuPrimaryModel]()
    var spuName = ""
    var appShowName: String? // 前端展示名
    /// spu状态：0.正常；1.下架；2.售罄；3.已删除
    var spuStatus = 0
    var spuPublishStatus: Int = 0 // spu上架状态0全部下架上1部分下架2架 ,(是否下架)
    var spuSoldOut: Int = 0 // spu是否售罄0未售罄1部分售罄2全部售罄(是否缺货)。
    /// 商品是否预售 spu预售态 0非预售1部分预售2全部预售
    var spuAdvanceSale = 0
    /// isbn
    var isbn: String = ""
    /// 商品类型：1.书；.非书
    var spuType = 1
    var appImgUrl: String? // 商品封面图 ,
    var pv = "0" // 感兴趣人数

    /// 出版社信息
    var pressInfo: PressInfoModel?
    /// 出版社展示名称
    var pressDisplayText: String {
        return pressInfo?.pressName ?? ""
    }

    // 出版时间 - 1.9.1
    var pressPublishDate = ""
    // 出版社名称  - 1.9.1
    var pressName = ""

    // 商品赠送图片
    var giftPictureUrl = ""

    var operationSettings: [Banner]?
    var showOperationSettings: [Banner]?
    var ifCollected: Bool = false // 是否收藏
    var shareDigest: String = ""
    var headerBackgroundColors = [CGColor]()
    /// 商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    /// 商品详情活动展示样式
    var activityGoodsDetailDisplayStyle: ActivityDisplayStyle = .onlySingleConditions
    /// 是否有活动
    var isActivity: Bool {
        return !goodsActivityDTOS.isNilOrEmpty
    }

    /// 关联的商品
    var goodsAggList: [LifeSkuModel]?
    /// 是否有关联SPU
    var isAssociatedSPU: Bool {
        return !goodsAggList.isNilOrEmpty
    }

    /// 预售详情
    var salesDetailModel: PreSalesDetailModel? {
        didSet {
//            self.displayGiftFriends = false
//            if self.isSupportPresent == 1 && self.salesDetailModel?.viewType == .started {
//                self.displayGiftFriends = true
//            }
            // 文创预售
            if let salesDetailModel = salesDetailModel, spuType == 3 {
                salesDetailModel.skuList.forEach { model in
                    if let skuModel = self.skus.first(where: { $0.skuCode == model.skuCode }) {
                        skuModel.stockAmount = model.advanceStock
                        if skuModel.stockAmount > 0 {
                            skuModel.soldOut = 0
                        } else {
                            skuModel.soldOut = 1
                        }
                    }
                }
            }
        }
    }

    var hasSaleProperty = false /// 是否有销售属性
    /// 图书分类
    var frontCategoryTree = [CategoryTreeDTO]()
    /// 主题标签
    var subjectTagList = [ThemeModel]()
    /// 商品开售状态：0.未开售；1.已开售（默认已开售）; 2.停售
    var onSale: Int = 1
    /// 开售时间
    var onSaleTime = ""
    /// 商品默认展示sku编码
    var displaySkuCode = ""
    var isSupportPresent = 0 // 是否为赠送商品 1 是，0 否，默认否
    /// 商品赠送分享图
    var giftPictureShareUrl = ""
    /// 商品赠送分享图类型 1 banner图 2 封面图
    var giftPictureShareUrlType = 1
    // ---------------本地----------------------
    var displayGiftFriends: Bool = false // 月饼商品 是否 展示赠送好友按钮
    var displaySkuCommentSentiment = 0 // 是否是点击赠送好友
    var isComboGoods: Bool = false
    var groupGoodsList: [GroupGoodsModel] = [GroupGoodsModel]() {
        didSet {
            isComboGoods = groupGoodsList.count > 0
        }
    }

    var couponHadGet = 1 // (最优解相关)最优券状态 1-已领取 2-未领取/部分未领取 3-无最优
    /// 文创规格
    var categoryProperties = [LifeSkuInfoDTO]()

    // 1.14.0 商品亮点
    var lightSpots: [String] = [String]()

    /// 分享主标题
    var spuShareTitle = ""
    /// 分享副标题
    var spuShareSubTitle = ""
    /// 分享缩略图片
    var spuShareImage = ""
    /// 海报图片
    var spuPosterImage = ""
    /// 是否展示sku弹窗
    var isShowSku = false
    ///  本地计数
    var reIndex = 0
    /// 是否缓存数据
    var isCache = false

    var spuSubjectTag: GoodsTagModel = GoodsTagModel()

    func didFinishMapping() {
        showOperationSettings = operationSettings?.filter({ $0.type == "APP" })
        // 限制开售
        if skuPrimaryProperty.count <= 0 && skus.count == 1 {
            onSale = skus.first!.onSale
            onSaleTime = skus.first!.onSaleTime
        }
        if isSupportPresent == 1 && spuStatus == 0 {
            displayGiftFriends = true
        }

        if appShowName == nil && spuName.count > 0 {
            appShowName = spuName
        }
        showAuthor = authorAdapter ?? [AuthorModel]()
        authorDisplayText = AuthorModel.joinedAuthorName(at: showAuthor)
        authorDisplayTitle = AuthorModel.filterAuthorTitle(at: showAuthor.first)
        dealWithActivityDisplayStyle()

        checkSPUData()

        // 是否有销售属性
        hasSaleProperty = skuPrimaryProperty.count > 0

        // 处理第一次的displaySkuCode
        if displaySkuCode.count == 0 {
            if goodsAggList?.count ?? 0 > 0 {
                for skuModel in skus {
                    if skuModel.spuCode == spuCode {
                        displaySkuCode = skuModel.skuCode
                        break
                    }
                }
            } else {
                displaySkuCode = skus.first?.skuCode ?? ""
            }
        }

        var hasProp = false
        for item in skus {
            if item.primaryProperty.count > 0 {
                hasProp = true
                break
            }
        }

        if hasProp && spuPublishStatus != 0 {
            isShowSku = true
        }
    }

    func checkSPUData() {
        if isAssociatedSPU { // 聚合商品
            if let goodsAggList = goodsAggList, goodsAggList.count > 0 {
                skuPrimaryProperty.removeAll()
                skus.removeAll()
                let skuPrimaryModel = LifeSkuPrimaryModel()
                skuPrimaryModel.propertyName = "规格"
                for skuModel in goodsAggList {
                    skuPrimaryModel.propertyValues.append(skuModel.aggregateName)
                    skuModel.conversionLifeSkuModel()
                    if skuModel.spuCode == spuCode && skuModel.imgUrl?.count == 0 {
                        skuModel.imgUrl = appImgUrl
                    }

                    skus.append(skuModel)
                }
                skuPrimaryProperty.append(skuPrimaryModel)
            }
        } else { // 多规格
            for skuModel in skus {
                skuModel.spuType = spuType
                skuModel.spuCode = spuCode
                if skuModel.imgUrl?.count == 0 {
                    skuModel.imgUrl = appImgUrl
                }
            }
        }
    }

    func dealWithActivityDisplayStyle() {
        let activityVouchers = goodsActivityDTOS?.filter({ $0.activityType == .COUPON }) ?? []
        let activityConditions = goodsActivityDTOS?.filter({ $0.activityType == .CONDITION }) ?? []
        if activityVouchers.count <= 0 && activityConditions.count == 1 {
            activityGoodsDetailDisplayStyle = .onlySingleConditions
        } else if activityVouchers.count <= 0 && activityConditions.count > 1 {
            activityGoodsDetailDisplayStyle = .onlyConditions
        } else if activityVouchers.count > 0 && activityConditions.count <= 0 {
            activityGoodsDetailDisplayStyle = .onlyVouchers
        } else {
            activityGoodsDetailDisplayStyle = .vouchersAndConditions
        }
    }

    /// 模型转换
    /// - Returns: GoodsResultModel
    func conversionGoodsResultModel() -> GoodsResultModel {
        let goodsModel = GoodsResultModel()
        goodsModel.spuCode = spuCode
        goodsModel.spuType = spuType
        goodsModel.appImgUrl = appImgUrl
        goodsModel.appShowName = appShowName ?? spuName
        goodsModel.authorAdapter = authorAdapter
        goodsModel.pressInfo = pressInfo
        goodsModel.pressName = pressName
        goodsModel.spuAdvanceSale = spuAdvanceSale
        goodsModel.pressPublishDate = pressPublishDate
        goodsModel.salePrice = salePrice
        goodsModel.standardPrice = standardPrice
        goodsModel.minSalePrice = minSalePrice
        goodsModel.maxSalePrice = maxSalePrice
        goodsModel.goodsActivityDTOS = goodsActivityDTOS
        goodsModel.showAuthor = showAuthor
        goodsModel.spuSubjectTag = spuSubjectTag
        return goodsModel
    }

    required init() {}
}

class CategoryTreeDTO: HandyJSON {
    var categoryCode = ""
    var categoryName = ""
    required init() {}
}

class LifeSkuInfoDTO: HandyJSON {
    var propertyName = ""
    var propertyValue = ""
    required init() {}
}

/// 预售详情
class PreSalesDetailModel: HandyJSON {
    /// 预售文案
    var preSaleShowDesc: String = ""
    /// 预售文案
    var advanceDescription: String = ""
    /// 预售状态1创建2开始3取消4结束
    var advanceStatus: Int = 0
    /// 真实库存总和
    var presentAdvanceStock: Int = 0
    /// 开始时间
    var advanceTime: String = ""
    /// 计算时间
    var finishTime: String = ""
    var batchName: String = ""
    var createTime: String = ""
    /// 发货时间
    var estimateDate: String = ""
    /// 预售ID
    var id: String = ""
    /// 限制购买数量
    var quantityLimit: Int = 0
    var skuCode: String = ""
    var spuName: String = ""
    /// 倒计时
    var countdownTime: Int = 0
    /// 服务器时间
    var systemTime: Date = Date()
    required init() {}
    var showAdvanceTime: String = ""
    var showEstimateDate: String = ""
    var showFinishTime: String = ""
    var viewType: BookAdvanceSaleBuyLeftViewType = .unStart
    /// 是否订阅过消息
    var isRemind: Bool = false
    var skuList = [GoodsPresaleSkuDTO]()
    // -------------------------本地
    func didFinishMapping() {
        if advanceTime.count > 0 {
            if let dateAdvanceTime = advanceTime.dateTimeIOS15_4 {
                showAdvanceTime = dateAdvanceTime.si.stringIOS15_4(withFormat: "MM-dd HH:mm")
            }
        }
        if finishTime.count > 0 {
            if let dateFinishTime = finishTime.dateTimeIOS15_4 {
                showFinishTime = dateFinishTime.si.stringIOS15_4(withFormat: "MM-dd HH:mm")
            }
        }
        if estimateDate.count > 0 {
            if let dateEstimateDate = estimateDate.date {
                showEstimateDate = dateEstimateDate.si.stringIOS15_4(withFormat: "MM-dd")
            }
        }
        switch advanceStatus {
        case 1:
            viewType = .unStart
            // QSign.shared.offsetTimestamp 此偏差1000
            if let startDate = advanceTime.dateTimeIOS15_4 {
                let time = Int(startDate.timeIntervalSince1970 - Date().timeIntervalSince1970 - QSign.shared.offsetTimestamp / 1000)
                if time <= 60 * 60 * 24 {
                    countdownTime = time
                    viewType = .startCountdown
                }
            }
        case 2:
            viewType = .started
            if presentAdvanceStock <= 0 {
                viewType = .soldOut
            }
        case 3:
            viewType = .cancel

        case 4:
            viewType = .end

        default:
            viewType = .end
        }
        if viewType == .started {
            advanceDescription = preSaleShowDesc
        } else {
            advanceDescription = ""
        }
    }
}

class GoodsPresaleSkuDTO: HandyJSON {
    /// 预售库存
    var advanceStock: Int = 0
    /// 限购数量
    var quantityLimit: Int = 0
    /// skuCode
    var skuCode: String = ""
    required init() {}
}

/// 购买限制 模型
class SalesBuyLimitModel: HandyJSON {
    /// 已购买数量
    var purchased: Int = 0
    /// 限制购买数量
    var limit: Int = 0
    /// 库存
    var stock: Int = 0

    required init() {}

    func didFinishMapping() {
        /// sku库存量小于0，重置为0，
        if stock < 0 {
            stock = 0
        }
    }
}

/// banner图 模型
class LifeSkuPrimaryModel: HandyJSON {
    var propertyName = ""
    var propertyValues = [String]()

    required init() {}
}

/// banner图 模型
class LifeSkuModel: HandyJSON {
    /// spu编码
    var spuCode = ""
    /// 商品类型：1.书；.3 文创 4 少儿
    var spuType = 1
    /// 商品是否预售：0.否；1.是
    var advanceSale = 0
    var advanceSaleTime: String? // 预售时间
    var barcode: String? // 条形码
    var imgUrl: String? // sku主图
    var logisticsTemplateId = 0 // 物流模板id ,
    var primaryProperty = "" // 主属性拼接(木-红色) ,
    var properties = [LifePropertiesModel]() // 属性 ,
    /// 商品上架状态：0.下架；1.上架中；2.已上架。
    var publishStatus = 0
    var publishTime: String? // 上架时间
    var saleAmount = 0 // 销量
    var salePrice: Double = 0.0 // 销售价格
    /// SKU Code
    var skuCode: String = ""
    var skuName: String? // sku名
    /// 是否售罄：0：未售罄；1：已售罄；
    var soldOut = 0
    var standardPrice: Double = 0.0 // 划线价
    var stockAmount = 0 // 库存量
    /// 新人专区专用字段
    var quantityLimit = 0 // 限购数量
    var storehouse: String?
    var detailUrl: String? // h5详情链接 ,
    var isSupportPresent = 0 // 是否为赠送商品 1 是，0 否，默认否
    ///  商品开售状态：0.未开售；1.已开售（默认已开售）；2.停售
    var onSale: Int = 1
    /// 开售时间
    var onSaleTime = ""
    var appAdvanceSaleTime = ""
    /// 商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    /// 单品赠送活动
    var goodsSingleActivitys: [ProductActivityModel]?
    
    var number = 1 // 购买数量
    var authorDisplayText: String = ""
    var pressDisplayText: String = ""
    var pressInfoUrl: String = "" // h5出版详情链接

    // 预售状态 0未开始 1预售中
    var advanceStatus: Int = 0

    // AggList特有的字段
    /// 购物车规格选择名称
    var aggregateName = ""
    /// 商品图片
    var image = ""

    // 商品中心商品是否可用 0不可用 1可用
    var centerControlAvailable: Int = 0

    // ---------------本地字段
    /// 预售限制购买模型
    var salesLimitModel: SalesBuyLimitModel?

    // PP售卖渠道 0-未开启 1-开启
    var appChannelOpen: Int = 1

    // 小程序售卖渠道 0-未开启 1-开启
    var miniChannelOpen: Int = 1

    // 企采售卖渠道 0-未开启 1-开启
    var enterpriseChannelOpen: Int = 0

    // 停售文案
    var onSaleCopyrighting = ""

    func conversionLifeSkuModel() {
        primaryProperty = aggregateName
    }

    func didFinishMapping() {
        /// sku库存量小于0，重置为0，
        if stockAmount < 0 {
            stockAmount = 0
        }
        //        appAdvanceSaleTime = "01.15"
        if let date = advanceSaleTime?.date(withFormat: "yyyy-MM-dd") {
            appAdvanceSaleTime = date.si.stringIOS15_4(withFormat: "MM.dd")
        }
    }

    required init() {}

    func assembleConfirmOrderInput(quantity: Int = 1,
                                   activityCode: String? = nil,
                                   advanceId: String? = nil,
                                   giftGoodsList: [ConfirmOrderGoodsModel]? = nil)
        -> ConfirmOrderInput {
        let input = ConfirmOrderInput()
        let goods = ConfirmOrderGoodsModel()
        goods.skuCode = skuCode
        goods.spuCode = spuCode
        goods.quantity = quantity
        goods.userChooseAmount = quantity
        goods.advanceSale = advanceSale
        goods.presaleId = advanceId
        goods.activityInfoCode = activityCode ?? ""
        input.advanceId = advanceId
        input.orderGoodsDetailList = [goods]
        input.giftGoodsList = giftGoodsList
        return input
    }
    
    func assembleConfirmOrderInputv2(quantity: Int = 1,
                                     activity: ProductActivityModel? = nil,
                                     activityInfoCode: String? = "",
                                     singleModel: ConfirmOrderGiftGoodsModel? = nil,
                                   advanceId: String? = nil,
                                   giftGoodsList: [ConfirmOrderGoodsModel]? = nil)
        -> ConfirmOrderInput {
        let input = ConfirmOrderInput()
        let goods = ConfirmOrderGoodsModel()
        goods.skuCode = skuCode
        goods.spuCode = spuCode
        goods.quantity = quantity
        goods.userChooseAmount = quantity
        goods.advanceSale = advanceSale
        goods.presaleId = advanceId
//        goods.activityInfoCode = activityCode ?? ""
            
            if activity?.activityType == .COUPON {
                goods.couponActivityInfoCode = activity?.activityCode
            } else {
                goods.activityInfoCode = activityInfoCode ?? ""
            }
//            goods.couponActivityInstanceCode = couponActivityInstanceCode
            
            goods.singleReachGiftProductInfo = singleModel
            
        input.advanceId = advanceId
        input.orderGoodsDetailList = [goods]
        input.giftGoodsList = giftGoodsList
        return input
    }
    
}

class LifePropertiesModel: HandyJSON {
    var propertyCode: String?
    var propertyName: String?
    var propertyType = 0
    var propertyValue: String?

    required init() {}
}

/// banner图 模型
class LifeBannerModel: HandyJSON {
    var contentTtype = 0
    var mediaName: String? //
    var mediaType: String? //
    var mediaUrl: String? //

    required init() {
    }
}

/// 出版信息
class PressInfoModel: HandyJSON {
    var isbn: String?
    var price: Double = 0.0
    var pressName: String?
    var pressCode: String?
    var publishBrand: String?
    var publishCompany: String?
    var publishDate: String?

    required init() {}
}

class GoodsActivityModel: HandyJSON {
    var activity = [ProductActivityModel]()
    var baseConditionCode = "" // 最优解条件活动编码，可能为null
    var baseConditionDiscount: Double = 0.0 // 最优解活动折扣 , 可能为null
    var baseCouponCodes = [String]() // 最优券
    var couponHadGet = 1 // 最优券状态 1-已领取 2-未领取/部分未领取 3-无最优
    var activityInfoCheckResponses = [GoodsCheckModel]() // 营销活动验证,不为空表示有参与次数不足的活动
    /// 单品赠送活动
    var singleReachGiftActivityList = [ProductActivityModel]()
    
    private var activityList: [ProductActivityModel]?
    private var joinActivityInfoCheckList: [GoodsCheckModel]?

    required init() {}
    
    func didFinishMapping() {
        if let activityList = activityList {
            activity = activityList
        }
        if let joinActivityInfoCheckList = joinActivityInfoCheckList {
            activityInfoCheckResponses = joinActivityInfoCheckList
        }
    }
}

class GoodsCheckModel: HandyJSON {
    var visibleName = "" // 可见的活动名称
    var userCanJoinAmount = 0 // 用户可参加次数
    var activityCode = "" // 活动编码

    required init() {}
}

/// 商品活动模型
class ProductActivityModel: HandyJSON, Equatable {
    static func == (lhs: ProductActivityModel, rhs: ProductActivityModel) -> Bool {
        return lhs.activityCode == rhs.activityCode
            && lhs.visibleDescription == rhs.visibleDescription
            && lhs.startDate == rhs.startDate
            && lhs.endDate == rhs.endDate
            && lhs.isCanJoin == rhs.isCanJoin
            && lhs.activityStatus == rhs.activityStatus
            && lhs.visibleName == rhs.visibleName
            && lhs.giftStatus == rhs.giftStatus
    }

    /// 活动显示类型
    var showType: String {
        if activityType == .CONDITION {
            return activityCategory.displayText
        }
        return "优惠券"
    }

    /// 可见的活动名称
    var visibleName: String = ""
    /// 有效起始时间
    var startDate: String = ""
    /// 有效结束时间
    var endDate: String = ""
    /// 活动状态
    var activityStatus: ActivityGoodsStatus = .NOT_VALID
    /// 活动编码
    var activityCode: String = ""
    /// 活动规则编码
    var activityRuleCode: String = ""
    /// 条件活动类型
    var activityCategory: ActivityCategory = .UNKOWN
    /// 活动说明
    var visibleDescription: String = ""
    /// 营销标签
    var description: String = ""
    /// 活动是否能可被选中
    var isCanJoin: Bool = false
    var tempIsCanJoin: Bool = false
    /// 是否没有库存 true-没库存 false-有库存"
    var nostock: Bool = false
    /// 活动类型
    var activityType: ActivityType = .UNKOWN
    /// 领取状态(activityType=COUPON时有效)
    var receive: Bool = false
    /// 前台显示标签
    var frontDisplayLabel: String = ""
    /// 活动是否管控
    var enabledLimit: String?
    /// 赠品状态 0领取赠品 1更换赠品(自定义)
    var giftStatus: Int = 0
    /// 立即购买选择的skuCode(自定义)
    var buySkuCode: String = ""
    /// 立即购买选择的数量(自定义)
    var buyAmount: Int = 1
    /// 是否领取状态
    var userChooseStatus: Bool = false
    var couponInfoCode: String?
    /// 提交订单活动code
    var createOrderActivityCode: String? {
        if isCanJoin == true {
            return activityCode
        }
        return nil
    }
    
    /// 是否需要领券
    var isNeedGetCoupon: Bool = false
    
    /// 参加活动的最小数量
    var compareValue: Int = 0
    
    /// 不满足活动条件
    var ruleConditionText: String = ""
    
    func didFinishMapping() {
       
        isNeedGetCoupon = activityType == .COUPON && !receive
        
        tempIsCanJoin = isCanJoin
        if activityType == .CONDITION {
            if activityCategory == .REACH_GIFT ||
                activityCategory == .EACH_REACH_GIFT {
                frontDisplayLabel = showType
                if nostock {
                    isCanJoin = false
                }
            } else {
                frontDisplayLabel = visibleName
            }
        } else {
            frontDisplayLabel = "领券\(visibleName)"
        }
        startDate = startDate.replacingOccurrences(of: "-", with: ".")
        endDate = endDate.replacingOccurrences(of: "-", with: ".")
        if enabledLimit == "ENABLED" {
            activityStatus = .INVALID
        }
    }

    func mapping(mapper: HelpingMapper) {
        mapper <<<
            activityCategory <-- "conditionActivityType"
        mapper <<<
            nostock <-- "noStock"
    }

    required init() {}
    
}

/// 商品劵活动模型
class ProductCouponActivityModel: HandyJSON {
    ///  优惠券唯一标识
    var activityCode = ""
    /// 券码，只有领取了的才有
    var couponInfoCode: String?
    /// 券背景图
    var backgroundImage = ""
    /// 类型
    var conditionActivityType: ActivityCouponCategory = .NONE
    ///   面值
    var discount = ""
    /// 是否已经领取 1.true 已领取 2.false 未领取
    var receive: Bool = false
    /// 有效期显示内容
    var timeText = ""
    /// 优惠券备注
    var visibleDescription = ""
    /// 优惠券标题
    var visibleName = ""
    /// 是否被选中
    var check: Bool = false
    /// 劵适用商品
    var skuCodes: [String] = [String]()
    /// 劵适用商品（不考虑叠加状态下优惠券可用的全部商品）
    var allSkuCodes: [String] = [String]()
    /// 是否可以叠加
    var superposition: Bool = false
    /// 是否展开
    var isExpand: Bool = false
    /// 优惠值颜色值
    var discountValueColor: String = "#046626"
    /// 展示名称颜色值
    var displayNameColor: String = "#046626"
    /// 有效期颜色值
    var receiveDateColor: String = "#7A7A7A"
    /// 优惠值颜色值
    var showDiscountColor: UIColor = UIColor.x046626
    /// 展示名称颜色值
    var showDisplayColor: UIColor = UIColor.x046626
    /// 有效期颜色值
    var showReceiveColor: UIColor = UIColor.x7A7A7A
    /// 测试数据
    var records = [GoodsResultModel]()

    /// 券规则的准入条件
    var activityRuleConditionDTO: ActivityRuleConditionModel?
    /// 券规则的优惠结果
    var activityRuleResultItemDTO: ActivityRuleResultModel?

    func mapping(mapper: HelpingMapper) {
        mapper <<< skuCodes <-- "sku"
        mapper <<< allSkuCodes <-- "allSku"
    }

    func didFinishMapping() {
        showDiscountColor = UIColor(hexString: discountValueColor) ?? UIColor.x046626
        showDisplayColor = UIColor(hexString: displayNameColor) ?? UIColor.x046626
        showReceiveColor = UIColor(hexString: receiveDateColor) ?? UIColor.x7A7A7A
    }

    func conversionProdctActivityModel() -> ProductActivityModel {
        let activityModel = ProductActivityModel()
        activityModel.activityCode = activityCode
        activityModel.couponInfoCode = couponInfoCode
        activityModel.visibleName = visibleName
        activityModel.activityType = .COUPON
        return activityModel
    }

    required init() {}
}

class MostDiscuontCouponModel: ProductCouponActivityModel {
    var goodsAdaptations = [MostDiscountGoodsModel]()
    var checkGoodsAdaptationCount = 0 // 已选适配商品数量
    var activityDiscountType: MostDiscuontType = .null // 1-缺少金额 2-缺少数量 NULL-不缺
    var checkGoodsAdaptationDiscount = 0.0 // 适配活动缺少金额
    var checkGoodsAdaptationPrice = 0.0 // 已选适配商品总金额
    override func didFinishMapping() {
        super.didFinishMapping()
        isExpand = true // 默认展开
    }
}

class MostDiscountGoodsModel: CartSku {
    var goodsCount = 0 // 商品数量
    var goodsImage = "" // 商品图片
    var goodsPrice = 0.0 // 商品价格
    override func mapping(mapper: HelpingMapper) {
        mapper <<< author <-- "authorAdapter"
        mapper <<< currentActivity <-- "currentGoodsActivityDTO"
    }
}

enum MostDiscuontType: Int, HandyJSONEnum {
    /// NULL-不缺
    case null = -1
    /// 1-缺少金额
    case lackMoney = 1
    /// 2-缺少数量
    case lackAmount = 2
}

enum GiftGoodsEnumType: String, HandyJSONEnum, Codable {
    /// 实物赠品
    case REAL_GIFT
    /// 优惠券
    case COUPON
    case GIVE_AWAY
    case QUALIFICATION_CODE
}

/// 换购/满赠商品信息
class ActivityGiftsModel: HandyJSON {
    var appShowName: String? // 前端展示名
//    var author: [AuthorModel]?  //作者 ,已经过期
    var authorAdapter: [AuthorModel]? // 作者 ,
    /// 显示作者
    var authorDisplayText: String = ""
    var authorDisplayTitle: String = ""
    var giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT
    /// 出版社
    var pressInfo: PressInfoModel?
    /// SKU优惠后的价格
    var discount = "0"
    var imgUrl: String? // SKU图片url
    var pressName: String = "" // SPU出版信息 ,
    var price = "0" // SKU价格 ,
    var recommendAmount: Int = 0 // 推荐数量 ,
    var unSale: Int = 0 // 是否只送不卖 0否 1是
    var skuCode: String = "" // SKU编码 ,
    var skuName: String = "" // SKU名称 ,
    var skuProperty: String = "" // 已选中SKU属性 ,
    var spuCode: String = "" // SPU编码 ,
    var spuName: String = "" // SPU名称 ,
    var stockAmount: Int = 0 // SKU库存
    var selectedState: Bool = false /// 选中状态
    var isSelect: Bool = true /// 是否可以选中
    var spuType: Int = 1
    var skuAdvanceSale: Bool = false // 是否预售 0否1是
    var number: Int = 1 // (自定义非后端解析后字段)购买数量
    var singleCategoryAmountMaxLimit: Int = 1 // (自定义非后端解析后字段)单个sku下数量最大限制
    var tempSingleCategoryAmountMaxLimit: Int = -1 // (自定义非后端解析后字段)单个sku下数量最大限制
    var disable: Bool? // 置灰
    func mapping(mapper: HelpingMapper) {
        mapper <<<
            selectedState <-- "selected"
    }

    func didFinishMapping() {
        number = recommendAmount
        // 处理商品名称信息
        if appShowName == nil {
            appShowName = spuName
        }
        let showAuthor = authorAdapter ?? [AuthorModel]()
        authorDisplayText = AuthorModel.joinedAuthorName(at: showAuthor)
        authorDisplayTitle = AuthorModel.filterAuthorTitle(at: showAuthor.first)
    }

    required init() {
    }
}

/// 换购/满赠商品信息
class ActivityGiftsListModel: HandyJSON {
    var categoryAmount: Int = 0 /// 可兑换多少种商品
    var gifts: [ActivityGiftsModel] = [ActivityGiftsModel]() // 赠品商品集合(包含激励等其他商品)
    var giftGoods: [ActivityGiftsModel] = [ActivityGiftsModel]() // 赠品商品
    var incentiveGoods: [ActivityGiftsModel] = [ActivityGiftsModel]() // 激励商品
    var selectedSkuCodeList: [String] = []
    required init() {}
    func didFinishMapping() {
        giftGoods = gifts.filter({ $0.giftTypeEnum == .REAL_GIFT })
        incentiveGoods = gifts.filter({ $0.giftTypeEnum == .COUPON })
    }
}

/// SKUSelectionView 模型
class SKUUpdateModel: HandyJSON {
    var isSeleted = false
    var selectedSku: LifeSkuModel?
    var selectedProperties = [""]

    required init() {
    }
}

enum ComboEnumType: String, HandyJSONEnum {
    case ADD_COMBO
    case STOCK_NOT_ENOUGH
    case PRESALE
    case ADVANCE_NOT_STARTED
}

class GroupGoodsModel: HandyJSON, Equatable {
    static func == (lhs: GroupGoodsModel, rhs: GroupGoodsModel) -> Bool {
        return lhs.comboCode == rhs.comboCode
    }

    /// 组件集合
    var comboGroupList: [GroupGoodsListModel] = [GroupGoodsListModel]()
    /// 名称
    var comboName = ""
    /// 套餐code
    var comboCode = ""
    /// 套餐简称
    var comboAbbreviateName = ""
    /// 定价
    var comboPrice = ""
    /// 优惠金额
    var discountAmount = ""
    /// 商品中心状态(0:正常 1:已停用 2:编辑中 3:待审核 4:审核未通过)
    var comboStatus: Int = 0
    /// 图片地址
    var imgUrl = ""
    /// 备注
    var memo = ""
    /// 是否预售（0：非预售 1.预售）
    var presaleStatus: Int = 0
    /// App发布状态（-1：已下架且未上过架 0：已下架且上过架 1.上架中）
    var publishStatus: Int = 1
    /// 0：未售罄 1：已售罄
    var soldOut: Int = 0
    /// 库存数量
    var stockAmount: Int = 0
    /// 组合数量数量
    var comboAmount: Int = 0
    /// 预售id
    var presaleId = ""

    /// 购买状态
    var comboPreSaleControl: ComboEnumType = .ADD_COMBO
    /// 组合活动
    var goodsActivityDTOS: [ProductActivityModel]?
    /// 组合 单品赠送活动
    var goodsSingleActivitys: [ProductActivityModel]?
    
    /// 是否所有商品组是矮cell
    var isAllShort = true
    var isSelected = false

    /// 组合排列的frame，购买弹窗
    var frame = CGRect.zero

    var displayAmount = NSMutableAttributedString()
    var displayDiscountPrice = ""
    var displayTotalPrice = NSMutableAttributedString()
    var displayGroupAmount: Int = 0
    var totalPriceMaxWidth: CGFloat = 0
    var discountPriceMaxWidth: CGFloat = 0
    var isDiscountAmount: Bool = false
    func didFinishMapping() {
        let total = "¥ " + (comboPrice.double() ?? 0).priceString
        let attributedTotalPrice = NSMutableAttributedString(string: total, attributes: [.foregroundColor: UIColor.xC50000, .font: UIFont.sBold(12)])
        attributedTotalPrice.addAttributes([.font: UIFont.sBold(10)], range: NSRange(location: 0, length: 1))
        var comboGroupCount: Int = 0
        comboGroupList.forEach({ comboGroupCount += ($0.optionalNum.int ?? 0) })
        displayGroupAmount = comboGroupCount
        let displayAmountStr = "共 \(comboGroupCount) 件"
        let attributedAmount = NSMutableAttributedString(string: displayAmountStr, attributes: [.foregroundColor: UIColor.black, .font: UIFont.xRegular(12)])
        attributedAmount.addAttributes([.font: UIFont.xMedium(12)], range: displayAmountStr.si.nsRange(from: displayAmountStr.range(of: "\(comboGroupCount)")!))

        displayAmount = attributedAmount
        displayTotalPrice = attributedTotalPrice
        if fabs(discountAmount.double() ?? 0) <= 0 {
            displayDiscountPrice = ""
            isDiscountAmount = false
        } else {
            displayDiscountPrice = "立减 \(fabs(discountAmount.double() ?? 0).priceString)"
            isDiscountAmount = true
        }
        let displayAmountWidth = displayAmount.size().width
        let displayTotalPriceWidth = displayTotalPrice.size().width
        let displayDiscountPriceWidth = displayDiscountPrice.si.widthForComment(font: .xRegular(9), height: 20) + 12
        discountPriceMaxWidth = displayDiscountPriceWidth
        totalPriceMaxWidth = max(max(displayAmountWidth, displayTotalPriceWidth), displayDiscountPriceWidth)

        for item in comboGroupList {
            if !item.isShort {
                isAllShort = false
                break
            }
        }
    }

    func assembleComboConfirmOrderInput(quantity: Int = 1,
                                        activityCode: String? = nil,
                                        advanceId: String? = nil,
                                        giftGoodsList: [ConfirmOrderGoodsModel]? = nil)
        -> ConfirmOrderInput {
        let input = ConfirmOrderInput()
        let goods = ConfirmOrderGoodsModel()
        goods.skuCode = comboCode
        goods.skuName = comboName
        goods.imgUrl = imgUrl
        goods.quantity = quantity
        goods.activityInfoCode = activityCode ?? ""
        goods.userChooseAmount = quantity
        goods.presaleId = advanceId
        var comboModels = [CartAddComboDetailModel]()
        comboGroupList.forEach {
            let addCartComboModel = CartAddComboDetailModel()
            /// 商品组合编码
            addCartComboModel.comboCode = self.comboCode
            /// 商品组合名称
            addCartComboModel.comboName = self.comboName
            /// 组件编码
            addCartComboModel.comboGroupCode = $0.comboGroupCode
            /// 组件名称
            addCartComboModel.comboGroupName = $0.comboGroupName
            /// 组件可选数量
            addCartComboModel.optionalNum = $0.optionalNum
            /// 商品sku编码
            addCartComboModel.skuCode = $0.currentSKU?.skuCode ?? ""
            /// 商品spu编码
            addCartComboModel.spuCode = $0.currentSKU?.spuCode ?? ""

            comboModels.append(addCartComboModel)
        }
        goods.comboDetail = comboModels
        input.advanceId = advanceId
        input.orderGoodsDetailList = [goods]
        input.giftGoodsList = giftGoodsList
        return input
    }

    
    /// 模型转换
    /// - Parameters:
    ///   - quantity: 数量
    ///   - activity: 活动信息
    ///   - couponActivityInstanceCode: 券的实例码
    ///   - singleGifts: 单品赠送 礼物
    ///   - advanceId:
    ///   - giftGoodsList: 活动赠品
    /// - Returns: 确认订单 计价需要模型
    func assembleComboConfirmOrderInputV2(quantity: Int = 1,
                                          activity: ProductActivityModel? = nil,
                                          activityCode: String? = "",
                                          singleModel: ConfirmOrderGiftGoodsModel? = nil,
                                          advanceId: String? = nil,
                                          giftGoodsList: [ConfirmOrderGoodsModel]? = nil)
    -> ConfirmOrderInput {
        let input = ConfirmOrderInput()
        let goods = ConfirmOrderGoodsModel()
        goods.skuCode = comboCode
        goods.skuName = comboName
        goods.imgUrl = imgUrl
        goods.quantity = quantity
        if activity?.activityType == .COUPON {
            goods.couponActivityInfoCode = activity?.activityCode
        } else {
            goods.activityInfoCode = activityCode ?? ""
        }
//        goods.couponActivityInstanceCode = couponActivityInstanceCode
        
        goods.singleReachGiftProductInfo = singleModel
        goods.userChooseAmount = quantity
        goods.presaleId = advanceId
        
        var comboModels = [CartAddComboDetailModel]()
        comboGroupList.forEach {
            let addCartComboModel = CartAddComboDetailModel()
            /// 商品组合编码
            addCartComboModel.comboCode = self.comboCode
            /// 商品组合名称
            addCartComboModel.comboName = self.comboName
            /// 组件编码
            addCartComboModel.comboGroupCode = $0.comboGroupCode
            /// 组件名称
            addCartComboModel.comboGroupName = $0.comboGroupName
            /// 组件可选数量
            addCartComboModel.optionalNum = $0.optionalNum
            /// 商品sku编码
            addCartComboModel.skuCode = $0.currentSKU?.skuCode ?? ""
            /// 商品spu编码
            addCartComboModel.spuCode = $0.currentSKU?.spuCode ?? ""
            
            comboModels.append(addCartComboModel)
        }
        goods.comboDetail = comboModels
        input.advanceId = advanceId
        input.orderGoodsDetailList = [goods]
        input.giftGoodsList = giftGoodsList
        return input
    }
    
    func getProductActivityJsonGoodsModel(model: CartAddModel) -> ConfirmOrderGoodsModel {
        
        return ConfirmOrderGoodsModel()
    }
    
    func conversionCartAddComboDetailModels() -> [CartAddComboDetailModel] {
        var addCartComboModels = [CartAddComboDetailModel]()
        comboGroupList.forEach {
            let addCartComboModel = CartAddComboDetailModel()
            /// 商品组合编码
            addCartComboModel.comboCode = self.comboCode
            /// 商品组合名称
            addCartComboModel.comboName = self.comboName
            /// 组件编码
            addCartComboModel.comboGroupCode = $0.comboGroupCode
            /// 组件名称
            addCartComboModel.comboGroupName = $0.comboGroupName
            /// 组件可选数量
            addCartComboModel.optionalNum = $0.optionalNum
            /// 商品sku编码
            addCartComboModel.skuCode = $0.currentSKU?.skuCode ?? ""
            /// 商品spu编码
            addCartComboModel.spuCode = $0.currentSKU?.spuCode ?? ""

            addCartComboModels.append(addCartComboModel)
        }
        return addCartComboModels
    }

    class func calculateFrame(tempGoodsGroupList: [GroupGoodsModel]) -> [GroupGoodsModel] {
        var leftX: CGFloat = 16
        var topY: CGFloat = 46
        for goodsGroupItem in tempGoodsGroupList {
            // 计算x,y位置
            var x: CGFloat = leftX
            var y: CGFloat = topY
            var width = goodsGroupItem.comboName.si.widthForComment(fontSize: 14) + 44
            width = min(width, QWidthScreen - 64)

            let maxX = x + width + 16
            if maxX > QWidthScreen - 32 {
                x = 16
                y = topY + 30 + 12
            }

            goodsGroupItem.frame = CGRect(x: x, y: y, width: width, height: 30)

            leftX = x + width + 16
            topY = y
        }
        return tempGoodsGroupList
    }

    required init() {
    }
}

class GroupGoodsListModel: HandyJSON {
    /// 套餐code
    var comboCode = ""
    /// 编码
    var comboGroupCode = ""
    /// 组件明细集合
    var comboGroupDetails: [GroupGoodsListComponentModel] = [GroupGoodsListComponentModel]()
    /// 名称
    var comboGroupName = ""
    /// 可选数量
    var optionalNum = ""
    /// 当前选择的sku
    var currentSKU: GroupGoodsListComponentModel?
    /// 是否是矮cell
    var isShort = false
    /// 商品详情选中的sku
    var displaySkuCode = ""
    func didFinishMapping() {
        currentSKU = comboGroupDetails.first
        if comboGroupDetails.count <= 1 && comboGroupName.count == 0 {
            isShort = true
        }
    }

    required init() {
    }
}

class GroupGoodsListComponentModel: HandyJSON {
    var authorAdapter: [AuthorModel]?

    /// 套餐code
    var comboCode = ""
    /// 套餐组件编码
    var comboGroupCode = ""
    /// 前端展示名
    var appShowName = ""
    /// sku主图
    var imgUrl = ""
    /// 主属性拼接
    var primaryProperty = ""
    /// 销售价格
    var salePrice = ""
    /// skuCode
    var skuCode = ""
    /// 是否售罄
    var soldOut: Bool = false
    /// 商品spu编码
    var spuCode = ""
    /// 出版社信息
    var pressInfo: PressInfoModel?
    /// skuType
    var skuType: Int = 0
    var advanceSale: Int = 0
    /// 出版社展示名称
    var pressDisplayText: String {
        return pressInfo?.pressName ?? ""
    }

    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
        return ""
    }

    required init() {
    }
}
