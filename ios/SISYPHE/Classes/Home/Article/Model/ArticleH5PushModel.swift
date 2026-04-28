//
//  ArticleH5PushModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/4/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ArticleH5PushModel: HandyJSON {

//=======================文章=======================
    /// 文章ID
    var articleId: String = ""
    /// 文章简介
    var description: String = ""
    /// 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
    var style: ArticleStyle = .none
    /// 标题
    var title: String = ""
    /// 状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
    var status: ArticleStatus = .release

//=======================商品或文创=======================
    var spuCode: String = ""
    var skuCode: String = ""
    var spuType = 0
    var index = ""
    /// 1链接，0卡片
    var link: Int = 0


    required init() {

    }

}


extension ArticleH5PushModel {
    func articleListModel() -> ArticleListModel {
        let model = ArticleListModel()

        model.articleId = articleId
        model.description = description
        model.style = style
        model.title = title
        model.status = status
        return model
    }

}
