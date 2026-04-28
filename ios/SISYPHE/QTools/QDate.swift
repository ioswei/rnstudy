//
//  QDate.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QDate: NSObject {

    static func timeTransRule(timeStamp: Double) -> String {
        //获取当前的时间戳
        let currentTime = Date().timeIntervalSince1970
        //时间戳为毫秒级要 ／ 1000， 秒就不用除1000，参数带没带000
        let timeSta:TimeInterval = TimeInterval(timeStamp / 1000)
        //时间差
        let reduceTime : TimeInterval = currentTime - timeSta
        //时间差小于60秒
        if reduceTime < 60 {
            return "刚刚"
        }
        //时间差大于一分钟小于60分钟内
        let mins = Int(reduceTime / 60)
        if mins < 60 {
            return "\(mins)分钟前"
        }
        //时间差大于一小时小于24小时内
        let hours = Int(reduceTime / 3600)
        if hours < 24 {
            return "\(hours)小时前"
        }
        //时间差大于一天小于30天内
        let days = Int(reduceTime / 3600 / 24)
        if days < 30 {
            return "\(days)天前"
        }

        let month = Int(reduceTime / 3600 / 24 / 30)
        if month < 12 {
            return "\(month)个月前"
        }

        let year = Int(reduceTime / 3600 / 24 / 30 / 12)
        return "\(year)年前"
    }

    static func timeTransYearFormat(timeStamp: Double) -> String {
        let date = NSDate(timeIntervalSince1970: timeStamp / 1000)
        let dfmatter = DateFormatter()
        //yyyy-MM-dd
        dfmatter.dateFormat = "yyyy-MM-dd"
        return dfmatter.string(from: date as Date)
    }
    
    static func timeTransYearFormat(timeStamp: Double, dateFormat: String) -> String {
        let date = NSDate(timeIntervalSince1970: timeStamp / 1000)
        let dfmatter = DateFormatter()
        //yyyy-MM-dd
        dfmatter.dateFormat = dateFormat
        return dfmatter.string(from: date as Date)
    }
    
    static func timeTransTimeStringFormat(timeStamp: Double) -> String {
        let date = NSDate(timeIntervalSince1970: timeStamp / 1000)
        let dfmatter = DateFormatter()
        //yyyy-MM-dd
        dfmatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        return dfmatter.string(from: date as Date)
    }
    
    static func convertStringToTimestamp(dateString: String) -> TimeInterval? {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        
        if let date = dateFormatter.date(from: dateString) {
            return date.timeIntervalSince1970
        } else {
            return nil // 返回nil表示无法解析日期字符串
        }
    }
    
    ///生成毫秒级别的时间戳
    static func generateCurrentSestion() -> String {
        let timestampInMilliseconds = Int64(Date().timeIntervalSince1970 * 1000)
        let dateString = String(timestampInMilliseconds)
        return dateString
    }
    
}
