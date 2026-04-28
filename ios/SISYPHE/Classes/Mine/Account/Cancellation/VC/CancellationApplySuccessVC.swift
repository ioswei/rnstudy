//
//  CancellationApplySuccessVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QNotification

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class CancellationApplySuccessVC: SBaseViewController {
    
    lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.backgroundColor = .xFAFAFA
        let tipView = CancellationTipTitleView()
        tipView.tipLabel.text = "注销申请已提交，您的账号将被注销"
        scrollView.addSubview(tipView)
        tipView.snp.makeConstraints { make in
            make.leading.top.trailing.width.equalToSuperview()
            make.height.equalTo(54)
        }
        let firstLabel = self.assembleLabel(text: R.string.localizable.accountCancellationLabel1())
        let secondLabel = self.assembleLabel(text: R.string.localizable.accountCancellationLabel2())
        let thirdLabel = self.assembleLabel(text: R.string.localizable.accountCancellationLabel3())
        scrollView.addSubviews([firstLabel, secondLabel, thirdLabel])
        firstLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(32)
            make.trailing.equalToSuperview().offset(-32)
            make.top.equalTo(tipView.snp.bottom)
        }
        secondLabel.snp.makeConstraints { make in
            make.left.right.equalTo(firstLabel)
            make.top.equalTo(firstLabel.snp.bottom).offset(16)
        }
        thirdLabel.snp.makeConstraints { make in
            make.left.right.equalTo(secondLabel)
            make.top.equalTo(secondLabel.snp.bottom).offset(16)
            make.bottom.equalToSuperview().offset((QiPhoneX ? -46 : -16) - 60)
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.title = "注销账号"
        self.view.addSubviews([self.scrollView])
        self.scrollView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        
        SiSYPHEAuth.logout(false)
        
    }
    
    override func leftAction() {
        self.navigationController?.popToRootViewController(animated: true)
    }
    
    private func assembleLabel(text: String) -> UILabel {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 4
        let attributedString = NSAttributedString(
            string: text, attributes: [.paragraphStyle: paragraphStyle]
        )
        label.attributedText = attributedString
        return label
    }

}
