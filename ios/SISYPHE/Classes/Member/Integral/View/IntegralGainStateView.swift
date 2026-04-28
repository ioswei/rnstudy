//
//  IntegralGainStateView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class IntegralGainStateView: UIView {

    let alreadyButton = NoHighlightButton().then { button in
        button.titleLabel?.font = .font_label_02_400()
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.setTitle("已生效", for: .normal)
        button.isSelected = true
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 6)
    }

    let waitingButton = NoHighlightButton().then { button in
        button.titleLabel?.font = .font_label_02_400()
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.setTitle("待生效", for: .normal)
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 6)
    }
    
    var stateChangeClosure: ((IntegralGainStatus) -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xFAFAFA
        let subviews = [self.waitingButton, self.alreadyButton]
        self.addSubviews(subviews)
        self.waitingButton.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(alreadyButton.snp.right).offset(SpacingMacro.spacing_xl)
        }
        self.alreadyButton.snp.makeConstraints { maker in
            maker.width.top.bottom.equalTo(self.waitingButton)
            maker.left.equalToSuperview().offset(SpacingMacro.spacing_m)
        }
        subviews.forEach({ $0.addTarget(self, action: #selector(stateChangeAction(_:)), for: .touchUpInside) })
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc private func stateChangeAction(_ sender: UIButton) {
        if sender.isSelected { return }
        sender.isSelected = true
        if sender == self.alreadyButton {
            self.stateChangeClosure?(.already)
            self.waitingButton.isSelected = false
        } else {
            self.stateChangeClosure?(.waiting)
            self.alreadyButton.isSelected = false
        }
    }

}
