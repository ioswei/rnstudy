//
//  QApi.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/13.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import Moya
import RxCocoa
import class RxSwift.Observable
import protocol RxSwift.ObservableType
import SiSYPHENetworkCache
import UIKit

enum QApiTarget {
    /// 数据接口
    case api(_ api: SNetworkingProtocol)
    /// 上传图片
    case uploadImage(_ api: SNetworkingPostImages)
    /// 下载文件
    case download(url: String, fileName: String?, pathExtension: String?)

    /// 缓存策略
    var cachePolicy: CachePolicy {
        switch self {
        case let .api(api):
            return api.cachePolicy
        default:
            return .default
        }
    }

    var domainType: DomainType {
        switch self {
        case let .api(api):
            return api.domainType
        default:
            return .main
        }
    }

    /// 是否有loading动画，不建议继续使用
    var showLoading: Bool {
        switch self {
        case let .api(api):
            return api.showLoading
        default:
            return false
        }
    }

    /// 校验规则
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case let .api(api):
            return api.verificationRule
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
}

// MARK: - QApiTarget download 下载文件

extension QApiTarget {
    var localLocation: URL {
        switch self {
        case let .download(url, fileName, pathExtension):
            // 这里最好将url加密一下，暂时没有加密
            let fileKey: String = url
            let directory: URL = FileSystem.downloadDirectory
            var filePath: URL = directory.appendingPathComponent(fileKey)
            if let name = fileName {
                let array = url.split(separator: "/")
                var arrayStrings: [String] = array.compactMap { "\($0)" }
                arrayStrings.removeLast()
                arrayStrings.append(name)
                let customFileUrl = arrayStrings.joined(separator: "/")
                filePath = directory.appendingPathComponent(customFileUrl)
            }
            if let pathExtension = pathExtension {
                filePath.appendPathExtension(pathExtension)
            }
            return filePath
        default:
            return URL(string: "")!
        }
    }

    var downloadDestination: DownloadDestination {
        // `createIntermediateDirectories` will create directories in file path
        return { _, _ in (self.localLocation, [.removePreviousFile, .createIntermediateDirectories]) }
    }
}

// MARK: - QApiTarget SiSYPHENetworkCacheProtocol 缓存

extension QApiTarget: SiSYPHENetworkCacheProtocol {
    var cachedPath: String {
        switch self {
        case let .api(api):
            return api.cachedPath
        default:
            return ""
        }
    }

    var cachedParameters: [String: Any]? {
        switch self {
        case let .api(api):
            return api.cachedParameters
        default:
            return nil
        }
    }

    var cacheExpireSeconds: TimeInterval {
        switch self {
        case let .api(api):
            return api.cacheExpireSeconds
        default:
            return 0
        }
    }
}

// MARK: - QApiTarget Moya TargetType

extension QApiTarget: TargetType {
    // 基础URL
    var baseURL: URL {
        switch self {
        case let .download(url, _, _):
            return URL(string: url)!
        case let .api(api):
            if let baseURLString = api.baseURLString {
                return URL(string: baseURLString)!
            }
        case let .uploadImage(api):
            if let baseURLString = api.baseURLString {
                return URL(string: baseURLString)!
            }
        }
        if domainType == .fts {
            return URL(string: QHostConfig.ftsDomain)!
        } else {
            return URL(string: QHostConfig.mainDomain)!
        }
    }

    var path: String {
        switch self {
        case let .api(api):
            return api.path
        case let .uploadImage(api):
            return api.path
        case .download:
            return ""
        }
    }

    var task: Task {
        switch self {
        case let .api(api):
            return api.task
        case let .uploadImage(api):
            return .uploadMultipart(api.data)
        case .download:
            return .downloadDestination(downloadDestination)
        }
    }

    var policy: URLRequest.CachePolicy? {
        switch self {
        case let .api(api):
            return api.policy
        default:
            return nil
        }
    }

    // 请求类型
    var method: Moya.Method {
        switch self {
        case let .api(api):
            return api.method
        case .uploadImage:
            return .post
        case .download:
            return .get
        }
    }

    /// 获取用于签名的字符串
    func signString() -> String {
        switch task {
        case let .requestData(data):
            return String(data: data, encoding: .utf8) ?? ""
        case let .requestParameters(parameters, _):
            if method == .post {
                /// 单独处理post标单请求方式
                switch self {
                case let .api(api):
                    if api.signString.isEmpty {
                        return JSONEncoding.default.getEncodeString(parameters: parameters)
                    }
                    return api.signString
                default:
                    return JSONEncoding.default.getEncodeString(parameters: parameters)
                }
            } else {
                return URLEncoding(
                    destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                ).getEncodeString(parameters: parameters)
            }
        default:
            return ""
        }
    }

    // 请求header添加参数
    var headers: [String: String]? {
        let tempAppVersion = QInfo.version
        var headers = [String: String]()
        switch method {
        case .post:
            headers = ["Content-Type": "application/json"]
        default:
            break
        }

        switch self {
        case let .api(api):
            if let preHeaders = api.headers {
                headers = preHeaders
            } else {
                addHeader()
            }
            api.addHeaders?.forEach({ (key: String, value: String) in
                headers[key] = value
            })
        case .download:
            addHeader()
            return nil
        default:
            addHeader()
            break
        }

        func addHeader() {
            let access = "\(Int(Date().unixTimestamp))"
            if SiSYPHEAuth.isSignIn {
                headers["Authorization"] = SiSYPHEAuth.token
            }
            headers["xxf_traffic_appversion"] = "ios_\(tempAppVersion!)"
            headers["appVersion"] = tempAppVersion
            headers["deviceUuid"] = QInfo.identifierNumber
            headers["deviceName"] = QInfo.model
            headers["deviceOs"] = QInfo.systemName + QInfo.systemVersion
            headers["devicePlatform"] = "iOS"

            #if DEBUG
                headers["xxf_traffic_id"] = QTools.shared.preProdTrafficId // A/B测试用
            #else
                headers["xxf_traffic_id"] = QTools.shared.productTrafficId
            #endif

            headers["X-BASE-VERSION"] = "1"
            headers["X-API-VERSION"] = tempAppVersion
            headers["X-App-Version"] = tempAppVersion
            headers["X-API-PLATFORM"] = "iOS"
            headers["x-xxf-access-origin"] = "APP"

            #if DEBUG
                if QTools.shared.localAdress?.isEmpty == false {
                    headers["x-xxf-instance-prefer"] = QTools.shared.localAdress
                }
            #endif

            let cliendId = QData.cache.string(forKey: QKeys.clientid.rawValue)
            if !cliendId.isEmpty {
                headers["clientId"] = cliendId
            }
            headers["accessDate"] = access
            let sign =
                "\(method.rawValue)/\(path)669ltz5fMww5Q5jZ\(access)\(tempAppVersion!)\(SiSYPHEAuth.token)"
            headers["apiSign"] = sign.si.md5()
            /// 加密相关
            let signString = signString()
            headers["sign"] = QSign.shared.signWithParmar(paramsString: signString)
            headers["appId"] = QSign.shared.getAppId()
            headers["nonce"] = QSign.shared.nonce
            headers["timestamp"] = QSign.shared.timestamp
        }

        return headers
    }

    var sampleData: Data {
        switch self {
        case let .api(api):
            return api.sampleData
        default:
            return "".data(using: String.Encoding.utf8)!
        }
    }
}

// MARK: - ObservableType

extension ObservableType where Element == Response {
    public func mapModel<T: HandyJSON>(_ type: T.Type) -> Observable<T> {
        return flatMap { response -> Observable<T> in
            Observable.just(try response.mapModel(T.self))
        }
    }

    public func authMapModel() -> Observable<ResponseModel> {
        return flatMap { response -> Observable<ResponseModel> in
            Observable.just(try response.authMapModel())
        }
    }
}

// MARK: - Response

extension Response { // 基础QData数据组装
    func authMapModel() throws -> ResponseModel {
        func dataToDictionary(data: Data) -> Dictionary<String, Any>? {
            do {
                let json = try JSONSerialization.jsonObject(with: data, options: .mutableContainers)

                let dic = json as! Dictionary<String, Any>

                return dic

            } catch _ {
                return nil
            }
        }
        if let dic = dataToDictionary(data: data), let response = SIConversionTool<ResponseModel>().parseDic(dic) {
            return response
        }
        let responseModel = ResponseModel()
        responseModel.code = .dataError
        responseModel.message = "服务器错误"
        return responseModel
    }

    func mapModel<T: HandyJSON>(_ type: T.Type) throws -> T {
        if statusCode == 204 {
            let model = QModel()
            model.code = .success
            return model as? T ?? T()
        }

        // ✅ 改成直接用 T 的 deserialize
        guard let object = T.deserialize(from: try mapString()) else {
            throw MoyaError.jsonMapping(self)
        }

        // ✅ 触发了 mapping 后，这些字段才有意义
        if let model = object as? QModel {
            if let data = model.data as? [String: Any] {
                model.pageNum = data["current"] as? Int ?? 0
                model.pageSize = data["size"] as? Int ?? 0
                if let total = data["total"] as? String {
                    model.total = Int(total) ?? 0
                } else {
                    model.total = data["total"] as? Int ?? 0
                }
                model.pages = data["pages"] as? Int ?? 0
            }

            model.statusCode = statusCode
            return model as? T ?? object
        }

        return object
    }

}

// MARK: - 扩展URL编码

/// 扩展URL编码
extension URLEncoding {
    func getEncodeString(parameters: [String: Any]?) -> String {
        guard let parameters = parameters else { return "" }
        var components: [(String, String)] = []

        for key in parameters.keys.sorted(by: <) {
            let value = parameters[key]!
            components += queryComponents(fromKey: key, value: value)
        }
        let string = components.map { "\($0)=\($1)" }.joined(separator: "&")
        return string.removingPercentEncoding ?? ""
    }
}

// MARK: - 扩展JSON编码

/// 扩展JSON编码
extension JSONEncoding {
    func getEncodeString(parameters: [String: Any]?) -> String {
        guard let parameters = parameters else { return "" }
        do {
            let data = try JSONSerialization.data(withJSONObject: parameters, options: options)
            return String(data: data, encoding: .utf8) ?? ""
        } catch {
        }
        return ""
    }
}
