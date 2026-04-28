//
//  QButton.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/24.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment

import UIKit
import RxCocoa


class QButton: UIButton {
    var outInset = UIEdgeInsets(top: -20, left: -20, bottom: 20, right: 20)
    var area = CGRect.zero

    override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        if area == .zero {
            area = bounds
        }
        
        var clickArea = area
        clickArea.origin.x += outInset.left
        clickArea.origin.y += outInset.top
        clickArea.size.width -= outInset.left-outInset.right
        clickArea.size.height -= outInset.top-outInset.bottom
        return clickArea.contains(point)
    }
    
}

extension UIButton {
    func advanceBuyButton() -> UIButton {
        let button = UIButton()
        button.isUserInteractionEnabled = false
        button.setTitle("预售购买", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.setImage(EFIconFontSisypheTool.imageArrowRight(color: .x046626, size: 16), for: .normal)
        button.isHidden = true
        button.tag = 14596
        button.titleLabel?.font = .xRegular(12)
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .right
        return button
    }

    func displayAdvanceBuyButton(advanceSale: Int = 0, isOnSaleStatus: Bool) {
        if isOnSaleStatus { return }   // “即可开售“    不展示
        if advanceSale != 0 { return } // "预售可以加购" 不展示
        if let superView = self.superview {
            var advanceutton: UIButton?
            if let button = superView.viewWithTag(14596) as? UIButton {
                advanceutton = button
            }
            if advanceutton == nil {
                let advanceBuyButton = self.advanceBuyButton()
                advanceutton = advanceBuyButton
                superView.addSubview(advanceBuyButton)
                advanceBuyButton.snp.makeConstraints { make in
                    make.right.bottom.equalTo(self)
                    make.width.equalTo(100)
                }
                advanceBuyButton.si.imagePosition(at: .right, space: -1)
            }
            if isOnSaleStatus {
                advanceutton?.isHidden = !isOnSaleStatus
                self.isHidden = isOnSaleStatus
                advanceutton?.setTitle("即将开售", for: .normal)
                advanceutton?.setTitleColor(.xD7A462, for: .normal)
                advanceutton?.setImage(EFIconFontSisypheTool.imageArrowRight(color: .xD7A462, size: 16), for: .normal)
            } else {
                advanceutton?.isHidden = advanceSale == 0
                self.isHidden = advanceSale != 0
                advanceutton?.setTitle("预售购买", for: .normal)
                advanceutton?.setTitleColor(.x046626, for: .normal)
                advanceutton?.setImage(EFIconFontSisypheTool.imageArrowRight(color: .x046626, size: 16), for: .normal)
            }
        }
    }
}
