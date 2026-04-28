//
//  SImagePickerToolBar.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit

class SImagePickerToolBar: UIView {
    static let height = QHeightBottom + 49

    private let blurView = UIVisualEffectView(effect: UIBlurEffect(style: .extraLight))

    let previewButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.xBlack(0.6), for: .disabled)
        button.setTitleColor(.black, for: .normal)
        button.setTitle("    预览    ", for: .normal)
        button.isEnabled = false
    }

    let sendButton = UIButton().then { button in
        button.cornerRadius = 2
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(UIColor(white: 1, alpha: 0.4), for: .disabled)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x046626.withAlphaComponent(0.4), for: .disabled)
        button.si.backgroundColor(.x046626, for: .normal)
        button.setTitle("    发送    ", for: .normal)
        button.isEnabled = false
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.addSubview(self.blurView)
        self.blurView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.addSubviews([self.previewButton, self.sendButton])
        self.previewButton.snp.makeConstraints { maker in
            maker.leading.top.equalToSuperview()
            maker.height.equalTo(46)
        }
        self.sendButton.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(8)
            maker.height.equalTo(30)
            maker.trailing.equalToSuperview().offset(-16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
