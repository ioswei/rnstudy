//
//  SweepApi.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation

import Moya

enum SweepApi: SNetworkingProtocol {
    
    ///查询isbn
    case findByIsbn(parameters: [String: Any])
    ///添加未收录isbn
    case addIsbn(parameters: [String: Any])
    
    /// 请求方法
    var method: Moya.Method {
        switch self {
        case .findByIsbn,
             .addIsbn:
            return .post
        }
    }
    
    /// 请求地址
    var path: String {
        switch self {
        case .findByIsbn:
            return "app-application-common-api-v2/anonymous/isbnSearch/findByIsbn"
        case .addIsbn:
            return "app-application-common-api-v2/anonymous/isbnSearch/addIsbn"
        }
    }
    
    /// 请求任务
    var task: Task {
        switch self {
        case
             .findByIsbn(parameters: let parameter),
             .addIsbn(parameters: let parameter):
            return .requestData(parameter.jsonData()!)
        }
    }
    
    /// 是否显示HUD
    var showLoading: Bool {
        switch self {
        case .findByIsbn:
            return false
        default:
            return true
        }
        
    }

}
