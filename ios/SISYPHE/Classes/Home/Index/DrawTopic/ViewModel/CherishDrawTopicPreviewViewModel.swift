//
//  CherishDrawTopicPreviewViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import RxSwift
import UIKit
import RxRelay

/// 每日画题浏览页ViewModel
class CherishDrawTopicPreviewViewModel: QViewModel {
    // 已经请求了几个月的数据
    var haveFetchMonthCount: Int = 0
    /// 最多请求7个月的数据
    let MaxMonthCount = 7
    var dayDrawingCurrentPageMonth: Int = 4
    var dayDrawingCurrentPageYear: Int = 2023
    
    var groupDataSource: [CherishDrawTopicModel] =  [CherishDrawTopicModel]()
    fileprivate let gregorian: NSCalendar! = NSCalendar(calendarIdentifier:NSCalendar.Identifier.gregorian)
    
    @objc static var shared: CherishDrawTopicPreviewViewModel {
        struct StaticCherishDrawTopicPreviewViewModel {
            static let instance : CherishDrawTopicPreviewViewModel = CherishDrawTopicPreviewViewModel()
        }
        return StaticCherishDrawTopicPreviewViewModel.instance
    }
    
    override init() {
        super.init()
        resetDatas()
    }
    
    ///每日画题
    let drawingVariable = BehaviorRelay<FocusConfigModelListData>(value: FocusConfigModelListData())
    
    /// 惜福阅历的数据
    let calendarVariable = BehaviorRelay<[FocusConfigCalendarModel]>(value: [FocusConfigCalendarModel]())
    
    /// 重置数据
    func resetDatas() {
        self.dayDrawingCurrentPageMonth = FocusViewModel.shared.currentServerTime.month
        self.dayDrawingCurrentPageYear = FocusViewModel.shared.currentServerTime.year
        
        self.haveFetchMonthCount = 0
        self.groupDataSource = []
        let drawingData = self.drawingVariable.value
        drawingData.list = []
        self.drawingVariable.accept(drawingData)
        self.calendarVariable.accept([])
    }
    
    // 点赞数据
    func queryBatchThumbs(todayGalleryIds: [String], refreshBlock: (([FocusConfigThumbsModel]) -> Void)? = nil) {
        if todayGalleryIds.count <= 0 {
            return
        }
        QNetworking.request(FoucsConfigApi.queryBatchThumbs(params: ["todayGalleryIds": todayGalleryIds]).mapi) {
            (model) in
            if model.code == .success {
                if let list = model.transform(type: FocusConfigThumbsModel.self, data: model.data as? [Any]) {
                    refreshBlock?(list)
                }
            }
        }
    }
    
    /// 是否在请求中
    private var inner_isRequesting = false
    
    /// 获取一个月的画题数据
    /// - Parameter pageSize: 默认取一个月31天的数据
    func fetchDayDrawing(pageSize: Int = 31) {
        if inner_isRequesting {
            return
        }
        inner_isRequesting = true
        
        if self.noMoreData() {
            inner_isRequesting = false
            return
        }
        
        var parameters: [String: Any] = ["pageSize": pageSize]
        parameters.updateValue(self.dayDrawingCurrentPageYear, forKey: "year" )
        parameters.updateValue(self.dayDrawingCurrentPageMonth, forKey: "pageNum" )
        let taget: QApiTarget =  FoucsConfigApi.focusConfig(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: FocusConfigModelListData.self) {
                    if tempModel.list?.count ?? 0 <= 0 {
                        tempModel.list = []
                    }
                    self.fetchCalendarDateList(drawingData: tempModel)
                } else {
                    self.inner_isRequesting = false
                    self.calculatePageNum()//处理pageNum
                    if self.noMoreData() {
                        self.refreshStatus.accept(.noMoreData)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh) //处理数据不规范 list 返回null
                    }
                }
            } else {
                self.inner_isRequesting = false
                self.refreshStatus.accept(.endFooterRefresh)
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    

    /// 根据获取到的画题数据，获取惜福阅历的数据
    /// - Parameter drawingData: 获取到的画题数据
    func fetchCalendarDateList(drawingData:FocusConfigModelListData) {
        guard let topicList = drawingData.list else {
            self.inner_isRequesting = false
            return
        }
                
        // 当月没有数据
        if topicList.count == 0 {
            self.inner_isRequesting = false
            self.calculatePageNum()//处理pageNum
            if self.noMoreData() {
                self.refreshStatus.accept(.noMoreData)
            } else {
                self.refreshStatus.accept(.endFooterRefresh) //处理数据不规范 list 返回null
            }
            return
        }
        
        
        let dateStrs = topicList.map { model in
            return model.showDate
        }
    
        // 请求惜福阅历数据
        QNetworking.request(IndexApi.getCalendarDateList(params: ["dateList": dateStrs]).mapi) { (model) in
            if model.code == .success {
                if let dateList = model.transform(type: FocusConfigCalendarModel.self, data: model.data as? [Any]) {
                    // 处理月份的组数据
                    self.calculateMonthGourp(drawingData: drawingData)
                    
                    // 惜福阅历数据
                    var preData = self.calendarVariable.value
//                    if preData.count == 0 {
//                        // 第一次获取到数据，需添加明天model
//                        let tomorrowModel = FocusConfigCalendarModel()
//                        // 设置明天的时间戳
//                        tomorrowModel.calendarDate = FocusViewModel.shared.currentServerTime.tomorrow.timeIntervalSince1970 * 1000
//                        preData.append(tomorrowModel)
//                    }
                    preData = preData + dateList.reversed()
                    self.calendarVariable.accept(preData)
                    
                    // 画题数据
                    let drawingData = self.drawingVariable.value
//                    if let drawingCount =  drawingData.list?.count, drawingCount == 0 {
//                        // 第一次获取到数据，需添加明天model
//                        drawingData.list = []
//                        let tomorrowModel = FocusConfigModel()
//                        tomorrowModel.inner_isTomorrow = true
//                        drawingData.list?.append(tomorrowModel)
//                    }
                    drawingData.list = (drawingData.list ?? []) + topicList
                    self.drawingVariable.accept(drawingData)
                    
                    
                    self.calculatePageNum()//处理pageNum
                }
                
                if self.noMoreData() {
                    self.refreshStatus.accept(.noMoreData)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh) //处理数据不规范 list 返回null
                }
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                self.refreshStatus.accept(.noMoreData)
            }
            self.inner_isRequesting = false
        }
    }
    /// 处理话题（月）图
    func calculateMonthGourp(drawingData:FocusConfigModelListData) {
        ///每日画题列表(月)图
        if self.groupDataSource.count == 0 {
            if let tempList = drawingData.list, tempList.count > 0 {
                ///分组数据
                if tempList.count > 3 {
                    //第一组
                    let topDrawTopicModel = CherishDrawTopicModel()
                    topDrawTopicModel.monthStr = "\(self.dayDrawingCurrentPageYear)年.\(self.dayDrawingCurrentPageMonth)月"
                    topDrawTopicModel.focusConfigModels = [tempList[0], tempList[1], tempList[2]]
                    self.groupDataSource.append(topDrawTopicModel)
                    
                    //第二组
                    var groupTempList = tempList
                    for _ in 0 ... 2 {
                        groupTempList.removeFirst()
                    }
                    let drawTopicModel = CherishDrawTopicModel()
                    drawTopicModel.monthStr = ""
                    drawTopicModel.focusConfigModels = groupTempList
                    self.groupDataSource.append(drawTopicModel)
                } else {
                    let drawTopicModel = CherishDrawTopicModel()
                    drawTopicModel.monthStr = "\(self.dayDrawingCurrentPageYear)年.\(self.dayDrawingCurrentPageMonth)月"
                    drawTopicModel.focusConfigModels = drawingData.list
                    self.groupDataSource.append(drawTopicModel)
                }
            }
        } else {
            ///分组数据
            if let tempList = drawingData.list, tempList.count > 0 {
                let drawTopicModel = CherishDrawTopicModel()
                drawTopicModel.monthStr = "\(self.dayDrawingCurrentPageYear)年.\(self.dayDrawingCurrentPageMonth)月"
                drawTopicModel.focusConfigModels = drawingData.list
                self.groupDataSource.append(drawTopicModel)
            }
        }
    }

    
    /// 是否还有更多数据
    /// - Returns: ture 没有更多数据。false还有数据
    func noMoreData() -> Bool {
        if self.haveFetchMonthCount >= self.MaxMonthCount {
            return true
        }
        return false
    }

    private func calculatePageNum() {
        self.inner_isRequesting = false
        self.haveFetchMonthCount = self.haveFetchMonthCount + 1
        let monthStr = (self.dayDrawingCurrentPageMonth >= 10 ? "\(self.dayDrawingCurrentPageMonth)" : "0\(self.dayDrawingCurrentPageMonth)")
        let dateStr = "\(self.dayDrawingCurrentPageYear)-\(monthStr)-01"
        if let fetchDataCurrentDate = dateStr.date {
            if let lastDate =  self.gregorian.date(byAdding: NSCalendar.Unit.month, value: -1, to: fetchDataCurrentDate) {
                self.dayDrawingCurrentPageYear = lastDate.year
                self.dayDrawingCurrentPageMonth = lastDate.month
            }
        }
        let modelCount = self.calendarVariable.value.count
        if modelCount >= 0 && modelCount <= 3 && !self.noMoreData() {
            // 如果请求后的总的数据少于3个，则再请求下一个月的数据。
            self.fetchDayDrawing()
        }
    }
}
