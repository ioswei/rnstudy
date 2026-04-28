//
//  SIMemberCodePopView.swift
//  SISYPHE
//
//  Created by yh on 2025/3/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIMemberCodePopView: UIView {
    
    var model = QRCodeInfoModel() {
        didSet {
            descLabel.text = model.visibleDescription
            timeLabel.text = "\(model.effectiveStartTime)～\(model.effectiveEndTime)"
            layoutIfNeeded()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                self.gradientLayer.frame = self.gradientLayerView.bounds
            }
        }
    }
    
    private var contentView: UIView = {
        let view = UIView()
        return view
    }()
    
    private var mainView: UIView = {
        let view = UIView()
        return view
    }()
    
    private var gradientLayerView: UIView = {
        let view = UIView()
        return view
    }()
    
    private let gradientLayer = CAGradientLayer()
    
    private var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "member_code_pop_icon")
        return view
    }()
    
    private var descContentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white.withAlphaComponent(0.8)
        return view
    }()
    
    private var descTitleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "会员权益"
        return label
    }()
    
    private var descImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "member_code_desc_icon")
        return view
    }()
    
    private var descLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_2
        label.numberOfLines = 0
        return label
    }()
    
    private var timeContentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white.withAlphaComponent(0.8)
        return view
    }()
    
    private var timeTitleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "有效期"
        return label
    }()
    
    private var timeImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "member_code_time_icon")
        return view
    }()
    
    private var timeLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_2
        label.numberOfLines = 0
        return label
    }()
    
    private var lookButton: UIButton = {
        let button = UIButton()
        button.setTitle("查看《会员章程》", for: .normal)
        button.setTitleColor(.color_text_icon_black_4, for: .normal)
        button.titleLabel?.font = .font_label_02_400()
        return button
    }()
    
    private var closeButton: UIButton = {
        let button = UIButton()
        button.setImage(SIKitIcon(.close_circle_line).si.imageWithTintColor(color: .color_text_icon_white_1), for: .normal)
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
    }
    
    private func setup() {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(tapDismiss))
        gestureRecognize.delegate = self
        addGestureRecognizer(gestureRecognize)
        
        backgroundColor = .clear
        
        mainView.backgroundColor = UIColor.color_background_white
        mainView.cornerRadius = SpacingMacro.radius_m
        descContentView.layer.cornerRadius = SpacingMacro.radius_m
        timeContentView.layer.cornerRadius = SpacingMacro.radius_m
        gradientLayerView.layer.addSublayer(gradientLayer)

        contentView.alpha = 0.0
        contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
        
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.equalTo(31.sfit)
            make.right.equalTo(-31.sfit)
            make.centerY.equalToSuperview()
        }
        
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
        }
        
        mainView.addSubviews([gradientLayerView, iconImageView, descContentView, timeContentView, lookButton])
        
        gradientLayerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
        }
        
        descContentView.snp.makeConstraints { make in
            make.top.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        timeContentView.snp.makeConstraints { make in
            make.top.equalTo(descContentView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        lookButton.snp.makeConstraints { make in
            make.top.equalTo(timeContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }
        
        descContentView.addSubviews([descImageView, descTitleLabel, descLabel])
        
        descTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        descImageView.snp.makeConstraints { make in
            make.bottom.equalTo(descTitleLabel.snp.bottom)
            make.left.equalTo(descTitleLabel.snp.left)
        }
        
        descLabel.snp.makeConstraints { make in
            make.top.equalTo(descTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        
        timeContentView.addSubviews([timeImageView, timeTitleLabel, timeLabel])
        
        timeTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        timeImageView.snp.makeConstraints { make in
            make.bottom.equalTo(timeTitleLabel.snp.bottom)
            make.left.equalTo(timeTitleLabel.snp.left)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(timeTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        
        lookButton.snp.makeConstraints { make in
            make.top.equalTo(timeContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }
        
        contentView.addSubview(closeButton)
        closeButton.snp.makeConstraints { make in
            make.top.equalTo(mainView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.centerX.bottom.equalToSuperview()
        }
        
        lookButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
        closeButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
        layoutIfNeeded()
        //        gradientLayerView.frame = CGRect(x: 0, y: 0, width: 328.sfit, height: 272.sfit)
        gradientLayer.colors = [
            UIColor(red: 0.969, green: 0.929, blue: 0.878, alpha: 1).cgColor,
            UIColor(red: 0.969, green: 0.969, blue: 0.969, alpha: 1).cgColor
        ]
        gradientLayer.locations = [0, 1]
        gradientLayer.startPoint = CGPoint(x: 0.25, y: 0.5)
        gradientLayer.endPoint = CGPoint(x: 0.75, y: 0.5)
        gradientLayer.frame = CGRect(x: 0, y: 0, width: 328.sfit, height: 272.sfit)
        //        layer.transform = CATransform3DMakeAffineTransform(CGAffineTransform(a: 0, b: 1, c: -1, d: 0, tx: 1, ty: 0))
        lookButton.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            self.dismiss()
            let webVC = QWebVC()
            webVC.urlString = QWebUrl.vipPrivacy
            webVC.naviTitle = "会员章程"
            self.si.getCurrentVC()?.navigationController?.pushViewController(webVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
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

extension SIMemberCodePopView: UIGestureRecognizerDelegate {
    public func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        if touch.view == contentView {
            return false
        }
        return true
    }
}
