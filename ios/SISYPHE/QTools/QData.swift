//
//  QData.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/8.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHECache

class QData {
    static let cache = SiSYPHECache(groupId: "user.data")
    ///商品详情主信息
    static let spumainCache = SiSYPHECache(groupId: "spumain.data")
    ///附近门店
    static let nearStoreCache = SiSYPHECache(groupId: "nearStore.data")
    ///兑换袋选中记录
    static let creditsiCache = SiSYPHECache(groupId: "credits.data")
    ///adv 启动广告
    static let advCache = SiSYPHECache(groupId: "adv.data")
}

struct GoodsDetailData {
    
    enum DetailDataType: String {
        ///商品详情主信息
        case spumain = "spumain"
    }
    
    ///缓存总个数
    static let totalCount: Int = 100
    ///达到边界删除的个数
    static let removeCount: Int = 80
    
    static func generateKey(code: String) -> String {
        let timestampInMilliseconds = Int64(Date().timeIntervalSince1970)
        let dateString = String(timestampInMilliseconds)
        ///防止包含的特殊情况
        return "\(dateString)_\(code)_"
    }
    
    static func addCacheKey(value: String, code: String, type: DetailDataType = .spumain) {

        var cacheData = SiSYPHECache()
        switch type {
        case .spumain:
            cacheData = QData.spumainCache
        }
//        var stringArray = cacheData.allKeys.sorted(by: <)
        var stringArray = cacheData.allKeys
        ///先删除再添加
        for key in stringArray {
            if key.contains("\(code)_") {
                // 如果键包含指定的 code，则从缓存中移除该键
                cacheData.removeValue(forKey: key)
            }
        }
        
        cacheData.set(string: value, forKey: GoodsDetailData.generateKey(code: code))
        ///判断是否触发边界
        if cacheData.allKeys.count < GoodsDetailData.totalCount {
            return
        }
        ///按时间排序升序
        stringArray = cacheData.allKeys.sorted(by: <)
        let keysToRemove = stringArray[0..<GoodsDetailData.removeCount] // 创建切片，包含要删除的前 removeCount 个元素

        // 逐个删除切片中的元素
        for key in keysToRemove {
            cacheData.removeValue(forKey: key)
        }
    }
    
    static func string(forKey code: String, type: DetailDataType = .spumain) -> String {
        
        var cacheData = SiSYPHECache()
        switch type {
        case .spumain:
            cacheData = QData.spumainCache
        }
        
        let stringArray: [String] = cacheData.allKeys
        var codeString = ""
        for key in stringArray {
            if key.contains("\(code)_") {
                // 如果键包含指定的 code，则从缓存中移除该键
                codeString = cacheData.string(forKey: key)
                break
            }
        }
        return codeString
    }
    /// 清空缓存
    static func clear() {
        QData.spumainCache.clear()
    }

}
