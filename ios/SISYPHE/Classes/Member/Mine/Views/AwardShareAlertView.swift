//
//  AwardShareAlertView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
import SnapKit


/// 关注状态
public enum AwardShareAlertType: Int, HandyJSONEnum {
    /// 获得了勋章
    case get = 0
    /// 分享成功，获得了勋章
    case shareSuccessGet = 1
    /// 未获得勋章
    case notGet = 2
}

class AwardShareAlertView: UIView {

    lazy var contentBackIMG = UIImageView(ossImageName: "award_alert_bg").then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    
    lazy var bgIMG = UIImageView(ossImageName: "award_alert_blue_bg").then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    
    lazy var titleLabel = UILabel.label(.xMedium(20), textColor: .adapterColor("#FEE2BE"), text: "").then {
        $0.textAlignment = .center
    }
    lazy var subTitleLabel = UILabel.label(.xRegular(14), textColor: .adapterColor("#FEE2BE"), text: "").then {
        $0.textAlignment = .center
        $0.alpha = 0.8
    }
    
    lazy var awardIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    
    lazy var awardNameLabel = UILabel.label(.sBold(28), textColor: .adapterColor("#FEE2BE"), text: "").then {
        $0.textAlignment = .center
    }
    lazy var awardRemarkLabel = UILabel.label(.sBold(14), textColor: .adapterColor("#FEE2BE"), text: "").then {
        $0.textAlignment = .center
    }
    
    lazy var getTimeLabel = UILabel.label(.xRegular(14), textColor: .adapterColor("#FEE2BE"), text: "")
    lazy var leftImageView = UIImageView(image: R.image.award_time_left())
    lazy var rightImageView = UIImageView(image: R.image.award_time_right())
    
    lazy var notGetPromtLabel = UILabel.label(.xRegular(14), textColor: .white, text: "").then {
        $0.alpha = 0.6
    }
    
    lazy var pathLabel = UILabel.label(.xRegular(12), textColor: UIColor.white, text: "可在「我的-我的勋章」中查看").then {
        $0.alpha = 0.45
        $0.textAlignment = .center
    }

    private lazy var closeButton = UIButton().then { (button) in
        button.setImage(R.image.shareClose(), for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }

    private lazy var confirmButton = UIButton().then { (button) in
        button.setTitleColor(UIColor.adapterColor("#0F1017"), for: .normal)
        button.titleLabel?.font = UIFont.xMedium(16)
        button.setTitle("分享勋章", for: .normal)
        button.addTarget(self, action: #selector(confirm), for: .touchUpInside)
        button.cornerRadius = 24.0
    }
    
    func config(model: AwardDetailModel) {
        
        // 非30周年勋章，隐藏标题和副标题
        titleLabel.isHidden = !model.is30Year()
        subTitleLabel.isHidden = !model.is30Year()
        
        if self.type == .get {
            titleLabel.text = "你是全国第 \(model.ranking) 位"
            titleLabel.font = .xRegular(14)
            titleLabel.alpha = 0.8
            subTitleLabel.text = "获得该勋章的西西弗书友"
            subTitleLabel.alpha = 0.8
        } else if self.type == .shareSuccessGet {
            titleLabel.text = "恭喜获得勋章"
            subTitleLabel.text = "你是全国第 \(model.ranking) 位获得该勋章的西西弗书友"
        } else {
            titleLabel.isHidden = true
            subTitleLabel.isHidden = true
            awardIMG.snp.remakeConstraints { make in
                make.top.equalTo(181.fit)
                make.width.height.equalTo(196.fit)
                make.centerX.equalToSuperview()
            }
            
            if !model.badgeCopywriting.isEmpty {
                self.notGetPromtLabel.text = model.badgeCopywriting
                confirmButton.snp.remakeConstraints { (make) in
                    make.top.equalTo(getTimeLabel.snp.bottom).offset(68)
                    make.height.equalTo(48)
                    make.width.equalTo(211)
                    make.centerX.equalToSuperview()
                }
            }
        }
        
        awardNameLabel.textColor = model.isBlue() ? .adapterColor("#CFF2FB") : .adapterColor("#FEE2BE")
        awardRemarkLabel.textColor = model.isBlue() ? .adapterColor("#CFF2FB") : .adapterColor("#FEE2BE")
        if model.isBlue() {
            contentBackIMG.isHidden = true
            bgIMG.isHidden = false
            leftImageView.image = R.image.blue_bage_left()
            rightImageView.image = R.image.blue_bage_right()
            self.notGetPromtLabel.isHidden = true
        } else {
            contentBackIMG.isHidden = false
            bgIMG.isHidden = true
            leftImageView.image = R.image.award_time_left()
            rightImageView.image = R.image.award_time_right()
            self.notGetPromtLabel.isHidden = false
        }
        awardNameLabel.text = model.badgeName
        awardRemarkLabel.text = model.badgeRemark

        getTimeLabel.alpha = 1
        if self.type == .notGet {
            getTimeLabel.alpha = 0.6
            getTimeLabel.text = "暂未获得"
            getTimeLabel.textColor = model.isBlue() ? .adapterColor("#CFF2FB") : .white

            leftImageView.snp.remakeConstraints { make in
                make.right.equalTo(getTimeLabel.snp.left).offset(-12)
                make.width.equalTo(33)
                make.height.equalTo(1)
                make.centerY.equalTo(getTimeLabel)
            }
            
            rightImageView.snp.remakeConstraints { make in
                make.left.equalTo(getTimeLabel.snp.right).offset(12)
                make.width.equalTo(33)
                make.height.equalTo(1)
                make.centerY.equalTo(getTimeLabel)
            }
            
            if model.isBlue() {
                confirmButton.setBackgroundImage( UIImage.init(named: "award_share_button_blue"), for: .normal)
                confirmButton.setTitleColor(UIColor.adapterColor("#0A3494"), for: .normal)
                confirmButton.setTitle("去参加活动", for: .normal)
            }  else {
                confirmButton.setTitleColor(UIColor.white, for: .normal)
                confirmButton.titleLabel?.font = UIFont.xMedium(16)
                confirmButton.setTitle("去领取", for: .normal)
                confirmButton.layer.borderColor = UIColor.white.cgColor
                confirmButton.layer.borderWidth = 1
            }
            
            awardIMG.si.loadImagePath(path: model.closeBadgeImage)
        } else {
            getTimeLabel.textColor = model.isBlue() ? .adapterColor("#CFF2FB") : .adapterColor("#FEE2BE")
            getTimeLabel.text = "\(model.createTime) 获得"
            awardIMG.si.loadImagePath(path: model.badgeImage)
            if model.isBlue() {
                confirmButton.setTitleColor(UIColor.adapterColor("#0A3494"), for: .normal)
                confirmButton.setBackgroundImage( UIImage.init(named: "award_share_button_blue"), for: .normal)
            } else {
                confirmButton.setTitleColor(UIColor.adapterColor("#0F1017"), for: .normal)
                confirmButton.setBackgroundImage( R.image.award_shareBtn_bg(), for: .normal)
            }
        }
    }


    private var confirmClosure: (() -> Void)?

    init(type: AwardShareAlertType = AwardShareAlertType.get, model: AwardDetailModel) {
        super.init(frame: CGRect.zero)
        self.type = type
        self.viewLayout()
        self.config(model: model)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = UIColor.adapterColor("#17120F")

        if self.type == .shareSuccessGet {
            self.addSubview(self.pathLabel)
            self.pathLabel.snp.makeConstraints { make in
                make.bottom.equalTo(-45)
                make.height.equalTo(18)
                make.centerX.equalToSuperview()
            }
        }
        
        addSubviews([contentBackIMG, bgIMG, closeButton, awardIMG, titleLabel, subTitleLabel, awardNameLabel, awardRemarkLabel, getTimeLabel, leftImageView, rightImageView, notGetPromtLabel, confirmButton])
        
        bgIMG.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        contentBackIMG.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.centerX.equalToSuperview()
            make.height.equalTo(482)
            make.width.equalTo(375)
        }
        
        closeButton.snp.makeConstraints { make in
            make.top.equalTo(56)
            make.right.equalTo(-16)
            make.width.height.equalTo(24)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(88)
            make.height.equalTo(20)
            make.centerX.equalToSuperview()
        }
        subTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.centerX.equalToSuperview()
        }
        
        awardIMG.snp.makeConstraints { make in
            make.top.equalTo(196.fit)
            make.width.height.equalTo(196.fit)
            make.centerX.equalToSuperview()
        }
        
        awardNameLabel.snp.makeConstraints { make in
            make.top.equalTo(awardIMG.snp.bottom).offset(24)
            make.height.equalTo(40.fit)
            make.centerX.equalToSuperview()
        }
        
        awardRemarkLabel.snp.makeConstraints { make in
            make.top.equalTo(awardNameLabel.snp.bottom).offset(8)
            make.height.equalTo(20.fit)
            make.centerX.equalToSuperview()
        }
        
        getTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(awardRemarkLabel.snp.bottom).offset(24)
            make.height.equalTo(20.fit)
            make.centerX.equalToSuperview()
        }
        
        leftImageView.snp.makeConstraints { make in
            make.right.equalTo(getTimeLabel.snp.left).offset(-4)
            make.width.equalTo(33)
            make.height.equalTo(1)
            make.centerY.equalTo(getTimeLabel)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(getTimeLabel.snp.right).offset(4)
            make.width.equalTo(33)
            make.height.equalTo(1)
            make.centerY.equalTo(getTimeLabel)
        }
        
        notGetPromtLabel.snp.makeConstraints { make in
            make.top.equalTo(getTimeLabel.snp.bottom).offset(8)
            make.height.equalTo(20.fit)
            make.centerX.equalToSuperview()
        }
        
        confirmButton.snp.makeConstraints { (make) in
            make.top.equalTo(getTimeLabel.snp.bottom).offset(40)
            make.height.equalTo(50)
            make.width.equalTo(214)
            make.centerX.equalToSuperview()
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.alpha = 0
        } completion: { (_) in
            self.removeFromSuperview()
        }
    }

    @objc func confirm() {
        self.dismiss()
        self.confirmClosure?()
    }
    
    var type = AwardShareAlertType.get
    
    func show(confirm: (() -> Void)? = nil) {
        guard let currentVC = self.si.getCurrentVC() else { return }
         
        self.confirmClosure = confirm
        currentVC.view.addSubview(self)

        self.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

        self.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2) {
            self.transform = .identity
        }
    }
}

