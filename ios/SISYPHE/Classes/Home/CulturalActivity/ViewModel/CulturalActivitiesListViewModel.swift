//
//  CulturalActivitiesListViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/11/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import HandyJSON
import class RxRelay.BehaviorRelay
import UIKit


enum CulturalActivitiesListPage: Int {
    ///聚焦页面
    case focus = 0
    ///城市页面
    case city = 1
    ///日历页面
    case calendar = 2
}

class CulturalActivitiesListViewModel: QViewModel {
    ///文化活动活动时间
    let dataActivitiesListCalendarVariable = BehaviorRelay<[String]>(value: [String]())
    ///文化活动列表
    let dataActivitiesListVariable = BehaviorRelay<CulturalActivitiesListData>(value: CulturalActivitiesListData())
    
    /// 当前站点数据
    var currentStation: [CulturalActivityListModel] = []
    
    /// 往期活动
    var previousActivities: [CulturalActivityListModel] = []
    
    /// 正常活动
    var normalActivities: [CulturalActivityListModel] = []
    
    /// 站点信息
    var stationCode: String?
    
    /// 获取文化活动列表
    /// - Parameters:
    ///   - firstPage: 是否是第一页
    ///   - activityTime: 活动时间 1970-01-01 00:00:00
    ///   - cityName: 活动城市 重庆，上海，不传查询全国
    func fetchCulturalActivitiesList(firstPage: Bool = true,
                                     activityTime: String? = nil,
                                     cityName: String? = nil,
                                     listPage: CulturalActivitiesListPage = .city) {
        let pageNum = firstPage ? 1 : self.dataActivitiesListVariable.value.pageNum + 1
        let pageSize = (listPage == .focus ? 20 : 10)
        var parameters: [String: Any] = [
            "pageNum": pageNum,
            "pageSize": pageSize]
        if let cityName = cityName, cityName.count > 0, cityName != "全国" {
            parameters.updateValue(cityName, forKey: "cityName")
        }
        if let activityTime = activityTime, activityTime.count > 0 {
            parameters.updateValue(activityTime, forKey: "activityTime")
        }
        if let stationCode = stationCode {
            parameters.updateValue(stationCode, forKey: "stationCode")
        }
        let taget: QApiTarget =  CulturalActivityApi.queryCulturalActivitiesChannelPage(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: CulturalActivitiesListData.self) {
                    if !firstPage {
                        if self.stationCode == nil {
                            if let previousActivities = tempModel.list?.filter({ $0.activityStatus == 3}) {
                                self.previousActivities.append(contentsOf: previousActivities)
                            }
                            if let normalActivities = tempModel.list?.filter({ $0.activityStatus != 3}) {
                                self.normalActivities.append(contentsOf: normalActivities)
                            }
                        } else {
                            if let currentStation = tempModel.list?.filter({ $0.stationCode == self.stationCode}) {
                                self.currentStation.append(contentsOf: currentStation)
                            }
                            if let previousActivities = tempModel.list?.filter({ $0.activityStatus == 3 && $0.stationCode != self.stationCode}) {
                                self.previousActivities.append(contentsOf: previousActivities)
                            }
                            if let normalActivities = tempModel.list?.filter({ $0.activityStatus != 3 && $0.stationCode != self.stationCode}) {
                                self.normalActivities.append(contentsOf: normalActivities)
                            }
                        }
                        let data = self.dataActivitiesListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataActivitiesListVariable.accept(data)
                    } else {
                        if self.stationCode == nil {
                            self.previousActivities = tempModel.list?.filter({ $0.activityStatus == 3}) ?? []
                            self.normalActivities = tempModel.list?.filter({ $0.activityStatus != 3}) ?? []
                        } else {
                            self.currentStation = tempModel.list?.filter({ $0.stationCode == self.stationCode}) ?? []
                            self.previousActivities = tempModel.list?.filter({ $0.activityStatus == 3 && $0.stationCode != self.stationCode}) ?? []
                            self.normalActivities = tempModel.list?.filter({ $0.activityStatus != 3 && $0.stationCode != self.stationCode}) ?? []
                        }
                        self.dataActivitiesListVariable.accept(tempModel)
                    }
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .none)
                }
            } else {
                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }


    /// 获取文化活动日历
    func fetchActivitiesListCalendar(cityName: String = "全国") {
        var parameters: [String: Any] = [:]
        if cityName != "全国" {
            parameters.updateValue(cityName, forKey: "cityName")
        }
        let taget: QApiTarget =  CulturalActivityApi.queryCulturalActivitiesCalendar(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.data as? [String] {
                    self.dataActivitiesListCalendarVariable.accept(tempModel)
                }
            }
        }
    }
}

/// 文化活动渠道
class CulturalActivitiesListData: HandyJSON {
    required init() {}
    ///总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [CulturalActivityListModel]?
    ///是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.list <-- "records"
        mapper <<< self.pageNum <-- "current"
    }
    func didFinishMapping() {
        self.isLastPage = !self.hasNextPage
    }
}
