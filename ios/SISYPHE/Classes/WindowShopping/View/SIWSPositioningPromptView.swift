//
//  SIWSPositioningPromptView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIWSPositioningPromptView: UIView {
    
    private lazy var contentView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var gradientLayerView: UIView = {
        let view = UIView()
        return view
    }()
    
    private let gradientLayer = CAGradientLayer()
    
    private lazy var mapImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ai_tip_map")
        return view
    }()
    
    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ai_tip_loc")
        return view
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_02_500()
        label.textColor = .color_text_icon_black_1
        label.text = "允许访问地理位置"
        label.textAlignment = .center
        return label
    }()
    
    private lazy var descLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_3
        label.numberOfLines = 0
        label.text = "解锁门店体验与热门推荐，逛店模式需要获得您的定位哦"
        return label
    }()
    
    private lazy var openButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L, block: true)
        button.setTitle("立即开启", .normal, .center)
        button.addTarget(self, action: #selector(openAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var cancelButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L, block: true)
        button.setTitle("取消", .normal, .center)
        button.setBackgroundColor(.white, .normal)
        button.setColor(.color_text_icon_black_3, .normal)
        button.setColor(.color_text_icon_black_3, .highlight)
        button.setColor(.color_text_icon_black_3, .selected)
        button.setBackgroundColor(.white, .highlight)
        button.setBackgroundColor(.white, .selected)
        button.addTarget(self, action: #selector(cancelAction), for: .touchUpInside)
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
    
    override func layoutSubviews() {
        super.layoutSubviews()
        gradientLayer.frame = gradientLayerView.bounds
        gradientLayerView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_m)
    }
    
    private func setup() {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(tapDismiss))
        gestureRecognize.delegate = self
        addGestureRecognizer(gestureRecognize)
        
        backgroundColor = .clear
        
        contentView.backgroundColor = UIColor.color_background_white
        contentView.cornerRadius = SpacingMacro.radius_m
        gradientLayerView.layer.addSublayer(gradientLayer)
        
        contentView.alpha = 0.0
        contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
        
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 327, height: 344).sfit)
            make.center.equalToSuperview()
        }
        
        contentView.addSubviews([gradientLayerView,
                                 mapImageView,
                                 iconImageView,
                                 titleLabel,
                                 descLabel,
                                 openButton,
                                 cancelButton])
        
        gradientLayerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(120.sfit)
        }
        iconImageView.snp.makeConstraints { make in
            make.top.equalTo(-17.sfit)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 72, height: 88).sfit)
        }
        
        mapImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalTo(gradientLayerView.snp.bottom)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(mapImageView.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.left.equalTo(SpacingMacro.spacing_xl)
            make.right.equalTo(-SpacingMacro.spacing_xl)
        }
        
        descLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_xl)
            make.right.equalTo(-SpacingMacro.spacing_xl)
        }
        
        openButton.snp.makeConstraints { make in
            make.top.equalTo(descLabel.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.left.equalTo(SpacingMacro.spacing_xl)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.height.equalTo(40.sfit)
        }
        
        cancelButton.snp.makeConstraints { make in
            make.top.equalTo(openButton.snp.bottom)
            make.left.equalTo(SpacingMacro.spacing_xl)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.height.equalTo(40.sfit)
        }
        
        layoutIfNeeded()
        gradientLayerView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_m)
        gradientLayer.colors = [UIColor(red: 0.91, green: 0.91, blue: 0.91, alpha: 1).cgColor,
                                UIColor.clear.cgColor]
        gradientLayer.locations = [0, 0.75]
        gradientLayer.startPoint = CGPoint(x: 0.5, y: 0) // 上方中间点
        gradientLayer.endPoint = CGPoint(x: 0.5, y: 1)
        gradientLayer.frame = CGRect(x: 0, y: 0, width: 327.sfit, height: 120.sfit)
        contentView.layer.masksToBounds = false
    }
    
    /// 显示弹窗
    /// - Parameter superView: 父级
    public func show(_ superView: UIView? = nil) {
        if let father = superView {
            frame = father.bounds
            father.addSubview(self)
        } else {
            frame = UIScreen.main.bounds
            UIApplication.shared.windows.first?.addSubview(self)
        }
        UIView.animate(withDuration: 0.25) {
            self.backgroundColor = .black.withAlphaComponent(0.5)
            self.contentView.alpha = 1.0
            self.contentView.transform = CGAffineTransform(scaleX: 1.0, y: 1.0)
        }
    }
    
    @objc private func openAction() {
        if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
            UIApplication.shared.open(url)
        }
        dismiss()
    }
    
    @objc private func cancelAction() {
        dismiss()
    }
    
    @objc private func tapDismiss() {
        dismiss()
    }
    
    /// 移除dialog
    public func dismiss() {
        UIView.animate(withDuration: 0.25) {
            self.backgroundColor = .clear
            self.contentView.alpha = 0.0
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
}

extension SIWSPositioningPromptView: UIGestureRecognizerDelegate {
    public func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        if touch.view == contentView {
            return false
        }
        return true
    }
}
