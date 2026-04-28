//
//  SKUGiftServiceCell.swift
//  SISYPHE
//
//  Created by awl on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit


class SKUGiftServiceCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.clipsToBounds = true
        self.contentView.addSubviews([containerImageView])
        containerImageView.addSubviews([titleLabel, giftBtn, unGiftBtn])
        
        containerImageView.snp.makeConstraints { make in
            make.top.equalTo(10)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(106)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(10)
        }
        
        giftBtn.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(18 + 10)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
        }
        
        unGiftBtn.snp.makeConstraints { make in
            make.left.right.height.equalTo(giftBtn)
            make.top.equalTo(giftBtn.snp.bottom).offset(1)
        }
        self.giftBtnClick(giftBtn)
        
    }
    
    lazy var containerImageView = UIImageView(image: R.image.ic_giftService_bg()).then { imageView in
        imageView.cornerRadius = 4.0
        imageView.isUserInteractionEnabled = true
    }

    lazy var titleLabel: UILabel = UILabel().then { lable in
        lable.font = .xSemibold(13)
        lable.textColor = .black
        lable.textAlignment = .left
        lable.text = "赠送给好友"
    }
    
    lazy var giftBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.ic_giftService_btn_nomal(), for: .normal)
        btn.setImage(R.image.ic_giftService_btn_select(), for: .selected)
        btn.setTitle("填写祝福语，给好友赠送电子祝福卡", for: .normal)
        btn.setTitleColor(UIColor.x7A7A7A, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.contentHorizontalAlignment = .left
        btn.imageEdgeInsets = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
        btn.titleEdgeInsets = UIEdgeInsets(top: 0, left: 25, bottom: 0, right: 0)
        btn.addTarget(self, action: #selector(giftBtnClick(_:)), for: .touchUpInside)
        btn.tag = 0
    }
    
    lazy var unGiftBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.ic_giftService_btn_nomal(), for: .normal)
        btn.setImage(R.image.ic_giftService_btn_select(), for: .selected)
        btn.setTitle("不用祝福语，直接购买", for: .normal)
        btn.setTitleColor(UIColor.x7A7A7A, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.contentHorizontalAlignment = .left
        btn.imageEdgeInsets = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
        btn.titleEdgeInsets = UIEdgeInsets(top: 0, left: 25, bottom: 0, right: 0)
        btn.addTarget(self, action: #selector(giftBtnClick(_:)), for: .touchUpInside)
        btn.tag = 1
    }
    
    @objc func giftBtnClick(_ btn: UIButton) {
        if btn.tag == 0 {
            giftBtn.isSelected = true
            unGiftBtn.isSelected = false
        } else {
            giftBtn.isSelected = false
            unGiftBtn.isSelected = true
        }
        
    }
    
}
