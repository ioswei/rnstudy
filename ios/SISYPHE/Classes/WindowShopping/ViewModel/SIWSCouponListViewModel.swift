//
//  SIWSCouponListViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/24.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSCouponListViewModel: QViewModel {
    private var pageNum = 1
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()
    
    var dataArray: [SIWSGoodsInfoDiscountsModel] = [SIWSGoodsInfoDiscountsModel]()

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
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        let api = SIWSApi.storeAvailableCouponPage(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIWSGoodsInfoDiscountsModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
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
