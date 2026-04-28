//
//  CaptchaModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/1/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

public enum RiskType: String, HandyJSONEnum {
    case slide
    case click
    case fullpage
}

open class CaptchaRegisterModel: HandyJSON {

    var success = 1
    var new_captcha = true
    var gt = ""
    var riskType = RiskType.slide
    var challenge = ""

    required public init() {}
}

open class CaptchaValidationModel: HandyJSON {

    var geetest_challenge = ""
    var geetest_seccode = ""
    var geetest_validate = ""

    required public init() {}
}
