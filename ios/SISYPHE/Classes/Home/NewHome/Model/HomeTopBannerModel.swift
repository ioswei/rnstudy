//
//  HomeTopBannerModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum HomeTopFontColorType: String {
    case white
    case blank
    func color() -> UIColor {
        if self == .white {
            return UIColor.white
        } else {
            return UIColor.black
        }
    }
}
class HomeTopBannerModel: HandyJSON {

/// 背景颜色 string
    var background:String = "#333333"
/// 跳转枚举字符,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS string
    var linkType:QNewLinkType = .NONE
/// 运营位名称 string
    var operationPositionName:String = ""
/// 运营位样式 string
    var operationPositionPatternUrl:String = ""
/// 跳转页面名称 string
    var skipName:String = ""
/// 跳转页面值（跳转值） string
    var skipValue:String = ""
/// 跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType:String = ""
/// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue:Int = 0
    /// 首页字体图标颜色 （1：浅色-2：深色）
    var fontIconColor = HomeTopColorType.dark

    required init() {}

}


enum HomeTopColorType: Int, HandyJSONEnum {
    case light = 1 //浅色
    case dark = 2 //深色
}
