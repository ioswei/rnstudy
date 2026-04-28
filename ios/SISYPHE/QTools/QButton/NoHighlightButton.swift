//
//  NoHighlightButton.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/3/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class NoHighlightButton: UIButton {

    override var isHighlighted: Bool {
        get {
            return false
        }
        set {
            super.isHighlighted = false
        }
    }
}
