//
//  ThemeListViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class ThemeListViewModel: QViewModel {
    let themeListRelay: BehaviorRelay = BehaviorRelay(value: [ThemeModel]())/// 主题列表
    let totalRelay: BehaviorRelay = BehaviorRelay(value: 0)
    let pageSize = 10
    var pageNum = 1
    
    /// 主题列表
    func fetchTopicList(categoryCode: String, type: ThemeListSortType, isFirst: Bool = false, filterCode: Bool = false, scrollToTopBlock: (()->Void)? = nil) {
        if isFirst {
            pageNum = 1
        }
        let parameters: [String : Any] = ["pageSize": pageSize, "pageNum": pageNum, "categoryCode": categoryCode,"type":type.rawValue,"filterCode":filterCode]
        QNetworking.request(ThemeAPI.topicList(parameters: parameters).mapi) { response in
            self.refreshStatus.accept(.endFooterRefresh)
            self.refreshStatus.accept(.endHeaderRefresh)
            QLoadActivity.share.dismiss()
            if response.code == .success {
                if let array = response.transform(type: ThemeModel.self, data: response.data?["records"] as? [Any]) {
                    if self.pageNum == 1 {
                        self.themeListRelay.accept(array)
                    }else{
                        var allList = self.themeListRelay.value
                        allList.append(contentsOf: array)
                        self.themeListRelay.accept(allList)
                    }
                    
                    if array.count < self.pageSize {
                        self.refreshStatus.accept(.noMoreData)
                    }
                    scrollToTopBlock?()
                    self.pageNum += 1
                }
                self.totalRelay.accept(response.total)
            } else {
                QToast(message: response.message ?? "数据获取失败，请稍后再试")
            }
        }
    }
}
