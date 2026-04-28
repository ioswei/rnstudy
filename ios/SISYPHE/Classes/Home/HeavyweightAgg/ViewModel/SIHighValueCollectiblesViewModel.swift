//
//  SIHighValueCollectiblesViewModel.swift
//  SISYPHE
//
//  Created by blank on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import UIKit

enum SIHighValueCollectiblesSection: CaseIterable {
    case main
}

class SIHighValueCollectiblesViewModel: QViewModel {
    
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()

    /// 是否为最热
    var isHot: Bool = false

    var dataArray: [SIHighValueCollectiblesModel] = [SIHighValueCollectiblesModel]()

    private var pageNum = 1

    func getData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        requestParams["orderField"] = isHot ? "HOTTEST" : "LATEST"
     
        let api = SIHomeApi.valuableCollectiblePage(params: requestParams).mapi
        QNetworking.request(api) { [weak self] response in
            guard let self = self else { return }
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIHighValueCollectiblesModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.dataArray = list
                    } else {
                        self.dataArray.append(contentsOf: list)
                    }
                    self.resultObject.onNext(.refresh((list, isReset, responseList.hasNextPage)))
                    self.pageNum = self.pageNum + 1
//                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                } else {
                    self.resultObject.onNext(.refresh(([], isReset, true)))
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "加载数据失败", .failure))
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }
}
