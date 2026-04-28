//
//  QPluginType.swift
//  SISYPHE
//
//  Created by blank on 2023/4/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import SiSYPHENetworkCache
import UIKit

public class QPluginType: PluginType {
    static let verificationCustom = "verificationCustomString"

    public func prepare(_ request: URLRequest, target: TargetType) -> URLRequest {
        if let target = target as? QApiTarget, !target.verificationRule.verificationCustom.isEmpty {
            var request = request
            request.addValue("\(target.verificationRule.verificationCustom)", forHTTPHeaderField: QPluginType.verificationCustom)
            return request
        }
        return request
    }

    public func willSend(_ request: RequestType, target: TargetType) {
    }

    public func didReceive(_ result: Result<Moya.Response, MoyaError>, target: TargetType) {
        var response: Response?
        switch result {
        case let .success(success):
            response = success

        case let .failure(failure):
            response = failure.response
        }
        // 记录接口请求
        guard let response = response else { return }
        requestResponseCaches(result: response)
        let headers = response.response?.allHeaderFields
        let cacheValue = (headers?["enableCache"] as? String)?.int ?? 1
        if cacheValue == 1 {
            QNetworking.enableCache = true
        } else {
            QNetworking.enableCache = false
            SiSYPHENetworkCache.clearAllCaches()
        }
    }

    /// 记录请求缓存
    /// - Parameter result: result
    private func requestResponseCaches(result: Response) {
        let headers = result.response?.allHeaderFields
        let cacheValue = (headers?["enableCache"] as? String)?.int ?? 1
        if cacheValue == 1 {
            QNetworking.enableCache = true
        } else {
            QNetworking.enableCache = false
            SiSYPHENetworkCache.clearAllCaches()
        }
    }
}

// MARK: -  登录新用户信息请求错误处理插件

public class QAuthErrorPluginType: PluginType {
    public func didReceive(_ result: Result<Moya.Response, MoyaError>, target: TargetType) {
        guard let target = target as? QApiTarget else { return }
        switch result {
        case .success:
            break
        case let .failure(failure):
            let model = QAuthErrorPluginType.getErrorModelAndTypeMessage(failure)
            SINetworkingConfig.shared.errorBlock?(failure, model.0, target, model.1)
        }
    }

    class func getErrorModelAndTypeMessage(_ moyaError: MoyaError) -> (ResponseModel, String) {
        let model = ResponseModel()
        model.code = .unknown
        var typeMessage = ""
        func handelMessage(_ error: Swift.Error) {
            let errorStr = "\(error)"
            if errorStr.range(of: "-1020") != nil ||
                errorStr.range(of: "-1009") != nil {
                QToast(message: "网络不可用，请稍后再试")
                typeMessage = "网络不可用"
                model.code = .networkError
            }
        }
        switch moyaError {
        case let .underlying(error, _):
            if let afError = error.asAFError {
                switch afError {
                case .explicitlyCancelled:
                    // 该请求被取消
                    model.code = .cancle
                    typeMessage = "接口重复请求被取消"
                default:
                    handelMessage(error)
                    break
                }
            } else {
                handelMessage(error)
            }
        case .jsonMapping:
            model.message = "服务器错误，请稍后再试"
            typeMessage = "返回数据错误或为空"
        default:
            break
        }
        return (model, typeMessage)
    }
}

// MARK: -  请求错误处理插件

public class QErrorPluginType: PluginType {
    public func didReceive(_ result: Result<Moya.Response, MoyaError>, target: TargetType) {
        guard let target = target as? QApiTarget else { return }
        switch result {
        case .success:
            break
        case let .failure(failure):
            let model = QErrorPluginType.getErrorModelAndTypeMessage(failure)
            SINetworkingConfig.shared.errorBlock?(failure, model.0, target, model.1)
        }
    }

    class func getErrorModelAndTypeMessage(_ moyaError: MoyaError) -> (QModel, String) {
        let model = QModel()
        model.code = .none
        var typeMessage = ""
        func handelMessage(_ error: Swift.Error) {
            let errorStr = "\(error)"
            if errorStr.range(of: "-1020") != nil ||
                errorStr.range(of: "-1009") != nil {
                QToast(message: "网络不可用，请稍后再试")
                typeMessage = "网络不可用"
                model.code = .netLost
            }
        }
        switch moyaError {
        case let .underlying(error, _):
            if let afError = error.asAFError {
                switch afError {
                case .explicitlyCancelled:
                    // 该请求被取消
                    model.code = .cancle
                    typeMessage = "接口重复请求被取消"
                default:
                    handelMessage(error)
                    break
                }
            } else {
                handelMessage(error)
            }
        case .jsonMapping:
            model.message = "服务器错误，请稍后再试"
            typeMessage = "返回数据错误或为空"
        default:
            break
        }
        return (model, typeMessage)
    }
}

// MARK: -  CachePolicyPlugin 插件

final class CachePolicyPlugin: PluginType {
    func prepare(_ request: URLRequest, target: TargetType) -> URLRequest {
        guard let policyGettable = target as? QApiTarget, let policy = policyGettable.policy else {
            return request
        }
        var mutableRequest = request
        mutableRequest.cachePolicy = policy

        return mutableRequest
    }
}
