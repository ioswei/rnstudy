//
//  PressRecommend.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/6/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON

/// 首页重磅详情h5交互分享。数据model
class ShareCommentHeavyModel: HandyJSON {
    /// 商品名称
    var goodsName = ""
    /// 商品图片
    var goodsImg = ""
    /// 评论
    var comment = CommentListModel()
    /// 标签
    var tag = ""
    /// 分享二维码
    var shareUrl = ""
    required init() {}
}
