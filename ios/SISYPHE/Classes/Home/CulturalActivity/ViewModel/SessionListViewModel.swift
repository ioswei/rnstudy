//
//  SessionListViewModel.swift
//  SISYPHE
//
//  Created by Link on 2021/9/10.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class SessionListViewModel: QViewModel {
    /// 巡回活动列表页数据
    let sessionListRelay: BehaviorRelay = BehaviorRelay(value: TourActivityModel())

    /// 巡回活动列表详情
    /// - Parameter activityId: 巡回活动编号
    func fetchSessionListDetail(tourActivityId: String) {
        QNetworking.request(
            CulturalActivityApi.sessionList(params: [
                "tourActivityId": tourActivityId, "showsLoading": true,
            ]).mapi
        ) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: TourActivityModel.self) {
                    tempModel.tourActivityId = tourActivityId
                    self.sessionListRelay.accept(tempModel)
                }
            } else {
                let tempModel = self.sessionListRelay.value
                tempModel.code = model.code
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
            }
        }
    }
}
