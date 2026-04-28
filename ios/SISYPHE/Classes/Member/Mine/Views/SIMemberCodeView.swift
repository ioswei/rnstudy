//
//  SIMemberCodeView.swift
//  SISYPHE
//
//  Created by yh on 2025/3/13.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit

class SIMemberCodeView: UIView {
    
    var refreshBlock: Function?
    
    var agreementBlock: Function?
    
    var model = QRCodeInfoModel() {
        didSet {
            if model.userCode.count > 0 {
                typeNameLabel.isHidden = false
                nodataImageView.isHidden = true
                codeLabel.isHidden = false
                ///二维码
                if let qrImage = model.userQrImage {
                    qrCodeImageView.image = qrImage
                } else {
                    DispatchQueue.global().async {
                        let userQrImage = UIImage.createClearQRCodeImage(text: self.model.userCode, color: .black, scale: 30)
                        DispatchQueue.main.async {
                            self.qrCodeImageView.image = userQrImage
                        }
                    }
                }
                
                ///条形码
                if let barImage = model.userBarImage {
                    barImageView.image = barImage
                } else {
                    DispatchQueue.global().async {
                        let userBarImage = UIImage.generateBarCode(messgae: self.model.userCode, width: 264, height: 62)
                        DispatchQueue.main.async {
                            self.barImageView.image = userBarImage
                        }
                    }
                }
                
                typeNameLabel.textColor = model.type == 4 ? .color_text_icon_black_3 : .color_text_icon_brand_primary
                topView.backgroundColor = model.type == 4 ? .color_background_brand_secondary_6 : .color_background_brand_primary_2
                leftLine.gradientColor = model.type == 4 ? .color_background_brand_secondary_6 : .color_background_brand_primary_2
                rightLine.gradientColor = model.type == 4 ? .color_background_brand_secondary_6 : .color_background_brand_primary_2
                timeLabel.isHidden = model.type != 4
                agreementButton.isHidden = model.type != 4
                arrowImageView.isHidden = model.type != 4
                //西西弗会员-1 西西弗书友-2 员工-3
                typeNameLabel.text = model.rightsPackagesName
                if model.type == 4 {
                    iconImageView.image = UIImage.init(named: "member_code_vip")
                } else if model.type == 2 {
                    iconImageView.image = UIImage.init(named: "member_code_book_user")
                } else if model.type == 3 {
                    iconImageView.image = UIImage.init(named: "member_code_user")
                }
                let attributes = [NSAttributedString.Key.kern: NSNumber(value: 4)]
                let attributedCode = NSAttributedString(string: model.userCode, attributes: attributes)
                codeLabel.attributedText = attributedCode
                if model.remainingDays < 0 {
                    timeLabel.text = ""
                } else if model.remainingDays == 0 {
                    timeLabel.text = "今天到期"
                } else if model.remainingDays > 15 {
                    timeLabel.text = "\(model.effectiveEndTime) 到期"
                } else {
                    timeLabel.text = "\(model.remainingDays)天后 到期"
                }
                typeNameLabel.snp.remakeConstraints { make in
                    make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                    make.centerY.equalToSuperview()
                    make.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xxs)
                    make.right.equalToSuperview().offset(model.type == 4 ? -12.sfit-SpacingMacro.spacing_xxs : 0.0)
                }
            } else {
                typeNameLabel.isHidden = true
                nodataImageView.isHidden = false
                codeLabel.isHidden = true
                timeLabel.isHidden = true
                agreementButton.isHidden = true
                arrowImageView.isHidden = true
            }
            
        }
    }
    
    private lazy var topView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_brand_primary_2
        return view
    }()
    
    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        return view
    }()
    
    private lazy var typeNameLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_brand_primary
        label.font = .font_label_03_400()
        return label
    }()
    
    private lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.text = "2026年1月1日 到期"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_05_400()
        return label
    }()
    
    private lazy var arrowImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = SIKitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_5)
        return imageView
    }()
    
    private lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var bgImageView = UIImageView().then { imageView in
        imageView.image = bgImage
    }
    
    private lazy var bgImage = UIImage.init(named: "member_code_bg")
    
    private lazy var contentBottomView : UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .clear
        imageView.contentMode = .scaleAspectFill
    }
    
    private lazy var barImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    
    private lazy var codeLabel = SILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_1
        label.textAlignment = .center
        label.isHidden = true
    }
    
    private lazy var refreshButton: SITextButton = {
        let button = SITextButton(size: .S, customSpacing: .spacing_xxs)
        button.append(SIKitIcon(.refresh).si.imageWithTintColor(color: .color_text_icon_black_3), .normal)
        button.append("点击刷新", .color_text_icon_black_3, .normal)
        button.append(SIKitIcon(.refresh).si.imageWithTintColor(color: .color_text_icon_black_3), .highlight)
        button.append("点击刷新", .color_text_icon_black_3, .highlight)
        button.addTarget(self, action: #selector(refreshAction), for: .touchUpInside)
//        button.rx.tap()
//            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
//            .subscribe(onNext: { [weak self] _ in
//                guard let self = self else { return }
//            }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    private lazy var bottomView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_gray_3
        let label = UILabel()
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_05_400()
        label.text = "在线下门店消费时，出示二维码，可获得积分"
        view.addSubview(label)
        label.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        return view
    }()
    
    private lazy var nodataImageView = UIImageView(image: R.image.memberCode_nodata()).then { imageView in
        //        imageView.addSubview(self.nodataLabel)
        //        self.nodataLabel.snp.makeConstraints { make in
        //            make.bottom.equalTo(-60)
        //            make.centerX.equalToSuperview()
        //        }
    }
    
    //    private lazy var nodataLabel = UILabel.label(.xRegular(12), textColor: .xC1C1C1, text: "二维码请求失败").then {
    //        label in
    //        label.isHidden = true
    //    }
    
    private lazy var leftLine: SIMemberCodeGradientView = {
        let gradientView = SIMemberCodeGradientView(frame: CGRect(x: 0, y: 0, width: 1, height: 444.sfit))
        gradientView.gradientColor = .color_background_brand_primary_2
        return gradientView
    }()
    
    private lazy var rightLine: SIMemberCodeGradientView = {
        let gradientView = SIMemberCodeGradientView(frame: CGRect(x: 0, y: 0, width: 1, height: 444.sfit))
        gradientView.gradientColor = .color_background_brand_primary_2
        return gradientView
    }()
    
    private lazy var agreementButton: UIButton = {
        let button = UIButton()
        button.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.agreementBlock?()
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    // MARK: - Lifecycle
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    private func viewLayout() {
        
        typeNameLabel.isHidden = true
        nodataImageView.isHidden = true
        codeLabel.isHidden = true
        
        cornerRadius = .radius_m
        addSubviews([topView, contentView, bottomView])
        
        topView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top)
        }
        
        let topContentView = UIView()
        topView.addSubviews([topContentView, timeLabel])

        topContentView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
            make.height.equalTo(34.sfit)
        }
        
//        topView.addSubviews([iconImageView, typeNameLabel, arrowImageView, timeLabel, agreementButton])
        topContentView.addSubviews([iconImageView, typeNameLabel, arrowImageView, agreementButton])
        
        iconImageView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 14, height: 14).sfit)
        }
        
        typeNameLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.centerY.equalToSuperview()
            make.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview().offset(-12.sfit-SpacingMacro.spacing_xxs)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.left.equalTo(typeNameLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalTo(typeNameLabel)
        }
        
        agreementButton.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.left)
            make.right.equalTo(arrowImageView.snp.right)
            make.top.bottom.equalToSuperview()
        }
        
        contentView.snp.makeConstraints { make in
            make.top.equalTo(typeNameLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top)
        }
        
        contentView.addSubviews([bgImageView, contentBottomView, qrCodeImageView, barImageView, codeLabel, refreshButton, nodataImageView, leftLine, rightLine])
        
        bgImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        
        contentBottomView.snp.makeConstraints { make in
            make.top.equalTo(bgImageView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
        qrCodeImageView.snp.makeConstraints { make in
            make.top.equalTo(60.sfit)
            make.size.equalTo(CGSize(width: 180, height: 180).sfit)
            make.centerX.equalToSuperview()
        }
        
        barImageView.snp.makeConstraints { make in
            make.top.equalTo(qrCodeImageView.snp.bottom).offset(60.sfit)
            make.size.equalTo(CGSize(width: 240, height: 56).sfit)
            make.centerX.equalToSuperview()
        }
        
        codeLabel.snp.makeConstraints { make in
            make.top.equalTo(barImageView.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.centerX.equalToSuperview()
        }
        
        refreshButton.snp.makeConstraints { make in
            make.top.equalTo(codeLabel.snp.bottom).offset(24.sfit)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-24.sfit)
        }
        
        nodataImageView.snp.makeConstraints { make in
            make.center.equalTo(qrCodeImageView)
            make.size.equalTo(qrCodeImageView)
        }
        
        leftLine.snp.makeConstraints { make in
            make.top.equalTo(8.sfit)
            make.left.bottom.equalToSuperview()
            make.width.equalTo(1)
        }
        
        rightLine.snp.makeConstraints { make in
            make.top.equalTo(8.sfit)
            make.right.bottom.equalToSuperview()
            make.width.equalTo(1)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(30.sfit)
        }
    }
    
    @objc private func refreshAction() {
        self.refreshBlock?()
    }
}


class SIMemberCodeGradientView: UIView {
    
    var gradientColor: UIColor = UIColor.red {
        didSet {
            if oldValue == gradientColor {
                return
            }
            let colors: [UIColor] = [.clear, gradientColor, .clear] // 白色到红色再到白色的颜色数组
            let gradientColors = colors.map { $0.cgColor } // 将UIColor转换为CGColor
            gradientLayer.colors = gradientColors
        }
    }
    
    override class var layerClass: AnyClass {
        return CAGradientLayer.self
    }
    
    var gradientLayer: CAGradientLayer {
        return self.layer as! CAGradientLayer
    }
    
    func setupGradient() {
        let colors: [UIColor] = [.clear, gradientColor, .clear] // 白色到红色再到白色的颜色数组
        let colorLocations: [NSNumber] = [0.0, 0.5, 1.0] // 颜色位置数组，表示渐变的位置
        let gradientColors = colors.map { $0.cgColor } // 将UIColor转换为CGColor
        
        gradientLayer.colors = gradientColors
        gradientLayer.locations = colorLocations
        gradientLayer.startPoint = CGPoint(x: 0.5, y: 0) // 渐变起点，这里是顶部中间
        gradientLayer.endPoint = CGPoint(x: 0.5, y: 1) // 渐变终点，这里是底部中间
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupGradient()
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        setupGradient()
    }
}
