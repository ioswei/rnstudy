//
//  CalenedarMixCouponView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  混合

import UIKit


class CalenedarMixCouponView: CalenedarCouponView {

    lazy var rightIntegralView = UIView().then { view in
        view.addSubview(self.integralImageView)
        view.addSubview(self.integralLabel)
        self.integralImageView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.width.height.equalTo(40)
            make.centerY.equalToSuperview()
        }
        self.integralLabel.snp.makeConstraints { make in
            make.left.equalTo(integralImageView.snp.right).offset(8)
            make.centerY.equalTo(integralImageView)
            make.right.equalToSuperview()
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.bgView.addSubviews([self.rightIntegralView])

        self.rightIntegralView.snp.remakeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(18)
            make.right.equalToSuperview()
            make.top.bottom.equalToSuperview()
        }
        
        
    }
    
    lazy var integralImageView = UIImageView(image: R.image.icon())
    
    lazy var integralLabel = UILabel.label(.xSemibold(12), textColor: UIColor.adapterColor("#2C2F2D"), text: "西西弗积分")
    
    var model = NCCouponModel() {
        didSet {
            if model.rewardType == .integral {
                self.rightIntegralView.isHidden = false
                self.rightContentView.isHidden = true
                if model.rewardImgUrl.count > 0 {
                    integralImageView.kf.setImage(with: URL(string: model.rewardImgUrl)) { [weak self] result in
                        guard let self = self else { return }

                        switch result {
                        case let .success(imageResult):
                            integralImageView.image = imageResult.image
                            
                        default:
                            break
                        }

                    }
                } else {
                    integralImageView.image = R.image.calendar_coupon_integal()
                }
                
                integralLabel.text = model.prizeTitle
                self.bgView.image = R.image.calendar_coupon_bg()
                
                let disCountStr = "+\(model.integralPrizeRespDTO.integral)"
                
                var font = UIFont.xbarlowBoldItalic(32)
                if disCountStr.count >= 6 {
                   font = UIFont.xbarlowBoldItalic(24)
                }
                self.discountLable.font = font
                
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.font, value: UIFont.xbarlowBoldItalic(18), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                
                
            } else {
                self.rightIntegralView.isHidden = true
                self.rightContentView.isHidden = false
                self.couponActivityModel = model.applyCouponResponseDTOS.first ?? ApplyCouponResponseDTOSModel()
            }
        }
    }
    
}
