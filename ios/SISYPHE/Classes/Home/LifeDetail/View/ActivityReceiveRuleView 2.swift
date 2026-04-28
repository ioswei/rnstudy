//
//  ActivityReceiveRuleView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import SiSYPHEBase
import UIKit
import SnapKit
enum RuleScenarios {
    case cart, goodsDetail, order, coupons
}

class ActivityReceiveRuleView: UIView {
    var expandBlock: Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.cornerRadius = 2
        self.layer.masksToBounds = false
        self.backgroundColor = UIColor(hex: 0xFDFCFA)
        self.shadowColor = UIColor.black.withAlphaComponent(0.05)
        self.shadowRadius = 5
        self.shadowOpacity = 25
        self.shadowOffset = CGSize.init(width: 2, height: 2)
        self.addSubview(self.titleLable)
        self.titleLable.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(5)
            make.bottom.equalTo(-5)
        }
        
        self.addSubview(self.expandButton)
        self.expandButton.snp.makeConstraints { make in
            make.left.equalTo(self.titleLable.snp.right).offset(6)
            make.centerY.equalTo(self.titleLable.snp.centerY)
            make.width.height.equalTo(10)
        }
        self.expandButton.setEnlargeEdge(top: 20, bottom: 20, left: 40, right: 40)
        
        self.addSubview(self.titleDesLable)
        self.titleDesLable.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(self.titleLable.snp.bottom).offset(2)
            make.right.equalTo(-16)
        }
    }
    
    var style: RuleScenarios = .cart {
        didSet {
            if style == .order {
                self.titleLable.font = .xRegular(10)
                self.titleDesLable.font = .xRegular(9)
            } else {
                self.titleLable.font = .xRegular(9)
                self.titleDesLable.font = .xRegular(8)
            }
        }
    }
    
    var isExpand: Bool = false {
        didSet {
            self.expandButton.isSelected = self.isExpand
            self.titleDesLable.isHidden = !self.isExpand
            if !self.isExpand {
                self.titleLable.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(5)
                    make.bottom.equalTo(-5)
                }
                self.titleDesLable.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(self.titleLable.snp.bottom).offset(2)
                    make.right.equalTo(-16)
                }
            } else {
                self.titleLable.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(5)
                }
                self.titleDesLable.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(self.titleLable.snp.bottom).offset(2)
                    make.right.equalTo(-16)
                    make.bottom.equalTo(-5)
                }
            }
        }
    }
    
    lazy var titleLable = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.text = "使用规则"
        label.numberOfLines = 1
    }
    
    lazy var titleDesLable = UILabel().then { label in
        label.font = .xRegular(9)
        label.textColor = .x7A7A7A
        label.text = "满300元减30元"
        label.numberOfLines = 0
    }
    
    private lazy var expandButton = NoHighlightButton().then { (button) in
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(click), for: .touchUpInside)
        button.setImage(R.image.icon_coupon_down(), for: .normal)
        button.setImage(R.image.icon_coupon_up(), for: .selected)
    }
    
    @objc func click() {
        self.expandBlock?()
    }
}
