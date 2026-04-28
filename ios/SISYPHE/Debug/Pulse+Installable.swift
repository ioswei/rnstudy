//
//  Pulse+Installable.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG
import Pulse

class PulseConfiguration: Installable {
    static func install() {
        if DebugSettings.shared.isPulseEnabled {
            URLSessionProxyDelegate.enableAutomaticRegistration()
        }
    }
}

#endif
