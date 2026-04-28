//
//  SeachModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/30.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

enum EntranceType: Int {
    case goods,
         summary,
         bestMatch, /// 最佳匹配
         recommend,  /// 推荐
         noData  /// 无数据
}

/// 文章
class SeachArticleData: HandyJSON {
    required init() {}
    ///总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [ArticleListModel]?
    ///是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.list <-- "records"
        mapper <<< self.pageNum <-- "current"
    }
    func didFinishMapping() {
        self.isLastPage = !self.hasNextPage
    }
    
}

//商品
class SearchGoodsData: HandyJSON {

    required init() {}
    ///总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 当前页面条数
    var pageSzie: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [GoodsResultModel]?
    ///是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.list <-- "records"
        mapper <<< self.pageNum <-- "current"
        mapper <<< self.pageSzie <-- "size"
    }
    func didFinishMapping() {
        self.isLastPage = !self.hasNextPage
    }
}

/// 可销售 状态 1.11.1增加判断是否可销售  商品中心管控状态 DO_NOT_SALE:不可销售 WITHOUT_RETURN:不可退货 DO_NOT_PURCHASE:不可进货 CP_SUSPEND_SALES:暂停卖券 NON_REFUNDABLE:不可退库

enum GoodsControlStatusStyle: String, SysAnalytics, HandyJSONEnum {
    case DO_NOT_SALE = "DO_NOT_SALE" //不可销售
    case WITHOUT_RETURN = "WITHOUT_RETURN" //不可退货
    case DO_NOT_PURCHASE = "DO_NOT_PURCHASE" //不可进货
    case CP_SUSPEND_SALES = "CP_SUSPEND_SALES" //暂停卖券
    case NON_REFUNDABLE = "NON_REFUNDABLE" //不可退库
}

class GoodsResultModel: HandyJSON, TagPropertyProtocol, Equatable {
    
    static func == (lhs: GoodsResultModel, rhs: GoodsResultModel) -> Bool {
        return lhs.spuCode == rhs.spuCode && lhs.uuid == rhs.uuid
    }
    required init() {
    }
    
    func hash(into hasher: inout Hasher) {
        hasher.combine(spuCode)
        hasher.combine(uuid)
    }
    
    var uuid = UUID()
    
    /// 足迹使用，创建的时间
    var createTime = ""
    var createDay: String {
        return createTime.components(separatedBy: " ").first ?? ""
    }
    var exts: [LifeSkuModel]?          //skuModel
    /// 内容简介
    var contentBrief: String = ""
    //判断（1：渲染推荐原因 2：渲染内容简介）少儿馆用
    var judgment = 0
    /// 作家信息
    var authorAdapter: [AuthorModel]?  //作者 ,
    var showAuthor = [AuthorModel]()  //展示作者信息(有作者展示作者，没有作者展示译者),
    /// 商品类型：1.书籍；3.文创；
    var spuType = 1
    /// 是否售罄(缺货)
    var ifSoldOut = false
    /// 是否过期(是否下架)
    var ifExpired = false
    /// 品管推荐？？？
    var operatorRecommend: String?
    /// 最大售价（仅非书）
    var maxSalePrice = 0.0
    /// 书类商品划线价
    var standardPrice = 0.0
    /// 商品spuCode
    var spuCode = ""
    /// 商品spuName
    var spuName = ""
    /// 最低划线价（仅非书）
    var minStandardPrice = 0.0
    /// 最低售价（仅非书）
    var minSalePrice = 0.0
    /// 商品名称
    var appShowName = ""
    /// 作者信息
    var authorName = ""
    /// 商品图片
    var appImgUrl: String?
    /// 运营广告？？？
    var operatorAdvertise: String?
    /// 出版社名称
    var pressName: String?
    /// 店铺用的出版信息
    var pressInfo: PressInfoModel?
    /// 最大划线价（仅非书）
    var maxStandardPrice = 0.0
    /// 书类商品售价
    var salePrice = 0.0
    
    /// 2.1.0后台新定义价格字段
    var price = 0.0
    
    /// spu上架状态0全部下架1部分下架2上架
    var spuPublishStatus = 0
    /// 商品是否预售：0.否；1.是。
    var spuAdvanceSale = 0
    /// sku信息
    var lifeModel: LifeModel?
    /// 站点信息?
    var stationsDTO: GoodsStationsDTO?
    /// 一级前台分类展示名称
    var firstCategoryName: String?
    ///前台类目Code
    var frontCategoryCode: String = ""
    ///用于镜像店八大分类判断
    var showCategoryCode: String?
    ///商品开售状态：0.未开售；1.全部SKU开售；2.部分SkU开售"
    var onSaleStatus: Int = 1
    /// 是否收藏
    var isCollection = true
    /// 最小年龄
    var minAge = -1
    /// 最大年龄
    var maxAge = -1
    
    /// 是否是只送不卖
    var unSale = 0
    /// 商品skuCode
    var skuCode = ""
    /// 样式类型(1-图书+文创、2-文创)。根据该类型确定列表是否为混排或者文创
    var styleType = 1
    /// 可销售 状态 1.11.1增加判断是否可销售  商品中心管控状态 DO_NOT_SALE:不可销售 WITHOUT_RETURN:不可退货 DO_NOT_PURCHASE:不可进货 CP_SUSPEND_SALES:暂停卖券 NON_REFUNDABLE:不可退库
    var centerControlStatus:GoodsControlStatusStyle?
    /// 不可搜索
    var openSearch = 0
    ///2.4.0营销新增
    /// 是否是组合
    var isCombo = false
    /// 组合商品包含商品数量
    var comboProductNum = 0
    /// 组件集合
    var comboGroupList: [GroupGoodsListModel] = [GroupGoodsListModel]()
    
    var ugcAuthorName = ""
    var authorDisplayText: String {
        return AuthorModel.joinedAuthorName(at: self.showAuthor)
    }
    var pressDisplayText: String {
        return self.pressInfo?.pressName ?? self.pressName ?? ""
    }
    
    // 出版时间 - 1.9.1
    var pressPublishDate = ""
    
    /// 三个一组，有一个包含有活动高度都要一致
    var groupIsActivity: Bool = false
    /// 商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    /// 前台类目集合
    var frontCategory: [Category]? {
        didSet{
            self.didFinishMapping()
        }
    }
    ///上新标签, TODAY("今日上新"), THREEDAYS("三天上新"),WEEK("本周上新"),MONTH("本月上新"),可用值:TODAY,THREEDAYS,WEEK,MONTH
    var timeTag: String?
    
    var stationCode: String?
    var stationName: String?
    
    class func checkGoodsGroupIsActivity(_ goodsList: [GoodsResultModel]) {
        goodsList.forEach(slice: 3) { groupedGoods in
            let isActivity = groupedGoods.contains(where: { ($0.goodsActivityDTOS?.count ?? 0) > 0 })
            groupedGoods.forEach({ $0.groupIsActivity = isActivity })
        }
    }
    
    func getUGCAuthorName() -> String{
        if ugcAuthorName.isEmpty {
            if self.authorDisplayText.isEmpty {
                return self.authorName
            } else {
                return self.authorDisplayText
            }
        } else {
            return ugcAuthorName
        }
    }
    
    /// 商品打标 - 1.15.0
    var spuSubjectTag: GoodsTagModel = GoodsTagModel()
//    /// 运营标签 - 1.15.0
//    var operationType: GoodsOperationType = .none
//    /// 特色标签 - 1.15.0
//    var featureType: GoodsFeatureType = .none

    func didFinishMapping() {
//        /// 运营标签
//        if spuSubjectTag.hasPopularity {
//            operationType = .hot
//        } else if spuSubjectTag.hasNew {
//            operationType = .new
//        } else {
//            operationType = .none
//        }
//
//        /// 特色标签
//        if spuSubjectTag.hasSisypheMade {
//            featureType = .sisyphe
//        } else if spuSubjectTag.hasExclusiveCultural {
//            featureType = .life
//        } else if spuSubjectTag.hasExclusiveChannel {
//            featureType = .channel
//        } else {
//            featureType = .none
//        }
        if appShowName.isEmpty {
            appShowName = spuName
        }
        
        if salePrice == 0 {
            salePrice = price
        }
        
        self.showAuthor = AuthorModel.filterAuthors(at: self.authorAdapter)
        if let categoryCode = self.frontCategory?.first(where: {!$0.categoryCode.hasPrefix("HDQ")})?.categoryCode {
            self.frontCategoryCode = categoryCode
            if self.frontCategoryCode.count >= 2 {
                self.showCategoryCode = String(self.frontCategoryCode.prefix(2))
            } else if self.frontCategoryCode.count >= 8 {
                self.showCategoryCode = String(self.frontCategoryCode.prefix(8))
            }
        }
    }
    
    /// 获取商品落地信息相关Codes（stationCode, spuCode, propCode, frontCategoryCode）
    func getGoodsInfoCodes() -> (String, String, String, String) {
        var stationCode = ShareData.instance.stationCode
        var propCode = ""
        var frontCategoryCode = ""
        
        if let stationsModel = self.stationsDTO{
            stationCode = stationsModel.stationCode
            
            if stationsModel.displayProps.count > 0 {
                propCode = stationsModel.displayProps.first ?? ""
            } else {
                 if stationCode == WillWinStationCode {
                     //问闻书店不二和文创
                     if let categoryCode = self.frontCategory?.first(where: {$0.categoryCode.hasPrefix(WillWinCategoryCodeWW) || $0.categoryCode.hasPrefix(WillWinCategoryCodeHDQB)})?.categoryCode {
                         if categoryCode.hasPrefix(WillWinCategoryCodeWW) {
                             frontCategoryCode = WillWinCategoryCodeWW
                         }
                         if categoryCode.hasPrefix(WillWinCategoryCodeHDQB) {
                             frontCategoryCode = WillWinCategoryCodeHDQB
                         }
                     }
                 } else {
                     //常规店铺不二和文创
                     if let categoryCode = self.frontCategory?.first(where: {$0.categoryCode.hasPrefix(ConventionalCategoryCodeBR) || $0.categoryCode.hasPrefix(ConventionalCategoryCodeA1)})?.categoryCode {
                         if categoryCode.hasPrefix(ConventionalCategoryCodeBR) {
                             frontCategoryCode = ConventionalCategoryCodeBR
                         }
                         if categoryCode.hasPrefix(ConventionalCategoryCodeA1) {
                             frontCategoryCode = ConventionalCategoryCodeA1
                         }
                     }
                 }
            }
        }
        
        return (stationCode, self.spuCode, propCode, frontCategoryCode)
    }
    
    /// 转换加购数据信息
    func conversionCartAddComboDetailModels() ->[CartAddComboDetailModel] {
        var addCartComboModels = [CartAddComboDetailModel]()
        self.comboGroupList.forEach {
           let addCartComboModel = CartAddComboDetailModel()
            /// 商品组合编码
            addCartComboModel.comboCode = $0.comboCode
            /// 商品组合名称
            addCartComboModel.comboName = ""
            /// 组件编码
            addCartComboModel.comboGroupCode = $0.comboGroupCode
            /// 组件名称
            addCartComboModel.comboGroupName = $0.comboGroupName
            /// 组件可选数量
            addCartComboModel.optionalNum = $0.optionalNum
            /// 商品sku编码
            addCartComboModel.skuCode = $0.currentSKU?.skuCode ?? ""
            /// 商品spu编码
            addCartComboModel.spuCode =  $0.currentSKU?.spuCode ?? ""
            
            addCartComboModels.append(addCartComboModel)
        }
        return addCartComboModels
    }
    
}

class ChildGoodsResult: HandyJSON , Equatable {
    static func == (lhs: ChildGoodsResult, rhs: ChildGoodsResult) -> Bool {
        return lhs.spuCode == rhs.spuCode
    }
    var spuCode = ""
    var skuCode = ""
    //判断（1：渲染推荐原因 2：渲染内容简介）
    var judgment = 0
    //推荐原因
    var recommendReason = ""
    //内容简介
    var contentBrief = ""
    var goodsSearchResponseDTO = GoodsResultModel()

    var selectSKUModel: LifeModel?  //选中skuModel
    private var _selected: Bool?
    var selected: Bool {
        get {
            return _selected ?? self.defaultChecked
        }
        set {
            _selected = newValue
        }
    }
    
    var defaultChecked: Bool {
        let extItem = self.goodsSearchResponseDTO.exts?.first
        if self.goodsSearchResponseDTO.ifExpired || self.goodsSearchResponseDTO.ifSoldOut || self.goodsSearchResponseDTO.onSaleStatus == 0 ||
            (self.goodsSearchResponseDTO.spuAdvanceSale != 0 && extItem?.advanceStatus == 0) || extItem?.centerControlAvailable == 0 || self.goodsSearchResponseDTO.centerControlStatus?.rawValue == GoodsControlStatusStyle.DO_NOT_SALE.rawValue {
            return false
        } else {
            return true
        }
    }
    
    func didFinishMapping() {
        self.selectSKUModel = self.goodsSearchResponseDTO.lifeModel
    }
    
    required init() {

    }
}

class GoodsStationsDTO: HandyJSON {
    ///上架时间
    var arriveTime: String = ""
    ///陈列价值
    var displayValue: String = ""
    ///区位编号
    var currentZoneDetail: String = ""
    ///陈列道具
    var displayProps: [String] = []
    ///站点编号
    var stationCode: String = ""
    ///区域名称
    var zoneName: String = ""
    required init() {

    }
}

class GoodsTagModel: HandyJSON {
    /// 是否有人气标签 boolean
    var hasPopularity = false
    /// 是否有新品标签 boolean
    var hasNew = false
    /// 是否有西西弗出品标签 boolean
    var hasSisypheMade = false
    /// 是否有独家渠道标签 boolean
    var hasExclusiveChannel = false
    /// 是否有独家文创标签 boolean
    var hasExclusiveCultural = false
    required init() {}
}


class SearchFeatureModel: HandyJSON {
    var uuid = UUID()
    /// 标题
    var title = ""
    /// 副标题
    var subTitle = ""
    /// 图片链接地址
    var imgUrl = ""

    /// 可用值:CATEGORY,CHANNEL,FIXED_TYPE string
    var linkType:MallKingKongType = .NONE
    var skipPageCode:QNewLinkType = .NONE
    
    required init() {}
    
    func didFinishMapping() {
        ///去除首末空格
        title = title.trimmingCharacters(in: .whitespaces)
        subTitle = subTitle.trimmingCharacters(in: .whitespaces)
    }
}


