//
//  SAConfigModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/1/11.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit
/**
 enable  总开关（前端默认值：true）
 flushInterval  两次数据发送的最小时间间隔,单位毫秒 （前端默认值：20*1000毫秒）
 flushBulkSize 本地缓存日志的最大条目数（前端默认值：100）
 */
class SAConfigModel: HandyJSON {
    var enable = true
    var flushInterval = 15 * 1000
    var flushBulkSize = 100
    required init() {}

}
