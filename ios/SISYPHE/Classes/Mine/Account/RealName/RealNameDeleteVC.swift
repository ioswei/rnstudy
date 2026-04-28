//
//  RealNameDeleteVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import Then
import SwifterSwift
import SnapKit
import RxCocoa


class RealNameDeleteVC: SBaseViewController {
    
    let background = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xECF4F0)
        let gradientView = UIView()
        let layer = CAGradientLayer()
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 285 + QHeightStatus)
        layer.colors = [UIColor(white: 1, alpha: 0).cgColor, UIColor.xF7F7F7.cgColor]
        layer.startPoint = CGPoint(x: 0.5, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 1)
        gradientView.layer.addSublayer(layer)
        view.addSubview(gradientView)
        gradientView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        let titleLabel = UILabel()
        titleLabel.font = .xMedium(22)
        titleLabel.textColor = .black
        titleLabel.text = R.string.localizable.realNameDeleteTitle()
        view.addSubviews([titleLabel])
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(32)
            make.top.equalToSuperview().offset(60 + QHeightStatus)
            make.height.equalTo(24)
        }
    }
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 8
        let titleLabel = self.assembleAttributedLabel(text: "温馨提示", font: .xMedium(14))
        titleLabel.textColor = .black
        let firstLabel = self.assembleAttributedLabel(text: "删除实名信息后卡包功能将无法使用。后续如需使用卡包，需要再次进行实名认证。", font: .xRegular(12))
        firstLabel.textColor = .x7A7A7A
        view.addSubviews([titleLabel, firstLabel])
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalToSuperview().offset(14)
        }
        firstLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
        }
    }
    
    lazy var cancelButton = UIButton().then { button in
        button.borderColor = .x046626
        button.borderWidth = 0.5
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitle("取 消", for: .normal)
        button.addTarget(self, action: #selector(leftAction), for: .touchUpInside)
    }
    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("我已阅读，确认删除", for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.viewModel.deleteRealName()
        }).disposed(by: self.rx.disposeBag)
    }
    
    let viewModel = RealNameViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .xF7F7F7
        self.customNavBarView.backgroundColor = .clear
        self.view.insertSubview(self.background, belowSubview: self.customNavBarView)
        self.background.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(285 + QHeightStatus)
        }
        self.view.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(self.background.snp.bottom).offset(-175)
            make.height.equalTo(100)
        }
        
        self.view.addSubviews([self.cancelButton, self.confirmButton])
        self.cancelButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -46 : -16)
            make.height.equalTo(40)
        }
        self.confirmButton.snp.makeConstraints { make in
            make.left.equalTo(self.cancelButton.snp.right).offset(12)
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.height.equalTo(self.cancelButton)
            make.width.equalTo(self.cancelButton).multipliedBy(180.0 / 150.0)
        }
        self.bind()
    }

    private func assembleAttributedLabel(text: String, font: UIFont) -> UILabel {
        let label = UILabel()
        label.numberOfLines = 0
        label.textColor = .x333333
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 5
        let attributedText = NSAttributedString(
            string: text,
            attributes: [.font: font, .paragraphStyle: paragraphStyle]
        )
        label.attributedText = attributedText
        return label
    }
    
    func bind() {
        self.viewModel.realNameRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.navigationController?.popViewController(animated: true)
        }).disposed(by: self.rx.disposeBag)
    }
}
