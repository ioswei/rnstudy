//
//  SKUModel.swift
//  SISYPHE
//
//  Created by blank on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEBase

/// 活动子类型：条件活动类型、券活动类型共用。
public enum SKUActivityCategory: String, Codable {
    /// 普通折扣券
    case NORMAL_DISCOUNT
    
    /// 满金额减现金券
    case FULL_PRICE_MINUS_CASH
    
    /// 满数量折扣券
    case FULL_QUANTITY_DISCOUNT
    
    /// 固定数量折扣券
    case FIXED_QUANTITY_DISCOUNT
    
    /// 满免券
    case FULL_QUANTITY_FREE
    
    /// 满金额折扣券
    case FULL_PRICE_DISCOUNT
    
    /// 满减满折类
    case REACH_MINUS_REACH_DISCOUNT
    
    /// 每满类
    case EACH_REACH
    
    /// 一口价
    case DRAW_LINE_PRICE
    
    /// 满赠类
    case REACH_GIFT
    
    /// 每满赠类
    case EACH_REACH_GIFT
    
    /// 类型替换 - 仅跳转选择赠品列表使用
    var toggleLifeModelCategory: ActivityCategory {
        get{
            switch self {
            case .NORMAL_DISCOUNT:
                return .UNKOWN
            case .FULL_PRICE_MINUS_CASH:
                return .UNKOWN
            case .FULL_QUANTITY_DISCOUNT:
                return .UNKOWN
            case .FIXED_QUANTITY_DISCOUNT:
                return .UNKOWN
            case .FULL_QUANTITY_FREE:
                return .UNKOWN
            case .FULL_PRICE_DISCOUNT:
                return .UNKOWN
            case .REACH_MINUS_REACH_DISCOUNT:
                return .UNKOWN
            case .EACH_REACH:
                return .EACH_REACH
            case .DRAW_LINE_PRICE:
                return .UNKOWN
            case .REACH_GIFT:
                return .REACH_GIFT
            case .EACH_REACH_GIFT:
                return .EACH_REACH_GIFT
            }
        }
    }
}

/// 活动可参加状态
public enum SKUActivityJoinStatus: String, Codable {
    /// 不可选择
    case SELECTABLE
    /// 勾选住
    case SELECTED
    /// 未选择
    case USABLE
}

/// 活动详情
class SKUActivityDetailModel: Codable {
    /// 活动编码    string
    var activityCode: String = ""
    
    /// 券领取状态(activityType=COUPON时有效)    boolean
    var receive: Bool?
    
    /// 活动子类型：条件活动类型、券活动类型共用。
    var activityCategory: SKUActivityCategory = .NORMAL_DISCOUNT
    
    /// 活动展示文本
    var showText: String = ""
    
    /// SELECTED("SELECTED", "已选"),  // 后端选中的
    /// USABLE("USABLE", "可用"),       // 可参加
    /// SELECTABLE("SELECTABLE", "可凑单"); // 不可参加
    /// 活动可参加状态,可用值:SELECTABLE,SELECTED,USABLE    string
    var activityJoinStatus: SKUActivityJoinStatus = .SELECTABLE
    
    /// 赠品是否已领完. 在赠品活动中使用    boolean
    var giftClaimedOut: Bool?
    
    /// 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON    string
    var activityType: ActivityType = .UNKOWN
    
    /// 主商品最小数量
    var mainProductMinQuantity: Int = 0
    
    /// 不满足活动条件
    var ruleConditionText: String = ""
    
    /// 活动类型 - 显示
    var activityCategoryName: String = "优惠券"
    
    /// 推荐的赠品商品列表
    var recGiftProductList: [SKUActivitySysSelectedModel]?
    
    /// 推荐赠品列表 转 购物车模型
//    var recGiftProductCartModelList: [CartAddModel] = [CartAddModel]()
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let activityCode = try? container.decode(String.self, forKey: .activityCode) {
            self.activityCode = activityCode
        }
        if let receive = try? container.decode(Bool.self, forKey: .receive) {
            self.receive = receive
        }
        if let activityCategory = try? container.decode(SKUActivityCategory.self, forKey: .activityCategory) {
            self.activityCategory = activityCategory
        }
        if let showText = try? container.decode(String.self, forKey: .showText) {
            self.showText = showText
        }
        if let activityJoinStatus = try? container.decode(SKUActivityJoinStatus.self, forKey: .activityJoinStatus) {
            self.activityJoinStatus = activityJoinStatus
        }
        if let giftClaimedOut = try? container.decode(Bool.self, forKey: .giftClaimedOut) {
            self.giftClaimedOut = giftClaimedOut
        }
        if let activityType = try? container.decode(ActivityType.self, forKey: .activityType) {
            self.activityType = activityType
        }
        if let mainProductMinQuantity = try? container.decode(Int.self, forKey: .mainProductMinQuantity) {
            self.mainProductMinQuantity = mainProductMinQuantity
        }
        if let ruleConditionText = try? container.decode(String.self, forKey: .ruleConditionText) {
            self.ruleConditionText = ruleConditionText
        }
        if let activityCategoryName = try? container.decode(String.self, forKey: .activityCategoryName) {
            self.activityCategoryName = activityCategoryName
        }
        
        if let recGiftProductList = try? container.decode([SKUActivitySysSelectedModel].self, forKey: .recGiftProductList) {
            self.recGiftProductList = recGiftProductList
//            self.toggleGiftModelToCartAddModel()
        }
        
    }
    
    /// 将推荐赠品 转为 购物车赠品模型
    public func toggleGiftModelToCartAddModel() -> [CartAddModel]? {
       let carts = recGiftProductList?.map({
           let cartModel = CartAddModel()
           cartModel.quantity = $0.quantity
           cartModel.spuCode = $0.spuCode
           cartModel.skuCode = $0.skuCode
           cartModel.giftTypeEnum = $0.giftTypeEnum
           return cartModel
        })
        
        return carts
    }
    
}

///当前系统选中的赠品
class SKUActivitySysSelectedModel: Codable {
    
    /// spu    string
    var spuCode: String = ""
    
    /// 规格
    var skuCode: String = ""
    
    /// 数量
    var quantity: String = "1"
    
    /// 赠品类型
    var giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        
        if let skuCode = try? container.decode(String.self, forKey: .skuCode) {
            self.skuCode = skuCode
        }
        
        if let quantity = try? container.decode(String.self, forKey: .quantity) {
            self.quantity = quantity
        }
        
        if let giftTypeEnum = try? container.decode(GiftGoodsEnumType.self, forKey: .giftTypeEnum) {
            self.giftTypeEnum = giftTypeEnum
        }
        
    }
}


/// 活动
class SKUActivityModel: Codable {
    /// 普通活动列表
    var activityList:[SKUActivityDetailModel] = []
    
    /// 单品满赠活动列表
    var singleReachGiftActivityList:[SKUActivityDetailModel] = []
    
    var joinActivityInfoCheckList: [SKUDynJoinActivityInfoModel] = []

    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let activityList = try? container.decode([SKUActivityDetailModel].self, forKey: .activityList) {
            self.activityList = activityList
        }
        if let singleReachGiftActivityList = try? container.decode([SKUActivityDetailModel].self, forKey: .singleReachGiftActivityList) {
            self.singleReachGiftActivityList = singleReachGiftActivityList
        }
        if let joinActivityInfoCheckList = try? container.decodeIfPresent([SKUDynJoinActivityInfoModel].self, forKey: .joinActivityInfoCheckList) {
            self.joinActivityInfoCheckList = joinActivityInfoCheckList
        }
    }
}


/// 限购信息
class SKULimitInfoModel: Codable {
    /// 用户已购数量
    var purchased: Int = 0
    
    /// 限购数量
    var limit: Int = 0
    
    /// 库存数量
    var stock: Int = 0
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let purchased = try? container.decode(Int.self, forKey: .purchased) {
            self.purchased = purchased
        }
        
        if let limit = try? container.decode(Int.self, forKey: .limit) {
            self.limit = limit
        }
        
        if let stock = try? container.decode(Int.self, forKey: .stock) {
            self.stock = stock < 1 ? 0 : stock
        }
        
    }
}

/// 底部按钮类型
public enum SKUButtonType: String, Codable {
    /// 加入购物车
    case CART
    
    /// 预售未开售
    case PRESALE_NOT_STARTED
    
    /// 预售购买
    case BUY_PRESALE
    
    /// 预售售罄
    case PRESALE_SOLD_OUT
    
    /// 到货提醒
    case ARRIVAL_REMINDER
    
    /// 立即购买
    case BUY_NOW
    
    /// 秒杀中
    case SECKILL_IN_PROGRESS
    
    /// 商品不支持购买
    case BUY_NOT_SUPPORTED
    
    /// 立即购买按钮禁用
    case BUY_NOW_DISABLED
    
    /// 加入购物车按钮禁用
    case CART_DISABLED
    
    /// 定时开售
    case TIMED_SALE
    
    /// 去兑换
    case GO_EXCHANGE
    
    /// 购物车确认切换规格
    case CART_CONFIRM_CHANGE_SPEC
    
    /// 售罄
    case SOLD_OUT
}

///// 处理活动次数
//class SKUDynJoinActivitInfoModel: Codable {
//    var activityCode: String = ""
//    var visibleName: String = ""
//    var visibleName: String = ""
//
//    {
//            "activityCode": "RGE202503130002",
//            "visibleName": "看看参与次数对不对v2",
//            "userCanJoinAmount": 2
//
//}

class SKUDynJoinActivityInfoModel: Codable {
    var visibleName = "" // 可见的活动名称
    var userCanJoinAmount = 0 // 用户可参加次数
    var activityCode = "" // 活动编码
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let visibleName = try? container.decode(String.self, forKey: .visibleName) {
            self.visibleName = visibleName
        }
        if let activityCode = try? container.decodeIfPresent(String.self, forKey: .activityCode) {
            self.activityCode = activityCode
        }
        if let userCanJoinAmount = try? container.decodeIfPresent(Int.self, forKey: .userCanJoinAmount) {
            self.userCanJoinAmount = userCanJoinAmount
        }
    }
}

/// 规格选择器动态信息
class SKUDynInfoModel: Codable {
    
    /// 按钮列表
    var bottomInfo: SKUDynInfoButtonsModel?
    
    /// 限购信息
    var purchaseLimitInfo: SKULimitInfoModel?
    
    /// 活动信息
    var activityInfo: SKUActivityModel = SKUActivityModel()
    
        
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let bottomInfo = try? container.decode(SKUDynInfoButtonsModel.self, forKey: .bottomInfo) {
            self.bottomInfo = bottomInfo
        }
        if let purchaseLimitInfo = try? container.decodeIfPresent(SKULimitInfoModel.self, forKey: .purchaseLimitInfo) {
            self.purchaseLimitInfo = purchaseLimitInfo
        }
        if let activityInfo = try? container.decodeIfPresent(SKUActivityModel.self, forKey: .activityInfo) {
            self.activityInfo = activityInfo
        }
    }
}

/// 规格选择器底部按钮信息
class SKUDynInfoButtonsModel: Codable {
    
    /// 按钮列表
    var buttonList: [SKUButtonType] = []
    
    /// 秒杀信息
    var seckillInfo: SIGoodsDetailSeckillInfoModel?
    
    /// 开售信息
    var onSaleInfo: SKUDynInfoButtonsStartShowModel = SKUDynInfoButtonsStartShowModel()
    
    /// 优惠价
    var discountedPrice: String = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let buttonList = try? container.decode([SKUButtonType].self, forKey: .buttonList) {
            self.buttonList = buttonList
        }
        if let seckillInfo = try? container.decodeIfPresent(SIGoodsDetailSeckillInfoModel.self, forKey: .seckillInfo) {
            self.seckillInfo = seckillInfo
        }
        if let onSaleInfo = try? container.decodeIfPresent(SKUDynInfoButtonsStartShowModel.self, forKey: .onSaleInfo) {
            self.onSaleInfo = onSaleInfo
        }
        if let discountedPrice = try? container.decodeIfPresent(String.self, forKey: .discountedPrice) {
            self.discountedPrice = discountedPrice
        }
    }
}

/// 规格选择器底部按钮 预售开售信息
class SKUDynInfoButtonsStartShowModel: Codable {
    
    /// 开售信息
    var showText: String = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
       
        if let showText = try? container.decodeIfPresent(String.self, forKey: .showText) {
            self.showText = showText
        }
    }
}


/// 销售规格选项
class SKUSaleProValuesInfoModel: Codable {
    /// 是否默认选中
    var defaultChecked: Bool = false
    
    /// 展示文本
    var showText: String = ""
    
    /// 是否可以选中
    var isEnabel: Bool = true
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let defaultChecked = try? container.decodeIfPresent(Bool.self, forKey: .defaultChecked) {
            self.defaultChecked = defaultChecked
        }
        if let showText = try? container.decodeIfPresent(String.self, forKey: .showText) {
            self.showText = showText
        }
    }
}

/// 销售属性
class SKUSaleProInfoModel: Codable {
    
    /// 销售规格名称
    var propertyName: String = ""
    
    /// 销售规格选项
    var propertyValues: [SKUSaleProValuesInfoModel] = []
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let propertyName = try? container.decodeIfPresent(String.self, forKey: .propertyName) {
            self.propertyName = propertyName
        }
        if let propertyValues = try? container.decodeIfPresent([SKUSaleProValuesInfoModel].self, forKey: .propertyValues) {
            self.propertyValues = propertyValues
        }
    }
}

/// 销售规格状态
public enum SISalePropertyStatusType: String, Codable {
    case NORMAL
    case SOLD_OUT
    case STOP_SALE
    case TIMED_SALE
}

/// sku信息
class SKUInfoModel: Codable {
    /// sku图片地址. 如果sku没图，后端会把spu图赋值
    var imgUrl = ""
    
    /// 销售规格状态. 业务上没有这个逻辑，后端整合逻辑后给到端上的值,可用值:NORMAL,PRESALE,SOLD_OUT,STOP_SALE,TIMED_SALE    string
    var salePropertyStatus: SISalePropertyStatusType = .NORMAL
    
    /// 销售规格. 来自：salePropertyList.propertyValues.showText使用-拼接    string
    var saleProperty = ""
    
    /// 销售规格. 来自：salePropertyList.propertyValues.showText 分拆    string
    var salePropertyGroup: [String] = []
    
    /// 销售价格    string
    var salePrice = ""
    
    /// 图书-作者名称    string
    var authorName = ""
    
    /// spuType    string
    var spuType: Int = 0
    
    /// spu编码    string
    var spuCode = ""
    
    /// 划线价格    string
    var standardPrice = ""
    
    /// 图书-出版社名称    string
    var pressName = ""
    
    /// sku编码    string
    var skuCode = ""
    
    /// 关联到的组合商品
    var comboCodeList:[String] = []
    
    /// spu名称
    var spuName: String = ""
    
    /// APP售卖渠道是否开启 0-未开启 1-开启
    var appChannelOpen: Int = 0
    
    /// 小程序售卖渠道是否开启 0-未开启 1-开启
    var miniChannelOpen: Int = 0
    
    /// 是否是预售商品
    var presale: Bool = false
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: .imgUrl) {
            self.imgUrl = imgUrl
        }
        if let salePropertyStatus = try? container.decodeIfPresent(SISalePropertyStatusType.self, forKey: .salePropertyStatus) {
            self.salePropertyStatus = salePropertyStatus
        }
        if let saleProperty = try? container.decodeIfPresent(String.self, forKey: .saleProperty) {
            self.saleProperty = saleProperty
            self.salePropertyGroup = saleProperty.components(separatedBy: "-")
        }
        if let salePrice = try? container.decodeIfPresent(String.self, forKey: .salePrice) {
            self.salePrice = salePrice
        }
        if let authorName = try? container.decodeIfPresent(String.self, forKey: .authorName) {
            self.authorName = authorName
        }
        if let spuType = try? container.decodeIfPresent(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
        if let spuCode = try? container.decodeIfPresent(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let standardPrice = try? container.decodeIfPresent(String.self, forKey: .standardPrice) {
            self.standardPrice = standardPrice
        }
        if let pressName = try? container.decodeIfPresent(String.self, forKey: .pressName) {
            self.pressName = pressName
        }
        if let skuCode = try? container.decodeIfPresent(String.self, forKey: .skuCode) {
            self.skuCode = skuCode
        }
        if let comboCodeList = try? container.decodeIfPresent([String].self, forKey: .comboCodeList) {
            self.comboCodeList = comboCodeList
        }
        if let spuName = try? container.decodeIfPresent(String.self, forKey: .spuName) {
            self.spuName = spuName
        }
        if let appChannelOpen = try? container.decodeIfPresent(Int.self, forKey: .appChannelOpen) {
            self.appChannelOpen = appChannelOpen
        }
        if let miniChannelOpen = try? container.decodeIfPresent(Int.self, forKey: .miniChannelOpen) {
            self.miniChannelOpen = miniChannelOpen
        }
        if let presale = try? container.decodeIfPresent(Bool.self, forKey: .presale) {
            self.presale = presale
        }
    }
}

/// 组合商品---组件集合详情
class SKUComGroupDetailModel: Codable {
    /// 商品spu编码    string
    var spuCode: String = ""
    
    /// 商品sku编码
    var skuCode: String = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let skuCode = try? container.decode(String.self, forKey: .skuCode) {
            self.skuCode = skuCode
        }
    }
}

/// 组合商品---组件集合
class SKUComGroupModel: Codable {
    /// 可选数量    integer
    var optionalNum: Int = 0
    
    /// 名称    string
    var comboGroupName: String = ""
    
    /// 编码
    var comboGroupCode: String = ""
    
    /// 组件明细集合    array    ComboGroupDetailResponse
    var comboGroupDetails: [SKUComGroupDetailModel] = []
    
    /// 当前选中的，默认为第一个
    var currentCom: SKUComGroupDetailModel?
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let optionalNum = try? container.decode(Int.self, forKey: .optionalNum) {
            self.optionalNum = optionalNum
        }
        if let comboGroupName = try? container.decode(String.self, forKey: .comboGroupName) {
            self.comboGroupName = comboGroupName
        }
        if let comboGroupCode = try? container.decode(String.self, forKey: .comboGroupCode) {
            self.comboGroupCode = comboGroupCode
        }
        if let currentCom = try? container.decode(SKUComGroupDetailModel.self, forKey: .currentCom) {
            self.currentCom = currentCom
        }
        if let comboGroupDetails = try? container.decode([SKUComGroupDetailModel].self, forKey: .comboGroupDetails) {
            self.comboGroupDetails = comboGroupDetails
            self.currentCom = comboGroupDetails.first
        }
    }
}

/// 组合套餐类型
public enum SIComboTypeType: String, Codable {
    /// FIXED_COMBO(1, "固定套餐"),
    case FIXED_COMBO
    ///  OPTION_COMBO(0, "随心配");
    case OPTION_COMBO
}

/// 组合商品信息
class SKUComModel: Codable, Equatable {
    static func == (lhs: SKUComModel, rhs: SKUComModel) -> Bool {
        return lhs.comboCode == rhs.comboCode
    }
    
    /// 图片
    var imgUrl: String = ""
    
    ///  销售规格状态. 业务上没有这个逻辑，后端整合逻辑后给到端上的值,可用值:NORMAL,PRESALE,SOLD_OUT,STOP_SALE,TIMED_SALE    string
    var salePropertyStatus: SISalePropertyStatusType = .NORMAL
    
    /// 组合内商品总数量    integer
    var comboAmount: Int = 0
    
    /// 名称    string
    var comboName: String = ""
    
    /// 定价    string
    var comboPrice: String = ""
    
    /// 套餐类型,可用值:FIXED_COMBO,OPTION_COMBO    string
    var comboType: SIComboTypeType = .FIXED_COMBO
    
    /// 组件集合    array    ComboGroupResponse
    var comboGroupList:[SKUComGroupModel] = []
    
    /// 优惠金额    number
    var discountAmount: Double = 0.00
    
    /// 券包用途    string
    var comboPurpose: String = ""
    
    /// 编码
    var comboCode: String = ""
    
    /// 组合排列的frame，购买弹窗
    var frame = CGRect.zero
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: .imgUrl) {
            self.imgUrl = imgUrl
        }
        if let salePropertyStatus = try? container.decode(SISalePropertyStatusType.self, forKey: .salePropertyStatus) {
            self.salePropertyStatus = salePropertyStatus
        }
        if let comboAmount = try? container.decode(Int.self, forKey: .comboAmount) {
            self.comboAmount = comboAmount
        }
        if let comboName = try? container.decode(String.self, forKey: .comboName) {
            self.comboName = comboName
        }
        if let comboPrice = try? container.decode(String.self, forKey: .comboPrice) {
            self.comboPrice = comboPrice
        }
        if let comboType = try? container.decode(SIComboTypeType.self, forKey: .comboType) {
            self.comboType = comboType
        }
        if let comboGroupList = try? container.decode([SKUComGroupModel].self, forKey: .comboGroupList) {
            self.comboGroupList = comboGroupList
        }
        let valueString = try container.decode(String.self, forKey: .discountAmount)
        // 将字符串转换为Double
        if let doubleValue = Double(valueString) {
            self.discountAmount = doubleValue
        }
        if let discountAmount = try? container.decode(Double.self, forKey: .discountAmount) {
            self.discountAmount = discountAmount
        }
        if let comboPurpose = try? container.decode(String.self, forKey: .comboPurpose) {
            self.comboPurpose = comboPurpose
        }
        if let comboCode = try? container.decode(String.self, forKey: .comboCode) {
            self.comboCode = comboCode
        }
        
    }
}

class SKUModel: Codable {
    /// sku信息列表
    var skuInfoList: [SKUInfoModel] = []
    
    /// 销售属性列表
    var salePropertyList: [SKUSaleProInfoModel] = []
    
    /// 组合商品信息
    var comboInfoList: [SKUComModel] = []
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let skuInfoList = try? container.decode([SKUInfoModel].self, forKey: .skuInfoList) {
            self.skuInfoList = skuInfoList
        }
        if let salePropertyList = try? container.decodeIfPresent([SKUSaleProInfoModel].self, forKey: .salePropertyList) {
            self.salePropertyList = salePropertyList
        }
        if let comboInfoList = try? container.decodeIfPresent([SKUComModel].self, forKey: .comboInfoList) {
//            self.comboInfoList = SKUModel.calculateFrame(tempGoodsGroupList: comboInfoList)
            self.comboInfoList = comboInfoList
        }
    }
    
    class func calculateFrame(tempGoodsGroupList: [SKUComModel]) -> [SKUComModel] {
        var leftX: CGFloat = 16.sfit
        var topY: CGFloat = 46.sfit
        for goodsGroupItem in tempGoodsGroupList {
            // 计算x,y位置
            var x: CGFloat = leftX
            var y: CGFloat = topY
            var width = goodsGroupItem.comboName.si.widthForComment(fontSize: 14.sfit) + 44.sfit
            width = min(width, QWidthScreen - 64.sfit)

            let maxX = x + width + 16.sfit
            if maxX > QWidthScreen - 32.sfit {
                x = 16.sfit
                y = topY + 30.sfit + 12.sfit
            }

            goodsGroupItem.frame = CGRect(x: x, y: y, width: width, height: 30.sfit)

            leftX = x + width + 16.sfit
            topY = y
        }
        return tempGoodsGroupList
    }
    
}
