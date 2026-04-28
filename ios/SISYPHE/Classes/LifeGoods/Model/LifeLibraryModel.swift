//
//  LifeLibraryModel.swift
//  SISYPHE
//
//  Created by blank on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

class LifeLibrarySubAdverModel: LifeLibraryAdverModel {
    var imgs: [LifeLibraryAdverModel] = [LifeLibraryAdverModel]()

    required init() {}
}

class LifeLibrarySubModel: HandyJSON {
    var goodsInfo: LifeLibrarySubGoodsModel?
    var advert: LifeLibrarySubAdverModel = LifeLibrarySubAdverModel()
    required init() {}
}

class LifeLibrarySubGoodsModel: GoodsResultModel {
    var label: PopularNewProductTagType?
    var height: CGFloat = 0
    var titleAttributedString: NSAttributedString = NSAttributedString()
    var priceAttributedString: NSAttributedString = NSAttributedString()

    required init() {}

//    lazy var maxLineAtt:NSAttributedString = {
//        let maxQute = NSTextAttachment()
//        maxQute.image = UIImage()
//        maxQute.bounds = CGRect(x: 0, y: 0, width: 4, height: 16)
//        let maxLineAtt = NSAttributedString(attachment: maxQute)
//        return maxLineAtt
//    }()
//
//    /// 预售标签
//    lazy var bookingImageString:NSAttributedString = {
//        let bookingQute = NSTextAttachment()
//        bookingQute.image = UIImage.init(named: "nb_item_bing")
//        bookingQute.bounds = CGRect(x: 0, y: -3, width: 28, height: 16)
//        let att = NSAttributedString(attachment: bookingQute)
//        return att
//    }()

    override func didFinishMapping() {
        super.didFinishMapping()
        height = LifeLibrarySubCell.imgaeHeight + LifeLibrarySubCell.titleTop + LifeLibrarySubCell.priceBottom
        if goodsActivityDTOS?.count ?? 0 > 0 || spuAdvanceSale > 0 {
            height = height + LifeLibrarySubCell.priceTopShowActivity + LifeLibrarySubCell.activityDisplayTop + LifeLibrarySubCell.activityDisplayHieght
        } else {
            height = height + LifeLibrarySubCell.priceTop
        }
        // 价格

        var price = ""
        if minSalePrice == maxSalePrice {
            price = "￥\(String(format: "%.2f", minSalePrice))"
        } else {
            price = "￥\(String(format: "%.2f", minSalePrice))-￥\(String(format: "%.2f", maxSalePrice))"
        }

        let attributedPrice = NSMutableAttributedString(
            string: price)
        attributedPrice.addAttribute(
            .font, value: LifeLibrarySubCell.priceSymbolFont, range: NSRange(location: 0, length: 1))
        attributedPrice.addAttribute(
            .font, value: LifeLibrarySubCell.priceFont, range: NSRange(location: 1, length: price.count - 1))
        priceAttributedString = attributedPrice
        height = height + heightOfAttributedString(priceAttributedString)

        // 标题
        let attr = NSMutableAttributedString(string: "")

        let p = NSMutableParagraphStyle()
        p.lineSpacing = (16 - LifeLibrarySubCell.titleFont.lineHeight)
        p.lineBreakMode = .byTruncatingTail
//        if self.spuAdvanceSale > 0 {
//            //预售标识
//            attr.append(bookingImageString)
//            attr.append(maxLineAtt)
//            attr.append(NSAttributedString.init(string: self.appShowName))
//            attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
//            attr.addAttribute(.font, value: LifeLibrarySubCell.titleFont as Any, range: NSMakeRange(0, attr.length))
//        } else {
        attr.append(NSAttributedString(string: appShowName))
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: LifeLibrarySubCell.titleFont as Any, range: NSMakeRange(0, attr.length))
//        }
        titleAttributedString = attr
        height = height + labelHeightForComment(font: LifeLibrarySubCell.titleFont, width: LifeLibrarySubCell.cellWidth - LifeLibrarySubCell.titleMargin * 2)
    }

    private func labelHeightForComment(font: UIFont, width: CGFloat) -> CGFloat {
        let label = UILabel()
        label.font = font
        label.frame = CGRect(x: 0, y: 0, width: width, height: CGFloat(MAXFLOAT))
        label.attributedText = titleAttributedString
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 0
        label.sizeToFit()
        return label.height > 37 ? 37 : label.height
    }

    // 计算富文本的高度
    func heightOfAttributedString(_ attributedString: NSAttributedString) -> CGFloat {
        let height = attributedString.boundingRect(with: CGSize(width: LifeLibrarySubCell.cellWidth - 2 * LifeLibrarySubCell.titleMargin, height: CGFloat(MAXFLOAT)), options: [.usesLineFragmentOrigin, .usesFontLeading], context: nil).height
        return ceil(height)
    }
}

///// 文创首页 更多推荐配置tab
// class LifeLibrarySearchModel: HandyJSON , Equatable {
//
//    static func == (lhs: LifeLibrarySearchModel, rhs: LifeLibrarySearchModel) -> Bool {
//        return lhs.shadingKey == rhs.shadingKey
//    }
//
//    /// 词条
//    var shadingKey = ""
//
//    required init() {}
//
// }

enum LifeLibraryMoreRecommendTabType: String, HandyJSONEnum {
    case CHOICENESS /// 精选
    case GOODS_GROUP /// 商品分类
    case CULTURAL_CLASSIFY /// 分类
}

/// 文创首页 更多推荐配置tab
class LifeLibraryMoreRecommendTabModel: HandyJSON, Equatable {
    static func == (lhs: LifeLibraryMoreRecommendTabModel, rhs: LifeLibraryMoreRecommendTabModel) -> Bool {
        return lhs.tabName == rhs.tabName &&
            lhs.tabType == rhs.tabType &&
            lhs.tabValue == rhs.tabValue
    }

    /// tab名称
    var tabName = ""

    /// tab类型,可用值:CHOICENESS,GOODS_GROUP,CULTURAL_CLASSIFY    string
    var tabType: LifeLibraryMoreRecommendTabType = LifeLibraryMoreRecommendTabType.CHOICENESS

    /// tab值. 当tabType=GOODS_GROUP时，值为商品组ID。当tabType=CULTURAL_CLASSIFY时，值为分类编码    string
    var tabValue = ""
    required init() {}
}

/// 文创首页 营销楼层 推荐
class LifeLibraryFloorRecommendListModel: HandyJSON, Equatable {
    static func == (lhs: LifeLibraryFloorRecommendListModel, rhs: LifeLibraryFloorRecommendListModel) -> Bool {
        return lhs.imgUrl == rhs.imgUrl &&
            lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue
    }

    /// 推荐位配图
    var imgUrl = ""

    /// 跳转类型,可用
    var linkType: QNewLinkType = .NONE

    /// 跳转名称
    var skipName = ""

    /// 跳转值    string
    var skipValue = ""

    /// 二级跳转类型    integer
    var subSkipType: Int = 0

    /// 二级跳转值    string
    var subSkipValue = ""

    required init() {}
}

enum LifeLibraryFloorType: String, HandyJSONEnum {
    case STANDARD // 标准样式
    case CUSTOM // 自定义样式
}

/// 文创首页 营销楼层
class LifeLibraryFloorModel: HandyJSON, Equatable {
    static func == (lhs: LifeLibraryFloorModel, rhs: LifeLibraryFloorModel) -> Bool {
        return lhs.linkType == rhs.linkType &&
            lhs.bgImgUrl == rhs.bgImgUrl &&
            lhs.floorType == rhs.floorType &&
            lhs.id == rhs.id &&
            lhs.recommendQuantity == rhs.recommendQuantity &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.title == rhs.title
    }

    ///  楼层背景图    string
    var bgImgUrl = ""

    ///  楼层类型,可用值:STANDARD,CUSTOM    string
    var floorType: LifeLibraryFloorType = .STANDARD

    /// 文创馆营销楼层配置ID    integer
    var id: Int = 0

    /// 跳转类型
    var linkType: QNewLinkType = .NONE

    /// 推荐位列表
    var recommendList: [LifeLibraryFloorRecommendListModel] = [LifeLibraryFloorRecommendListModel]()

    /// 推荐位数量    integer
    var recommendQuantity: Int = 0

    var goods: [GoodsResultModel] = [GoodsResultModel]()

    /// 跳转名称
    var skipName = ""

    /// 跳转值    string
    var skipValue = ""

    /// 二级跳转类型    integer
    var subSkipType: Int = 0

    /// 二级跳转值    string
    var subSkipValue = ""

    /// 楼层标题
    var title = ""

    required init() {}
}

/// 文创首页 广告区域
class LifeLibraryAdverModel: HandyJSON, Equatable {
    static func == (lhs: LifeLibraryAdverModel, rhs: LifeLibraryAdverModel) -> Bool {
        return lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.title == rhs.title &&
            lhs.type == rhs.type &&
            lhs.upTime == rhs.upTime
    }

    /// anonymous/culturalcreative/adconfig/list
    /// 商品图片
    ///
    var imageUrl = ""

    var imgUrl = ""

    /// 跳转枚举字符,
    var linkType: QNewLinkType = .NONE

    /// 跳转页面名称    string
    var skipName = ""

    /// 跳转页面值（跳转值）    string
    var skipValue = ""

    /// 跳转子类型    integer
    var subSkipType: Int = 0

    /// 跳转值子参数 如主题标签页的分类编码    string
    var subSkipValue = ""

    /// 标题
    var title = ""

    /// banner类型,可用值:A,B    string
    var type = ""

    /// 上架时间
    var upTime = ""

    required init() {}
}

///// 文创首页 文学畅销榜商品
// class LifeLibraryCulturalRrankGoodsIndoModel: HandyJSON , Equatable {
//
//    static func == (lhs: LifeLibraryCulturalRrankGoodsIndoModel, rhs: LifeLibraryCulturalRrankGoodsIndoModel) -> Bool {
//        return lhs.imgUrl == rhs.imgUrl &&
//        lhs.name == rhs.name
//    }
//
//    /// 商品图片
//    var imgUrl = ""
//
//    /// 商品图片
//    var name = ""
//
//    required init() {}
// }
//
///// 文创首页 文学畅销榜商品
// class LifeLibraryCulturalRrankGoodsModel: HandyJSON , Equatable {
//
//    static func == (lhs: LifeLibraryCulturalRrankGoodsModel, rhs: LifeLibraryCulturalRrankGoodsModel) -> Bool {
//        return lhs.rankTypeEnum == rhs.rankTypeEnum &&
//        lhs.title == rhs.title &&
//        lhs.goodsInfos == rhs.goodsInfos
//    }
//
//    /// 列表展示的商品名称和图片
//    var goodsInfos:[LifeLibraryCulturalRrankGoodsIndoModel] = [LifeLibraryCulturalRrankGoodsIndoModel]()
//
//    /// 排行榜类型,可用值:BA_TOTAL_RANKING,BA_FIRST_RANKING,BA_SECOND_RANKING,BA_THIRD_RANKING    string
//    var rankTypeEnum = ""
//
//    ///  排行榜名称
//    var title = ""
//
//    required init() {}
// }
//
///// 文创首页 文学畅销榜 底图
// class LifeLibraryCulturalRrankModel: HandyJSON {///anonymous/culturalcreative/rank/image
//    /// 图标链接
//    var imgUrl = ""
//
//    required init() {}
// }

/// 文创首页金刚区 分类
class LifeLibraryClassificationModel: HandyJSON, Equatable {
    static func == (lhs: LifeLibraryClassificationModel, rhs: LifeLibraryClassificationModel) -> Bool {
        return lhs.iconUrl == rhs.iconUrl &&
            lhs.id == rhs.id &&
            lhs.linkType == rhs.linkType &&
            lhs.showName == rhs.showName &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.sort == rhs.sort &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue
    }

    /// 图标链接
    var iconUrl = ""

    /// 自增id
    var id: Int = 0

    /// 跳转类型
    var linkType: QNewLinkType = .NONE

    /// 展示名称    string
    var showName = ""

    /// 跳转页面名称 string
    var skipName = ""

    /// 跳转值    string
    var skipValue = ""

    /// 序号    integer
    var sort: Int = 0

    ///  跳转子类型    integer
    var subSkipType: Int = 0

    /// 跳转值子参数
    var subSkipValue: String = ""

    required init() {}
}
