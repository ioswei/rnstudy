//
//  ReactNativeManger.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/22.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import React
import UIKit

class ReactNativeManger: NSObject, RCTBridgeDelegate {
    func sourceURL(for bridge: RCTBridge) -> URL? {
        bundleURL
    }
    
    static let shared = ReactNativeManger()
    
    var bridge: RCTBridge?
    
    override init() {
        super.init()
        self.bridge = RCTBridge(delegate: self)
    }
    
#if DEBUG
    func makeTestViewController() -> UIViewController {
        return ReactNativeDebugViewController(module: "ReactNative")
    }
#endif

    var bundleURL: URL {
#if DEBUG
        RCTBundleURLProvider.sharedSettings().jsBundleURL(forBundleRoot: "index") ?? URL(
            string: "http://localhost:8081/index.bundle?platform=ios")!
#else
        Bundle.main.url(forResource: "main", withExtension: "jsbundle")!
#endif
    }
}

#if DEBUG
final class ReactNativeDebugViewController: RNBaseViewController {
    override var title: String? {
        get {
            "React Native 调试"
        }
        set {
            super.title = newValue
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        navigationController?.setNavigationBarHidden(false, animated: true)
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        navigationController?.setNavigationBarHidden(true, animated: true)
    }
}

final class ReactNativeHybridViewController: RNBaseViewController {}

#endif
