//
//  SIWSGoodsInfoDiscountsNoDataCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/16.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class SIWSGoodsInfoDiscountsNoDataCell: BaseCell {
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSStronglyGoodsInfoDiscountsType else { return }
            if !SiSYPHEAuth.isSignIn {
                titleLabel.text = "登录可查看你可使用的优惠"
                signInButton.isHidden = false
                iconImageView.image = UIImage.init(named: "ws_goosInfo_no_sign_In_empty")
                iconImageView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(61.sfit)
                }
            } else {
                iconImageView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(89.sfit)
                }
                titleLabel.text = model == .activity ? "暂无活动" : "暂无优惠券"
                signInButton.isHidden = true
                iconImageView.image = model == .activity ? R.image.pld_empty() : UIImage.init(named: "ws_goosInfo_empty")
            }
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var iconImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = R.image.no_Coupons()
        return imageView
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "暂无优惠券"
        return label
    }()
    
    private lazy var signInButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L, block: true)
        button.setTitle("去登录", .normal, .center)
        button.addTarget(self, action: #selector(signInAction), for: .touchUpInside)
        return button
    }()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
            make.height.equalTo(318.sfit)
        }
        
        let maskPath = UIBezierPath(
            roundedRect: CGRectMake(0, 0, QWidthScreen - SpacingMacro.spacing_s * 2.0, 318.sfit),
            byRoundingCorners: [.bottomLeft, .bottomRight],
            cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))
        
        let shape = CAShapeLayer()
        shape.path = maskPath.cgPath
        containerView.layer.mask = shape
        
        containerView.addSubviews([iconImageView,
                                   titleLabel,
                                   signInButton])
        
        iconImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(89.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        signInButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_m)
            make.size.equalTo(CGSize(width: 96, height: 40).sfit)
        }
    }
    
    @objc private func signInAction() {
        QLink.linkLogin()
    }
    
}
