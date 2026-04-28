//
//  SISFSPagerViewTransformer.swift
//  SISYPHE
//
//  Created by AWL on 2021/5/25.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewTransformer
import UIKit
import class SiSYPHEUIKit.FSPagerView

class SISFSPagerViewTransformer: FSPagerViewTransformer {

    open override func proposedInteritemSpacing() -> CGFloat {

        guard let _ = self.pagerView else {
            return 0
        }
        if self.type == .linear {
            return -8
        } else {
            return super.proposedInteritemSpacing()
        }
    }
}
