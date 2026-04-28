//
//  PaddingLabel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/3.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class PaddingLabel: UILabel {
    var textInsets: UIEdgeInsets = .zero

    override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: textInsets))
    }

    override func textRect(forBounds bounds: CGRect, limitedToNumberOfLines numberOfLines: Int) -> CGRect {
        let insets = textInsets
        var rect = super.textRect(forBounds: bounds.inset(by: insets),
                                  limitedToNumberOfLines: numberOfLines)

        rect.origin.x -= insets.left
        rect.origin.y -= insets.top
        rect.size.width += (insets.left + insets.right)
        rect.size.height += (insets.top + insets.bottom)
        return rect
    }

    class func paddingLabel(_ font: UIFont, textColor: UIColor, text: String) -> PaddingLabel {
        let label = PaddingLabel()
        label.font = font
        label.textColor = textColor
        label.text = text
        return label
    }
}
