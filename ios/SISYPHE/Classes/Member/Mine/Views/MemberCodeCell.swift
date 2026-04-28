//
//  MemberCodeCell.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/27.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import SnapKit
import SwifterSwift
import Then
import UIKit


class MemberCodeCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([
            avatarBackground, qrCodeImageView, barImageView, codeLabel,
            tipLabel, logoView, avatarImageView,
            refreshButton, warnIcon, degreeButton,
            nodataIMG,
        ])
        self.makeConstraints()
        bindModel()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
    }
    
    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        self.refreshButton.si.imagePosition(at: .left, space: 3)
        self.degreeButton.si.imagePosition(at: .left, space: 3)
    }
    
    var actionBlock: Function?
    
    var model = QRCodeInfoModel() {
        didSet {
            
            if model.userCode.count > 0 {
                nodataIMG.isHidden = true
                codeLabel.isHidden = false
                degreeButton.isHidden = false
                
                if model.rightsPackagesName.count == 0 {
                    degreeButton.isHidden = true
                }
                
                ///二维码
                if let qrImage = model.userQrImage {
                    qrCodeImageView.image = qrImage
                } else {
                    DispatchQueue.global().async {
                        let userQrImage = UIImage.createClearQRCodeImage(text: self.model.userCode, color: .black, scale: 30)
                        DispatchQueue.main.async {
                            self.qrCodeImageView.image = userQrImage
                        }
                    }
                }
                
                ///条形码
                if let barImage = model.userBarImage {
                    barImageView.image = barImage
                } else {
                    DispatchQueue.global().async {
                        let userBarImage = UIImage.generateBarCode(messgae: self.model.userCode, width: 264, height: 62)
                        DispatchQueue.main.async {
                            self.barImageView.image = userBarImage
                        }
                    }
                }
                
                degreeButton.setTitle(model.rightsPackagesName, for: .normal)
                //西西弗会员-1 西西弗书友-2 员工-3
                if model.type == 1 {
                    degreeButton.borderColor = .xD7A462
                    degreeButton.setTitleColor(.xD7A462, for: .normal)
                    degreeButton.backgroundColor = UIColor.adapterColor("#FFFBF5")
                    degreeButton.setImage(R.image.memberCode_member(), for: .normal)
                } else if model.type == 2 {
                    degreeButton.borderColor = .x046626
                    degreeButton.setTitleColor(.x046626, for: .normal)
                    degreeButton.backgroundColor = UIColor.adapterColor("#EDF3EF")
                    degreeButton.setImage(R.image.memberCode_friend(), for: .normal)
                    
                } else if model.type == 3 {
                    degreeButton.borderColor = .x046626
                    degreeButton.setTitleColor(.x046626, for: .normal)
                    degreeButton.backgroundColor = UIColor.adapterColor("#EDF3EF")
                    degreeButton.setImage(R.image.memberCode_staff(), for: .normal)
                }
                
                let attributes = [NSAttributedString.Key.kern: NSNumber(value: 4)]
                let attributedCode = NSAttributedString(string: model.userCode, attributes: attributes)
                codeLabel.attributedText = attributedCode
                
            } else {
                nodataIMG.isHidden = false
                nodataLabel.isHidden = false
                codeLabel.isHidden = true
                degreeButton.isHidden = true
            }
            
        }
    }
    
    func bindModel() {
        refreshButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.actionBlock?()
            }).disposed(by: self.rx.disposeBag)
    }
    
    func makeConstraints() {
        avatarBackground.snp.makeConstraints { (make) in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
        }
        
        avatarImageView.snp.makeConstraints { make in
            make.width.height.equalTo(66)
            make.centerX.equalToSuperview()
            make.top.equalTo(12)
        }
        
        degreeButton.snp.makeConstraints { make in
            make.height.equalTo(20)
            make.width.equalTo(95)
            make.top.equalTo(avatarImageView.snp.bottom).offset(12)
            make.centerX.equalToSuperview()
        }
        
        qrCodeImageView.snp.makeConstraints { (make) in
            make.top.equalTo(degreeButton.snp.bottom).offset(13.5)
            make.width.height.equalTo(180)
            make.centerX.equalToSuperview()
        }
        nodataIMG.snp.makeConstraints { make in
            make.edges.equalTo(qrCodeImageView)
        }
        self.barImageView.snp.makeConstraints { make in
            make.top.equalTo(self.qrCodeImageView.snp.bottom).offset(15)
            make.size.equalTo(CGSize(width: 264, height: 62))
            make.centerX.equalToSuperview()
        }
        codeLabel.snp.makeConstraints { (make) in
            make.top.equalTo(barImageView.snp.bottom).offset(7.5)
            make.centerX.equalToSuperview()
        }
        refreshButton.snp.makeConstraints { make in
            make.width.equalTo(80)
            make.height.equalTo(30)
            make.top.equalTo(barImageView.snp.bottom).offset(36)
            make.centerX.equalToSuperview()
        }
        
        tipLabel.snp.makeConstraints { (make) in
            make.bottom.equalTo(-12)
            make.centerX.equalToSuperview().offset(8)
        }
        warnIcon.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.centerY.equalTo(tipLabel)
            make.right.equalTo(tipLabel.snp.left).offset(-4)
        }
        
        logoView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.bottom.equalTo(tipLabel.snp.top).offset(-12)
        }
    }
    
    let qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
    }
    let barImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    let codeLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.textAlignment = .center
        label.isHidden = true
    }
    
    let tipLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor.adapterColor("#BBBBBB")
        label.textAlignment = .center
        label.text = "在线下门店消费时，出示二维码，可获取积分"
    }
    //权益按钮
    lazy var degreeButton = UIButton().then { (button) in
        button.cornerRadius = 10
        button.borderColor = .x046626
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("西西弗书友", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.backgroundColor = UIColor.adapterColor("#EDF3EF")
        button.setImage(R.image.memberCode_friend(), for: .normal)
        button.isUserInteractionEnabled = false
        button.isHidden = true
    }
    
    lazy var refreshButton = UIButton().then { (btn) in
        btn.setImage(R.image.memberCode_refresh(), for: .normal)
        btn.setTitleColor(.x7A7A7A, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.setTitle("点击刷新", for: .normal)
        
    }
    
    let logoView = UIImageView(image: R.image.ic_s_logo())
    
    lazy var nodataIMG = UIImageView(image: R.image.memberCode_nodata()).then { imageView in
        imageView.addSubview(self.nodataLabel)
        self.nodataLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-60)
            make.centerX.equalToSuperview()
        }
    }
    lazy var nodataLabel = UILabel.label(.xRegular(12), textColor: .xC1C1C1, text: "二维码请求失败").then {
        label in
        label.isHidden = true
    }
    
    let avatarBackground = UIImageView(image: R.image.bg_pop_vip()).then { imageView in
        imageView.contentMode = .scaleToFill
    }
    
    let warnIcon = UIImageView.init(image: R.image.ic_order_warn_gray())
    
    let avatarImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 33
        imageView.contentMode = .scaleAspectFill
        imageView.si.addHeaderBorder()
        let gender = SiSYPHEAuth.userModel?.accountResponse?.gender
        let placeholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
        imageView.si.loadImagePath(path: SiSYPHEAuth.userModel?.avatarUrl, placeholder: placeholder)
    }
}
