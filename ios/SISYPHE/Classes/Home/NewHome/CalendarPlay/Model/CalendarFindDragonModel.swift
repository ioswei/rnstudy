//
//  CalendarFindDragonModel.swift
//  SISYPHE
//
//  Created by awl on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class CalendarFindHeadModel: HandyJSON {

    var linkType: QNewLinkType = .NONE
/// 跳转页面名称 string
    var skipName:String = ""
/// 跳转页面值（跳转值） string
    var skipValue:String = ""
/// 跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType:Int = 0
/// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue:String = ""
/// 顶部图片配置uri string
    var topImageUrl:String = ""

    required init() {}

}


class CalendarHandlyRecordsModel: HandyJSON {
    var litUpTimeFormat: String = ""
    var goods: [CalendarFindRecordsModel] = []
    required init() {}
}


class CalendarFindRecordsModel: HandyJSON {
    
    /// 生肖图对应日期 string
    var calendarDate:String = ""
    /// 点亮时间 string(date-time)
    var litUpTime:String = ""
    /// 生肖图地址 string
    var shengxiaoUrl:String = ""
    /// "YYYY年-MM月"
    var litUpTimeFormat:String = ""
//    /// "yyyyMM"
//    var sort: String = ""
    required init() {}
}

enum FromLightType {
    ///主页面
    case main
    ///龙字玩法
    case drag


}

class CalendarFindDragonModel: HandyJSON {

    /// 是否是当次签到
    var litUp: Bool = false
    
/// 点亮时间 string(date-time)
    var litUpTime:String = ""
/// 全国第几位点亮的书友 integer(int32)
    var ranking:Int = 0
/// 生肖介绍 string
    var shengxiaoDescription:String = ""
/// 生肖标题 string
    var shengxiaoTitle:String = ""
/// 生肖图地址 string
    var shengxiaoUrl:String = ""
    ///农历日期
    var lunarCalendar:String = ""
    //==================本地字段
    //"yyyy-MM-dd"
    var currentTime:String = "" {
        didSet {
            self.didFinishMapping()
        }
    }
    var dayTime:String = ""
    var monthTime:String = ""
    var weekTime:String = ""
    
    var holiday:String = ""
    var yearFormat:String = ""
    
    var isToday = true
    
    var orginRect: CGRect = .zero
    var fromPage = FromLightType.main

    required init() {}
    
    func didFinishMapping() {
        if currentTime.count > 0 {
            
            self.yearFormat = formatDateString(currentTime)
            
            
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            if let data = dateFormatter.date(from: currentTime) {
                
                let calendar = NSCalendar.current
                let com = calendar.dateComponents([.year, .month, .day, .weekday], from: data)
                switch com.weekday! - 1 {
                case 1:
                    weekTime = "星期一"  //MONDAY" //Monday
                case 2:
                    weekTime = "星期二"  //"TUESDAY"//Tuesday
                case 3:
                    weekTime = "星期三"  //"WEDNESDAY"//Wednesday
                case 4:
                    weekTime = "星期四"  //"THURSDAY"//Thursday
                case 5:
                    weekTime = "星期五"  //"FRIDAY"//Friday
                case 6:
                    weekTime = "星期六"  //"SATURDAY"//Saturday
                case 0:
                    weekTime = "星期日"  //"SUNDAY"//Sunday
                default:
                    weekTime = ""
                }
                
            }
            
            let components = currentTime.components(separatedBy: "-")
            if components.count == 3 {
                monthTime = components[1]
                dayTime = components[2]
            }
            //获取节假日
            if currentTime.getSpecialDayName() == FestivalType.chuxi.rawValue {
                holiday = "除夕"
            } else if currentTime.getSpecialDayName() == FestivalType.chunjie.rawValue {
                holiday = "春节"
            } else if currentTime.getSpecialDayName() == FestivalType.yuanxiao.rawValue {
                holiday = "元宵"
            } else if currentTime.getSpecialDayName() == FestivalType.qingming.rawValue {
                holiday = "清明"
            } else if currentTime.getSpecialDayName() == FestivalType.duanwu.rawValue {
                holiday = "端午"
            } else if currentTime.getSpecialDayName() == FestivalType.qixi.rawValue {
                holiday = "七夕"
            } else if currentTime.getSpecialDayName() == FestivalType.zhongqiu.rawValue {
                holiday = "中秋"
            } else if currentTime.getSpecialDayName() == FestivalType.guoqing.rawValue {
                holiday = "国庆"
            } else if currentTime.getSpecialDayName() == FestivalType.chongyang.rawValue {
                holiday = "重阳"
            }
            
        }
    }
    
    func formatDateString(_ dateString: String) -> String {
        let inputFormatter = DateFormatter()
        inputFormatter.dateFormat = "yyyy-MM-dd"

        if let date = inputFormatter.date(from: dateString) {
            let outputFormatter = DateFormatter()
            outputFormatter.dateFormat = "yyyy年MM月dd日"
            return outputFormatter.string(from: date)
        }

        return ""
    }

}

