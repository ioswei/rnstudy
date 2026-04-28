//
//  QWeixin.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/26.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import UIKit
import WechatOpenSDK
import UPPayment

class QWeixin: NSObject, WXApiDelegate {
    static let share = QWeixin()

    private let appid = QUnion.appId.weixin
    private let secret = QUnion.appSecret.weixin

    private var payYiBaoResult: ((PayResult, String) -> Void)?
    private var payResult: ((PayResult, String) -> Void)?
    private var codeResult: ((Bool, String) -> Void)?
    private var infoResult: ((Bool, Any?) -> Void)?
    private var shareResult: ((Bool, String) -> Void)?

    class func exp_registerApp(appId: String = share.appid) {
        #if DEBUG
        WXApi.startLog(by: WXLogLevel.detail) { (log) in
            DebugLogTool.sprint(log)
        }
        #endif

    
        WXApi.registerApp(appId, universalLink: "https://m.sisyphe.cn/")
        /// 银联微信集成
        UMSPPPayUnifyPayPlugin.registerApp(appId, universalLink: "https://m.sisyphe.cn/")
    }

    func exp_application(_ app: UIApplication, open url: URL, options: [UIApplication.OpenURLOptionsKey: Any] = [:]) {
        if url.absoluteString.hasPrefix(appid) {
            WXApi.handleOpen(url, delegate: self)
        }
    }

    func exp_application(_ application: UIApplication, continue userActivity: NSUserActivity, restorationHandler: @escaping ([UIUserActivityRestoring]?) -> Void) {
        if userActivity.activityType == NSUserActivityTypeBrowsingWeb && userActivity.webpageURL != nil {
            DebugLogTool.sprint("activityType = \(userActivity.webpageURL!)")
            if let querys = userActivity.webpageURL!.queryParameters {
                if let type = querys["type"], let tag = Int(type) {
                    let title = querys["title"] ?? ""
                    QPageLink.skipHTML(type: QLinkType(rawValue: tag) ?? .none, prams: querys["id"], title: title, isOut: true)
                }
            }
        }
        WXApi.handleOpenUniversalLink(userActivity, delegate: self)
    }

    ///调起微信支付
    func exp_pay(params: [String: Any], result: ((PayResult, String) -> Void)?) {
        let request = PayReq()
        if let partnerId = params["partnerid"] as? String {
            request.partnerId = partnerId
        }
        if let prepayId = params["prepayid"] as? String {
            request.prepayId = prepayId
        }
        if let nonceStr = params["noncestr"] as? String {
            request.nonceStr = nonceStr
        }
        if let timeStamp = params["timestamp"] as? String {
            request.timeStamp = UInt32(timeStamp.int ?? 0)
        }
        if let sign = params["sign"] as? String {
            request.sign = sign
        }
        if let package = params["package"] as? String {
            request.package = package
        }

        WXApi.send(request, completion: { (success: Bool) -> Void in
            if !success {
                QToast(message: "拉起微信失败，请检查是否安装微信")
                result?(.failure, "")
            }
        })
        payResult = result
    }
    
    /// 跳转小程序
    func jumpToMiniProgram(_ originalID: String, path: String, result: ((PayResult, String) -> Void)?) {
        let miniProgram = WXLaunchMiniProgramReq.object()
        miniProgram.userName = originalID
        miniProgram.path = path
        miniProgram.miniProgramType = WXMiniProgramType.release
        WXApi.send(miniProgram)
        payYiBaoResult = result
    }

    ///获取微信信息
    func exp_authInfoResult(scope: String = "snsapi_userinfo",
                            codeResult: ((Bool, String) -> Void)? = nil,
                            infoResult: ((Bool, Any?) -> Void)? = nil) {
        let request = SendAuthReq()
        request.scope = scope
        request.state = "\(request)"
        DispatchQueue.main.async {
            WXApi.sendAuthReq(request, viewController: self.si.getCurrentVC()!, delegate: self, completion: nil)
            self.infoResult = infoResult
            self.codeResult = codeResult
        }
    }

    ///分享文本
    func exp_shareText(text: String, isTimeline: Bool = false, result: ((Bool, String) -> Void)?) {
        let request = SendMessageToWXReq()
        request.bText = true
        request.text = text
        request.scene = isTimeline ? Int32(WXSceneTimeline.rawValue) : Int32(WXSceneSession.rawValue)
        WXApi.send(request) { (success) in
            if !success {
                QToast(message: "拉起微信失败，请检查是否安装微信")
            }
        }
    }

    ///分享图片
    func exp_shareImage(image: UIImage, thumImage: UIImage, isTimeline: Bool = false, result:@escaping (Bool, String?) -> Void) {
        let object = WXImageObject()
        object.imageData = image.pngData()!

        let media = WXMediaMessage()
        media.thumbData = thumImage.pngData()!
        media.mediaObject = object

        let request = SendMessageToWXReq()
        request.bText = false
        request.message = media
        request.scene = isTimeline ? Int32(WXSceneTimeline.rawValue) : Int32(WXSceneSession.rawValue)

        WXApi.send(request) { (success) in
            if !success {
                QToast(message: "拉起微信失败，请检查是否安装微信")
            }
        }
        shareResult = result
    }

    ///分享链接
    func exp_shareUrl(title: String?,
                      content: String?,
                      url: String,
                      thumImage: UIImage?,
                      isTimeline: Bool = false,
                      result: @escaping (Bool, String) -> Void) {
        let object = WXWebpageObject()
        object.webpageUrl = url.removingPercentEncoding ?? ""

        let media = WXMediaMessage()
        if let image = thumImage {
            //方案二
            var canvasSizeWidth = image.size.width
            if canvasSizeWidth < image.size.height {
                canvasSizeWidth = image.size.height
            }
            let smallSizeWidth: CGFloat = 120.0
            let canvasSize = CGSize.init(width: canvasSizeWidth, height: canvasSizeWidth)
            let canvasImage = QTools.shared.drawImageOnCanvas(image, canvasSize: canvasSize, canvasColor: (isTimeline ? UIColor.xF7F7F7 :UIColor.white))
            if let newImage = canvasImage.scaled(toWidth: smallSizeWidth, opaque: false) {
                media.setThumbImage(newImage)
            } else {
                //方案一
                let size = image.size
                let width: CGFloat = smallSizeWidth
                let center =  CGPoint(x: size.width/2 - width/2, y: size.height/2 - width/2)
                let newImage = image.cropped(to: CGRect(origin: center, size: CGSize(width: width, height: width)))
                media.setThumbImage(newImage)
            }

        }
        if title != nil {
            media.title = title!
        }
        if content != nil {
            media.description = content!
        }
        media.mediaObject = object

        let request = SendMessageToWXReq()
        request.bText = false
        request.message = media
        request.scene = isTimeline ? Int32(WXSceneTimeline.rawValue) : Int32(WXSceneSession.rawValue)

        WXApi.send(request) { (success) in
            if !success {
                QToast(message: "拉起微信失败，请检查是否安装微信")
            }
        }
        shareResult = result
    }

    ///微信返回结果
    func onResp(_ resp: BaseResp) {
        if let pay = resp as? PayResp {
            payResp(pay)
        } else if let auth = resp as? SendAuthResp {
            infoResp(auth)
        } else if let share = resp as? SendMessageToWXResp {
            shareResp(share)
        } else if let pay = resp as? WXLaunchMiniProgramResp {
            payYiBaoResp(pay)
        }
    }

    ///支付结果
    func payResp(_ resp: PayResp) {
        var message = "支付失败"
        var result = PayResult.failure

        switch resp.errCode {
        case WXSuccess.rawValue:
            message = "支付成功"
            result = .success

        case WXErrCodeUserCancel.rawValue:
            message = "支付取消"
            result = .cancel

        default:
            break
        }

        if payResult != nil {
            payResult!(result, message)
        }
    }
    
    ///支付结果
    func payYiBaoResp(_ resp: WXLaunchMiniProgramResp) {
        var message = "支付失败"
        var result = PayResult.failure
        
        if resp.extMsg == "status=cancel" {
            message = "支付取消"
            result = .cancel
        } else if resp.extMsg == "status=success" {
            message = "支付成功"
            result = .success
        }
        if payYiBaoResult != nil {
            payYiBaoResult!(result, message)
        }
    }

    ///授权结果
    func infoResp(_ resp: SendAuthResp) {
        if resp.errCode == WXSuccess.rawValue {
            if codeResult != nil {
                if resp.code != nil {
                    codeResult!(true, resp.code!)
                } else {
                    codeResult!(false, "授权失败")
                }
                return
            }
            let baseUrl = "https://api.weixin.qq.com/sns/oauth2/access_token"
            let tokenUrl = "\(baseUrl)?appid=\(appid)&secret=\(secret)&code=\(resp.code ?? "")&grant_type=authorization_code"
            URLSession.shared.dataTask(with: URL(string: tokenUrl)!) { (data, _, _) in
                guard data != nil else {
                    if self.codeResult != nil {
                        self.codeResult!(false, "获取信息失败")
                    }
                    return
                }
                let dict = try? JSONSerialization.jsonObject(with: data!, options: .allowFragments) as? [String: String?]
                self.userInfo(info: dict)
            }.resume()
        } else if resp.errCode == WXErrCodeUserCancel.rawValue {
            if codeResult != nil {
                codeResult!(false, "用户已取消")
            }
            if infoResult != nil {
                infoResult!(false, "用户已取消")
            }
        } else {
            if codeResult != nil {
                codeResult!(false, "获取信息失败")
            }
            if infoResult != nil {
                infoResult!(false, "获取信息失败")
            }
        }
    }

    ///获取用户信息
    func userInfo(info: [String: String?]?) {
        guard info != nil else {
            if self.infoResult != nil {
                self.infoResult!(false, nil)
            }
            return
        }
        let baseUrl = "https://api.weixin.qq.com/sns/userinfo"
        let tokenUrl = "\(baseUrl)?access_token=\(String(describing: info!["access_token"]))&openid=\(String(describing: info!["openid"]))"
        URLSession.shared.dataTask(with: URL(string: tokenUrl)!) { (data, _, _) in
            guard data != nil else {
                if self.infoResult != nil {
                    self.infoResult!(false, nil)
                }
                return
            }
            let dict = try? JSONSerialization.jsonObject(with: data!, options: .allowFragments)
            self.infoResult?(true, dict)
        }.resume()
    }

    func shareResp(_ resp: SendMessageToWXResp) {
        var message = "分享失败"
        var result = false

        switch resp.errCode {
        case WXSuccess.rawValue:
            message = "分享成功"
            result = true

        case WXErrCodeUserCancel.rawValue:
            message = "分享取消"
            result = true

        default:
            break
        }

        if shareResult != nil {
            shareResult!(result, message)
        }
    }
}
