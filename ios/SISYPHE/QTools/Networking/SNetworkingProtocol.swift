//
//  SNetworkingProtocol.swift
//  SISYPHE
//
//  Created by blank on 2024/4/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya
import HandyJSON
import RxSwift

/// 校验规则
public struct VerificationRule<path, parameters, custom, cancle> {
    /// 是否校验地址
    public var verificationPath: Bool = false

    /// 是否校验参数
    public var verificationParameters: Bool = false

    /// 自定义校验
    public var verificationCustom: String = ""

    /// 是否校验完成之后取消
    public var verificatioCancle: Bool = true

    public init(path: Bool, parameters: Bool) {
        verificationPath = path
        verificationParameters = parameters
    }

    public init(path: Bool, parameters: Bool, cancle: Bool) {
        verificationPath = path
        verificationParameters = parameters
        verificatioCancle = cancle
    }

    public init(custom: String) {
        verificationCustom = custom
    }
}

/// 域名类型
public enum DomainType: Int {
    case main = 0
    case fts // 快捷加速域名
}

/// 缓存策略
public enum CachePolicy {
    /**
     * 默认策略
     * 请求前先检查是否存在未过期缓存
     * 若存在未过期缓存，直接返回缓存结果，不再进行网络请求
     * 若不存在未过期缓存，则清理缓存（若存在），并进行网络请求，刷新缓存，返回结果
     */
    case `default`

    /**
     * 缓存优先
     * 请求前先检查是否存在未过期缓存
     * 若存在未过期缓存，返回缓存结果，并进行网络请求
     * 网络请求完成后刷新缓存，返回结果
     */
    case cacheFirst
}

// MARK: - SNetworkingProtocol 网络请求基础协议

public protocol SNetworkingProtocol {
    /// 缓存策略
    var cachePolicy: CachePolicy { get }

    /// 缓存地址
    var cachedPath: String { get }

    /// 缓存数据
    var cachedParameters: [String: Any]? { get }

    /// 缓存时间
    var cacheExpireSeconds: TimeInterval { get }

    /// 请求类型
    var method: Moya.Method { get }

    /// baseURLString
    var baseURLString: String? { get }
    
    /// 请求地址
    var path: String { get }

    ///  任务
    var task: Task { get }

    @available(*, deprecated, message: "尽量不要使用该属性控制Loading加载")
    /// 是否showLoading
    var showLoading: Bool { get }

    /// 域名类型
    var domainType: DomainType { get }

    /// 签名
    var signString: String { get }

    /// 追加header
    var addHeaders: [String: String]? { get }
    
    /// 重写header
    var headers: [String: String]? { get }

    /// 校验规则
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> { get }
    
    /// 样本
    var sampleData: Data { get }
    
    /// URLRequest  缓存策略
    var policy: URLRequest.CachePolicy? { get }

}

extension SNetworkingProtocol {
    /// 缓存策略
    var cachePolicy: CachePolicy { .default }

    /// 缓存地址
    var cachedPath: String { "" }

    /// 缓存数据
    var cachedParameters: [String: Any]? { nil }

    /// 缓存时间
    var cacheExpireSeconds: TimeInterval { 0 }

    /// 请求类型
    var method: Moya.Method { .post }

    /// baseURLStringString
    var baseURLString: String? { nil }
    
    ///  任务
    var task: Task { .requestPlain }

    /// 是否showLoading
    var showLoading: Bool { false }

    /// 域名类型
    var domainType: DomainType { .main }

    /// 签名
    var signString: String { "" }

    /// 追加header
    var addHeaders: [String: String]? { nil }

    /// 重置header
    var headers: [String: String]? { nil }

    /// 校验规则
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> { VerificationRule(path: false, parameters: false) }

    var mapi: QApiTarget {
        return .api(self)
    }
    
    var sampleData: Data {
        return "".data(using: String.Encoding.utf8)!
    }
   
    /// URLRequest  缓存策略
    var policy: URLRequest.CachePolicy? { nil }
}

// MARK: - SNetworkingPostImages 上传图片协议

public protocol SNetworkingPostImages: SNetworkingProtocol {
    /// 上传图片
    var image: UIImage { get }

    /// 多部分/表单数据
    var data: [MultipartFormData] { get }

    /// 限制最大字节
    var maxByteLength: Int { get }
}

extension SNetworkingPostImages {
    /// 多部分/表单数据
    var data: [MultipartFormData] {
        func generateFileName() -> String {
            let currentDate = Date()
            let timestamp = currentDate.timeIntervalSince1970
            let dateString = currentDate.si.stringIOS15_4(withFormat: "yyyy/MM/dd")
            return "\(dateString)/\(timestamp.string.si.md5())"
        }
        // 压缩图片
        guard let imageData = image.si.compressedData(maxByteLength: maxByteLength), !imageData.isEmpty
        else { return [] }
        let suffix = imageData.imageFormat.rawValue
        let fileName = "\(generateFileName()).\(suffix)"
        let mimeType = "image/\(suffix)"
        let file = MultipartFormData(
            provider: .data(imageData), name: "file",
            fileName: fileName, mimeType: mimeType
        )
        let type = MultipartFormData(
            provider: .data(mimeType.data(using: .utf8) ?? Data()),
            name: "Content-Type"
        )
        return [file, type]
    }

    /// 限制最大字节
    var maxByteLength: Int { 5 * 1024 * 1024 }

    var mapi: QApiTarget {
        return .uploadImage(self)
    }
}
