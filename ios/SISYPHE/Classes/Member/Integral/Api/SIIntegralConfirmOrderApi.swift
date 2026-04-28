//
//  SIIntegralConfirmOrderApi.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum SIIntegralConfirmOrderApi: SNetworkingProtocol {
    /// 兑换袋-兑换商品下单-订单确认页计价
    case integralProductCalculator(params: [String: Any])
    /// 兑换袋-兑换商品下单-创建订单
    case integralCreateOrder(params: [String: Any])
    /// 查询积分订单详情
    case integralOrderDetail(params: [String: Any])
    /// 查询积分订单售后列表
    case integralAfterSalesPage(params: [String: Any])
    var path: String {
        switch self {
        case .integralProductCalculator:
            return "app-application-mall-api-v2/integral/action/integral-product-calculator"
        case .integralCreateOrder:
            return "app-application-mall-api-v2/integral/action/integral-create-order"
        case .integralOrderDetail:
            return "app-application-mall-api-v2/order/query/v2/integral-order-detail"
        case .integralAfterSalesPage:
            return "app-application-mall-api-v2/after-sales/query/v2/integral-after-sales-page"
        }
    }

    var method: Moya.Method {
        switch self {
        case .integralProductCalculator,
             .integralCreateOrder,
             .integralAfterSalesPage:
            return .post
        case .integralOrderDetail:
            return .get
        }
    }

    var task: Task {
        switch self {
        case let .integralProductCalculator(parameters),
             let .integralCreateOrder(parameters),
            let .integralAfterSalesPage(parameters):
            return .requestData(parameters.jsonData()!)
        case .integralOrderDetail(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        }
    }

    var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .integralCreateOrder:
            return VerificationRule(path: true, parameters: false, cancle: true)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
}
