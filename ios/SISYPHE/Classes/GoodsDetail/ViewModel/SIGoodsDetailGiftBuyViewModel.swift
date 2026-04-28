//
//  SIGoodsDetailGiftBuyViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/12/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIGoodsDetailGiftBuyViewModel: QViewModel {
    /// 查询换购/满赠商品列表
    /// - Parameters:
    ///   - source:  ConfirmOrderSource
    ///   - activityCode:  activityCode
    ///   - showLoading:  是否需要活动指示器
    func fetchActivityGifts(activityCode: String,
                            skuCode: String = "",
                            amount: Int = 1,
                            cancelAll: Int = 0,
                            selectGifts: [String]? = nil,
                            isChoseComb: Bool = false) {
        var gifts = [Dictionary<String, Any>]()
        selectGifts?.forEach({ gifts.append(["skuCode": $0]) })
        var param = ["activityCode": activityCode,
                     "gifts": gifts,
                     "cancelAll": cancelAll,
                     "showLoading": false,
                     "productInfoList": [["productCode": skuCode, "amount": amount]]] as [String: Any]
        if isChoseComb {
            param.updateValue([["productCode": skuCode, "amount": amount, "productType": "MEAL_PACKAGE"]], forKey: "productInfoList")
        }
        QNetworking.request(BookDetailApi.fetchActivityGiftsBuy(params: param).mapi) { response in
            if response.code == .success {
                if let tempModel = response.transform(type: ActivityGiftsListModel.self) {
                    self.resultObject.onNext(.refresh(tempModel))
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.toastStateObject.onNext((response.message ?? "请求赠品失败", .failure))
            }
        }
    }
}

