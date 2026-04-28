//
//  ChoseCouponBottomView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/14.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChoseCouponBottomView: UIView {
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(10), title: "温馨提示", fontColor: .x333333)
    }
    
    lazy var desLabel1 = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "1. 优惠券赠送后将从您的券包中移除", fontColor: .x999999)
    }
    
    lazy var desLabel2 = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "2. 好友超时未领取或在赠送记录中取消赠送，会返还至券包中", fontColor: .x999999)
    }
    
    lazy var confirmButton = UIButton().then { button in
        button.qk.setProperty(font: .xMedium(16), title: "请选择赠送的优惠券", fontColor: .white)
        button.setBackgroundImage(UIImage(color: UIColor.xC1C1C1, size: CGSize(width: 10, height: 10)), for: .disabled)
        button.setBackgroundImage(UIImage(color: UIColor.x046626, size: CGSize(width: 10, height: 10)), for: .normal)
        button.isEnabled = false
        button.cornerRadius = 4
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubviews([titleLabel, desLabel1, desLabel2,confirmButton])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(12)
            make.height.equalTo(14)
        }
        
        desLabel1.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(31)
            make.height.equalTo(14)
        }
        
        desLabel2.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(49)
            make.height.equalTo(14)
        }
        
        confirmButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(79)
            make.height.equalTo(48)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
