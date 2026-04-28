//
//  IntegralDetailViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import Foundation
import RxCocoa

class IntegralDetailViewModel: QViewModel {
    
    let statisticsRelay = BehaviorRelay<IntegralStatisticsModel>(value: IntegralStatisticsModel())
    
    func fetchIntegralStatistics() {
        QNetworking.request(UserApi.integralStatistics.mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: IntegralStatisticsModel.self) {
                    self.statisticsRelay.accept(model)
                } else {
                    QToast(message: "用户积分统计解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取用户积分统计失败")
            }
        }
    }
}
