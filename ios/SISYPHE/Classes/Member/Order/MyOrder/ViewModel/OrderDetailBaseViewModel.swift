//
//  OrderDetailBaseViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/7/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseViewModel
import UIKit

class OrderDetailBaseViewModel: QViewModel {

    /// type = 1 退款 type = 2 退货 3 评论举报 6 退款（退回商品）原因 7 换货  9 取消订单原因
    func afterCancelReason( resultBlock:(([MyAfterRefundtypeModel])->(Void))? ) {
        var params = [String: Any]()
        params["type"] = 9
        QNetworking.request(QOrderApi.afterRefundtype(params: params).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: MyAfterRefundtypeModel.self, data: model.data as? [Any]) {
                    resultBlock?(tempModel)
                }
            } else {
                resultBlock?([MyAfterRefundtypeModel]())
            }
        }
    }
}
