//
//  MyOrderOfflineDeliveryCodeCell.swift
//  SISYPHE
//
//  Created by blank on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


/// 提货码
class MyOrderOfflineDeliveryCodeView: QModalView {
    private let codeSize = CGSize(width: 160, height: 160)
    private let barCodeSize = CGSize(width: 146, height: 28)

    var code = "" {
        didSet {
            self.codeLabel.text = code
            self.codeImageView.image = UIImage.createQrCodeColor(codeSting: code, color: .black)
            self.barCodeImageView.image = UIImage.generateBarCode(messgae: code, width: barCodeSize.width, height: barCodeSize.height)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.4)
        backViewHeight = 398

        backView.addSubview(titleCodeLabel)
        backView.addSubview(codeImageView)
        backView.addSubview(barCodeImageView)
        backView.addSubview(codeLabel)
        backView.addSubview(explainLabel)

        setUpUI()
    }

    private func setUpUI() {
        titleCodeLabel.snp.makeConstraints { make in
            make.top.equalTo(self.backView).offset(24)
            make.centerX.equalTo(self.backView)
        }
        codeImageView.snp.makeConstraints { make in
            make.top.equalTo(self.titleCodeLabel.snp.bottom).offset(20)
            make.centerX.equalTo(self.backView)
            make.size.equalTo(codeSize)
        }
        barCodeImageView.snp.makeConstraints { make in
            make.top.equalTo(self.codeImageView.snp.bottom).offset(8)
            make.centerX.equalTo(self.codeImageView)
            make.size.equalTo(barCodeSize)
        }
        codeLabel.snp.makeConstraints { make in
            make.top.equalTo(self.barCodeImageView.snp.bottom).offset(2)
            make.centerX.equalTo(self.backView)
        }
        explainLabel.snp.makeConstraints { make in
            make.top.equalTo(self.codeLabel.snp.bottom).offset(4)
            make.left.equalTo(self.backView).offset(52)
            make.right.equalTo(self.backView).offset(-52)
        }
    }

    private lazy var titleCodeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xMedium(18)
        label.text = "提货码"
    }

    private lazy var codeImageView = UIImageView().then { _ in
    }

    private lazy var barCodeImageView = UIImageView().then { _ in
    }

    private lazy var codeLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.text = ""
    }

    lazy var explainLabel = UILabel().then { label in
        label.textColor = .adapterColor("#333333")
        label.font = .xRegular(12)
        label.text = " *请凭此提货码前往指定门店支付尾款并提货， \n提货码为订单取货凭证，请您妥善保管"
        label.numberOfLines = 0
        label.textAlignment = .center
    }
}
