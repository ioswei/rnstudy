//
//  Category.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/4.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Alamofire
import Foundation
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QNotification

enum CategoryLevel: Int {
    case first, second, third
}

class Category: HandyJSON, Codable, Equatable {
    static func == (lhs: Category, rhs: Category) -> Bool {
        return (lhs.categoryCode == rhs.categoryCode && lhs.categoryName == rhs.categoryName)
    }

    // 商城分类
    static let root = Category()
    static var allCategoryList = [Category]()
    // 商城分类(榜单场景使用)
    static let rankRoot = Category()
    static var allRankCategoryList = [Category]()

    private static let maxRetryTimes = 3
    private static var retryTimes = 0
    private static var loaded = false
    private static let reachabilityManager = NetworkReachabilityManager.default
    private static var networkStatus = NetworkReachabilityManager.NetworkReachabilityStatus.unknown {
        didSet {
            let reachable =
                self.networkStatus == .reachable(.ethernetOrWiFi)
                    || self.networkStatus == .reachable(.cellular)
            if reachable && oldValue == .notReachable && self.loaded {
                self.retryTimes = 0
                self.loadAllCategory()
            }
        }
    }

    required init() {}
    var categoryDescription: String = ""
    var categoryCode = ""
    var categoryName = ""
    var childList = [Category]()
    var parent: Category?
    var isSelected = false
    /// 类型 1总榜-畅销榜 2总榜-新书榜 3总榜-月榜
    var rankListType: Int = 1

    var level: Int = 1

    /// 文创图片
    var iconUrl = ""
    /// 是否是文创
    var hasCulture = false
    /// 节点列表
    var categoryCodes: [String] = [String]()

    class func loadAllCategory() {
        if !loaded {
            reachabilityManager?.startListening(onUpdatePerforming: { status in
                self.networkStatus = status
            })
        }

        loaded = true
        QNetworking.request(FoucsConfigApi.allCategory.mapi) { model in
            // 获取成功，缓存到文件
            if model.code == .success {
                if let firstLevel = model.transform(type: Category.self, data: model.data as? [Any]) {
                    self.root.childList.removeAll()
                    self.root.childList.append(contentsOf: firstLevel)
                    self.retryTimes = 0
                    if let storeJSON = try? JSONEncoder().encode(firstLevel) {
                        QData.cache.set(data: storeJSON, forKey: QKeys.category.rawValue)
                    }
                    DispatchQueue.global().async {
                        self.allCategoryList.removeAll()
                        self.ergodicChildren(category: self.root)
                        QNotification.post(name: QNotificationKey.categoriesLoaded.name, object: nil)
                    }
                    return
                }
            }

            // 获取失败，先从缓存中取上次数据
            if let storedData = QData.cache.data(forKey: QKeys.category.rawValue) {
                if let firstLevel = try? JSONDecoder().decode([Category].self, from: storedData) {
                    self.root.childList.removeAll()
                    self.root.childList.append(contentsOf: firstLevel)
                    DispatchQueue.global().async {
                        self.allCategoryList.removeAll()
                        self.ergodicChildren(category: self.root)
                        QNotification.post(name: QNotificationKey.categoriesLoaded.name, object: nil)
                    }
                    return
                }
            }

            // 重试
            self.retryTimes += 1
            if self.retryTimes <= self.maxRetryTimes {
                self.loadAllCategory()
            }
        }
    }

    class func ergodicChildren(category: Category) {
        allCategoryList.append(contentsOf: category.childList)
        category.childList.forEach { subCategory in
            subCategory.parent = category
            self.ergodicChildren(category: subCategory)
        }
    }

    class func loadCategory(code: String) -> Category {
        guard let category = allCategoryList.first(where: { $0.categoryCode == code }) else {
            return Category()
        }
        return category
    }

    /// 查找第一级分类
    func filterFirstCategory(by categoryId: String) -> Category? {
        if let category = Category.root.childList.first(where: {
            if categoryCode == $0.categoryCode { return true }
            if $0.childList.first(where: {
                if categoryCode == $0.categoryCode { return true }
                if ($0.childList.first(where: { categoryCode == $0.categoryCode })) != nil {
                    return true
                }
                return false
            }) != nil {
                return true
            }
            return false
        }) {
            return category
        }
        return nil
    }
}

extension Category {
    /// 获取榜单分类
    class func loadRankListAllCategory() {
        QNetworking.request(FoucsConfigApi.allRankListCategory.mapi) { model in
            // 获取成功，缓存到文件
            if model.code == .success {
                if let firstLevel = model.transform(type: Category.self, data: model.data as? [Any]) {
                    self.rankRoot.childList.removeAll()
                    self.rankRoot.childList.append(contentsOf: firstLevel)
                    if let storeJSON = try? JSONEncoder().encode(firstLevel) {
                        QData.cache.set(data: storeJSON, forKey: QKeys.rankListcategory.rawValue)
                    }
                    DispatchQueue.global().async {
                        self.allRankCategoryList.removeAll()
                        self.ergodicRankChildren(category: self.rankRoot)
                    }
                    return
                }
            }

            // 获取失败，先从缓存中取上次数据
            if let storedData = QData.cache.data(forKey: QKeys.rankListcategory.rawValue) {
                if let firstLevel = try? JSONDecoder().decode([Category].self, from: storedData) {
                    self.rankRoot.childList.removeAll()
                    self.rankRoot.childList.append(contentsOf: firstLevel)
                    DispatchQueue.global().async {
                        self.allRankCategoryList.removeAll()
                        self.ergodicRankChildren(category: self.rankRoot)
                    }
                    return
                }
            }
        }
    }

    class func ergodicRankChildren(category: Category) {
        allRankCategoryList.append(contentsOf: category.childList)
        category.childList.forEach { subCategory in
            subCategory.parent = category
            self.ergodicRankChildren(category: subCategory)
        }
    }
}
