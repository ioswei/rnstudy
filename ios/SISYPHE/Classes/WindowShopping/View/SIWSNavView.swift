//
//  SIWSNavView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIWSNavView : UIView {
    
    var dissmissBlock: (() -> Void)?
    
    var selectShopBlock: (() -> Void)?
    
    var selectStation: Station? {
        didSet {
            guard let selectStation = selectStation else { return }
            titleLabel.text = selectStation.showName
            descLabel.text = selectStation.addressDetail
        }
    }
    
    var colorType: UIColor = UIColor.white {
        didSet {
            if colorType == oldValue { return }
            if colorType == .white {
                iconImageView.image = UIImage.init(named: "ws_nav_icon")
                descLabel.textColor = .color_text_icon_white_3
                downImageView.image = UIImage.kitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_white_3)
                titleLabel.textColor = .color_text_icon_white_1
                closeButton.setBackgroundColor(.white.withAlphaComponent(0.3), .normal)
                closeButton.setBackgroundColor(.white.withAlphaComponent(0.3), .selected)
                closeButton.setBackgroundColor(.white.withAlphaComponent(0.3), .highlight)
                closeButton.setColor(.color_text_icon_white_3, .normal)
                closeButton.setColor(.color_text_icon_white_3, .selected)
                closeButton.setColor(.color_text_icon_white_3, .highlight)
            } else {
                iconImageView.image = UIImage.init(named: "ws_nav_icon")?.si.imageWithTintColor(color: .color_text_icon_black_1)
                descLabel.textColor = .color_text_icon_black_3
                downImageView.image = UIImage.kitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_black_3)
                titleLabel.textColor = .color_text_icon_black_1
                closeButton.setBackgroundColor(.black.withAlphaComponent(0.3), .normal)
                closeButton.setBackgroundColor(.black.withAlphaComponent(0.3), .selected)
                closeButton.setBackgroundColor(.black.withAlphaComponent(0.3), .highlight)
                closeButton.setColor(.color_text_icon_black_3, .normal)
                closeButton.setColor(.color_text_icon_black_3, .selected)
                closeButton.setColor(.color_text_icon_black_3, .highlight)
            }
        }
    }
    
    private lazy var contentView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var gradientLayerView: UIView = {
        let view = UIView()
        return view
    }()
    
    
    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_nav_icon")
        return view
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = SILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        return label
    }()
    
    private lazy var downImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_white_3)
        return view
    }()
    
    private lazy var descLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_white_3
        label.numberOfLines = 0
        return label
    }()
    
    private lazy var closeButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .gray, size: .M, block: true)
        button.setTitle("退出逛店", .normal, .center)
        button.setBorderColor(.clear, .normal)
        button.setBorderColor(.clear, .selected)
        button.setBorderColor(.clear, .highlight)
        button.setBackgroundColor(.white.withAlphaComponent(0.3), .normal)
        button.setBackgroundColor(.white.withAlphaComponent(0.3), .selected)
        button.setBackgroundColor(.white.withAlphaComponent(0.3), .highlight)
        button.setColor(.color_text_icon_white_3, .normal)
        button.setColor(.color_text_icon_white_3, .selected)
        button.setColor(.color_text_icon_white_3, .highlight)
        button.addTarget(self, action: #selector(closeAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var selectShopButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(selectShopAction), for: .touchUpInside)
        return button
    }()
    
    override init(frame: CGRect) {
        super.init(frame: UIScreen.main.bounds)
        setup()
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        setup()
    }
    
    private func setup() {
        addSubviews([iconImageView,
                     titleLabel,
                     downImageView,
                     descLabel,
                     closeButton,
                     selectShopButton])
        
        iconImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 32, height: 32).sfit)
        }
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(3)
            make.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
        downImageView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.centerY.equalTo(titleLabel.snp.centerY)
            make.right.lessThanOrEqualTo(-96.sfit)
        }
        selectShopButton.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(titleLabel.snp.top)
            make.bottom.equalTo(titleLabel.snp.bottom)
            make.right.equalTo(downImageView.snp.right)
        }
        descLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom)
            make.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.lessThanOrEqualTo(-96.sfit)
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
        closeButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.size.equalTo(CGSize(width: 72, height: 32).sfit)
            make.centerY.equalToSuperview()
        }
    }
    
    
    @objc private func closeAction() {
        self.dissmissBlock?()
    }
    
    @objc private func selectShopAction() {
        self.selectShopBlock?()
    }
    
}
