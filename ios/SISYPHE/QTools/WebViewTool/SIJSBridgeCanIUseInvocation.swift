//
//  SIJSBridgeCanIUseInvocation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/7/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSJSBridge

class SIJSBridgeCanIUseInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let schema = parameters?["schema"] as? String else {
            fail(withValues: nil, completed: true)
            return
        }

        finish(withValues: ["data": SiSJSBridgeConfiguration.shared().canInvokeFunction(schema)], completed: true)
    }
}
