//
//  PrivacyProtocolFooterView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then
import TTTAttributedLabel

class PrivacyProtocolFooterView: UIView {
    
    static let frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 112 + QHeightBottom)
    
    lazy var protocolLabel = TTTAttributedLabel(frame: .zero).then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .center
        label.linkAttributes = [NSAttributedString.Key.foregroundColor: UIColor(hex: 0xD7A462) as Any]
        label.activeLinkAttributes = [NSAttributedString.Key.foregroundColor: UIColor(hex: 0xD7A462) as Any]
        label.text = "了解详细信息，可点击《西西弗APP隐私政策》查看"
        label.addLink(to: URL(string: "protocol://")!, with: NSRange(location: 10, length: 12))
        label.delegate = self
    }
    
    var protocolClosure: Function?
    
    override init(frame: CGRect) {
        super.init(frame: Self.frame)
        self.backgroundColor = .clear
        self.addSubview(self.protocolLabel)
        self.protocolLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(6)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension PrivacyProtocolFooterView: TTTAttributedLabelDelegate {
    
    func attributedLabel(_ label: TTTAttributedLabel!, didSelectLinkWith url: URL!) {
        if url.absoluteString == "protocol://" {
            self.protocolClosure?()
        }
    }
}
