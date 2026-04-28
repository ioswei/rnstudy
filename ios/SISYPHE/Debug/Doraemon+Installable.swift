//
//  Doraemon+Installable.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG

import DoraemonKit
import UIKit

struct Doraemon: Installable {
    static func install() {
        if DebugSettings.shared.isDoraemonEnabled {
            DoraemonManager.shareInstance().install(withStartingPosition: CGPointMake(UIScreen.main.bounds.width - 60, 400))
        }
    }
}

#endif
