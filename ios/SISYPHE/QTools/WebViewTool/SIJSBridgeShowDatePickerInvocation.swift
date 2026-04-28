//
//  SIJSBridgeShowDatePickerInvocation.swift
//  SISYPHE
//
//  Created by blank on 2024/8/6.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSJSBridge
import SiSYPHEUIKit
import UIKit

/// 调用日期选择组件
class SIJSBridgeShowDatePickerInvocation: SiSJSBridgeInvocation, SICalendarPopViewDelegate {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        let configModel = SICalendarConfig()
        if let value = parameters?["selectType"] as? String {
            let selectType = Int("\(value)") ?? 0
            if selectType == 0 {
                configModel.selectType = .SelectTypeOneDate
            } else {
                configModel.selectType = .SelectTypeAreaDate
            }
        }
        if let value = parameters?["limitMonth"] {
            configModel.limitMonth = Int("\(value)") ?? 0
        }
        if let value = parameters?["startDate"] {
            configModel.startDate = Int("\(value)") ?? 0
        }
        if let value = parameters?["endDate"] {
            configModel.endDate = Int("\(value)") ?? 0
        }
        if let value = parameters?["beforeTodayCanTouch"] as? Bool {
            configModel.beforeTodayCanTouch = value
        }
        if let value = parameters?["afterTodayCanTouch"] as? Bool {
            configModel.afterTodayCanTouch = value
        }
        if let selectDateArray = parameters?["selectDateArray"] as? [String] {
            var dateArray: [NSDateComponents] = []
            for string in selectDateArray {
                let dateFormatter = DateFormatter()
                dateFormatter.dateFormat = "yyyy-MM-dd"
                dateFormatter.locale = Locale(identifier: "en_US_POSIX")
                dateFormatter.timeZone = TimeZone(secondsFromGMT: 0) // 根据需要设置时区
                if let date = dateFormatter.date(from: string) {
                    dateArray.append(SICalendarManager.dateToComponents(date: date))
                }
            }
            configModel.selectDotArray = dateArray
        }
        if let value = parameters?["showType"] as? String {
            let showType = Int("\(value)") ?? 0
            if showType == 0 {
                configModel.type = SICalendarOptionType.CalendarPastType
            } else if showType == 1 {
                configModel.type = SICalendarOptionType.CalendarMidType
            } else if showType == 2 {
                configModel.type = SICalendarOptionType.CalendarFutureType
            }
        }

        let actionView = SICalendarPopView()
        actionView.configModel = configModel
        actionView.delegate = self
        actionView.show()
    }

    func didSelect(_ popView: SiSYPHEUIKit.SICalendarPopView, _ calendarView: SiSYPHEUIKit.SISectionCalendarView, beginTime: Int, endTime: Int) {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        let startDate = dateFormatter.string(from: Date(timeIntervalSince1970: TimeInterval(beginTime)))
        let endDate = endTime > 0 ? dateFormatter.string(from: Date(timeIntervalSince1970: TimeInterval(endTime))) : ""
        finish(withValues: ["startDate": startDate, "endDate": endDate], completed: true)
    }

    func selectCompletionTime(_ popView: SiSYPHEUIKit.SICalendarPopView, _ calendarView: SiSYPHEUIKit.SISectionCalendarView, beginTime: Int, endTime: Int) {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        let date = dateFormatter.string(from: Date(timeIntervalSince1970: TimeInterval(beginTime)))
        finish(withValues: ["startDate": date, "endDate": date], completed: true)
    }

    func dismiss(_ popView: SiSYPHEUIKit.SICalendarPopView, _ calendarView: SiSYPHEUIKit.SISectionCalendarView) {}
}
