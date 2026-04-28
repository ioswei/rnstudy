//
//  SIBLRankListShareModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIBLRankListShareModel: Codable {
    
    var rankList: [SIBLRankListItemShareModel]?
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let rankList = try? container.decode([SIBLRankListItemShareModel].self, forKey: CodingKeys.rankList) {
            self.rankList = rankList
        }
    }
    
}

class SIBLRankListItemShareModel: Codable {
    /** 组合角色编码 */
    var comboRoleCode: String = ""
    /** 总票数 */
    var num: Int = 0
    /** 百分比 */
    var percentage: Int = 0
    /** 角色信息（2 个人）*/
    var roleInfo: [SIBLRankListRoleInfoShareModel]?

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        if let comboRoleCode = try? container.decode(String.self, forKey: CodingKeys.comboRoleCode) {
            self.comboRoleCode = comboRoleCode
        }

        if let num = try? container.decode(Int.self, forKey: CodingKeys.num) {
            self.num = num
        }

        if let percentage = try? container.decode(Int.self, forKey: CodingKeys.percentage) {
            self.percentage = percentage
        }

        if let roleInfo = try? container.decode([SIBLRankListRoleInfoShareModel].self, forKey: CodingKeys.roleInfo) {
            self.roleInfo = roleInfo
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case roleInfo
        case comboRoleCode
        case num
        case percentage
    }
}

class SIBLRankListRoleInfoShareModel: Codable {
    /** 角色图片 */
    var img = ""
    /** 角色名 */
    var name = ""

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        if let img = try? container.decode(String.self, forKey: CodingKeys.img) {
            self.img = img
        }

        if let name = try? container.decode(String.self, forKey: CodingKeys.name) {
            self.name = name
        }
        
        enum CodingKeys: String, CodingKey {
            case img
            case name
        }

    }
}
