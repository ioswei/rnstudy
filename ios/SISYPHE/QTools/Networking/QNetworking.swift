//
//  QNetworking.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/14.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Alamofire
import Foundation
import Kingfisher
import Moya
import protocol RxSwift.Disposable
import struct RxSwift.Disposables
import class RxSwift.Observable
import protocol RxSwift.ObservableType
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import SiSYPHEUrlRoutes

import SiSYPHENetworkCache

class QNetworking: NSObject {
    private static let instance = QNetworking()

    public static var enableCache = true

    // 设置请求超时时间
    static let requestTimeoutClosure = {
        (endpoint: Endpoint, done: @escaping MoyaProvider<QApiTarget>.RequestResultClosure) in
        DispatchQueue.main.asyncAfter(deadline: .now() + SINetworkingConfig.getApiInvokeDegradationTimeUsing()) {
            do {
                var request = try endpoint.urlRequest()
                request.timeoutInterval = SINetworkingConfig.shared.timeoutInterval
                done(.success(request))
            } catch {
                return
            }
        }
    }

    /// 默认请求提供器，设置插件
    static let provider: MoyaProvider<QApiTarget> = {
        var pluginTypes: [PluginType] = [PluginType]()
        pluginTypes.append(contentsOf: QNetworking.pluginTypes)
        pluginTypes.append(QErrorPluginType())
        return MoyaProvider<QApiTarget>(
            requestClosure: requestTimeoutClosure,
            plugins: pluginTypes)
    }()

    /// 登录请求提供器，设置插件
    static let authProvider: MoyaProvider<QApiTarget> = {
        var pluginTypes: [PluginType] = [PluginType]()
        pluginTypes.append(contentsOf: QNetworking.pluginTypes)
        pluginTypes.append(QAuthErrorPluginType())
        return MoyaProvider<QApiTarget>(
            requestClosure: requestTimeoutClosure,
            plugins: pluginTypes)
    }()

    /// 样本请求供应
    static let sampleProvider: MoyaProvider<QApiTarget> = {
        MoyaProvider<QApiTarget>.init(stubClosure: MoyaProvider<QApiTarget>.immediatelyStub, plugins: QNetworking.pluginTypes)
    }()

    /// 取消全部网络请求
    static func cancelAllRequests() {
        provider.session.cancelAllRequests()
    }

    /// 网络请求方法，针对多个请求处理完成回调之后，进行业务处理，可以考虑，使用RX信号量去管理，不用再写GCD group
    /// - Parameters:
    ///   - token: 请求配置
    ///   - responseHandler: 请求回调
    /// - Returns: 返回当前请求的信号量
    static func requestObserable(_ token: QApiTarget, responseHandler: @escaping (_ response: QModel) -> Void) -> Observable<QModel> {
        return Observable.create { observer in
            QNetworking.request(token) { responseModel in
                responseHandler(responseModel)
                observer.on(.next(responseModel))
                observer.onCompleted()
            }
            return Disposables.create {
            }
        }
    }

    /// 网络请求方法，针对多个请求处理完成回调之后，进行业务处理，可以考虑，使用RX信号量去管理，不用再写GCD group
    /// - Parameters:
    ///   - token: 请求配置
    ///   - responseHandler: 请求回调
    /// - Returns: 返回当前请求的信号量
    static func sampleRequestObserable(_ token: QApiTarget, responseHandler: @escaping (_ response: QModel) -> Void) -> Observable<QModel> {
        return Observable.create { observer in
            QNetworking.sampleRequest(token) { responseModel in
                responseHandler(responseModel)
                observer.on(.next(responseModel))
                observer.onCompleted()
            }
            return Disposables.create {
            }
        }
    }

    /// 网络请求方法
    static func request(_ token: QApiTarget, responseHandler: @escaping (_ response: QModel) -> Void) {
        requestWithProvider(provider, token, responseHandler: responseHandler)
    }

    /// 样本数据网络请求方法
    static func sampleRequest(_ token: QApiTarget, responseHandler: @escaping (_ response: QModel) -> Void) {
        requestWithProvider(sampleProvider, token, responseHandler: responseHandler)
    }

    /// 用户相关请求
    /// - Parameters:
    ///   - token: api
    ///   - responseHandler: 返回回调
    static func requestAuth(_ token: QApiTarget, responseHandler: @escaping (_ response: ResponseModel) -> Void) {
        requestAuthWithProvider(provider, token, responseHandler: responseHandler)
    }

    /// 网络请求方法 登录处理
    /// - Parameters:
    ///   - provider: 插件供应
    ///   - token: Api
    ///   - responseHandler: 返回回调
    private static func requestAuthWithProvider(_ provider: MoyaProvider<QApiTarget>, _ token: QApiTarget, responseHandler: @escaping (_ response: ResponseModel) -> Void) {
        #if !develop
            if enableCache && token.cacheRequired {
                if let cachedData = SiSYPHENetworkCache.read(fromCache: token) {
                    do {
                        let cachedModel = try JSONDecoder().decode(ResponseModel.self, from: cachedData)
                        responseHandler(cachedModel)
                        if token.cachePolicy == .default {
                            return
                        }
                    } catch {
                        debugPrint("Error decoding JSON: \(error)")
                    }
                }
            }
        #endif
        // 校验判断
        if token.verificationRule.verificationParameters || token.verificationRule.verificationPath || !token.verificationRule.verificationCustom.isEmpty {
            verificationRequest(token: token) { requestUrl in
                if let requestUrl = requestUrl, token.verificationRule.verificatioCancle {
                    requestUrl.cancel()
                }
                request()
            }
        } else {
            request()
        }

        /// 请求
        func request() {
            provider.rx.request(token).asObservable().map({ result -> Response in
                result
            }).authMapModel().subscribe(onNext: { model in
                                            if model.code == .forbiden || model.code == .forbidenNewCode {
                                                SINetworkingConfig.shared.tokenInvalidBlock?()
                                            }
                                            if model.code.rawValue == "429" {
                                                /// 限流了
                                                QToast(message: "系统繁忙，请稍后再试")
                                                model.message = "系统繁忙，请稍后再试"
                                            }
                                            SINetworkingConfig.shared.mapModelSubscribeOnNextBlock?(model, token)
                                            #if !develop
                                                if self.enableCache && model.code == .success && token.cacheRequired {
                                                    do {
                                                        let encoder = JSONEncoder()
                                                        let data = try encoder.encode(model)
                                                        SiSYPHENetworkCache.save(response: data, forCache: token)
                                                    } catch {
                                                        debugPrint("转换错误: \(error)")
                                                    }
                                                }
                                            #endif
                                            DispatchQueue.main.async {
                                                responseHandler(model)
                                            }
                                        },
                                        onError: { error in
                                            var model: ResponseModel
                                            if let merror = error as? MoyaError {
                                                model = QAuthErrorPluginType.getErrorModelAndTypeMessage(merror).0
                                            } else {
                                                model = ResponseModel()
                                                model.code = .unknown
                                            }

                                            DispatchQueue.main.async {
                                                responseHandler(model)
                                            }
                                        }
            ).disposed(by: instance.rx.disposeBag)
        }
    }

    private static func requestWithProvider(_ provider: MoyaProvider<QApiTarget>, _ token: QApiTarget, responseHandler: @escaping (_ response: QModel) -> Void) {
        /// 网络状态
        if NetwrokMonitor.shared.block != nil {
            NetwrokMonitor.shared.block = { result in
                if let status = result as? QNetworkReachabilityStatus {
                    if status == .reachable {
                        provider.cancelCompletion(
                            { _ in
                                QLoadActivity.share.dismiss()
                            }, target: token)
                    }
                }
            }
        }
        #if !develop
            if enableCache && token.cacheRequired {
                if let cachedData = SiSYPHENetworkCache.read(fromCache: token),
                   let jsonString = String(data: cachedData, encoding: .utf8),
                   let cachedModel = QModel.deserialize(from: jsonString) {
                    responseHandler(cachedModel)
                    if token.cachePolicy == .default {
                        return
                    }
                }
            }
        #endif
        // 校验判断
        if token.verificationRule.verificationParameters || token.verificationRule.verificationPath || !token.verificationRule.verificationCustom.isEmpty {
            verificationRequest(token: token) { requestUrl in
                if let requestUrl = requestUrl, token.verificationRule.verificatioCancle {
                    requestUrl.cancel()
                }
                request()
            }
        } else {
            request()
        }

        /// 请求
        func request() {
            provider.rx.request(token).asObservable().map({ result -> Response in
                result
            }).mapModel(QModel.self).subscribe(
                onNext: { model in
                    if model.code == .forbiden || model.code == .forbidenNewCode {
                        SINetworkingConfig.shared.tokenInvalidBlock?()
                        return
                    }

                    if model.statusCode == 429 {
                        /// 限流了
                        QToast(message: "系统繁忙，请稍后再试")
                        model.message = "系统繁忙，请稍后再试"
                    }

                    if model.code == .successOld {
                        model.code = .success
                    }

                    SINetworkingConfig.shared.mapModelSubscribeOnNextBlock?(model, token)
                    SINetworkingConfig.shared.mapModelSubscribeRefreshBlock?(model, token, responseHandler)

                    #if !develop
                        if self.enableCache && model.code == .success && token.cacheRequired {
                            if let data = model.toJSONString()?.data(using: .utf8) {
                                SiSYPHENetworkCache.save(response: data, forCache: token)
                            }
                        }
                    #endif
                    responseHandler(model)
                },
                onError: { error in
                    var model: QModel
                    if let merror = error as? MoyaError {
                        model = QErrorPluginType.getErrorModelAndTypeMessage(merror).0
                    } else {
                        model = QModel()
                        model.code = .none
                    }
                    SINetworkingConfig.shared.errorRefreshBlock?(model, token, responseHandler)
                    responseHandler(model)
                }
            ).disposed(by: instance.rx.disposeBag)
        }
    }
}

// MARK: - QPluginType 插件

extension QNetworking {
    /// 获取插件集合
    /// - Returns: 插件集合
    static let pluginTypes: [PluginType] = {
        #if DEBUG
        if DebugSettings.shared.isNetworkLogEnabled {
                return [logingPlugin(), activityPlugin(), pluginType(), CachePolicyPlugin()]
            } else {
                return [activityPlugin(), pluginType(), CachePolicyPlugin()]
            }
        #else
            return [activityPlugin(), pluginType(), CachePolicyPlugin()]
        #endif
    }()

    /// 日志插件
    static func logingPlugin() -> NetworkLoggerPlugin {
        let configuration = NetworkLoggerPlugin.Configuration(logOptions: .verbose)
        return NetworkLoggerPlugin(configuration: configuration)
    }

    /// 加载指示器插件
    static func activityPlugin() -> NetworkActivityPlugin {
        return NetworkActivityPlugin { state, type in
            switch state {
            case .began:
                if let target = type as? QApiTarget, target.showLoading {
                    delayToMainThread(0) {
                        QLoadActivity.share.loading()
                    }
                }

            case .ended:
                if let target = type as? QApiTarget, target.showLoading {
                    delayToMainThread(0) {
                        QLoadActivity.share.dismiss()
                    }
                }
            }
        }
    }

    static func pluginType() -> QPluginType {
        return QPluginType()
    }
}

// MARK: -  verification Request 校验请求

extension QNetworking {
    /// 校验请求
    static func verificationRequest(token: QApiTarget, _ verificationHandler: @escaping (_ request: Request?) -> Void) {
        let endpoint: Endpoint = provider.endpoint(token)
        var httpBody: Data?
        switch endpoint.task {
        case let .requestData(data):
            httpBody = data
        default:
            break
        }
        provider.session.withAllRequests { requests in
            requests.forEach {
                guard let request = $0.request, let absoluteString: String = $0.request?.url?.absoluteString else { return }
                if token.verificationRule.verificationParameters && token.verificationRule.verificationPath {
                    switch endpoint.task {
                    case let .requestParameters(parameters, _):
                        if endpoint.url == absoluteString {
                            verificationHandler($0)
                            return
                        } else {
                            var dictionary: [String: Any] = [:]
                            var string = absoluteString.replacingOccurrences(of: "\(token.baseURL.absoluteString)\(token.path)", with: "")
                            if string.count > 0 {
                                string = string.replacingOccurrences(of: "?", with: "")
                                if string.count > 0 {
                                    let array: [String] = string.components(separatedBy: "&")
                                    array.forEach { itmeStrings in
                                        let itmeArray = itmeStrings.components(separatedBy: "=")
                                        if itmeArray.count == 2 {
                                            dictionary["\(itmeArray[0])"] = [itmeArray[1]]
                                        }
                                    }

                                    // 找到 "?" 的位置索引
                                    let index = absoluteString.firstIndex(of: "?")
                                    var string = ""
                                    if let index = index {
                                        string = String(absoluteString[..<index])
                                    }
                                    if comparisonDictionary(dic1: parameters, dic2: dictionary) && endpoint.url == string {
                                        verificationHandler($0)
                                        return
                                    }
                                }
                            }
                        }
                    default:
                        if let requestHttpBody = request.httpBody, let httpBody = httpBody {
                            if let requestDict = try? JSONSerialization.jsonObject(with: requestHttpBody, options: .allowFragments) as? [String: Any], let dict = try? JSONSerialization.jsonObject(with: httpBody, options: .allowFragments) as? [String: Any] {
                                if comparisonDictionary(dic1: requestDict, dic2: dict) && endpoint.url == absoluteString {
                                    verificationHandler($0)
                                    return
                                }
                            }
                        }
                    }
                } else {
                    if token.verificationRule.verificationPath {
                        switch endpoint.task {
                        case .requestParameters: //
                            if absoluteString.contains("\(token.baseURL.absoluteString)\(token.path)") {
                                verificationHandler($0)
                                return
                            }
                        default:
                            if endpoint.url == absoluteString {
                                verificationHandler($0)
                                return
                            }
                        }
                    } else if !token.verificationRule.verificationCustom.isEmpty {
                        if let allHTTPHeaderFields = request.allHTTPHeaderFields, allHTTPHeaderFields.keys.contains(QPluginType.verificationCustom), let string = allHTTPHeaderFields[QPluginType.verificationCustom] {
                            if string == token.verificationRule.verificationCustom {
                                verificationHandler($0)
                                return
                            }
                        }
                    }
                }
            }
        }
        verificationHandler(nil)
    }

    /// 对比两个字典
    static func comparisonDictionary(dic1: Dictionary<String, Any>, dic2: Dictionary<String, Any>) -> Bool {
        var equal: Bool = true
        if dic1.keys.count == dic2.keys.count {
            dic1.forEach { (key: String, value: Any) in
                if dic2.keys.contains(key) {
                    if let value = value as? Int, let value2 = dic2[key] as? Int {
                        if value != value2 {
                            equal = false
                            return
                        }
                    } else if let value = value as? Double, let value2 = dic2[key] as? Double {
                        if value != value2 {
                            equal = false
                            return
                        }
                    } else if let value = value as? String, let value2 = dic2[key] as? String {
                        if value != value2 {
                            equal = false
                            return
                        }
                    } else if let value = value as? CGFloat, let value2 = dic2[key] as? CGFloat {
                        if value != value2 {
                            equal = false
                            return
                        }
                    } else if let value = value as? NSNumber, let value2 = dic2[key] as? NSNumber {
                        if value != value2 {
                            equal = false
                            return
                        }
                    } else if let value = value as? Float, let value2 = dic2[key] as? Float {
                        if value != value2 {
                            equal = false
                            return
                        }
                    }
                } else {
                    equal = false
                    return
                }
            }
        } else {
            return false
        }
        return equal
    }
}

// MARK: -  download 下载文件

extension QNetworking {
    static func request(target: QApiTarget, progress: ProgressBlock?, completion: @escaping (WebService.Result) -> Void) -> Cancellable {
        return provider.request(target, progress: progress) { result in
            switch result {
            case .success:
                let data = readFile(fileURL: target.localLocation)
                if let data = data {
                    completion(.success(data, target.localLocation))
                } else {
                    completion(.failure("download fail"))
                }
            case let .failure(error):
                completion(.failure("download fail: \(error.localizedDescription)"))
            }
        }
    }

    static func readFile(fileURL: URL?) -> Data? {
        if let fileURL = fileURL {
            do {
                let data = try Data(contentsOf: fileURL, options: .mappedIfSafe)
                return data
            } catch {
                debugPrint("Error loading data from file at \(fileURL.path): \(error)")
                return nil
            }
        } else {
            return nil
        }
    }

    /// 下载图片
    static func downLoadNetworkPicture(_ urls: [String]?, failHandle: Function? = nil, completionHandler: ((Dictionary<String, UIImage>) -> Void)?) {
        guard let items = urls else {
            failHandle?()
            return
        }
        if items.isEmpty {
            completionHandler?(Dictionary<String, UIImage>())
            return
        }
        let group = DispatchGroup()
        var resultDic = Dictionary<String, UIImage>()
        for i in 0 ..< items.count {
            guard let urlString = items[safe: i]?.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
                  let url = URL(string: urlString) else {
                failHandle?()
                return
            }
            group.enter()
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case let .success(imageResult):
                    resultDic.updateValue(imageResult.image, forKey: url.cacheKey)
                    group.leave()
                default:
                    group.leave()
                    break
                }
            }
        }
        group.notify(queue: .main) {
            completionHandler?(resultDic)
        }
    }
}
