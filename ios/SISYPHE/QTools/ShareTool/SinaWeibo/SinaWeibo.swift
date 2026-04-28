//
//  SinaWeibo.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/12/14.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Weibo_SDK

class SinaWeibo: NSObject {
    static let share = SinaWeibo()
    private let appid = QUnion.appId.weibo
    private var shareResult:((Bool, String)->())?
    func register() {
        DispatchQueue.global().async {
            WeiboSDK.registerApp(self.appid, universalLink: "https://m.sisyphe.cn/")
        }
        #if DEBUG
        WeiboSDK.enableDebugMode(true)
        #endif
    }
    /// 分享链接
    func share(model: ShareModel!,result: @escaping (Bool, String?)->()) {
        guard let model = model else {
            return
        }
        let msg = WBMessageObject()
        model.thumbImage = ((model.shareType == 2 || model.shareType == 11) ? (model.thumbImage ?? R.image.store_goods_pld()) : model.thumbImage)
        if let image = model.thumbImage {
            if model.shareType == 1 {
                msg.text = (model.urlTitle ?? "") +  "\(model.shareUrl?.removingPercentEncoding ?? "")"
            } else if model.shareType == 4 {
                msg.text = "分享西西弗"+(model.title ?? "") +  "\(model.shareUrl?.removingPercentEncoding ?? "")"
            } else if model.shareType == 10 || model.shareType == 11 {
                msg.text = (model.sinaTitle ?? "") +  "\(model.shareUrl?.removingPercentEncoding ?? "")"
            } else  {
                msg.text = (model.title ?? "") +  "\(model.shareUrl?.removingPercentEncoding ?? "")"
            }

            let page = WBImageObject()
            page.imageData = image.pngData()
            msg.imageObject = page

//            var canvasSizeWidth = image.size.width
//            if canvasSizeWidth < image.size.height {
//                canvasSizeWidth = image.size.height
//            }
//            let smallSizeWidth: CGFloat = 240.0
//            let canvasSize = CGSize.init(width: canvasSizeWidth, height: canvasSizeWidth)
//            let canvasImage = QTools.shared.drawImageOnCanvas(image, canvasSize: canvasSize, canvasColor: UIColor.white)
//            if let newImage = canvasImage.scaled(toWidth: smallSizeWidth, opaque: true) {
//                msg.text = (model.title ?? "") + (model.desc ?? "") +  "\(model.shareUrl?.removingPercentEncoding ?? "")"
//
//                let page = WBImageObject()
//                page.imageData = newImage.pngData()
//                msg.imageObject = page
//            } else {
//                msg.text = (model.title ?? "")
//
//                let page = WBWebpageObject()
//                page.objectID = "sisyphe_\(Date().unixTimestamp)"
//                page.webpageUrl = "\(model.shareUrl?.removingPercentEncoding ?? "")"
//                page.title = (model.desc ?? "")
//                page.scheme = "sisyphe://"
//                msg.mediaObject = page
//            }
        }
        let req:WBSendMessageToWeiboRequest = WBSendMessageToWeiboRequest.request(withMessage: msg) as! WBSendMessageToWeiboRequest
        WeiboSDK.send(req)
        shareResult = result
    }
    
    /// 分享图片
    /// - Parameter image:
    func shareImage(image:UIImage,result: @escaping (Bool, String?)->()) {
         let msg = WBMessageObject()
         let page = WBImageObject()
        page.imageData = image.pngData()
        msg.imageObject = page
         let req:WBSendMessageToWeiboRequest = WBSendMessageToWeiboRequest.request(withMessage: msg) as! WBSendMessageToWeiboRequest
         WeiboSDK.send(req)
        shareResult = result
     }


    /// 压缩图片
    /// - Parameters:
    ///   - maxLength: 最大长度
    ///   - image: image
    /// - Returns: data
    func compressImageOnlength(maxLength: Int, image: UIImage) -> Data? {
        guard let vData = image.jpegData(compressionQuality: 1) else { return nil }
        if vData.count < maxLength {
            return vData
        }
        var compress:CGFloat = 0.9
        guard var data = image.jpegData(compressionQuality: compress) else { return nil }
        while data.count > maxLength && compress > 0.01 {
            compress -= 0.02
            data = image.jpegData(compressionQuality: compress)!
        }
        return data
    }
    
    /// 是否安装新浪微博客户端
    /// - Returns: true: 安装; false: 未安装
    func isInstall() -> Bool {
        return WeiboSDK.isWeiboAppInstalled()
    }
    
    /// 是否支持分享到新浪微博客户端
    /// - Returns: true: 支持; false: 不支持
    func isCanShare() -> Bool {
        return WeiboSDK.isCanShareInWeiboAPP()
    }
    
    
    func handleOpenURL(url:URL) {
        WeiboSDK.handleOpen(url, delegate: self)
    }
}


extension SinaWeibo: WeiboSDKDelegate {
    func didReceiveWeiboRequest(_ request: WBBaseRequest!) {
        
    }
    
    func didReceiveWeiboResponse(_ response: WBBaseResponse!) {
        if response is WBSendMessageToWeiboResponse {
            if response.statusCode == .success {//分享成功
                shareResult?(true, "")
            } else {//分享失败
                shareResult?(false, "")
           }
        }
    }

}
