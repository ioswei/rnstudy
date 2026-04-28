//
//  SIWSGoodsInfoDiscountsActionCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/16.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen

import UIKit

class SIWSGoodsInfoDiscountsActionCell: BaseCell {
    
    /// 是否为展开状态
    var isOpen: Bool = false {
        didSet {
            if oldValue == isOpen {
                return
            }
            titleLabel.text = isOpen ? "收起" : "展开更多"
            let openImage = UIImage.kitIcon(.chevron_down).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_down).withTintColor(.color_text_icon_black_3)
            let foldImage = UIImage.kitIcon(.chevron_up).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_up).withTintColor(.color_text_icon_black_3)
            chevronRightImageView.image = isOpen ? foldImage : openImage
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var dataView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_3
        label.text = "展开更多"
        return label
    }()
    
    private lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_black_3)
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
        }
        
        let maskPath = UIBezierPath(
            roundedRect: CGRectMake(0, 0, QWidthScreen - SpacingMacro.spacing_s * 2.0, 20.sfit + SpacingMacro.spacing_s),
            byRoundingCorners: [.bottomLeft, .bottomRight],
            cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))

        let shape = CAShapeLayer()
        shape.path = maskPath.cgPath
        containerView.layer.mask = shape
        
        containerView.addSubviews([dataView])
        
        dataView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.centerX.equalToSuperview()
            make.height.equalTo(20.sfit)
        }
        
        dataView.addSubviews([titleLabel,
                              chevronRightImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        chevronRightImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview()
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.centerY.equalToSuperview()
        }
    }
}
