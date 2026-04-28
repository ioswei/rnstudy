//
//  SIJSBridgeRedirectToInvocation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/8/1.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSJSBridge
import WebKit

class SIJSBridgeRedirectToInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let urlString = parameters?["url"] as? String,
           let url = URL(string: urlString),
           let webView = webViewController().sis_webView as? WKWebView
        {
            webView.load(URLRequest(url: url))
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}
