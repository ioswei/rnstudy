//
//  AwardViewModel.swift
//  SISYPHE
//
//  Created by awl on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class AwardViewModel: QViewModel {

    var awardInfo = BehaviorRelay<AwardModel>(value: AwardModel())
    
    /// 获取423活动配置信息
    func getReadMonthConfig() {
        QNetworking.request(UserApi.badgePageList.mapi) { (model) in
            if model.code == .success {
                if let readModel = model.transform(type: AwardModel.self) {
                    self.awardInfo.accept(readModel)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
}
