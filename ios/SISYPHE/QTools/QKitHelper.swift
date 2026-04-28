//
//  QKitHelper.swift
//  framework
//
//  Created by liyuanbo on 2019/7/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import Foundation
import UIKit
import WebKit


class QKitHelper: NSObject {
    private var loadConfigFinish = false

    static let kitHelper: QKitHelper = {
        let helper = QKitHelper()
        helper.loadWebViews.append(helper.preLoadWebView)
        return helper
    }()
    
    /// 总共加载的WKWebView池
    private var loadWebViews = [WKWebView]()
    
    /// 当下预加载的WKWebView
    private lazy var preLoadWebView: WKWebView = {
        let view = QKitHelper.initWebView()
        view.navigationDelegate = self
        //首次初始化，加载预初始化资源
        view.si.loadSisypheURLString(urlString: "\(QHostConfig.getShareWebDetailEnviment)preload-assets-for-app.html")
        return view
    }()

    func configKit() {
//        self.clearWebViewCache()
//        configUserAgent()
    }
    
    /// 创建初始化一个新的预加载WKWebView
    /// - Returns: WKWebView
    private class func initWebView() -> WKWebView {
        let webView = WKWebView(frame: .zero, configuration: QKitHelper.configuration())
        if #available(iOS 16.4, *) {
            webView.isInspectable = true
        }
        return webView
    }

    /// 获取加载的webView
    /// - Returns: WKWebView
    class func loadWebView() -> WKWebView {
        if QKitHelper.kitHelper.loadConfigFinish {
            defer {
                // 设置一个新预加载的网页
                QKitHelper.kitHelper.preLoadWebView = QKitHelper.initWebView()
                QKitHelper.kitHelper.loadWebViews.append(QKitHelper.kitHelper.preLoadWebView)
            }
            return QKitHelper.kitHelper.preLoadWebView
        } else {
            // 预加载页面没有加载完成，直接初始化（基本很少出现）
            let webView = QKitHelper.initWebView()
            QKitHelper.kitHelper.loadWebViews.insert(webView, at: 0)
            return webView
        }
    }

//    /// 设置为空白页面
//    class func setBlankPage(_ webView: WKWebView) {
//        webView.si.loadSisypheURLString(urlString: "\(QHostConfig.getWebDetailEnviment)preload-assets-for-app.html")
//        let request = URLRequest(url: URL(string: "about:blank")!)
//        webView.load(request)
//        webView.loadHTMLString("", baseURL: URL(string: QHostConfig.getWebDetailEnviment)!)
//    }

    /// 重置，移除最后一个加载的页面
    class func removeLastWebView() {
        if QKitHelper.kitHelper.loadWebViews.count < 2 {
            return
        }
        QKitHelper.kitHelper.loadWebViews.remove(at: QKitHelper.kitHelper.loadWebViews.count - 2)
    }

    /// 重置，移除当前加载的页面
    class func removeWebView(_ webView: WKWebView) {
        if QKitHelper.kitHelper.loadWebViews.count < 2 {
            return
        }
        QKitHelper.kitHelper.loadWebViews.removeAll(where: { $0 == webView })
    }

    /// 重置所有，移除所有，保留预初始化webView
    class func resetting() {
        QKitHelper.kitHelper.loadWebViews.removeAll(where: { $0 != QKitHelper.kitHelper.preLoadWebView })
    }

    /// 清除webview缓存
    class func clearWebViewCache() {
        let date = Date(timeIntervalSince1970: 0)
        WKWebsiteDataStore.default().removeData(ofTypes: ["WKWebsiteDataTypeFetchCache", "WKWebsiteDataTypeCookies", "WKWebsiteDataTypeWebSQLDatabases", "WKWebsiteDataTypeSessionStorage", "WKWebsiteDataTypeMemoryCache", "WKWebsiteDataTypeDiskCache", "WKWebsiteDataTypeServiceWorkerRegistrations", "WKWebsiteDataTypeOfflineWebApplicationCache", "WKWebsiteDataTypeIndexedDBDatabases"],
                                                modifiedSince: date,
                                                completionHandler: {})
    }
    
    /// configuration
    /// - Returns: 创建configuration
    class func configuration() -> WKWebViewConfiguration {
        let config = WKWebViewConfiguration()
        /// 网页设置默认可以播放媒体音乐
        config.allowsInlineMediaPlayback = true
        config.allowsAirPlayForMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        return config
    }
}

extension QKitHelper: WKNavigationDelegate {
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        loadConfigFinish = true
        webView.navigationDelegate = nil
    }
}

extension QKitHelper {
    /// 设置UA
    func configUserAgent() {
        preLoadWebView.si.evaluateNavigator()
    }
}
