//
//  CherishCalendarViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.DebugLogTool
import class SiSYPHEBase.BaseListResponseModel

import UIKit

import SwifterSwift
import SiSYPHEUIKit


enum FetchDatAattribute {
    case last, next, normal
}
///发现宝藏
enum SweepCalendarGuide {
    ///标准版，龙版，过去，未来，可请求，默认
    case norg, zoda, past, futer, can, def
}

class CherishCalendarViewModel: QViewModel {
    
    /// 记录 是否点进 可以 首次自动翻页 - 老板暂时要去掉-不知道会不会加回来
    lazy var recordFirstAnimat = BehaviorRelay<Bool>(value: false)
    
    /// 是否可以获取活动
    lazy var sweepCanGuide = BehaviorRelay<SweepCalendarGuide>(value: SweepCalendarGuide.def)
    
    /// 未允许开启小精灵时 存储数据
    lazy var calendarBeforGuideModel = BehaviorRelay<NCCActivityStatusModel>(value: NCCActivityStatusModel())
    /// 阅历活动的引导信息 - 小精灵
    /// 是否开启活动
    lazy var calendarGuideModel = BehaviorRelay<NCCActivityStatusModel>(value: NCCActivityStatusModel())
    ///延迟显示
    lazy var calendarGuideDelay = BehaviorRelay<Int>(value: -1)
    
    //    let countdownTimer: DispatchSourceTimer = DispatchSource.makeTimerSource(queue: DispatchQueue.global())
    
    /// 阅历明天见
    lazy var calendarTomorrowModel = BehaviorRelay<NCCalendarTomorrowModel>(value: NCCalendarTomorrowModel())
    
    /// 阅历 领取记录
    lazy var calendarRecords = BehaviorRelay<[NCCClaimRecordModel]>(value: [NCCClaimRecordModel]())
    
    private var pageNum = 1
    private let pageSize = 20
    
    private let minDateStr: String = "2023-01-01"
    private let maxDate: Date = QSign.shared.getSystemTime()
    private let prePullNumber: Int = 5 //最小值5，最大值可选
    /// 获取日历集合
    /// - Parameters:
    ///   - selectDate: 当前选中的日期
    ///   - dataListBlock: 返回日期集合数据
    ///   - failBlock: 失败
    func fetchDateList(selectDate: Date = Date(), attribute: FetchDatAattribute = .normal, dataListBlock: (([FocusConfigCalendarModel]) -> Swift.Void)? = nil, failBlock: ((QModel) -> Swift.Void)? = nil) {
        var dateStrs = [String]()
        let dateFormat = "yyyy-MM-dd"
        switch attribute {
        case .normal:
            var tempPrePullNumber = self.prePullNumber
            if selectDate.si.stringIOS15_4(withFormat: dateFormat) == Date().si.stringIOS15_4(withFormat: dateFormat) {
                tempPrePullNumber = self.prePullNumber * 2
            }
            for index in 1 ... tempPrePullNumber {
                let lastDate = selectDate.addingTimeInterval(-TimeInterval(3600*24*index))
                if lastDate.timeIntervalSince1970 >= self.minDateStr.date(withFormat: dateFormat)?.timeIntervalSince1970 ?? 0 {
                    dateStrs.insert(lastDate.si.stringIOS15_4(withFormat: dateFormat), at: 0)
                }
            }
            dateStrs.append(selectDate.si.stringIOS15_4(withFormat: dateFormat))
            for index in 1 ... self.prePullNumber {
                let nextDate = selectDate.addingTimeInterval(TimeInterval(3600*24*index))
                if nextDate.timeIntervalSince1970 < self.maxDate.timeIntervalSince1970 {
                    dateStrs.append(nextDate.si.stringIOS15_4(withFormat: dateFormat))
                }
            }
        case .last:
            for index in 1 ... self.prePullNumber {
                let lastDate = selectDate.addingTimeInterval(-TimeInterval(3600*24*index))
                if lastDate.timeIntervalSince1970 >= self.minDateStr.date(withFormat: dateFormat)?.timeIntervalSince1970 ?? 0 {
                    dateStrs.insert(lastDate.si.stringIOS15_4(withFormat: dateFormat), at: 0)
                }
            }
        case .next:
            for index in 1 ... self.prePullNumber {
                let nextDate = selectDate.addingTimeInterval(TimeInterval(3600*24*index))
                if nextDate.timeIntervalSince1970 < self.maxDate.timeIntervalSince1970 {
                    dateStrs.append(nextDate.si.stringIOS15_4(withFormat: dateFormat))
                }
            }
        }
        
        if dateStrs.count > 0 {
            QNetworking.verificationRequest(token: IndexApi.getCalendarDateList(params: ["dateList": dateStrs]).mapi) { request in
                if request != nil {
                    DebugLogTool.sprint("================已经包含请求")
                    SILoading.dismiss()
                } else {
                    QNetworking.request(IndexApi.getCalendarDateList(params: ["dateList": dateStrs]).mapi) { (model) in
                        if model.code == .success {
                            if let dateList = model.transform(type: FocusConfigCalendarModel.self, data: model.data as? [Any]) {
                                dataListBlock?(dateList)
                            }
                        } else {
                            failBlock?(model)
                        }
                        SILoading.dismiss()
                    }
                }
                
            }
        } else {
            SILoading.dismiss()
        }
    }
    
    
    /// 获取特殊日期
    /// - Parameters:
    ///   - dateStrs: 滑动的当月 【yyyy-MM-dd】
    ///   - dataListBlock:  返回日期集合数据
    func fetchSpecialDayDateList(dateStrs: [String], dataListBlock: (([FocusConfigSpecialDayCalendarModel]) -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.getCalendarSpecialDayDateList(params: ["dateList": dateStrs]).mapi) { (model) in
            if model.code == .success {
                if let dateList = model.transform(type: FocusConfigSpecialDayCalendarModel.self, data: model.data as? [Any]) {
                    dataListBlock?(dateList)
                }
            }
        }
    }
    
    /// 获取明天见的数据  日期百分比
    func fetchSeeYouTomorrow() {
        QNetworking.request(IndexApi.seeYouTomorrow.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: NCCalendarTomorrowModel.self) {
                    self.calendarTomorrowModel.accept(dataModel)
                }
            }
        }
    }
    
    /// 阅历反馈
    func fetchCalendarFeedBack(id: String, type: String, sucess:(() -> Swift.Void)? = nil) {
        if id.isEmpty {
            return
        }
        QNetworking.request(IndexApi.feedback(params: ["calendarId": id, "feedbackButtonType":type]).mapi) { (model) in
            if model.code == .success {
                sucess?()
            }
        }
    }
    
    /// 获取领取记录
    func fetchCalendarClaimRecordsList(refrsh: Bool) {
        if refrsh {
            pageNum = 1
        }
        QNetworking.request(IndexApi.findClaimRecords(params: ["pageNum": pageNum, "pageSize":pageSize]).mapi) { (model) in
            if model.code == .success {
                if let responseModel = model.transform(type: BaseListResponseModel.self) {
                    if let responseList = [NCCClaimRecordModel].deserialize(from: responseModel.list) as? [NCCClaimRecordModel] {
                        var items = self.calendarRecords.value
                        if self.pageNum == 1 {
                            items.removeAll()
                        }
                        items.append(contentsOf: responseList)
                        self.calendarRecords.accept(items)
                        self.refreshObject.onNext(nil)
                    }
                    if responseModel.hasNextPage {
                        self.pageNum += 1
                        self.refreshStatus.accept(.endHeaderRefresh)
                        self.refreshStatus.accept(.endFooterRefresh)
                    } else {
                        self.refreshStatus.accept(.noMoreData)
                    }
                } else {
                    self.refreshStatus.accept(.endHeaderRefresh)
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            } else {
                QToast(message: model.message ?? "获取领取记录列表失败")
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
    
    ///检测扫码当天 是否有活动开启
    func sweepCheckActivityConfit(date: Date = QSign.shared.getSystemTime() , type: NCCalendarType) {
        
        if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: date) {
            ///当天
            QNetworking.request(IndexApi.checkActivity.mapi) { (model) in
                if model.code == .success {
                    if let dataModel = model.transform(type: NCCActivityStatusModel.self) {
                        //本地判断当天是否显示 - 2版本
                        //开启有活动
                        if dataModel.canApply {
                            if type == .norm {
                                ///未显示标准
                                self.sweepCanGuide.accept(.norg)
                                return
                            }
                            
                            if type == .zodiac {
                                ///未显示龙版
                                self.sweepCanGuide.accept(.zoda)
                                return
                            }
                            
                        }
                        
                    }
                    self.sweepCanGuide.accept(.can)
                }
            }
        } else {
            //非今天
            if Calendar.current.compare(date, to: QSign.shared.getSystemTime(), toGranularity: .day) == .orderedAscending {
                //之前 非本年
                if date.year < 2024 {
                    self.sweepCanGuide.accept(.past)
                } else {
                    ///获取活动
                    self.sweepCanGuide.accept(.can)
                }
            } else {
                self.sweepCanGuide.accept(.futer)
            }
            
        }
        
    }
    
    /// 检测当前是否有活动开启
    /// 获取引导信息
    func queryGuideActivityConfig() {
        QNetworking.request(IndexApi.preCheckAndQueryConfig.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: NCCActivityStatusModel.self) {
                    self.calendarBeforGuideModel.accept(dataModel)
                    if self.sweepCanGuide.value == .can || self.sweepCanGuide.value == .def {
                        ///获取活动信息
                        self.calendarGuideModel.accept(dataModel)
                    }
                }
            }
        }
    }
    
    /// 开启倒计时 小精灵显示延迟
    func calendarGuideUpdateCountdown() {
        let countdownTimer: DispatchSourceTimer = DispatchSource.makeTimerSource(queue: DispatchQueue.global())
        var remainingTime = self.calendarGuideModel.value.guideConfig.guideEffectDelay
        countdownTimer.schedule(deadline: .now(), repeating: 1.0)
        // 定义定时器的任务
        countdownTimer.setEventHandler { [weak self] in
            // 在主线程更新UI
            DispatchQueue.main.async {
                // 判断是否倒计时结束
                if remainingTime > 0 {
                    remainingTime -= 1
                } else {
                    self?.calendarGuideDelay.accept(0)
                    // 倒计时结束时取消定时器
                    countdownTimer.suspend()
                }
            }
        }
        
        // 启动定时器
        countdownTimer.resume()
        
    }
    
    
    //MARK: - 校验点击区域-点击时判断该区域是否能够获取福利
    func calenderCheckRegion(area: Int, activityIdBlock: ((String) -> Swift.Void)? = nil, fail:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.checkRegion(params: ["area": area]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: NCCalendarAreaClickModel.self) {
                    activityIdBlock?( dataModel.isShow ? dataModel.activityId : "" )
                }
            } else {
                fail?()
            }
        }
    }
    
    
    
    
}
