//
//  SIWSCommodityRngeViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSCommodityRngeViewModel: QViewModel {
    private var pageNum = 1
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()
    
    var dataArray: [SIWSGoodsListModel] = [SIWSGoodsListModel]()

    /// 排序方向，升序或者降序,可用值:ASC,DESC
    var orderDirection: String? = "DESC"
    
    /// 排序方式,可用值:LATEST,PRICE,TOTAL_SOLD_VOLUME        false
    var orderField: String? = "LATEST"

    /// 活动编码
    var activityCode = ""
    
    /// 搜索关键字
    var keyword = ""
    
    var stationCode: String?

    /// 获取数据
    /// - Parameter isReset: 是否重置
    func getData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        if let orderDirection = orderDirection {
            requestParams["orderDirection"] = orderDirection
        }
        requestParams["orderField"] = orderField
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        requestParams["activityCode"] = activityCode
        if !keyword.isEmpty {
            requestParams["keyword"] = keyword
        }
        let api = SIWSApi.marketingActivityProductPage(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIWSGoodsListModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.dataArray = list
                    } else {
                        self.dataArray.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.resultObject.onNext(.refresh(isReset))
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
}
