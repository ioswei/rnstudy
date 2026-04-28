//
//  HomeKingKongModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum HomeLinkType: String, HandyJSONEnum {
    /// 门店找书
    case APP_STORE_SEARCH_BOOK
    /// 重磅发售
    case APP_HEAVYWEIGHT_RELEASE
    /// 榜单
    case APP_LIST
    /// 新书
    case APP_NEW_BOOK
    /// 主题选书
    case APP_THEME_BOOK_SELECTION
    /// 每日荐书
    case APP_DAILY_RECOMMENDATION
    /// 分类
    case APP_CLASSIFICATION
    /// 书单
    case APP_BOOK_LIST
    /// 书摘书评
    case APP_DIGEST_BOOK_REVIEW
    /// 我的卡包
    case APP_MY_CARD_BAG
    /// 我的积分
    case APP_MY_POINTS
    /// 新人专区
    case APP_NEW_USER_ZONE
    case NONE
}

class HomeKingKongModel: HandyJSON {

/// 飘红配置 string
    var floatingRed:String =  ""
///  string
    var imgUrl:String =  ""
/// 可用值:CATEGORY,CHANNEL,FIXED_TYPE string
    var linkType:MallKingKongType = .NONE
///  string
    var name:String =  ""
///  string
    var skipPageCode:String =  ""
///  string
    var skipPageName:String =  ""
    
    /// 通用跳转类型
    var jumpType: QNewLinkType = .NONE
    /// 首页跳转类型
    var homeType: HomeLinkType = .NONE
    
    func didFinishMapping() {
        if linkType != .CATEGORY {
            jumpType = QNewLinkType.init(rawValue: skipPageCode) ?? .NONE
            homeType = HomeLinkType.init(rawValue: skipPageCode) ?? .NONE
        }
    }

    required init() {}

}
