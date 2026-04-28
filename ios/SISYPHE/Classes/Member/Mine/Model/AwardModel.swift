//
//  AwardModel.swift
//  SISYPHE
//
//  Created by awl on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class AwardModel: HandyJSON {

    /// 勋章信息
    var data = [AwardDetailModel]()
    /// 是否展示白标勋章
    var more = false
    var sharText = ""
    
    func didFinishMapping() {
        
        data.forEach {
            $0.sharText = sharText
        }
        
        if more {
            let model = AwardDetailModel()
            model.more = true
            data.append(model)
        }
    }
    
    required init() {}
    
}


class AwardDetailModel: HandyJSON {
    /// 勋章类型 badge_30：30周年勋章
    var type = ""
    ///勋章编码
    var badgeCode = ""
    ///勋章背景图
    var badgeImage = ""
    ///勋章名称
    var badgeName = ""
    ///勋章描述
    var badgeRemark = ""
    ///未点亮勋章图
    var closeBadgeImage = ""
    ///获取时间 ,未点亮时为null
    var getTime: Double = 0.0
    ///是否点亮
    var light = false
    ///排行数 ,未点亮时为null
    var ranking = 0
    ///分享地址
    var sharUrl = ""
    ///未获得时的提示信息
    var badgeCopywriting = ""
    
    ///跳转类型
    var linkType: QNewLinkType = .NONE
    ///跳转值
    var skipValue = ""
    
    ///分享海报底部文案
    var sharText:String = ""
    
    ////===================本地字段
    var more = false
    var createTime = ""
    
    func didFinishMapping() {
        if light {
            createTime = QDate.timeTransYearFormat(timeStamp: getTime,dateFormat: "yyyy.MM.dd")
        }
    }
    
    func is30Year() -> Bool {
        return self.type == "badge_30"
    }
    
    func isBlue() -> Bool {
        if self.badgeCode == "BG0000000011" || self.badgeCode == "BG0000000010" {
            return true
        }
        return false
    }

    required init() {}
    
}

extension AwardDetailModel {
    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.awardModel = self
        return shareModel
    }

}



