//
//  SiWidgetBundle.swift
//  SiWidget
//
//  Created by 张传海 on 2024/7/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import WidgetKit
import SwiftUI

@main
struct SiWidgetBundle: WidgetBundle {
    var body: some Widget {
        widgets()
    }
    
    func widgets() -> some Widget {
        return WidgetBundleBuilder.buildBlock(SiWidget(index: 0), SiWidget(index: 1), SiWidget(index: 2))
    }
}
