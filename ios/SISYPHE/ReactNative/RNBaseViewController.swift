//
//  RNBaseViewController.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import React
import UIKit

class RNBaseViewController: UIViewController {
    var module: String
    
    var initialProperties: [AnyHashable: Any]?
    
    var isLifecycleEventEnabled: Bool = false
        
    init(module: String, initialProperties: [AnyHashable: Any]? = nil, isLifecycleEventEnabled: Bool = false) {
        self.module = module
        self.initialProperties = initialProperties
        self.isLifecycleEventEnabled = isLifecycleEventEnabled
        super.init(nibName: nil, bundle: nil)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func loadView() {
        let rnView = RNBaseView(module: module, initialProperties: initialProperties)
        view = rnView
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        if isLifecycleEventEnabled {
            EventEmitter.shared.dispatch(name: "onResume", body: ["module": module])
        }
    }
    
}
