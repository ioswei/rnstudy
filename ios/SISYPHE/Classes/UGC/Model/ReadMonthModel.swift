//
//  ReadMonthModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ReadMonthModel: HandyJSON {
    /// -1-否,1-是,可用值:-1,1
    var indexOperationOpen = ""
    /// 我的页面 勋章右边运营文案
    var operationCopywriting = ""
    /// 1-活动未开始,2-活动进行中,3-活动已结束,4-活动已关闭,可用值:1,2,3,4
    var readActivityState = ""
    /// 阅历运营位
    var firstOperation: ChildrenHotThemeModel?
    /// 活动回顾
    var readingEventCover: ChildrenHotThemeModel?
    /// 规则跳转配置
    var readingRule: ChildrenHotThemeModel?
    /// 底部运营位
    var secondOperation: ChildrenHotThemeModel?
    /// 广场入口
    var squareState: ReadMonthSquareStateModel?
    /// 勋章运营位
    var thirdOperation: ChildrenHotThemeModel?
    
    required init() {}
    
}

class ReadMonthSquareStateModel: HandyJSON {
    /// 广场入口banner
    var squareBannerImage = [String]()
    /// 广场入口是否开启
    var squareOpen = false
    /// 跳转页面值（跳转值） 左书单
    var leftSkipValue = ""
    var leftLinkType = ""
    /// 跳转页面值（跳转值） 右动态
    var rightSkipValue = ""
    var rightLinkType = ""
    
    /// bannner 跳转界面值
    var bannerLinkType = ""
    var bannerSkipValue = ""
   
    
    required init() {}
}

/// 初音未来
class ChuYinShopActitiveModel: HandyJSON {
    
    /// 运营位主键id integer(int64)
    var id: String = ""

    /// 跳转枚举字符,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS string
    var linkType: String = ""

    /// 运营位名称 string
    var operationPositionName: String = ""

    /// 运营位样式 string
    var operationPositionPatternUrl: String = ""

    /// 跳转页面名称 string
    var skipName: String = ""

    /// 跳转页面值（跳转值） string
    var skipValue: String = ""

    /// 跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType: Int = 0

    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""
    
    required init() {}
}
