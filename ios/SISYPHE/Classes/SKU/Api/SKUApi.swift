//
//  SISKUApi.swift
//  SISYPHE
//
//  Created by blank on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

/// 规格选择器
enum SKUApi: SNetworkingProtocol {
    /// 规格选择器
    case selectorInfo(params: [String: Any])
    /// 规格选择器-动态信息
    case selectorDynInfo(params: [String: Any])
    
    var path: String {
        switch self {
        case .selectorInfo:
            return "app-application-cart-api/sale-prop/selector-info/get"
        case .selectorDynInfo:
            return "app-application-cart-api/sale-prop/selector-dyn-info/get"
        }
    }
    
    var method: Moya.Method {
        return .post
    }
    
    var task: Task {
        switch self {
        case .selectorInfo(let parameters),
                .selectorDynInfo(let parameters):
            return .requestData(parameters.jsonData()!)
        }
    }
}

