//
//  NCCClaimRecordModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

/// 阅历 领取记录model
class NCCClaimRecordModel: HandyJSON {
    
    ///  string
        var imgUrl:String = " "
    /// 可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE,CHILD_RANK,CHILD_TOPIC_CATEGORY_PAGE,APP_MAIN_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_FAMILY_CARD_DETAILS string
        var linkType:String = " "
    ///  string
        var receiveSource:String = " "
    ///  string(date-time)
        var receiveTime:String = " "
    ///  string
        var receiveTitle:String = " "
    ///  string
        var receiveType:String = " "
    ///  string
        var receiveUserCode:String = " "
    ///  string
        var skipName:String = " "
    ///  string
        var skipValue:String = " "
    ///  integer(int32)
        var subSkipType:Int = 0
    ///  string
        var subSkipValue:String = " "
    
    /// 领取日期Date
    var timeDate: Date {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        if let date = dateFormatter.date(from: receiveTime) {
            return date
        } else {
            return Date()
        }
    }
    
    var monthStr: String {
        let outputDateFormatter = DateFormatter()
        outputDateFormatter.dateFormat = "yyyy年MM月"
        let formattedDateString = outputDateFormatter.string(from: timeDate)
        return formattedDateString
    }
    
    required init() {}
}
