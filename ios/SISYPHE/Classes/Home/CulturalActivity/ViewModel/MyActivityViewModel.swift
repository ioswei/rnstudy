//
//  MyActivityViewModal.swift
//  SISYPHE
//
//  Created by Link on 2021/9/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay

import UIKit

class MyActivityViewModel: QViewModel {
    var myActivityRelay: BehaviorRelay = BehaviorRelay(value: MyActivityListModal())

    /// 获取报名成功信息
    func fetchMyActivityList(pageNum: Int, pageSize: Int, hud: Bool = false) {
        QNetworking.request(CulturalActivityApi.myActivityList(params: [
            "pageNum": pageNum, "pageSize": pageSize, "showsLoading": hud]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: MyActivityListModal.self) {
                    self.myActivityRelay.accept(tempModel)
                }
                self.resultObject.onNext(.refresh(nil))
            } else {
                QToast(message: model.message ?? "请求失败，请稍后再试")
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
            }
        }
    }
}

class MyActivityListModal: HandyJSON {
    var current = 0
    var hitCount = false
    var pages = 0
    var searchCount = false
    var size = 0
    var total = 0
    var records: [MyActivityModel] = []

    required init() {}
}
