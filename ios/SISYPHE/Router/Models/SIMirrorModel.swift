//
//  SIMirrorStoreCategoryModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import HandyJSON

//MARK: - 普通店全部分类页面
class SIMirrorStoreCategoryModel: Codable  {
    /// 标题
    public var title: String = ""
    /// 站点
    public var stationCode: String = ""
    /// 门店类型
    public var storeStyle: StoreToolBarStyle = .conventional
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let stationCode = try? container.decode(String.self, forKey: CodingKeys.stationCode) {
            self.stationCode = stationCode
        }
        if let storeStyle = try? container.decode(StoreToolBarStyle.self, forKey: CodingKeys.storeStyle) {
            self.storeStyle = storeStyle
        }
    }

    enum CodingKeys: String, CodingKey {
        case title
        case stationCode
        case storeStyle
    }
}

//MARK: - 跳转首页
class SIAppMainModel: Codable {
    /// 下标
    public var index: Int = 0
    /// 延迟(秒)
    public var delay: Int = 0
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let index = try? container.decode(Int.self, forKey: CodingKeys.index) {
            self.index = index
        }
        if let delay = try? container.decode(Int.self, forKey: CodingKeys.delay) {
            self.delay = delay
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case index
        case delay
    }
}

//MARK: - 榜单详情
class SIBrandDetailRouteModel: Codable, Equatable {
    
    public var type: NewTotalRankDetailType = .category
    public var code: String = ""
    public var fatherCode: String = ""
    public var timeType: RankDetailTimeType = .day

    static func == (lhs: SIBrandDetailRouteModel, rhs: SIBrandDetailRouteModel) -> Bool {
        return lhs.type == rhs.type &&
        lhs.code == rhs.code &&
        lhs.fatherCode == rhs.fatherCode
    }
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let type = try? container.decode(NewTotalRankDetailType.self, forKey: CodingKeys.type) {
            self.type = type
        }
        if let code = try? container.decode(String.self, forKey: CodingKeys.code) {
            self.code = code
        }
        if let fatherCode = try? container.decode(String.self, forKey: CodingKeys.fatherCode) {
            self.fatherCode = fatherCode
        }
        if let timeType = try? container.decode(RankDetailTimeType.self, forKey: CodingKeys.timeType) {
            self.timeType = timeType
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case type
        case code
        case fatherCode
        case timeType
    }
    
}

//MARK: - 搜索
class SISearchRouteInfo: Codable {
    /** 搜索底纹词*/
    public var searchShading: String?
    /** 来源页面 */
    public var sourceFrom: String?
    /** 微博 */
    public var shadings: [ShadingWordModel]?
    
    public var keywords: String?
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let searchShading = try? container.decode(String.self, forKey: CodingKeys.searchShading) {
            self.searchShading = searchShading
        }
        if let sourceFrom = try? container.decode(String.self, forKey: CodingKeys.sourceFrom) {
            self.sourceFrom = sourceFrom
        }
        if let shadings = try? container.decode([ShadingWordModel].self, forKey: CodingKeys.shadings) {
            self.shadings = shadings
        }
        if let keywords = try? container.decode(String.self, forKey: CodingKeys.keywords) {
            self.keywords = keywords
        }
    }
}

public class SISearchPressProductnfo: Codable {
    
    /// 搜索出版社名称
    var searchPressSearchName:String = ""
    /// 搜索类型
    var searchPressSearchType:String = ""
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
  
        if let searchPressSearchName = try? container.decode(String.self, forKey: CodingKeys.searchPressSearchName) {
            self.searchPressSearchName = searchPressSearchName
        }
        if let searchPressSearchType = try? container.decode(String.self, forKey: CodingKeys.searchPressSearchType) {
            self.searchPressSearchType = searchPressSearchType
        }
       
    }
    
}

//MARK: - 活动详情

class SIActivityDetailModel: Codable {
    
    /// 商品活动code
    public var goodsActivityCode: String = ""
    
    /// 活动规则code
    public var goodsActivityRuleCode: String = ""
    
    /// 商品活动规则状态类型
    public var  goodsActivityStatusType: ActivityType = .UNKOWN
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let goodsActivityCode = try? container.decode(String.self, forKey: CodingKeys.goodsActivityCode) {
            self.goodsActivityCode = goodsActivityCode
        }
        if let goodsActivityRuleCode = try? container.decode(String.self, forKey: CodingKeys.goodsActivityRuleCode) {
            self.goodsActivityRuleCode = goodsActivityRuleCode
        }
        if let goodsActivityStatusType = try? container.decode(ActivityType.self, forKey: CodingKeys.goodsActivityStatusType) {
            self.goodsActivityStatusType = goodsActivityStatusType
        }
    }
}

//MARK: - 多作者弹窗 - 商详
class SIAuthorListSheetModel: Codable {
    
    /// 标题
    var title = "作者"
    /// 作者/译者等 列表
    var list = [SIGoodsDetailAuthorModel]()
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let list = try? container.decode([SIGoodsDetailAuthorModel].self, forKey: CodingKeys.list) {
            self.list = list
        }
    }
}
