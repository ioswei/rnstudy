//
//  AIUtils.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

#if DEBUG
var isPreview: Bool {
    ProcessInfo.processInfo.environment["XCODE_RUNNING_FOR_PREVIEWS"] == "1"
}

var isPreviewTarget: Bool {
    /// 判断bundle identifier是否包含Preview
    Bundle.main.bundleIdentifier == "com.sisyphe.app.swiftui.SwiftUIPreview"
}
#endif
