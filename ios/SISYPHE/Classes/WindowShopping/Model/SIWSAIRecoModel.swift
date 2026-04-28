//
//  SIWSAIRecoModel.swift
//  SISYPHE
//
//  Created by yh on 2025/5/12.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIWSAIRecoTagModel: Codable {
    
    /// 编码
    var code = ""
    
    /// 显示标题
    var title = ""
    
    /// 编码
    var checked: Bool = false
    
    /// 选项最大可选数量 0为多选
    var maxSelectionCount: Int = 0
    
    /// 选项最小可选数量
    var minSelectionCount: Int = 1
    
    /// 选项列表
    var children: [SIWSAIRecoTagModel] = []
  
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let code = try? container.decode(String.self, forKey: .code) {
            self.code = code
        }
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let checked = try? container.decode(Bool.self, forKey: .checked) {
            self.checked = checked
        }
        if let maxSelectionCount = try? container.decode(Int.self, forKey: .maxSelectionCount) {
            self.maxSelectionCount = maxSelectionCount
        }
        if let minSelectionCount = try? container.decode(Int.self, forKey: .minSelectionCount) {
            self.minSelectionCount = minSelectionCount
        }
        if let children = try? container.decode([SIWSAIRecoTagModel].self, forKey: .children) {
            self.children = children
        }
    }
}

class SIWSAIRecoGoodsModel: Codable {

    /// 书封图片URL
    var appImageUrl = ""
    
    /// 店内位置
    var storeLocation = ""
    
    /// 不感兴趣
    var uninterested: Bool = false
    
    /// spuType
    var spuType: Int = 0
    
    /// spuCode
    var spuCode = ""
    
    /// 是否已收藏
    var collected: Bool = false
  
    /// 展示标签
    var label: SIWSGoodsInfoLabelModel = SIWSGoodsInfoLabelModel()

    /// 商品介绍类型,可用值:AI,NORMAL    string
    var productIntroType: SIWSGoodsInfoIntroType = .AI

    /// 商品名称    string
    var title = ""
      
    /// 商品介绍
    var productIntro = ""

    /// 作者
    var author = ""
    
    /// 出版社
    var pressName = ""
    
    /// 本地记录当前商品的页码
    var page: Int = 1

    /// 本地记录
    var refresh: Bool = false
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let appImageUrl = try? container.decode(String.self, forKey: .appImageUrl) {
            self.appImageUrl = appImageUrl
        }
        if let storeLocation = try? container.decode(String.self, forKey: .storeLocation) {
            self.storeLocation = storeLocation
        }
        if let uninterested = try? container.decode(Bool.self, forKey: .uninterested) {
            self.uninterested = uninterested
        }
        if let spuType = try? container.decode(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let collected = try? container.decode(Bool.self, forKey: .collected) {
            self.collected = collected
        }
        if let label = try? container.decode(SIWSGoodsInfoLabelModel.self, forKey: .label) {
            self.label = label
        }
        if let productIntroType = try? container.decode(SIWSGoodsInfoIntroType.self, forKey: .productIntroType) {
            self.productIntroType = productIntroType
        }
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let productIntro = try? container.decode(String.self, forKey: .productIntro) {
            self.productIntro = productIntro
        }
        if let author = try? container.decode(String.self, forKey: .author) {
            self.author = author
        }
        if let pressName = try? container.decode(String.self, forKey: .pressName) {
            self.pressName = pressName
        }
        if let page = try? container.decode(Int.self, forKey: .page) {
            self.page = page
        }
        if let refresh = try? container.decode(Bool.self, forKey: .refresh) {
            self.refresh = refresh
        }
    }
}

class SIWSAIRecoListModel: Codable {
    var rcmndBookList: [SIWSAIRecoGoodsModel] = []
    var lastRequest: Bool = false
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let rcmndBookList = try? container.decode([SIWSAIRecoGoodsModel].self, forKey: .rcmndBookList) {
            self.rcmndBookList = rcmndBookList
        }
        if let lastRequest = try? container.decode(Bool.self, forKey: .lastRequest) {
            self.lastRequest = lastRequest
        }
    }
}

class SIWSAIRecoModel: Codable {
    
    ///  精选推荐
    var curatedRcmndResult: SIWSAIRecoListModel = SIWSAIRecoListModel()
    
    /// 少儿推荐
    var childrenRcmndResult: SIWSAIRecoListModel = SIWSAIRecoListModel()
    
    /// 推荐ID    string
    var rcmndId: String?
    
    /// 推荐请求ID    string
    var rcmndReqId: String?
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let curatedRcmndResult = try? container.decode(SIWSAIRecoListModel.self, forKey: .curatedRcmndResult) {
            self.curatedRcmndResult = curatedRcmndResult
        }
        if let childrenRcmndResult = try? container.decode(SIWSAIRecoListModel.self, forKey: .childrenRcmndResult) {
            self.childrenRcmndResult = childrenRcmndResult
        }
        if let rcmndId = try? container.decode(String.self, forKey: .rcmndId) {
            self.rcmndId = rcmndId
        }
        if let rcmndReqId = try? container.decode(String.self, forKey: .rcmndReqId) {
            self.rcmndReqId = rcmndReqId
        }
    }
}
