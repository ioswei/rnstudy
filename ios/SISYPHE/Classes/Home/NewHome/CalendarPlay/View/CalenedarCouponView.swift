//
//  CalenedarCouponView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CalenedarCouponView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        
        self.addSubview(self.bgView)
        self.bgView.addSubviews([self.discountbgView,
                                 self.rightContentView])
        
        self.bgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        self.discountbgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(82)
        }
        
        self.rightContentView.snp.makeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(18)
            make.right.equalTo(-40)
            make.top.bottom.equalToSuperview()
        }
    }
    
    var couponActivityModel: ApplyCouponResponseDTOSModel = ApplyCouponResponseDTOSModel() {
        didSet {
            self.handlyModel()
        }
    }
    
    func handlyModel() {
//        let tempModel = couponActivityModel.couponImgTemplate
    
//        self.taggingDateLable.textColor = UIColor.init(hexString: tempModel.receiveDateFontColor)
//        self.taggingTitleLable.textColor =  UIColor.init(hexString: tempModel.displayNameFontColor)
//        self.discountLable.textColor = UIColor.init(hexString: tempModel.discountValueFontColor)
        
        self.taggingDateLable.textColor = .x7A7A7A
        self.taggingTitleLable.textColor = UIColor.adapterColor("#2C2F2D")
        self.discountLable.textColor = .x046626
        
        self.bgView.image = R.image.calendar_coupon_bg()

        self.taggingTitleLable.text = self.couponActivityModel.visibleName
        self.taggingDateLable.text = self.couponActivityModel.validityTime
        
        if self.couponActivityModel.visibleName.count > 10 {
            self.taggingTitleLable.snp.remakeConstraints { make in
                make.bottom.equalTo(rightContentView.snp.centerY).offset(4)
                make.left.equalToSuperview()
                make.right.equalTo(0)
            }
        } else {
            self.taggingTitleLable.snp.remakeConstraints { make in
                make.bottom.equalTo(rightContentView.snp.centerY).offset(-2)
                make.left.equalToSuperview()
                make.right.equalTo(0)
            }
        }

        
        let typePur = self.couponActivityModel.couponType
        if typePur == .NORMAL_DISCOUNT || typePur == .FULL_QUANTITY_DISCOUNT || typePur == .FIXED_QUANTITY_DISCOUNT {//普通折扣券 [xx]折
            let disCountStr = "\(couponActivityModel.discount)折"
            let attText = NSMutableAttributedString.init(string: disCountStr)
            attText.addAttribute(.font, value: UIFont.xbarlowBoldItalic(32), range: NSRange.init(location: 0, length: couponActivityModel.discount.count))
            attText.addAttribute(.font, value: UIFont.xSemibold(10), range: NSRange.init(location: couponActivityModel.discount.count, length: 1))
    //        attText.addAttribute(.baselineOffset, value: 0, range: NSRange.init(location: 0, length: 1))
            self.discountLable.attributedText = attText
        } else if typePur == .FULL_PRICE_MINUS_CASH || typePur == .CASH_VOUCHER { //¥[xxx]
            let disCountStr = "¥\(couponActivityModel.discount)"
            let attText = NSMutableAttributedString.init(string: disCountStr)
            attText.addAttribute(.font, value: UIFont.xbarlowBoldItalic(14), range: NSRange.init(location: 0, length: 1))
            var font = UIFont.xbarlowBoldItalic(32)
            if couponActivityModel.discount.count >= 5 {
                font = UIFont.xbarlowBoldItalic(24)
            }
            
            attText.addAttribute(.font, value: font, range: NSRange.init(location: 1, length: couponActivityModel.discount.count))
    //        attText.addAttribute(.baselineOffset, value: 0, range: NSRange.init(location: 0, length: 1))
            self.discountLable.attributedText = attText
        } else { //免费
            self.discountLable.text = "免费"
            self.discountLable.font = .xSemibold(20)
        }

    }
    
    lazy var bgView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.image = R.image.goodsDetail_vouchers()
        return view
    }()
    
    lazy var discountbgView: UIView = {
        let view = UIImageView()
        view.backgroundColor = .clear
        view.addSubview(self.discountLable)
        self.discountLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(0)
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        return view
    }()
    
    lazy var discountLable: UILabel = {
        let view = UILabel()
        view.font = .xbarlowBoldItalic(32)
        view.textAlignment = .center
        view.textColor = .x046626
        view.lineBreakMode = .byTruncatingTail
        view.minimumScaleFactor = 0.6
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var rightContentView = UIView().then { view in
        view.addSubview(taggingTitleLable)
        view.addSubview(taggingDateLable)
        self.taggingTitleLable.snp.makeConstraints { make in
            make.bottom.equalTo(view.snp.centerY).offset(4)
            make.left.equalToSuperview()
            make.right.equalTo(0)
        }
        self.taggingDateLable.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(2)
            make.right.equalTo(0)
        }
    }
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(8)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 2
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var taggingTitleLable: UILabel = {
        let view = UILabel()
        view.font = .xSemibold(12)
        view.textAlignment = .left
        view.textColor = UIColor.adapterColor("#2C2F2D")
        view.numberOfLines = 2
        view.text = "满200元可用"
        view.lineBreakMode = .byTruncatingTail
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    
}
