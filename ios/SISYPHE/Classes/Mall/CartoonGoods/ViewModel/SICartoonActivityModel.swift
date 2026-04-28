//
//  SICartoonActivityModel.swift
//  SISYPHE
//
//  Created by awl on 2024/5/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import UIKit

class SICartoonActivityModel: QViewModel {
    
    var pageNum = 1
    ///状态 0 进行中 1 已结束
    var status = 0
    
    var dataArray: [SICartoonActivityListModel] = [SICartoonActivityListModel]()
    
    func getData(_ isReset: Bool = false) {
        if isReset {
            pageNum = 1
        }
        var requestParams: [String: Any] = [:]
        requestParams["status"] = status
        requestParams["pageNum"] = pageNum
        QNetworking.request(SICartoonApi.activityList(params: requestParams).mapi) { response in
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SICartoonActivityListModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.dataArray = list
                    } else {
                        self.dataArray.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.resultObject.onNext(.next(true))
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
            } else {
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.failed)
//                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }

}
