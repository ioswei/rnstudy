//
//  SIHeavyweightListViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/5/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import UIKit

enum SIHomeHeavyTimeSection: CaseIterable {
    case main
}

enum SIHeavyweightListReloadType: Int {
    /// 重置
    case reset
    /// 插到前面
    case insertFront
    /// 插到后面
    case insertBack
}

class SIHeavyweightListViewModel: QViewModel {
    var categoryLabelListRelay = BehaviorRelay<[SIReleaseCCategoryModel]>(value: [SIReleaseCCategoryModel]())

    /// 顶部tab数据获取失败
    let categoryLabelListErrorSubject = PublishSubject<QResultAction>()

    /// 列表数据获取完成
    let listSubject = PublishSubject<Any?>()
    
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()

    /// 选中的分类
    var categoryCode: Int?

    /// 是否为最热
    var isHot: Bool = false

    /// 开始时间，日历选择
    var beginDate: String = ""

    /// 应该滚动到哪一数据
    var shouldScrollToModel: SIHeavyweightAggModel?

    /// 重磅发售日历 数据列表
    var calendarMap: Dictionary<String, SIHWCalendarModel> = Dictionary()

    /// 重磅发售日历 最小
    var calendarMin: String?

    /// 重磅发售日历 最大
    var calendarMax: String?

    /// 离当前时间最近的一条数据
    var recentModel: SIHeavyweightAggModel?

    var dataArray: [SIHeavyweightAggModel] = [SIHeavyweightAggModel]()

    private var pageNum = 1
    /// 获取顶部tab 分类数据
    func getTabData() {
        QNetworking.request(SIHomeApi.releaseCalendarCategory.mapi) { response in
            if response.code == .success {
                var array = [SIReleaseCCategoryModel]()
                if let responseList = SIConversionTool<SIReleaseCCategoryModel>().parseArray(response.data as? [Any]) {
                    array.append(contentsOf: responseList)
                }
                let allModel = SIReleaseCCategoryModel()
                allModel.categoryName = "全部"
                array.insert(allModel, at: 0)
                self.categoryLabelListRelay.accept(array)
                self.getData(.reset)
            } else {
                self.categoryLabelListErrorSubject.onNext(response.code == .forbidenNewCode ? .lost : .failed)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
                self.skeletonViewSubject.onNext(nil)
            }
        }
    }

    /// 获取数据，beginDate为空，刷新类型为reset时为获取离当前日期最近的数据
    /// - Parameter type: 刷新类型
    func getData(_ type: SIHeavyweightListReloadType, _ completeBlock: (() -> Void)? = nil) {
        if type == .insertFront && dataArray.count == 0 {
            self.listSubject.onNext(nil)
            return
        }
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 20
        if isHot {
            if type == .reset {
                pageNum = 1
            }
            requestParams["pageNum"] = pageNum
        } else {
            // 起点日期(yyyyMMdd)
            // 操作：BEFORE 日期之前 ，CURRENT 当前日期 ，AFTER 日期之后,可用值:AFTER,BEFORE,CURRENT
            if type == .insertBack {
                requestParams["operator"] = "BEFORE"
                requestParams["beginDate"] = self.dataArray.last?.releaseDate
            } else if type == .insertFront {
                requestParams["operator"] = "AFTER"
                requestParams["beginDate"] = self.dataArray.first?.releaseDate
            } else {
                if !beginDate.isEmpty {
                    requestParams["operator"] = "CURRENT"
                    requestParams["beginDate"] = beginDate
                }
            }
        }

        requestParams["hasWantedSort"] = isHot
        if let categoryCode = categoryCode {
            requestParams["categoryId"] = categoryCode
        }
        let api = SIHomeApi.releaseCalendarPage(params: requestParams).mapi
        shouldScrollToModel = nil
        QNetworking.request(api) { [weak self] response in
            guard let self = self else { return }
            self.skeletonViewSubject.onNext(nil)
            if type == .reset {
                self.dataArray.removeAll()
            }
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIHeavyweightAggModel>>().parseDic(response.data as? [String: Any]), var list = responseList.list {
                    // 最热需要分页
                    if self.isHot {
                        self.pageNum = self.pageNum + 1
                    } else {
                        // 首次进来，找出离当前时间最近的一个
                        if type == .reset {
                            let nowTimestamp = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
                            var minModel: SIHeavyweightAggModel?
                            var minOffset: Double?
                            list.enumerated().forEach { _, model in
                                let timeInterval = model.releaseShowDate.timeIntervalSince1970 // 转换为时间戳
                                let currentOffset = abs(nowTimestamp / 1000 - timeInterval)
                                if self.beginDate.isEmpty {
                                    // 首次进来，获取当前日期最近的数据
                                    if let offset = minOffset {
                                        if currentOffset < offset {
                                            minOffset = currentOffset
                                            minModel = model
                                        }
                                    } else {
                                        minOffset = currentOffset
                                        minModel = model
                                    }
                                } else {
                                    // 获取具体日期的数据，数据重置，找到当前具体日期的数据（后台返回的是具体日期的前后20天的数据）
                                    if model.releaseDate == self.beginDate {
                                        minModel = model
                                        return
                                    }
                                }
                            }
                            // 保存离当前日期最近的数据
                            if beginDate.isEmpty {
                                self.recentModel = minModel
                            }
                            self.shouldScrollToModel = minModel
                        }
                    }
                    let hasData: Bool = list.count > 0
                    // 删除重复数据
                    list.removeAll { self.dataArray.contains($0) }
                    if type == .insertFront {
                        self.dataArray.insert(contentsOf: list, at: 0)
                    } else {
                        self.dataArray.append(contentsOf: list)
                    }
                    // 1、数据 2、数据加载方式 3、本次请求是否含有数据(由于做了筛选数据操作，筛选时可能已经导致数据为空，不能根据数据源判断是否含有数据)
                    self.refreshObject.onNext((list, type, self.isHot ? responseList.hasNextPage : hasData))
                } else {
                    if type == .reset {
                        self.refreshObject.onNext(([], type, false))
                    }
                }
                self.listSubject.onNext(nil)
            } else if response.code != .cancle {
                self.refreshObject.onNext(([], type, true))
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
                self.listSubject.onNext(nil)
            } else {
//                self.refreshObject.onNext(([], type, true))
            }
            completeBlock?()
        }
    }

    /// 想要操作
    /// - Parameter model: 重磅数据
    func want(_ model: SIHeavyweightAggModel) {
        var requestParams: [String: Any] = [:]
        requestParams["releaseCalendarId"] = model.releaseCalendarId
        requestParams["wanted"] = model.currentUserWanted
        QNetworking.request(IndexApi.wantBlockbuster(params: requestParams).mapi) { response in
            if response.code == .success {
            } else {
                self.resultObject.onNext(.toast(response.message ?? "失败"))
            }
        }
    }

    /// 获取重磅日历
    /// - Parameters:
    ///   - dateMonth: 月份
    ///   - categoryId: 分类ID
    func fetchCalendarData(_ dateMonth: String) {
        if calendarMap.keys.contains(dateMonth) {
            /// 如果已有数据 则不请求
            refreshObject.onNext(dateMonth)
            return
        }
        var requestParams: [String: Any] = [:]
        if let categoryCode = categoryCode {
            requestParams["categoryId"] = categoryCode
        }
        requestParams["dateMonth"] = dateMonth
        QNetworking.request(SIHomeApi.releaseCalendarCalendar(params: requestParams).mapi) { response in
            if response.code == .success {
                if let calendarData = SIConversionTool<SIHWCalendarModel>().parseDic(response.data as? [String: Any]) {
                    self.calendarMap.updateValue(calendarData, forKey: dateMonth)
                    self.refreshObject.onNext(calendarData)
                }
            }
        }
    }
}
