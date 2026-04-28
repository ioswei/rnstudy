//
//  DefaultAnimation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import UIKit

extension Animation {
    static var defaultSpring: Animation {
        .spring(response: 0.55, dampingFraction: 1.0, blendDuration: 0)
    }
}
