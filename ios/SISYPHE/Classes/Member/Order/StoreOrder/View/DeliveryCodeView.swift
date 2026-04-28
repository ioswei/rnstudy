//
//  DeliveryCodeView.swift
//  SISYPHE
//
//  Created by Link on 2023/7/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then


class DeliveryCodeView: UIView {

    lazy var qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    lazy var codeImageView = UIImageView()
    
    lazy var completeView = UIView().then { view in
        view.backgroundColor = .adapterColor("#EDF2EF", 0.94)
        let imageView = UIImageView()
        imageView.image = R.image.order_deliver()
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.left.equalTo(30)
            make.width.height.equalTo(68)
            make.top.equalTo(33)
        }
        view.isHidden = true
    }
 
    lazy var codeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10.fit), title: "", fontColor: .x7A7A7A)
    }
    lazy var codeTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10.fit), title: "提货码", fontColor: .x7A7A7A)
    }
    
    var isCompleted: Bool = false {
        didSet {
            completeView.isHidden = !isCompleted
        }
    }
    
    var codeString = "" {
        didSet {
            codeLabel.text = codeString
            qrCodeImageView.image = UIImage.createQRCodeImage(codeString, image: nil)
            codeImageView.image = UIImage.generateBarcodeImage(content: codeString, size: CGSize(width: 124, height: 24))
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        addSubviews([qrCodeImageView, codeImageView, completeView, codeLabel, codeTitleLabel])
        qrCodeImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
            make.width.height.equalTo(124.fit)
        }
        
        codeImageView.snp.makeConstraints { make in
            make.top.equalTo(qrCodeImageView.snp.bottom).offset(8)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 124, height: 24).fit)
        }
        
        completeView.snp.makeConstraints { make in
            make.top.left.right.equalTo(qrCodeImageView)
            make.bottom.equalTo(codeImageView)
        }
        
        codeLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(codeImageView.snp.bottom).offset(2)
            make.height.equalTo(16)
        }
        
        codeTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(codeLabel.snp.bottom).offset(-2)
            make.height.equalTo(16)
            make.bottom.equalToSuperview()
        }
    }
    
}
