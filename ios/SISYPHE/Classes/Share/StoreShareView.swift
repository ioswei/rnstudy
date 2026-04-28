//
//  StoreShareView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/23.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then


class StoreShareView: UIView {

    static let height = 498.fit

    let background = UIImageView()
    let logo = UIImageView(image: R.image.ic_share_logo())
    let qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    let nameLabel = UILabel().then { label in
        label.font = .xRegular(9.fit)
        label.textColor = .xBlack(0.65)
        label.text = "西西弗APP"
    }
    let addressLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.numberOfLines = 0
    }
    let addressIcon = UIImageView(image: R.image.store_share_lcation_icon())
    let storeLabel = UILabel().then { label in
        label.font = .xMedium(20)
        label.textColor = .black
    }
    
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.background)
        self.background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.background.addSubviews([self.logo, self.qrCodeImageView, self.nameLabel,
                                     self.addressLabel, self.addressIcon, self.storeLabel])
        self.logo.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20.fit)
            make.bottom.equalToSuperview().offset(-28.fit)
            make.size.equalTo(CGSize(width: 79, height: 45).fit)
        }
        self.qrCodeImageView.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-20.fit)
            make.bottom.equalToSuperview().offset(-34.fit)
            make.width.height.equalTo(48.fit)
        }
        self.nameLabel.snp.makeConstraints { make in
            make.centerX.equalTo(self.qrCodeImageView)
            make.top.equalTo(self.qrCodeImageView.snp.bottom).offset(2.fit)
        }
        self.addressLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20.fit + 10 + 7)
            make.bottom.equalTo(self.logo.snp.top).offset(-32.fit)
            make.trailing.equalToSuperview().offset(-116.fit)
        }
        self.addressIcon.snp.makeConstraints { make in
            make.left.equalTo(20.fit)
            make.top.equalTo(self.addressLabel).offset(2.fit)
        }
        self.storeLabel.snp.makeConstraints { make in
            make.left.equalTo(20.fit)
            make.bottom.equalTo(self.addressIcon.snp.top).offset(-10.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            guard let model = shareModel else { return }
            switch model.stationType {
            case .red:
                self.background.si.setOSSImage("store_share_red")
            case .black:
                self.background.si.setOSSImage("store_share_black")
            default:
                self.background.si.setOSSImage("store_share_green")
            }
            self.addressLabel.text = model.storeAddress
            self.addressLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            self.storeLabel.text = model.storeName
            let shareUrl = (model.shareUrl ?? "").removingPercentEncoding ?? ""
            self.qrCodeImageView.image = UIImage.createClearQRCodeImage(text: shareUrl)
        }
    }
}
