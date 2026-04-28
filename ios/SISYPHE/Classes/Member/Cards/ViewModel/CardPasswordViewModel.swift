//
//  CardPasswordViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/4/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CardPasswordViewModel: QViewModel {
    /// 弱密码校验
    func badPasswordVerify(password:String, resultBlock: ((CardBindResultModel) -> Void)? = nil) {
        QNetworking.request(CardsApi.badPasswordVerify(parameters: ["password": password]).mapi) { (response) in
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    resultBlock?(passwordModel)
                }
            } else {
                let model = CardBindResultModel()
                model.badPassword = true
                model.badPasswordReason = "密码验证异常"
                resultBlock?(model)
            }
        }
    }
}
