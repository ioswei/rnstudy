//
//  WinWillQuestionModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/5/25.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class WinWillQuestionModel: HandyJSON {

    /// 数字编号
    var code: String = ""
    /// 标题
    var content: String?
    /// 创建时间
    var createTime: String = ""
    /// 消息ID
    var id: String = ""
    /// 图片
    var image: String = ""
    /// 分享地址
    var shareUrl = ""

    required init() {}


    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.questionCode = self.code
        shareModel.questionContent = self.content ?? ""
        shareModel.shareUrl = self.shareUrl
        shareModel.questionIMGUrl = self.image
        return shareModel
    }
}
