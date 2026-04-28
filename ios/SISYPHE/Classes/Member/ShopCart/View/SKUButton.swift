//
//  SKUButton.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class SKUButton: UIButton {

    enum SKUState {
        case normal
        case disable
    }

    private static let arrowWidth: CGFloat = 18

    let arrow = UIImageView().then { imageView in
        let image = EFIconFontSisypheTool.arrowDown(color: UIColor(hex: 0x7a7a7a)!, size: 10)
        imageView.contentMode = .center
        imageView.image = image
    }

    let skuLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        label.lineBreakMode = .byTruncatingTail
    }

    var skuState = SKUState.normal {
        didSet {
            if self.skuState == .normal {
                self.isUserInteractionEnabled = true
                self.arrow.isHidden = false
                self.skuLabel.snp.updateConstraints { maker in
                    maker.trailing.equalTo(-20)
                }
            } else {
                self.isUserInteractionEnabled = false
                self.arrow.isHidden = true
                self.skuLabel.snp.updateConstraints { maker in
                    maker.trailing.equalTo(-8)
                }
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xF0F0F0
        self.si.viewRadius(2)
        self.addSubviews([self.skuLabel, self.arrow])
        self.arrow.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-2)
            maker.width.equalTo(18)
        }
        self.skuLabel.snp.makeConstraints { maker in
            maker.leading.equalTo(8)
            maker.centerY.equalToSuperview()
            maker.trailing.equalTo(-20)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func setTitle(_ title: String?, for state: UIControl.State) {
        self.skuLabel.text = title
    }

    class func buttonWidth(_ title: String, skuState: SKUState, available: Bool) -> CGFloat {
        if title.isEmpty { return 0 }
        let titleWidth = title.si.widthForComment(font: .xLight(12))
        var tempAttributewidth = QWidthScreen-252
        if !available {
            tempAttributewidth = QWidthScreen - 152 - 32 - 40
        }
        return 8 + min(titleWidth, tempAttributewidth-8-(skuState == .normal ? 20 : 8)-8) + (skuState == .normal ? 20 : 8)
    }
}
