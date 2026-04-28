//
//  MyOrderOfflineOrderCodeView.swift
//  SISYPHE
//
//  Created by blank on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit


/// 订单编码
class MyOrderOfflineOrderCodeView: QModalView {
    private let codeWidth = 226.0
    private let codeHeight = 92.0
    var code = "" {
        didSet {
            self.codeLabel.text = code
            self.codeImageView.image = UIImage.generateBarCode(messgae: code, width: codeWidth, height: codeHeight)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.3)
        backViewHeight = 401

        backView.addSubview(titleCodeLabel)
        backView.addSubview(codeImageView)
        backView.addSubview(codeLabel)
        backView.addSubview(copyButton)
        backView.addSubview(characterLabel)
        backView.addSubview(explainLabel)

        setUpUI()
    }

    private func setUpUI() {
        titleCodeLabel.snp.makeConstraints { make in
            make.top.equalTo(self.backView).offset(24)
            make.centerX.equalTo(self.backView)
        }
        codeImageView.snp.makeConstraints { make in
            make.top.equalTo(self.titleCodeLabel.snp.bottom).offset(36)
            make.centerX.equalTo(self.backView)
            make.size.equalTo(CGSize(width: codeWidth, height: codeHeight))
        }
        codeLabel.snp.makeConstraints { make in
            make.top.equalTo(self.codeImageView.snp.bottom).offset(8)
            make.centerX.equalTo(self.backView)
        }
        copyButton.snp.makeConstraints { make in
            make.top.equalTo(self.codeLabel.snp.bottom).offset(36)
            make.centerX.equalTo(self.backView)
            make.size.equalTo(CGSize(width: 80, height: 32))
        }
        characterLabel.snp.makeConstraints { make in
            make.top.equalTo(self.copyButton.snp.bottom).offset(43)
            make.left.equalTo(self.backView).offset(45)
        }
        explainLabel.snp.makeConstraints { make in
            make.top.equalTo(self.characterLabel.snp.top)
            make.left.equalTo(self.characterLabel.snp.right).offset(2)
            make.right.equalTo(self.backView.snp.right).offset(-50)
        }
    }

    private lazy var titleCodeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xMedium(18)
        label.text = "订单编码"
    }

    private lazy var codeImageView = UIImageView().then { _ in
    }

    private lazy var codeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
        label.text = ""
    }

    private lazy var copyButton = UIButton().then { button in
        button.setTitle("复制", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.layer.cornerRadius = 4
        button.layer.borderColor = UIColor(red: 0.02, green: 0.40, blue: 0.15, alpha: 1.00).cgColor
        button.layer.borderWidth = 1
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if !self.code.isEmpty {
                UIPasteboard.general.string = self.code
                QToast(message: "已复制")
            }
        }).disposed(by: self.rx.disposeBag)
    }

    private lazy var characterLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.text = "*"
    }

    lazy var explainLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.text = ""
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }
}
