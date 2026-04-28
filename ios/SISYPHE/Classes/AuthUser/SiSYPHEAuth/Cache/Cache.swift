//
//  Cache.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import SiSYPHECache

public extension SiSYPHEAuth {

    internal enum CacheKey: String {
        case user = "User"
    }

    internal class Cache {
        
        private static let cache = SiSYPHECache(groupId: "SiSYPHEAuth")

        class func save(data: Data?, forKey key: CacheKey) {
            self.cache.set(data: data, forKey: key.rawValue)
        }

        class func loadData(forKey key: CacheKey) -> Data? {
            return self.cache.data(forKey: key.rawValue)
        }

        /// 清除缓存
        class func clear() {
            self.cache.clear()
        }
    }
}
