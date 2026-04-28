//
//  CommentSubjectModel.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum CommentRefType: Int, HandyJSONEnum {
    case article = 1 //文章
    case calendar = 2 //阅历
    case goods = 3 //商品
    case winWill = 4 //概念店千问
    case activity = 5 // 文化活动
    case author = 6 // 作者详情
    case video = 7 // 视频详情
    case bookComment = 8 //书评
    case bookDigest = 9 //书摘
    case bookList = 10 //阅读月-阅读书单
    case readMonth = 11 //阅读月-阅读动态
    case blockbuster = 15 //新版-重磅发售
    case shareWinWill = 1001 //头部概念店分享,与概念店样式不一样
}

class CommentSubjectModel: HandyJSON {

    required init() {

    }
    ///关联ID
    var refId: String?
    ///关联类型 1文章2阅历 ,3商品
    var refType: CommentRefType = .article
    /// 商品类型：1.书籍；3.文创；
    var spuType = 0
    ///标题
    var title: String = ""
    ///封面图(书单使用)
    var articleShowImgDTO: ArticleShowImgDTO?
    
    /// 书摘书评内容
    var review: ReviewExcerptListModel?
    /// 表示当前 书评书摘是否可以显示
    var show = true
    /// 表示当前书评书摘不能显示的原因
    var errorMessage = ""
    /// 商品图片
    var goodsImg: String = ""
    ///阅历日期
    var calendarDate: Double?
    ///分享Url
    var shareUrl: String = ""
    /// 类别
    var style: CardIndexDisplayStyle = .unknown
    /// 标签 - 不一定有
    var tag = ""
    /// 重磅-封面图
    var resourceUrl = ""
    
    ///阅历日期Str
    var calendarDateStr: String {
        var date = Date.init()
        if let time = calendarDate {
            date = NSDate.init(timeIntervalSince1970: TimeInterval(time/1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        return "\(com.year ?? 0)-\(com.month ?? 0)-\(com.day ?? 0)"
    }

    var monthStr: String {
        var date = Date.init()
        if let time = calendarDate {
            date = NSDate.init(timeIntervalSince1970: TimeInterval(time/1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        return "\(com.month ?? 0)"
    }

    var dayStr: String {
        var date = Date.init()
        if let time = calendarDate {
            date = NSDate.init(timeIntervalSince1970: TimeInterval(time/1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        return "\(com.day ?? 0)"
    }

    var weekDayStr: String {
        var date = Date.init()
        if let time = calendarDate {
            date = NSDate.init(timeIntervalSince1970: TimeInterval(time/1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        switch com.weekday!-1 {
        case 1:
            return "Mon."
        case 2:
            return "Tues."
        case 3:
            return "Wed."
        case 4:
            return "Thur."
        case 5:
            return "Fri."
        case 6:
            return "Sat."
        case 0:
            return "Sun."
        default:
            return ""
        }
    }
    /// 是否是周末
    var isWeek: Bool {
        var date = Date.init()
        if let time = calendarDate {
            date = NSDate.init(timeIntervalSince1970: TimeInterval(time/1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        switch com.weekday!-1 {
        case 1,
             2,
             3,
             4,
             5:
            return false
        case 6,
             0:
            return true
        default:
            return false
        }
    }
    func didFinishMapping() {
        if self.review != nil && self.refId == nil {
            self.refId = self.review?.currentDataInfo.reviewId
        }
    }
}

//视频信息model
class ReviewVideoCategoryModel: HandyJSON {

    /// 视频ID ,
    var videoId: String = ""
    /// 视频标题
    var videoTitle: String = ""
    /// 视频简介
    var videoDescribe: String = ""
    /// 视频图片
    var videoImgUrl: String = ""
    /// 视频时长，单位秒
    var videoDuration: Int = 0
    /// 视频播放地址
    var videoUrl: String = ""
    /// 视频分享地址
    var shareUrl: String = ""
    // 视频发布 时间戳
    var firstReleaseTime: Double = 0.0
    
    required init() {

    }
}
