//
//  FocusConfigCalendarModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

enum FestivalType: String {
    case chuxi = "除夕" //
    case chunjie = "春节" //
    case yuanxiao = "元宵" //
    case qingming = "清明" //
    case duanwu = "端午" //
    case qixi = "七夕" //
    case zhongqiu = "中秋" //
    case guoqing = "国庆" //
    case chongyang = "重阳" //
}

class FocusConfigCalendarModel: HandyJSON {
    /// 每日一问
    var ask: String?
    /// 作者
    var author = ""
    /// 书名
    var bookName = ""
    /// 品牌
    var brand = ""
    /// 阅历日期
    var calendarDate: Double?
    /// 絮叨
    var chatter = ""
    /// 天干地支
    var chineseEra = ""
    /// 评论数量
    var commentCount: Int = 0
    /// 龙字是否点亮
    var isLitUp: Bool = false
    /// 评论输入框引导语
    var commentInputBoxGuide = ""
    /// 动效文件类型(1-gif, 2-json)
    var effectFileType: Int = 0
    /// 动效文件地址
    var effectFileUrl = ""
    /// 动效延时播放秒数
    var effectLazyOpenSecond: Int = 0

    /// 书摘
    var excerpt = ""

    /// 反馈按钮文案1
    var feedbackButtonOne = ""
    /// 反馈按钮文案2
    var feedbackButtonTwo = ""
    /// 引导反馈文案
    var feedbackContent = ""
    /// 是否启用动效配置
    var hasEffectConfig: Bool = false
    /// 是否显示阅历反馈
    var hasShowFeedback: Bool = false

    /// 农历日期
    var lunarCalendar = ""
    /// 出版社
    var press = ""

    /// 生肖介绍
    var shengxiaoDescription = ""
    /// 生肖标题
    var shengxiaoTitle = ""
    /// 生肖图地址
    var shengxiaoUrl = ""

    /// 节假日
    var specialDay = ""
    /// 历史上的今天
    var todayHistory = ""
    /// 商品封面图
    var appImgUrl = ""
    var spu = ""
    /// 商品类型：1.书籍；3.文创；4 少儿馆
    var spuType = 1
    /// 传统节假日图片
    var festivalsImage: UIImage?
    /// 传统节假日背景图 - OSS
    var festivalsBackImage: String = "mask_bg"
    /// 插画地址
    var url: String?

    /// 新增卡片节假背景图
    var cardfestivalImage: UIImage?

    var cardfestivalColor: UIColor?

    /// 阅历类型
    var calendarType: NCCalendarType = .norm

    /// 日期显示
    var showCardDayStr = ""
    /// 2022-01-01
    var shareCalendarDate: String?
    var currentDate: Date = Date()
    /// 阅历显示日期
    var calendarDateString: String = ""
    var refId: String = ""
    var commentCountStr: String? {
        if commentCount >= 999 {
            return "\(999)+"
        } else {
            return "\(commentCount)"
        }
    }

    /// 新增，需要在mouthStr后面实例化才有值
    var mouthChineseStr: String {
        var date = Date()
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        let month = com.month ?? 1
        mouthNumberStr = "\(month)"
        switch month {
        case 1:
            return "一月"
        case 2:
            return "二月"
        case 3:
            return "三月"
        case 4:
            return "四月"
        case 5:
            return "五月"
        case 6:
            return "六月"
        case 7:
            return "七月"
        case 8:
            return "八月"
        case 9:
            return "九月"
        case 10:
            return "十月"
        case 11:
            return "十一月"
        case 12:
            return "十二月"
        default:
            return ""
        }
    }

    /// 新增，需要在mouthStr后面实例化才有值
    var mouthNumberStr: String = ""

    var monthStr: String {
        var date = Date()
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        let month = com.month ?? 1
        mouthNumberStr = "\(month)"
        switch month {
        case 1:
            return "JAN"
        case 2:
            return "FEB"
        case 3:
            return "MAR"
        case 4:
            return "APR"
        case 5:
            return "MAY"
        case 6:
            return "JUN"
        case 7:
            return "JUL"
        case 8:
            return "AUG"
        case 9:
            return "SEPT"
        case 10:
            return "OCT"
        case 11:
            return "NOV"
        case 12:
            return "DEC"
        default:
            return ""
        }
    }

    var dayStr: String {
        var date = Date()
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        let currentDay = com.day ?? 1
        if currentDay < 10 {
            return "0\(currentDay)"
        }
        return "\(currentDay)"
    }

    var weekDayStr: String {
        var date = Date()
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        switch com.weekday! - 1 {
        case 1:
            return "星期一" // MONDAY" //Monday
        case 2:
            return "星期二" // "TUESDAY"//Tuesday
        case 3:
            return "星期三" // "WEDNESDAY"//Wednesday
        case 4:
            return "星期四" // "THURSDAY"//Thursday
        case 5:
            return "星期五" // "FRIDAY"//Friday
        case 6:
            return "星期六" // "SATURDAY"//Saturday
        case 0:
            return "星期日" // "SUNDAY"//Sunday
        default:
            return ""
        }
    }

    var weekDayEnStr: String {
        var date = Date()
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
        let calendar = NSCalendar.current
        let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
        switch com.weekday! - 1 {
        case 1:
            return "MON" // MONDAY" //Monday
        case 2:
            return "TUE" // "TUESDAY"//Tuesday
        case 3:
            return "WED" // "WEDNESDAY"//Wednesday
        case 4:
            return "THU" // "THURSDAY"//Thursday
        case 5:
            return "FRI" // "FRIDAY"//Friday
        case 6:
            return "SAT" // "SATURDAY"//Saturday
        case 0:
            return "SUN" // "SUNDAY"//Sunday
        default:
            return ""
        }
    }

    func fetchFestival() {
        let year = currentDate.year
        let month = String(format: "%02d", currentDate.month)
        let day = String(format: "%02d", currentDate.day)

        let dateStr = "\(year)-\(month)-\(day)"

        if dateStr.getSpecialDayName() == FestivalType.chuxi.rawValue {
            festivalsImage = R.image.chuxi_icon()
            festivalsBackImage = "mask_bg_fu"
            cardfestivalImage = R.image.calendar_share_chunjie()
            cardfestivalColor = .adapterColor("#B90008")
        } else if dateStr.getSpecialDayName() == FestivalType.chunjie.rawValue {
            festivalsImage = R.image.chunjie_icon()
            festivalsBackImage = "mask_bg_fu"
            cardfestivalImage = R.image.calendar_share_chunjie()
            cardfestivalColor = .adapterColor("#B90008")
        } else if dateStr.getSpecialDayName() == FestivalType.yuanxiao.rawValue {
            festivalsImage = R.image.yuanxiao_icon()
            festivalsBackImage = "mask_bg_fu"
            cardfestivalImage = R.image.calendar_share_yuanxiao()
            cardfestivalColor = .adapterColor("#B90008")
        } else if dateStr.getSpecialDayName() == FestivalType.qingming.rawValue {
            festivalsImage = R.image.qingming_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_qingming()
            cardfestivalColor = .adapterColor("#40A978")
        } else if dateStr.getSpecialDayName() == FestivalType.duanwu.rawValue {
            festivalsImage = R.image.duanwu_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_duanwu()
            cardfestivalColor = .adapterColor("#44653B")
        } else if dateStr.getSpecialDayName() == FestivalType.qixi.rawValue {
            festivalsImage = R.image.qixi_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_qixi()
            cardfestivalColor = .adapterColor("#6F2558")
        } else if dateStr.getSpecialDayName() == FestivalType.zhongqiu.rawValue {
            festivalsImage = R.image.zhongqiu_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_zhongqiu()
            cardfestivalColor = .adapterColor("#162333")
        } else if dateStr.getSpecialDayName() == FestivalType.guoqing.rawValue {
            festivalsImage = R.image.guoqing_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_guoqing()
            cardfestivalColor = .adapterColor("#91000D")
        } else if dateStr.getSpecialDayName() == FestivalType.chongyang.rawValue {
            festivalsImage = R.image.chongyang_icon()
            festivalsBackImage = "mask_bg_no_fu"
            cardfestivalImage = R.image.calendar_share_chongyang()
            cardfestivalColor = .adapterColor("#F9A673")
        }
    }

    /// 评论列表
    var commentList = [CommentListModel]()

    func didFinishMapping() {
        if let tempDate = calendarDate {
            currentDate = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
            shareCalendarDate = currentDate.si.stringIOS15_4(withFormat: "yyyy-MM-dd")
            showCardDayStr = "\(currentDate.day)"
        }
        if chatter.isEmpty {
            chatter = "吃早餐 多运动 不熬夜 常反思"
        }
        fetchFestival()
    }

    func mapping(mapper: HelpingMapper) {
        mapper <<< refId <-- "id"
    }

    required init() {}
}

class FocusConfigSpecialDayCalendarModel: HandyJSON {
    /// 节假日
    var specialDay = ""
    /// 阅历日期
    var calendarDate: Double?
    /// 是否存在节假日
    var whetherThereIsSpecialDay: Bool = false
    var refId: String = ""
    var date = Date()
    func mapping(mapper: HelpingMapper) {
        mapper <<< refId <-- "id"
    }

    func didFinishMapping() {
        if let tempDate = calendarDate {
            date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
        }
    }

    required init() {}
}
