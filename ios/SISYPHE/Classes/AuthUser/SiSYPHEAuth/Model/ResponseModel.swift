//
//  ResponseModel.swift
//  SiSYPHEAuth
//
//  Created by trimaximus on 2020/9/14.
//  Copyright © 2020 SiSYPHE. All rights reserved.
//

import Foundation
import HandyJSON
public enum StatusCode: String, Codable {
    case unknown
    case success = "000"
    case failure = "-1"
    case forbiden = "401"
    case forbidenNewCode = "200001"
    // 绑定第三方，第三方已绑定其他账号
    case bindThirdPartOther = "200011"
    // 第三方登录，未绑定手机号
    case noneMobile = "200012"
    case disable = "200008"
    case frozen = "200009"
    case signInLimited = "200018"
    /// 第三方登录，手机号已绑定其他账号
    case bindPhoneOther = "200019"
    case audit = "7007"
    case networkError
    case dataError
    ///  取消
    case cancle = "cancleRequest"
}

public class ResponseModel: Codable {
    var timestamp = ""
    var id = ""
    var code = StatusCode.unknown
    var message = ""
    var commandName: String?
    @SIJSON var data: Any?
    @SIJSON var result: Any?
    var authToken = ""

    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let timestamp = try? container.decode(String.self, forKey: CodingKeys.timestamp) {
            self.timestamp = timestamp
        }
        if let id = try? container.decode(String.self, forKey: CodingKeys.id) {
            self.id = id
        }
        if let message = try? container.decode(String.self, forKey: CodingKeys.message) {
            self.message = message
        }
        if let commandName = try? container.decode(String.self, forKey: CodingKeys.commandName) {
            self.commandName = commandName
        }
        if let authToken = try? container.decode(String.self, forKey: CodingKeys.authToken) {
            self.authToken = authToken
        }
        if let data = try? container.decode(SIJSON.self, forKey: CodingKeys.data) {
            self.data = data.wrappedValue
        }
        if let result = try? container.decode(SIJSON.self, forKey: CodingKeys.result) {
            self.result = result.wrappedValue
        }
        if let code = try? container.decode(StatusCode.self, forKey: CodingKeys.code) {
            self.code = code
        }
    }
}
