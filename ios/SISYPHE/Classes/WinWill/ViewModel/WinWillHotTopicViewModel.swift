//
//  WinWillHotTopicViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class WinWillHotTopicViewModel: QViewModel {
    static let instance = WinWillHotTopicViewModel()
    /// 热门标签
    let winwillTagList: BehaviorRelay = BehaviorRelay<[WinWillTagModel]>(value: [])
    let fullWinwillTagList: BehaviorRelay = BehaviorRelay<[WinWillTagModel]>(value: [])
    private var lastTagCode: String?  {
        return QData.cache.string(forKey: QKeys.winwillTagListLaseCodeKey.rawValue)
    }
//    func fetchWinwillTagPageNum() {
//        let tagCode = QData.cache.string(forKey: QKeys.winwillTagListLaseCodeKey.rawValue)
//        if !tagCode.isEmpty {
//            self.lastTagCode = tagCode
//        }
//    }
    /// 热门标签
    func fetchWinwillTag() {
        QNetworking.request(VirtualStoreApi.queryWinwillHotTag.mapi){ [weak self] (model) in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: WinWillTagModel.self, data: model.data as? [Any]) {
                    self.winwillTagList.accept(self.buildData(tagList: tempModel))
                    self.fullWinwillTagList.accept(tempModel)
                    QData.cache.set(string: tempModel.toJSONString() ?? "", forKey: QKeys.winwillTagListKey.rawValue)
                } else {
                    // 极限
                    self.winwillTagList.accept([])
                    self.fullWinwillTagList.accept([])
                }
            } else {
                let json = QData.cache.string(forKey: QKeys.winwillTagListKey.rawValue)
                if let tempModel = [WinWillTagModel].deserialize(from: json) as? [WinWillTagModel] {
                    self.fullWinwillTagList.accept(tempModel)
                    self.winwillTagList.accept(self.buildData(tagList: tempModel))
                } else {
                    // 极限
                    self.winwillTagList.accept([])
                    self.fullWinwillTagList.accept([])
                }
            }
        }
    }

    private func buildData(tagList: [WinWillTagModel]) -> [WinWillTagModel] {
        if tagList.count <= 10 {
            QData.cache.set(string: tagList.last?.tagCode ?? "", forKey: QKeys.winwillTagListLaseCodeKey.rawValue)
            return tagList
        } else {
            var tagIndexs = [Int]()
            if let index = tagList.firstIndex(where: {$0.tagCode == (self.lastTagCode ?? "")}) {
                var headIndex = index + 1
                while (1 != 0) {
                    if headIndex > tagList.count - 1 {
                        headIndex = 0
                    }
                    tagIndexs.append(headIndex)
                    if tagIndexs.count >= 10 {
                        break
                    }
                    headIndex += 1
                }
            } else {
                for index in 0 ..< 10 {
                    tagIndexs.append(index)
                }
            }
            var tempTagLists = [WinWillTagModel]()
            for index in tagIndexs {
                tempTagLists.append(tagList[index])
            }
            QData.cache.set(string: tempTagLists.last?.tagCode ?? "", forKey: QKeys.winwillTagListLaseCodeKey.rawValue)
            return tempTagLists
        }
    }
}
