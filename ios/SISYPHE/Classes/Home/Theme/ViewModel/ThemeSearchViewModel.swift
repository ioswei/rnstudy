//
//  ThemeSearchViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class ThemeSearchViewModel: QViewModel {
    var keyword: String?
    let themeListRelay: BehaviorRelay = BehaviorRelay(value: [ThemeModel]())/// 主题列表
    let totalRelay: BehaviorRelay = BehaviorRelay(value: 0)
    let pageSize = 10
    var pageNum = 1
    
    /// 主题列表
    func fetchSearchTopicList(firstPage: Bool = true,
                              showsLoading: Bool = false, remeber: Bool = false) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        if firstPage {
            pageNum = 1
        }
        let parameters: [String : Any] = ["pageSize": pageSize, "pageNum": pageNum, "keyword": searchKeywords,"showsLoading": showsLoading, "remember":remeber]

        QNetworking.request(ThemeAPI.topicSearch(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let array = response.transform(type: ThemeModel.self, data: response.data?["records"] as? [Any]) {
                    if self.pageNum == 1 {
                        self.themeListRelay.accept(array)
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }else{
                        var allList = self.themeListRelay.value
                        allList.append(contentsOf: array)
                        self.themeListRelay.accept(allList)
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    
                    if array.count < self.pageSize {
                        self.refreshStatus.accept(.noMoreData)
                    }
                    self.pageNum += 1
                }
                self.totalRelay.accept(response.total)
            } else {
                self.refreshStatus.accept(.none)
                QToast(message: response.message ?? "")
            }
        }
    }
}
