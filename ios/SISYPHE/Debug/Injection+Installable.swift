//
//  Injection+Installable.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/7/3.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG

import Foundation
import SiSYPHEBase

struct Injection: Installable {
    static func install() {
        guard DebugSettings.shared.isInjectionEnabled else {
            return
        }

        do {
            let injectionBundle = Bundle(
                path: "/Applications/InjectionIII.app/Contents/Resources/iOSInjection.bundle")
            if let bundle = injectionBundle {
                try bundle.loadAndReturnError()
            } else {
                DebugLogTool.sDebugPrint("Injection注入失败,未能检测到Injection")
            }

        } catch {
            DebugLogTool.sDebugPrint("Injection注入失败\(error)")
        }
    }
}

#endif
