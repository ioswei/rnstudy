//
//  Appdelegate+NetWorking.swift
//  SISYPHE
//
//  Created by blank on 2024/9/3.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya
import let SiSYPHEBase.QNotification
import enum SiSYPHEBase.SEmptyState
import SiSYPHEEmptyDataSet
import SiSYPHEUrlRoutes
import UIKit

// MARK: - 配置网络

extension AppDelegate {
    class func setNetWorking() {
        // token过期
        SINetworkingConfig.shared.tokenInvalidBlock = {
            // 退出登录
            SiSYPHEAuth.logoutClearConfig()
            if let currentVC = getCurrentVC() {
                ExceptionSignOutController.present(from: currentVC)
            }
        }
        // 映射模型订阅成功空视图回调
        SINetworkingConfig.shared.mapModelSubscribeRefreshBlock = { model, token, responseHandler in
            if model.code == .none || model.code == .fail {
                if token.path == SINetworkingConfigApi.getApiInvokeDegradationTime.path {
                    return
                }
            }
        }
        // 映射模型订阅成功回调
        SINetworkingConfig.shared.mapModelSubscribeOnNextBlock = { model, _ in
            guard let model = model as? QModel else { return }
            if model.code == .versionUpdate {
                model.code = .success
                VersionForceAlertView.display(model.message ?? "")
            }
            
            if model.code == .currentActivityExpired || model.code == .toCartActivityExpired {
                QToast(message: model.message ?? "活动已失效")
                QNotification.post(name: QNotificationKey.activityExpired.name, object: nil)
                // 去结算，活动失效，强制返回(产品定的)
                if model.code == .currentActivityExpired, let currentVC = Self.getCurrentVC() {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                        currentVC.navigationController?.popViewController(animated: true)
                    }
                }
            }
        }
        // 请求失败
        SINetworkingConfig.shared.errorBlock = { error, _, token, typeMessage in
            AppDelegate.erroeBurialPoint(token: token, typeMessage: typeMessage, error: error)
        }
        
        // 请求失败空视图刷新
        SINetworkingConfig.shared.errorRefreshBlock = { model, token, responseHandler in
            
        }
        SINetworkingConfig.shared.fetchApiInvokeDegradationTimeUsingGET()
    }
    
    /// 错误日志埋点
    private class func erroeBurialPoint(token: QApiTarget, typeMessage: String, error: Swift.Error) {
        // 上传埋点
        let endpoint: Endpoint = QNetworking.provider.endpoint(token)
        /// 打印头部信息
        //                    debugPrint(endpoint.url,endpoint.httpHeaderFields)
        
        var httpBody: Data?
        switch endpoint.task {
        case let .requestData(data):
            httpBody = data
        default:
            break
        }
        var requestBody = ""
        
        if let httpBody = httpBody {
            if let dict = try? JSONSerialization.jsonObject(with: httpBody, options: []) as? [String: Any] {
                requestBody = dict.jsonString() ?? ""
                //                debugPrint(requestBody)
            }
        }
        /// 处理特殊字符串方便后台解析
        var filteredString = "\(error)"
        filteredString = filteredString.replacingOccurrences(of: "\\", with: "")
        filteredString = filteredString.replacingOccurrences(of: "{", with: "")
        filteredString = filteredString.replacingOccurrences(of: "}", with: "")
        filteredString = filteredString.replacingOccurrences(of: "\"", with: "")
        
        let jsonDic: [String: Any] = [
            "url": endpoint.url, "requestBody": requestBody, "errorMessage": filteredString,
            "errorType": typeMessage,
        ]
        
        let buryPram: [String: Any] = [
            "SystemErrorType": "general", "SystemEventType": token.method.rawValue, "SystemData": jsonDic,
        ]
        Tracker.track(event: QBuryPoint.SystemError, properties: buryPram)
    }
}
