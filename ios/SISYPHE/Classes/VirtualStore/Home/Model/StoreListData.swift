//
//  StoreListData.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/19.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

class StoreListData: HandyJSON {
    required init() {}
    ///总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [StoreInfoModel]?
    ///是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.list <-- "records"
        mapper <<< self.pageNum <-- "current"
    }
    func didFinishMapping() {
        self.isLastPage = !self.hasNextPage
    }
}
