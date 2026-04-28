//
//  NewTotalRankDetailScrollView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import UIKit

class NewTotalRankDetailScrollView: UIScrollView {

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
    }
    
    func reload() {

    }
    
    /// 这是实现手势穿透的关键代码
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        return true
    }
}
