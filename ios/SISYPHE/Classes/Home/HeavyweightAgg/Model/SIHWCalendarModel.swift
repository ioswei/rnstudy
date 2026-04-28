//
//  SIHWCalendarModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIHWCalendarModel: Codable, Equatable {
    static func == (lhs: SIHWCalendarModel, rhs: SIHWCalendarModel) -> Bool {
        return lhs.list == rhs.list &&
        lhs.maxDate == rhs.maxDate &&
        lhs.minDate == rhs.minDate
    }
    
    /// 数据
    var list: [SIHWCalendarListItemModel] = [SIHWCalendarListItemModel]()
    /// 最大范围日期
    var maxDate: String = ""
    /// 最小范围日期
    var minDate: String = ""
    /// 尽情期待
    var moreList: [SIHWCalendarListItemModel] = [SIHWCalendarListItemModel]()
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let list = try? container.decode([SIHWCalendarListItemModel].self, forKey: CodingKeys.list) {
            self.list = list
            if !list.isEmpty {
                ///获取敬请期待
                moreList = list.filter({ $0.releaseDate.hasSuffix("99") })
            }
        }
        
        if let maxDate = try? container.decode(String.self, forKey: CodingKeys.maxDate) {
            self.maxDate = maxDate
        }
        
        if let minDate = try? container.decode(String.self, forKey: CodingKeys.minDate) {
            self.minDate = minDate
        }
    }
}
 
class SIHWCalendarListItemModel: Codable, Equatable {
    static func == (lhs: SIHWCalendarListItemModel, rhs: SIHWCalendarListItemModel) -> Bool {
        return lhs.releaseTag == rhs.releaseTag &&
        lhs.releaseDate == rhs.releaseDate &&
        lhs.countNum == rhs.countNum &&
        lhs.releaseCalendarId == rhs.releaseCalendarId
    }
    
    /// 重磅ID
    var releaseCalendarId: Int = 0
    /// 发售日期 string
    var releaseDate: String = ""
    /// 发售标签 string
    var releaseTag: String = ""
    /// 商品数量 integer
    var countNum: Int = 0
    
    init() {
        
    }
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let releaseCalendarId = try? container.decode(Int.self, forKey: CodingKeys.releaseCalendarId) {
            self.releaseCalendarId = releaseCalendarId
        }
        
        if let releaseDate = try? container.decode(String.self, forKey: CodingKeys.releaseDate) {
            self.releaseDate = releaseDate
        }
        
        if let releaseTag = try? container.decode(String.self, forKey: CodingKeys.releaseTag) {
            self.releaseTag = releaseTag
        }
        
        if let countNum = try? container.decode(Int.self, forKey: CodingKeys.countNum) {
            self.countNum = countNum
        }
    }
    
}
