//
//  H5SignModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/5/16.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class H5SignModel: HandyJSON {
    /// 请求参数 queryParams或者requestBody
    var params = ""
    /// 请求方法：REQUEST_BODY, URL_QUERY
    var bodyType = ""
    required init() {}
}
