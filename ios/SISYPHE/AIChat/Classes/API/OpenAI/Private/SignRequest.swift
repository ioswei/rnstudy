//
//  SignRequest.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

extension JSONRequest {
    
    func sign(request: inout URLRequest) throws -> Bool {
        /// 登录验证
        if SiSYPHEAuth.isSignIn {
            request.setValue(SiSYPHEAuth.token, forHTTPHeaderField: "Authorization")
        }
        
        if let body = body {
            let jsonData = try JSONEncoder().encode(body)
            if let jsonString = String(data: jsonData, encoding: .utf8) {
                request.setValue(QSign.shared.signWithParmar(paramsString: jsonString), forHTTPHeaderField: "sign")
                /// 加密相关
                request.setValue(QSign.shared.getAppId(), forHTTPHeaderField: "appId")
                request.setValue(QSign.shared.nonce, forHTTPHeaderField: "nonce")
                request.setValue(QSign.shared.timestamp, forHTTPHeaderField: "timestamp")
            }
            request.httpBody = jsonData
        }
        
        return true
    }
}
