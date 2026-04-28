//
//  QTwoBtnAlert.swift
//  SISYPHE
//
//  Created by 李西 on 2020/4/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import SnapKit
import SwifterSwift
import Then
import UIKit

class QTwoBtnAlert: UIView {
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(18)
        label.textColor = .x046626
        label.text = "提醒"
    }

    let contentLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
    }

    let contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 10
    }

    lazy var leftButton = UIButton().then { button in
        button.si.backgroundColor(.white, for: .normal)
        button.cornerRadius = 5
        button.borderColor = .xF0F0F0
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(16)
        button.setTitleColor(.x333333, for: .normal)
        button.setTitle("取消", for: .normal)
        button.addTarget(self, action: #selector(self.dismiss), for: .touchUpInside)
    }

    lazy var rightButton = UIButton().then { button in
        button.si.backgroundColor(.x046626, for: .normal)
        button.cornerRadius = 5
        button.titleLabel?.font = .xRegular(16)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确认", for: .normal)
        button.addTarget(self, action: #selector(self.rightButtonClicked), for: .touchUpInside)
    }
    
    var confirmClosure: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.45)
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 318, height: 167))
            make.center.equalToSuperview()
        }
        self.contentView.addSubviews([self.titleLabel, self.contentLabel, self.leftButton, self.rightButton])
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(24)
        }
        self.contentLabel.snp.makeConstraints { make in
            make.top.equalTo(self.titleLabel.snp.bottom).offset(18)
            make.centerX.equalTo(self.titleLabel)
        }
        self.leftButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-68)
            make.bottom.equalTo(-16)
            make.size.equalTo(CGSize(width: 96, height: 40))
        }
        self.rightButton.snp.makeConstraints { make in
            make.centerY.size.equalTo(self.leftButton)
            make.left.equalTo(self.leftButton.snp.right).offset(40)
        }
    }
    
    convenience init(content: String, confirmAction: Function? = nil) {
        self.init(frame: .zero)
        self.contentLabel.text = content
        self.confirmClosure = confirmAction
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func show() {
        guard let window = QMainWindow else { return }
        self.alpha = 0
        self.frame = window.bounds
        window.addSubview(self)
        UIView.animate(withDuration: 0.25) {
            self.alpha = 1
        }
    }
    
    @objc func rightButtonClicked() {
        self.confirmClosure?()
        self.dismiss()
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.25) {
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
}
