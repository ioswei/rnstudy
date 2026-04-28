//
//  AnswerButton.swift
//  SISYPHE
//
//  Created by Link on 2021/9/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class AnswerButton: UIButton {
    var choseIcon: UIImageView?

    override var isSelected: Bool {
        didSet {
            if isSelected {
                choseIcon?.image = R.image.applyComfirm_header_question_sel()
            } else {
                choseIcon?.image = R.image.applyComfirm_header_question_nor()
            }
        }
    }

    override var isHighlighted: Bool {
        set {
        }
        get {
            return false
        }
    }
}
