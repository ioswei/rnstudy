//
//  CulReviewDetailModel.swift
//  SISYPHE
//
//  Created by sy.best on 2024/1/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 查询活动回顾详情

import protocol HandyJSON.HandyJSON
import UIKit


class CulReviewDetailModel: HandyJSON {
    
    /// 活动编号 integer(int64)
    var activityId:Int = 0
    /// 活动文章回顾信息 ActivityReviewInfoResDTO#ArticleReviewInfo
    var articleReviewInfo:ArticleReviewInfoModel = ArticleReviewInfoModel()
    /// 照片回顾信息列表 array
    var photoReviewInfos:[PhotoReviewInfosModel] = [PhotoReviewInfosModel]()
    /// 活动文字回顾信息 ActivityReviewInfoResDTO#TextReviewInfo
    var textReviewInfo:TextReviewInfoModel = TextReviewInfoModel()
    
    /// 活动回顾详情 是否显示活动回顾模块
    var reviewInfoHidden: Bool = true
    
    /// 活动回顾详情 是否显示活动回顾模块顶部分割线
    var reviewTopLineHidden: Bool = true
    
    func didFinishMapping() {
        reviewInfoHidden = (photoReviewInfos.count == 0 && textReviewInfo.text.isEmpty)
        reviewTopLineHidden = reviewInfoHidden && articleReviewInfo.subSkipValue.count == 0
    }
    
    required init() {}
    
}

class ArticleReviewInfoModel: HandyJSON {
    
    /// 回顾文章对应linkType：APP_INNER_BOOKLIST,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE,CHILD_RANK,CHILD_TOPIC_CATEGORY_PAGE,APP_MAIN_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_FAMILY_CARD_DETAILS string
    var linkType:QNewLinkType = .NONE
    /// 跳转页面名称 string
    var skipName:String = ""
    /// 跳转页面值（跳转值） string
    var skipValue:String = ""
    /// 跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType:Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue:String = ""
    
    required init() {}
    
}

class PhotoReviewInfosModel: HandyJSON {
    
    /// 简介 string
    var description:String = ""
    /// 图片 string
    var imgUrl:String = ""
    
    required init() {}
    
}

class TextReviewInfoModel: HandyJSON {
    
    /// 文字信息 string
    var text:String = ""
    
    /// 文字是否全部展示
    var inner_unForld: Bool = false
    
    required init() {}
    
}
