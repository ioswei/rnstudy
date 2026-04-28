//
//  SearchHistoryKit.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import SiSYPHECache

enum SearchHistoryType: String {
    case goods = "SearchHistory",
         order = "OrderSearchHistory",
         virtualStore = "VirtualStoreSearchHistory",
         storeList = "VirtualStoreSearchHistoryList",
         themeList = "ThemeListSearchHistory",
         childrenList = "ChildrenListSearchHistory",
         findBookList = "findBookListSearchHistory",
         ugcSearchList = "ugcSearchList",
         lifeList = "lifeListSearchHistory",
        cartoonList = "cartoonListSearchHistory"
}
/// 搜索历史记录
class SearchHistoryKit: NSObject {
    
    var uploadHistoryArr = [[String: Any]]()
    
    private let cache = SiSYPHECache(groupId: "SearchHistory")

    override init() {
        super.init()
        self.initialize()
    }

    init(type: SearchHistoryType) {
        super.init()
        self.searchType = type
        self.initialize()
    }

    // 默认商品
    var searchType: SearchHistoryType = .goods

    // 从文件中加载搜索历史记录
    private func initialize() {
        let resultString = self.cache.string(forKey: self.searchType.rawValue)
        if resultString.count > 0 {
            self.historyList = resultString.components(separatedBy: ",")
        }
    }
    
    // 1.7.1 新增历史记录
    public func addSearchHistoryToCloud(searchKey key: String, searchTime time: String, searchDiscoveryChannel channel: Int) {
        if key.isEmpty { return }
        // 登录后上传给云端的
        if !SiSYPHEAuth.isSignIn {
            
            let dict = ["searchKey": key, "searchTime": time, "searchDiscoveryChannel": channel] as [String : Any]
            if uploadHistoryArr.count > 0 {
                if let lastTime = uploadHistoryArr.last?["searchTime"] as? String, lastTime != time { // 去重
                    uploadHistoryArr.append(dict)
                }
            } else {
                uploadHistoryArr.append(dict)
            }
     
            // 未登录时记录在本地的
            if let index = self.historyList.firstIndex(of: key) {
                self.historyList.remove(at: index)
            }
            self.historyList.insert(key, at: 0)

            self.cache.set(string: self.historyList.joined(separator: ","), forKey: self.searchType.rawValue)
        }
    }

    // 新增/更新历史记录
    public func addSearchHistoryItemToList(searchHistory item: String) {
        if let index = self.historyList.firstIndex(of: item) {
            self.historyList.remove(at: index)
        }
        self.historyList.insert(item, at: 0)
        if self.historyList.count > 20 {
            self.historyList.removeLast()
        }
        self.cache.set(string: self.historyList.joined(separator: ","), forKey: self.searchType.rawValue)
    }

    // 获取历史记录
    public func getSearchHistoryList() -> [String] {
        if self.historyList.count > 20 { // 1.7.1 大于20条，前端只显示20条
            let arr = Array(self.historyList.prefix(20))
            return arr
        }
        return self.historyList
    }

    // 删除全部数据
    public func removeAllSearchHistory() {
        self.historyList.removeAll()
        self.cache.removeValue(forKey: self.searchType.rawValue)
    }
    
    // 清空所有搜索数据
    static func clearAllHistory() {
        SearchHistoryKit.shared.removeAllSearchHistory()
        SearchHistoryKit.sharedOrder.removeAllSearchHistory()
        SearchHistoryKit.sharedVirtualStore.removeAllSearchHistory()
        SearchHistoryKit.sharedChildrenList.removeAllSearchHistory()
        SearchHistoryKit.sharedFindBookList.removeAllSearchHistory()
        SearchHistoryKit.sharedUGCListList.removeAllSearchHistory()
        SearchHistoryKit.sharedThemeList.removeAllSearchHistory()
        SearchHistoryKit.sharedLifeListList.removeAllSearchHistory()
        SearchHistoryKit.sharedCartoonListList.removeAllSearchHistory()
    }

    // MARK: - Properties
    static let shared = SearchHistoryKit()
    static let sharedOrder = SearchHistoryKit(type: .order)
    static let sharedVirtualStore = SearchHistoryKit(type: .virtualStore)
    static let sharedStoreList = SearchHistoryKit(type: .storeList)
    static let sharedThemeList = SearchHistoryKit(type: .themeList)
    static let sharedChildrenList = SearchHistoryKit(type: .childrenList)
    static let sharedFindBookList = SearchHistoryKit(type: .findBookList)
    static let sharedUGCListList = SearchHistoryKit(type: .ugcSearchList)
    static let sharedLifeListList = SearchHistoryKit(type: .lifeList)
    static let sharedCartoonListList = SearchHistoryKit(type: .cartoonList)
    
    /// 历史搜索记录数组
    private var historyList = [String]()
    
}
