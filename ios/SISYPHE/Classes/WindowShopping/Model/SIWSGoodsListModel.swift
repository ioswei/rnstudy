//
//  SIWSGoodsListModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import MobileCoreServices

enum SIWSStronglyRecoTagType: String, Codable {
    case EXCLUSIVE_INFO
    case POPULARITY_INFO
    case RANK
    case RECOMMENDATION_9W
    case SELL_WELL_INFO
}

class SIWSCategoryModel: NSObject, Codable {
    
    /// 分类编码    string
    var categoryCode = ""
    
    /// 分类名称
    var categoryName = ""
    
    override init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let categoryCode = try? container.decode(String.self, forKey: .categoryCode) {
            self.categoryCode = categoryCode
        }
        if let categoryName = try? container.decode(String.self, forKey: .categoryName) {
            self.categoryName = categoryName
        }
    }
}

extension SIWSCategoryModel: NSItemProviderWriting {
    
    // 返回支持的类型标识符
    static var writableTypeIdentifiersForItemProvider: [String] {
        return [kUTTypeData as String]  // 返回 Data 类型
    }
    
    // 实现异步加载数据的方法
    func loadData(withTypeIdentifier typeIdentifier: String,
                  forItemProviderCompletionHandler completionHandler: @escaping @Sendable (Data?, Error?) -> Void) -> Progress? {
        
        let progress = Progress(totalUnitCount: 1)  // 创建一个简单的 Progress 对象
        
        // 异步编码 SIWSCategoryModel 到 Data
        DispatchQueue.global(qos: .userInitiated).async {
            do {
                let encoder = JSONEncoder()
                let data = try encoder.encode(self)  // 将 SIWSCategoryModel 转换为 Data
                progress.completedUnitCount = 1  // 标记进度为完成
                
                // 回调返回数据
                DispatchQueue.main.async {
                    completionHandler(data, nil)
                }
            } catch {
                progress.completedUnitCount = 1  // 如果失败，也将进度标记为完成
                // 回调返回错误
                DispatchQueue.main.async {
                    completionHandler(nil, error)
                }
            }
        }
        return progress  // 返回 Progress 对象
    }
}

class SIWSGoodsListModel: Codable {
    
    /// 是否已收藏    boolean
    var collected: Bool = false
    
    /// SPU编码
    var spuCode = ""
    
    /// 书封图片URL
    var appImageUrl = ""
    
    /// 作者    string
    var author = ""
    
    /// 出版社    string
    var pressName = ""
    
    /// 展示标签
    var label = ""
    
    /// 商品名称
    var title = ""
    
    /// 营销活动列表
    var marketingActivityList: [String] = []
    
    ///  店铺位置    string
    var storeLocation = ""
    
    /// 产品价格信息
    var salePrice: String = "0.00"
    
    ///  spuType
    var spuType: Int = 0
    
    /// 展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO
    var labelType: SIWSStronglyRecoTagType?
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let collected = try? container.decode(Bool.self, forKey: .collected) {
            self.collected = collected
        }
        if let appImageUrl = try? container.decode(String.self, forKey: .appImageUrl) {
            self.appImageUrl = appImageUrl
        }
        if let author = try? container.decode(String.self, forKey: .author) {
            self.author = author
        }
        if let label = try? container.decode(String.self, forKey: .label) {
            self.label = label
        }
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let marketingActivityList = try? container.decode([String].self, forKey: .marketingActivityList) {
            self.marketingActivityList = marketingActivityList
        }
        if let storeLocation = try? container.decode(String.self, forKey: .storeLocation) {
            self.storeLocation = storeLocation
        }
        if let salePrice = try? container.decode(String.self, forKey: .salePrice) {
            self.salePrice = salePrice
        }
        if let spuType = try? container.decode(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
        if let labelType = try? container.decode(SIWSStronglyRecoTagType.self, forKey: .labelType) {
            self.labelType = labelType
        }
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let pressName = try? container.decode(String.self, forKey: .pressName) {
            self.pressName = pressName
        }
    }
}
