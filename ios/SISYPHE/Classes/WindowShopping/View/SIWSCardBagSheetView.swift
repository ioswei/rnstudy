//
//  SIWSCardBagSheetView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/21.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import protocol RxSwift.Disposable
import class RxSwift.Observable
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
 
class SIWSCardBagSheetView: SIActionSheetView {
    
    private let viewModel = SIWindowShoppingViewModel()
    
    private lazy var topContentView: UIView = {
        let view = UIView()
        view.cornerRadius = .radius_m
        view.layer.borderColor = UIColor.color_line_gray_2.cgColor
        view.layer.borderWidth = 1
        return view
    }()
    
    private lazy var topTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "我的卡包余额"
        label.textColor = UIColor.color_text_icon_black_1
        label.font = .font_title_03_500()
        return label
    }()
    
    private lazy var numberLabel: UILabel = {
        let label = UILabel()
        label.text = "暂时还没有余额哦"
        label.textColor = UIColor.color_text_icon_brand_primary
        label.font = .font_label_03_400()
        return label
    }()
    
    private lazy var desLabel: UILabel = {
        let label = UILabel()
        label.textColor = UIColor.color_text_icon_black_4
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.minimumLineHeight = UIFont.font_body_04_400().slineHeight
        paragraphStyle.maximumLineHeight = UIFont.font_body_04_400().slineHeight
        paragraphStyle.lineHeightMultiple = 0
        paragraphStyle.alignment = .center
        label.attributedText = NSMutableAttributedString(string: "卡包内所有信息、数据均来自西西弗线下门店\n阅读卡、礼品卡仅限线下门店使用", attributes: [NSAttributedString.Key.paragraphStyle: paragraphStyle])
        label.font = .font_body_04_400()
        label.numberOfLines = 0
        return label
    }()
    
    private lazy var iconImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "card_default")
        return imageView
    }()
    
    private lazy var viewButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .color, size: .M, block: true)
        button.setTitle("查看卡包", .normal, .center)
        button.addTarget(self, action: #selector(viewAction), for: .touchUpInside)
        return button
    }()

    private lazy var bindingButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .color, size: .M, block: true)
        button.setTitle("绑定新卡", .normal, .center)
        button.addTarget(self, action: #selector(bindingAction), for: .touchUpInside)
        return button
    }()

    override init(frame: CGRect) {
        super.init(frame: frame)
        isHandleBar = true
    }
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewLayout() {
        super.viewLayout()
        handView.backgroundColor = .clear
        mainView.backgroundColor = UIColor.color_background_gray_1
        contentView.backgroundColor = UIColor.color_background_gray_1
      
        let layer = CAGradientLayer()
        layer.colors = [
          UIColor(red: 1, green: 1, blue: 1, alpha: 1).cgColor,
          UIColor(red: 0.929, green: 0.991, blue: 0.95, alpha: 1).cgColor
        ]
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0.25, y: 0.5)
        layer.endPoint = CGPoint(x: 0.75, y: 0.5)
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_m * 2, height: 225.sfit)
        topContentView.layer.addSublayer(layer)
        
        contentView.addSubviews([topContentView,
                                 viewButton,
                                 bindingButton])
        topContentView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(225.sfit)
        }
        
        topContentView.addSubviews([topTitleLabel,
                                    numberLabel,
                                    desLabel,
                                    iconImageView])
        
        topTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
        }
        
        numberLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(topTitleLabel.snp.bottom).offset(56.sfit)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(numberLabel.snp.bottom).offset(19.sfit)
        }
        
        iconImageView.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 80, height: 80).sfit)
        }
        
        viewButton.snp.makeConstraints { make in
            make.top.equalTo(topContentView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(32.sfit)
        }
        
        bindingButton.snp.makeConstraints { make in
            make.top.equalTo(topContentView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.equalTo(viewButton.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(32.sfit)
            make.width.equalTo(viewButton.snp.width)
            make.bottom.equalTo(-215.sfit)
        }
        
        topContentView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.dismiss()
            routeToURL(SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue, ["showAddCard": false])
        }).disposed(by: rx.disposeBag)
        
        mainView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshData()
        }
        self.numberLabel.attributedText = createAttributedString("0")
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }
    // MARK: bind
    
    override func bind() {
        super.bind()
        viewModel.userInfoRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self, let model = model else { return }
            self.mainView.si.removeEmptyView()
            if model.balance == 0 {
                self.numberLabel.text = "暂时还没有余额哦"
            } else {
                self.numberLabel.attributedText = self.createAttributedString(model.balance.formattedWithCommas())
            }
            self.mainView.si.dismissHud()
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let `self` = self else { return }
            self.mainView.si.dismissHud()
            switch action {
            case .failed:
                self.mainView.si.reloadEmptyView(.faild)
            case .toast(let message):
                self.mainView.si.reloadEmptyView(.faild)
                SIToast.makeToast(message, .failure)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        refreshData()
    }
    
    // MARK: Method
    
    private func refreshData() {
        self.mainView.si.addHud()
        self.viewModel.fetchUserInfo()
    }
    
    private func createAttributedString(_ number: String) -> NSAttributedString {
        // 创建需要显示的文本
        let left = "总余额 "
        let unit = " 元"
        
        // 创建一个可变的属性字符串
        let attributedString = NSMutableAttributedString()
        
        let leftAttributes: [NSAttributedString.Key: Any] = [
            .font: UIFont.font_label_03_400(),
            .foregroundColor: UIColor.color_text_icon_brand_primary
        ]
        attributedString.append(NSAttributedString(string: left, attributes: leftAttributes))
        
        let numberAttributes: [NSAttributedString.Key: Any] = [
            .font: UIFont.xRegular(32.sfit),
            .foregroundColor: UIColor.color_text_icon_brand_primary
        ]
        attributedString.append(NSAttributedString(string: number, attributes: numberAttributes))
        
        // 设置 "积分" 部分的属性
        let unitAttributes: [NSAttributedString.Key: Any] = [
            .font: UIFont.font_label_03_400(),
            .foregroundColor: UIColor.color_text_icon_brand_primary
        ]
        attributedString.append(NSAttributedString(string: unit, attributes: unitAttributes))
        
        return attributedString
    }

    @objc private func viewAction() {
        dismiss()
        routeToURL(SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue, ["showAddCard": false])
    }
    
    @objc private func bindingAction() {
        dismiss()
        routeToURL(SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue, ["showAddCard": true])
    }
}

