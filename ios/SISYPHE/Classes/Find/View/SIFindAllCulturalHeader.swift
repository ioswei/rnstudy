//
//  SIFindAllCulturalHeader.swift
//  SISYPHE
//
//  Created by yh on 2025/4/27.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIFindAllCulturalHeader: UITableViewHeaderFooterView {
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .font_title_05_500()
        label.text = "往期活动"
        label.textColor = .color_text_icon_black_3
    }
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    var addRoundedCorners: Bool = false {
        didSet {
            if addRoundedCorners == oldValue {
                return
            }
            let maskPath = UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen, height: Self.height()),
                byRoundingCorners: [.topLeft, .topRight],
                cornerRadii: addRoundedCorners ? CGSize(width: SpacingMacro.radius_l, height: SpacingMacro.radius_l) : CGSize.zero)
            let shape = CAShapeLayer()
            shape.path = maskPath.cgPath
            containerView.layer.mask = shape
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        containerView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_l)
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        backgroundColor = .color_background_gray_1
        contentView.backgroundColor = .color_background_gray_1

        contentView.addSubview(containerView)

        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        containerView.addSubviews([titleLabel])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(UIFont.font_title_05_500().slineHeight)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func height() -> CGFloat {
        return SpacingMacro.spacing_xs * 2.0 + UIFont.font_title_05_500().slineHeight
    }
}
