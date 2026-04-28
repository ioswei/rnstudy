//
//  SIGoodsDetailModel.swift
//  SISYPHE
//
//  Created by blank on 2024/10/16.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 独家
class SIGoodsDetailExclusiveodel: Codable {
    var title: String = ""
    var comment: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let comment = try? container.decode(String.self, forKey: .comment) {
            self.comment = comment
        }
    }
}

/// 头部
class SIGoodsDetailHeaderModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var appImageUrl: String = ""
    var videos: [String] = []
    var detailImageList: [String] = []
    var exclusive: SIGoodsDetailExclusiveodel?
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let appImageUrl = try? container.decode(String.self, forKey: CodingKeys.appImageUrl) {
            self.appImageUrl = appImageUrl
        }
        if let videos = try? container.decode([String].self, forKey: CodingKeys.videos) {
            self.videos = videos
        }
        if let detailImageList = try? container.decode([String].self, forKey: CodingKeys.detailImageList) {
            self.detailImageList = detailImageList
        }
        if let exclusive = try? container.decode(SIGoodsDetailExclusiveodel.self, forKey: CodingKeys.exclusive) {
            self.exclusive = exclusive
        }
    }
}

enum SIGoodsDetailLableType: String, Codable {
    /// 预售
    case PRESALE
    /// 券
    case COUPON
    /// 条件 满减
    case CONDITION
}

/// 营销标签
class SIGoodsDetailActivityModel: Codable {
    var labelList: [SIGoodsDetailLableModel] = []
    var giftProductInfo: SIGoodsDetailGiftModel?
    
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let labelList = try? container.decode([SIGoodsDetailLableModel].self, forKey: .labelList) {
            self.labelList = labelList
        }
        if let giftProductInfo = try? container.decode(SIGoodsDetailGiftModel.self, forKey: .giftProductInfo) {
            self.giftProductInfo = giftProductInfo
        }
    }
}

/// 营销标签 赠品显示
class SIGoodsDetailGiftModel: Codable {
    var activityCode = ""
    // 赠品最小数量
    var mainProductMinQuantity = 0
    var conditionActivityType: ActivityCategory = .UNKOWN
    var showText = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let activityCode = try? container.decode(String.self, forKey: .activityCode) {
            self.activityCode = activityCode
        }
        if let showText = try? container.decode(String.self, forKey: .showText) {
            self.showText = showText
        }
        if let mainProductMinQuantity = try? container.decode(Int.self, forKey: .mainProductMinQuantity) {
            self.mainProductMinQuantity = mainProductMinQuantity
        }
        if let conditionActivityType = try? container.decode(ActivityCategory.self, forKey: .conditionActivityType) {
            self.conditionActivityType = conditionActivityType
        }
    }
}

/// 营销标签
class SIGoodsDetailLableModel: Codable {
    var code: String = ""
    var showText: String = ""
    var type: SIGoodsDetailLableType = .PRESALE
    // true表示已经领了
    var receive: Bool = false
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let code = try? container.decode(String.self, forKey: .code) {
            self.code = code
        }
        if let showText = try? container.decode(String.self, forKey: .showText) {
            self.showText = showText
        }
        if let type = try? container.decode(SIGoodsDetailLableType.self, forKey: .type) {
            self.type = type
        }
        if let receive = try? container.decode(Bool.self, forKey: .receive) {
            self.receive = receive
        }
    }
}

/// 价格/标题
class SIGoodsDetailPriceModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var productPrice: SIGoodsDetailPromiseInfoPriceModel = SIGoodsDetailPromiseInfoPriceModel()
    
    var rollingCopyList: [String] = []
    
    var labelList: [SIGoodsDetailLableModel] = []
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        
        if let productPrice = try? container.decode(SIGoodsDetailPromiseInfoPriceModel.self, forKey: CodingKeys.productPrice) {
            self.productPrice = productPrice
        }
        
        if let rollingCopyList = try? container.decode([String].self, forKey: CodingKeys.rollingCopyList) {
            self.rollingCopyList = rollingCopyList
        }
        if let labelList = try? container.decode([SIGoodsDetailLableModel].self, forKey: CodingKeys.labelList) {
            self.labelList = labelList
        }
    }
}

///价格
class SIGoodsDetailPromiseInfoPriceModel: Codable {
    ///最小价格
    var minSalePrice: String = ""
    ///最小价格
    var maxSalePrice: String = ""
    
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let minSalePrice = try? container.decode(String.self, forKey: .minSalePrice) {
            self.minSalePrice = minSalePrice
        }
        if let maxSalePrice = try? container.decode(String.self, forKey: .maxSalePrice) {
            self.maxSalePrice = maxSalePrice
        }
    }
}


class SIGoodsDetailPromiseInfoModel: Codable {
    var title: String = ""
    var content: String = ""
    var support: Bool = false
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let content = try? container.decode(String.self, forKey: .content) {
            self.content = content
        }
        if let support = try? container.decode(Bool.self, forKey: .support) {
            self.support = support
        }
    }
}

/// 服务保障
class SIGoodsDetailPromiseModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var promiseInfoList: [SIGoodsDetailPromiseInfoModel] = []
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let promiseInfoList = try? container.decode([SIGoodsDetailPromiseInfoModel].self, forKey: CodingKeys.promiseInfoList) {
            self.promiseInfoList = promiseInfoList
        }
    }
}

/// 标题
class SIGoodsDetailTitleModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var recommendText: String = ""
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let recommendText = try? container.decode(String.self, forKey: CodingKeys.recommendText) {
            self.recommendText = recommendText
        }
    }
}

/// 榜单
class SIGoodsDetailRankModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var name: String = ""
    
    var rankType: NewTotalRankDetailType = .none
    
    var categoryCode: String = ""
    
    var ranking: Int = 1
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let name = try? container.decode(String.self, forKey: CodingKeys.name) {
            self.name = name
        }
        if let rankType = try? container.decode(NewTotalRankDetailType.self, forKey: CodingKeys.rankType) {
            self.rankType = rankType
        }
        if let categoryCode = try? container.decode(String.self, forKey: CodingKeys.categoryCode) {
            self.categoryCode = categoryCode
        }
        if let ranking = try? container.decode(Int.self, forKey: CodingKeys.ranking) {
            self.ranking = ranking
        }
    }
}

/// 作者
class SIGoodsDetailAuthorModel: Codable {
    var code: String = ""
    var name: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let code = try? container.decode(String.self, forKey: .code) {
            self.code = code
        }
        if let name = try? container.decode(String.self, forKey: .name) {
            self.name = name
        }
    }
}

/// 出版社
class SIGoodsDetailPressModel: Codable {
    var name: String = ""
    var h5Url: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let name = try? container.decode(String.self, forKey: .name) {
            self.name = name
        }
        if let h5Url = try? container.decode(String.self, forKey: .h5Url) {
            self.h5Url = h5Url
        }
    }
}

/// SKU
class SIGoodsDetailSkuModel: Codable {
    var checkedSkuCode: String = ""
    var checkedSkuName: String = ""
    var imageList: [String] = []
    var count: Int = 0
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let checkedSkuCode = try? container.decode(String.self, forKey: .checkedSkuCode) {
            self.checkedSkuCode = checkedSkuCode
        }
        if let checkedSkuName = try? container.decode(String.self, forKey: .checkedSkuName) {
            self.checkedSkuName = checkedSkuName
        }
        if let imageList = try? container.decode([String].self, forKey: .imageList) {
            self.imageList = imageList
        }
        if let count = try? container.decode(Int.self, forKey: .count) {
            self.count = count
        }
    }
}

/// SKU 作者 出版社
class SIGoodsDetailInfoModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var skuInfo: SIGoodsDetailSkuModel = SIGoodsDetailSkuModel()
    
    var authorList: [SIGoodsDetailAuthorModel] = []
    var pressInfo: SIGoodsDetailPressModel = SIGoodsDetailPressModel()
    
    /// 赠品（便于本地显示处理）
    var giftProductInfo: SIGoodsDetailGiftModel?
    
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let skuInfo = try? container.decode(SIGoodsDetailSkuModel.self, forKey: CodingKeys.skuInfo) {
            self.skuInfo = skuInfo
        }
        
        if let authorList = try? container.decode([SIGoodsDetailAuthorModel].self, forKey: CodingKeys.authorList) {
            self.authorList = authorList
        }
        if let pressInfo = try? container.decode(SIGoodsDetailPressModel.self, forKey: CodingKeys.pressInfo) {
            self.pressInfo = pressInfo
        }
        if let giftProductInfo = try? container.decode(SIGoodsDetailGiftModel.self, forKey: CodingKeys.giftProductInfo) {
            self.giftProductInfo = giftProductInfo
        }
        
    }
}

/// banner
class SIGoodsDetailBannerModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var imgUrl: String = ""
    
    var skipValue: String = ""
    
    var skipName: String = ""
    
    var subSkipType: Int = 0
    
    var subSkipValue: String = ""
    
    var linkType: QNewLinkType = .NONE
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let skipValue = try? container.decode(String.self, forKey: CodingKeys.skipValue) {
            self.skipValue = skipValue
        }
        if let skipName = try? container.decode(String.self, forKey: CodingKeys.skipName) {
            self.skipName = skipName
        }
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
        if let linkType = try? container.decode(QNewLinkType.self, forKey: CodingKeys.linkType) {
            self.linkType = linkType
        }
    }
}

/// web
class SIGoodsDetailWebModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var h5Url: String = ""
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let h5Url = try? container.decode(String.self, forKey: CodingKeys.h5Url) {
            self.h5Url = h5Url
        }
    }
}

/// 底部预售
class SIGoodsDetailPresaleInfoModel: Codable {
    var startShowText: String = ""
    var endShowText: String = ""
    var startTime: String = ""
    var id: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let startShowText = try? container.decode(String.self, forKey: .startShowText) {
            self.startShowText = startShowText
        }
        if let endShowText = try? container.decode(String.self, forKey: .endShowText) {
            self.endShowText = endShowText
        }
        if let startTime = try? container.decode(String.self, forKey: .startTime) {
            self.startTime = startTime
        }
        if let id = try? container.decode(String.self, forKey: .id) {
            self.id = id
        }
    }
}

/// 底部秒杀
class SIGoodsDetailSeckillInfoModel: Codable {
    var showText: String = ""
    var hasInActivitySession: Bool = false
    var hasInReleaseCalendar: Bool = false
    var linkType: QNewLinkType = .NONE
    var skipValue: String = ""
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let showText = try? container.decode(String.self, forKey: .showText) {
            self.showText = showText
        }
        if let hasInActivitySession = try? container.decode(Bool.self, forKey: .hasInActivitySession) {
            self.hasInActivitySession = hasInActivitySession
        }
        
        if let hasInReleaseCalendar = try? container.decode(Bool.self, forKey: .hasInReleaseCalendar) {
            self.hasInReleaseCalendar = hasInReleaseCalendar
        }
        if let skipValue = try? container.decode(String.self, forKey: .skipValue) {
            self.skipValue = skipValue
        }
        if let linkType = try? container.decode(QNewLinkType.self, forKey: .linkType) {
            self.linkType = linkType
        }
    }
}

/// 底部按钮类型
public enum SIGoodsDetailActionType: String, Codable {
    case CART
    case SUBSCRIBE_PRESALE
    case SUBSCRIBED_PRESALE
    case BUY_PRESALE
    case PRESALE_SOLD_OUT
    case ARRIVAL_REMINDER
    case BUY_NOW
    case BUY_NOT_SUPPORTED
    case SECKILL_IN_PROGRESS
    /// 立即购买置灰
    case BUY_NOW_DISABLED
    ///
    case CART_DISABLED
}

/// 商品详情底部
class SIGoodsDetailBottomModel: Codable {
    var collected: Bool = false
    var presaleInfo: SIGoodsDetailPresaleInfoModel?
    var seckillInfo: SIGoodsDetailSeckillInfoModel?
    var onSaleInfo: SIGoodsDetailOnSaleInfoModel?
    var buttonList: [SIGoodsDetailActionType] = []
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let collected = try? container.decode(Bool.self, forKey: .collected) {
            self.collected = collected
        }
        if let presaleInfo = try? container.decodeIfPresent(SIGoodsDetailPresaleInfoModel.self, forKey: .presaleInfo) {
            self.presaleInfo = presaleInfo
        }
        if let seckillInfo = try? container.decodeIfPresent(SIGoodsDetailSeckillInfoModel.self, forKey: .seckillInfo) {
            self.seckillInfo = seckillInfo
        }
        if let buttonList = try? container.decode([SIGoodsDetailActionType].self, forKey: .buttonList) {
            self.buttonList = buttonList
        }
        if let onSaleInfo = try? container.decode(SIGoodsDetailOnSaleInfoModel.self, forKey: .onSaleInfo) {
            self.onSaleInfo = onSaleInfo
        }
    }
}

class SIGoodsDetailOnSaleInfoModel: Codable {
    var showText: String = ""
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let showText = try? container.decode(String.self, forKey: .showText) {
            self.showText = showText
        }
    }
}

class SIGoodsDetailModel: Codable {
    var cardList: [SICardModel<SIGoodsDetailCellEnum>] = [SICardModel<SIGoodsDetailCellEnum>]()
    var bottomInfo: SIGoodsDetailBottomModel = SIGoodsDetailBottomModel()
    var spuInfo: SIGoodsDetailSpuInfoModel = SIGoodsDetailSpuInfoModel()
    var shareInfo: SIGoodsDetailShareModel?
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let cardList = try? container.decode([SICardModel<SIGoodsDetailCellEnum>].self, forKey: .cardList) {
            self.cardList = cardList
        }
        if let bottomInfo = try? container.decodeIfPresent(SIGoodsDetailBottomModel.self, forKey: .bottomInfo) {
            self.bottomInfo = bottomInfo
        }
        if let spuInfo = try? container.decodeIfPresent(SIGoodsDetailSpuInfoModel.self, forKey: .spuInfo) {
            self.spuInfo = spuInfo
        }
        if let shareInfo = try? container.decode(SIGoodsDetailShareModel.self, forKey: .shareInfo) {
            self.shareInfo = shareInfo
        }
    }
}

class SIGoodsDetailSpuInfoModel: Codable {
    var spuCode: String = ""
    var spuType: Int = 1
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let spuType = try? container.decodeIfPresent(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
    }
}

class SIGoodsDetailCategoryTreeInfoModel: Codable {
    var categoryCode: String = ""
    var categoryName: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let categoryCode = try? container.decode(String.self, forKey: .categoryCode) {
            self.categoryCode = categoryCode
        }
        if let categoryName = try? container.decodeIfPresent(String.self, forKey: .categoryName) {
            self.categoryName = categoryName
        }
    }
}

class SIGoodsDetailCategoryTreeModel: SICardInfoModel {
    var isReset: Bool = true
    
    var title: String = ""
    
    var cardType: String?
    
    var isEffective: Bool = true
    
    var collectionViewOffsets: CGPoint = .zero
    
    var layoutOffsets: CGPoint = .zero
    
    var frontCategoryTree: [SIGoodsDetailCategoryTreeInfoModel] = []
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let frontCategoryTree = try? container.decode([SIGoodsDetailCategoryTreeInfoModel].self, forKey: CodingKeys.frontCategoryTree) {
            self.frontCategoryTree = frontCategoryTree
        }
    }
}

/// 分享
class SIGoodsDetailShareModel: Codable {
    var h5Url: String = ""
    var author: String = ""
    var spuShareSubTitle: String = ""
    var spuShareImage: String = ""
    var spuPosterImage: String = ""
    var spuShareTitle: String = ""
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let h5Url = try? container.decode(String.self, forKey: .h5Url) {
            self.h5Url = h5Url
        }
        if let author = try? container.decodeIfPresent(String.self, forKey: .author) {
            self.author = author
        }
        if let spuShareSubTitle = try? container.decodeIfPresent(String.self, forKey: .spuShareSubTitle) {
            self.spuShareSubTitle = spuShareSubTitle
        }
        if let spuShareImage = try? container.decodeIfPresent(String.self, forKey: .spuShareImage) {
            self.spuShareImage = spuShareImage
        }
        if let spuPosterImage = try? container.decodeIfPresent(String.self, forKey: .spuPosterImage) {
            self.spuPosterImage = spuPosterImage
        }
        if let spuShareTitle = try? container.decodeIfPresent(String.self, forKey: .spuShareTitle) {
            self.spuShareTitle = spuShareTitle
        }
    }
}

/// 刷新
class SIGoodsDetailRefreshModel: Codable {
    var marketingLabelList: [SIGoodsDetailLableModel] = []
    var userBehaviorInfo: SIGoodsDetailUserInfoModel = SIGoodsDetailUserInfoModel()
    var giftProductInfo: SIGoodsDetailGiftModel?
    
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let marketingLabelList = try? container.decode([SIGoodsDetailLableModel].self, forKey: .marketingLabelList) {
            self.marketingLabelList = marketingLabelList
        }
        if let userBehaviorInfo = try? container.decodeIfPresent(SIGoodsDetailUserInfoModel.self, forKey: .userBehaviorInfo) {
            self.userBehaviorInfo = userBehaviorInfo
        }
        if let giftProductInfo = try? container.decodeIfPresent(SIGoodsDetailGiftModel.self, forKey: .giftProductInfo) {
            self.giftProductInfo = giftProductInfo
        }
    }
}

class SIGoodsDetailUserInfoModel: Codable {
    var collected: Bool = false
    var presaleSubscribed: Bool = false
    init() {}
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let collected = try? container.decodeIfPresent(Bool.self, forKey: .collected) {
            self.collected = collected
        }
        if let presaleSubscribed = try? container.decodeIfPresent(Bool.self, forKey: .presaleSubscribed) {
            self.presaleSubscribed = presaleSubscribed
        }
    }
}
