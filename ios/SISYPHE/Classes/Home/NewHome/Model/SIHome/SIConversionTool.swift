//
//  SIConversionTool.swift
//  SISYPHE
//
//  Created by blank on 2024/5/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 转换工具
public struct SIConversionTool<T: Decodable> {
    /// 将字典转换为Model
    /// - Parameter dictionary: 字典
    /// - Returns: Model
    func parseDic(_ dictionary: [String: Any]?) -> T? {
        guard let dictionary = dictionary else { return nil }
        // 将字典转换为Data
        if let jsonData = try? JSONSerialization.data(withJSONObject: dictionary, options: []) {
            // 成功转换，jsonData是一个Data对象
            let decoder = JSONDecoder()
            do {
                let models = try decoder.decode(T.self, from: jsonData)
                return models
            } catch {
                logger.error("Error decoding JSON: \(error)")
                return nil
            }
        } else {
            logger.error("无法将字典转换为Data")
            return nil
        }
    }
    
    /// 将泛型字典[AnyHashable : Any]转换为Model
    /// - Parameter dictionary: 字典
    /// - Returns: Model
    func parseGenericDic(_ dictionary:  [AnyHashable : Any]?) -> T? {
        guard let dictionary = dictionary else { return nil }
        // 将字典转换为Data
        if let jsonData = try? JSONSerialization.data(withJSONObject: dictionary, options: []) {
            // 成功转换，jsonData是一个Data对象
            let decoder = JSONDecoder()
            do {
                let models = try decoder.decode(T.self, from: jsonData)
                return models
            } catch {
                logger.error("Error decoding JSON: \(error)")
                return nil
            }
        } else {
            logger.error("无法将 [AnyHashable : Any]换为Data")
            return nil
        }
    }
    
    /// 转换为数组模型
    /// - Parameter dictionaryArray: 字典数组
    /// - Returns: 模型数组
    func parseArray(_ dictionaryArray: [Any]?) -> [T]? {
        guard let dictionary = dictionaryArray else { return nil }
        // 将字典转换为Data
        if let jsonData = try? JSONSerialization.data(withJSONObject: dictionary, options: []) {
            // 成功转换，jsonData是一个Data对象
            let decoder = JSONDecoder()
            do {
                let models = try decoder.decode([T].self, from: jsonData)
                return models
            } catch {
                logger.error("Error decoding JSON: \(error)")
                return nil
            }
        } else {
            logger.error("无法将字典转换为Data")
            return nil
        }
    }
    
}

/// 分页数组模型
public class SIResponseList<T: Decodable>: Decodable {
    /// 总条数
    public var total: Int = 0
    /// 总页数
    public var pages: Int = 0
    /// 当前页
    public var pageNum: Int = 0
    /// 是否有下一页
    public var hasNextPage: Bool = false
    /// 是否有上一页
    public var hasPreviousPage: Bool = false
    /// 数量
    public var size: Int = 0
    /// 数据列表
    public var list: [T]?
    
    private enum CodingKeys: String, CodingKey {
        case total
        case pages
        case pageNum = "current"
        case hasNextPage
        case hasPreviousPage
        case list = "records"
        case size
    }
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        total = try container.decode(Int.self, forKey: .total)
        if let pages = try? container.decode(Int.self, forKey: .pages) {
            self.pages = pages
        }
        if let pageNum = try? container.decode(Int.self, forKey: .pageNum) {
            self.pageNum = pageNum
        }
        if let size = try? container.decode(Int.self, forKey: .size) {
            self.size = size
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: .hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let hasPreviousPage = try? container.decode(Bool.self, forKey: .hasPreviousPage) {
            self.hasPreviousPage = hasPreviousPage
        }
        if let list = try? container.decode([T].self, forKey: .list) {
            self.list = list
        }
    }
}

public protocol SICardInfoModel: Codable {
    var title: String { get set }
    var cardType: String? { get set }
    
    /// 是否有效
    var isEffective: Bool { get set }
    
    /// 是否重置
    var isReset: Bool { get set }
    
    /// 滚动位置记录
    var collectionViewOffsets: CGPoint { get set }
    
    /// laout位置记录
    var layoutOffsets: CGPoint { get set }
}

public extension SICardInfoModel {
    var isReset: Bool { true }
}

public class SICardBaseModel: SICardInfoModel {
    public var title = ""
    public var isReset: Bool = true
    public var isEffective: Bool
    public var cardType: String?
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
}

public protocol SICardModelProtocol: Codable {
    var modelClass: SICardInfoModel.Type { get }
}

public class SICardModel<T: SICardModelProtocol>: Codable {
    public var cardID: T?
    public var hasNextPage: Bool?
    public var info: SICardInfoModel?
    private enum CodingKeys: String, CodingKey {
        case cardID
        case hasNextPage
        case info
    }
    
    public init(cardID: T) {
        self.cardID = cardID
    }
    
    // 解码初始化方法
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let cardID = try? container.decode(T.self, forKey: .cardID) {
            self.cardID = cardID
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: .hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let id = cardID, let info = try? container.decode(id.modelClass.self, forKey: .info) {
            self.info = info
        }
    }
    
    public func encode(to encoder: Encoder) throws {
    }
}
