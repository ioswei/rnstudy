//
//  ElectronicTicketHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ElectronicTicketHeaderView: UIView {

    var model:OfflineOrderModel? {
        didSet {
            if let model = model {
                shopNameLabel.text = model.stationName
                codeLabel.text = model.orderCode
                self.codeImageView.image = UIImage.generateBarCode(messgae: model.orderCode, width: 210, height: 86)
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.addSubview(self.logoImageView)
        self.addSubview(self.codeImageView)
        self.addSubview(self.codeLabel)
        self.addSubview(self.shopNameLabel)

        setUpUI()
        
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    private func setUpUI() {
        self.logoImageView.snp.makeConstraints { make in
            make.top.equalTo(self).offset(64)
            make.centerX.equalTo(self)
        }
        self.codeImageView.snp.makeConstraints { make in
            make.top.equalTo(logoImageView.snp.bottom).offset(24)
            make.centerX.equalTo(self)
            make.size.equalTo(CGSize(width: 210, height: 86))
        }
        self.codeLabel.snp.makeConstraints { make in
            make.top.equalTo(codeImageView.snp.bottom).offset(5)
            make.centerX.equalTo(self)
        }
        self.shopNameLabel.snp.makeConstraints { make in
            make.top.equalTo(codeLabel.snp.bottom).offset(12)
            make.left.equalTo(self.snp.left).offset(24)
            make.right.equalTo(self.snp.right).offset(-24)
            make.bottom.equalTo(self.snp.bottom).offset(-30)
        }
    }
    
    private lazy var logoImageView = UIImageView().then { imageView in
        imageView.image = UIImage.init(named: "electronic_ticke_sisyphe")
    }
    
    private lazy var codeImageView = UIImageView().then { imageView in
        
    }
    
    private lazy var codeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .sBold14
        label.text = ""
    }

    private lazy var shopNameLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .sBold18
        label.text = ""
        label.textAlignment = .center
    }
}
