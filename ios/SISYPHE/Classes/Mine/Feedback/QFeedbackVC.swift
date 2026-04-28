//
//  QFeedbackVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import UIKit

import RxCocoa
import SiSYPHEUIKit

class QFeedbackVC: SBaseViewController {
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
    }
    override func rightAction() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }

        if self.textView.text.trimmed.count >= 10 {
            self.feadback()
        } else if self.textView.text.trimmed.count > 0 {
            SIToast.makeToast("反馈内容不能少于10个字", .warning)
        }
    }
    //MARK: - bindViewModel
    func bindViewModel() {
        self.customNavBarView.rightButton.isEnabled = false
        textView.rx.didChange.asObservable().subscribe { (_) in
            guard self.textView.markedTextRange?.isEmpty ?? true else {
                self.placeholdLabel.isHidden = true
                return
            }
            if var text = self.textView.text {
                if text.count > 200 {
                    text = text[safe: 0..<200] ?? ""
                    self.textView.text = text
                }
            }
            let length = self.textView.text!.count
            self.placeholdLabel.isHidden = length == 0 ? false:true
            self.limitLabel.text = "\(length)/200"
            self.customNavBarView.rightButton.isEnabled = (length == 0 ? false : true)
            self.limitLabel.textColor = length == 0 ? UIColor.x999999 : UIColor.adapterColor("#333333")
            self.textView.layer.borderColor = length == 0 ? UIColor.adapterColor("#C1C1C1").cgColor:UIColor.adapterColor("#333333").cgColor
                     
        }.disposed(by: rx.disposeBag)
    }
    
    // MARK: - network
    func feadback() {
        QNetworking.request(UserApi.feadback(params: ["description": self.textView.text!]).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                QLink.dismiss(1)
                SIToast.makeToast("提交成功")
            } else {
                SIToast.makeToast("提交失败", .failure)
            }
        }
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = R.string.localizable.helpFeadbackTtile()
        self.customNavBarView.rightTitle = "提交"
        view.addSubview(backView)
        backView.snp.makeConstraints { (make) in
            make.top.equalTo(NavBarHeight)
            make.left.right.bottom.equalToSuperview()
        }
        
        backView.addSubview(titleView)
        titleView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(46)
        }
        
        backView.addSubview(textView)
        textView.snp.makeConstraints { (make) in
            make.top.equalTo(titleView.snp.bottom)
            make.left.equalTo(16)
            make.height.equalTo(150.fit)
            make.right.equalTo(-16)
        }
        
        textView.addSubview(placeholdLabel)
        placeholdLabel.snp.makeConstraints { (make) in
            make.top.equalTo(10)
            make.left.equalTo(14)
            make.right.equalTo(-14)
        }
        
        backView.addSubview(limitLabel)
        limitLabel.snp.makeConstraints { (make) in
            make.top.equalTo(textView.snp.bottom).offset(4)
            make.right.equalTo(-16)
        }
    }
    
    // MARK: - lazy properties
    lazy var backView: UIView = {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        
        return view
    }()
    
    lazy var titleView: QSettingTitleView = {
        let view = QSettingTitleView()
        view.titleLabel.text = "请填写您的反馈意见"
        return view
    }()
    
    lazy var placeholdLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor(hex: 0xC1C1C1)!
        view.numberOfLines  = 1
        view.text = R.string.localizable.feadbackTextViewPlaceholder()
        
        return view
    }()
    
    lazy var textView: UITextView = {
        let view = UITextView()
        view.font = .xLight(14)
        view.backgroundColor = .xFAFAFA
        view.textColor = UIColor.adapterColor("#333333")
        view.textContainerInset = UIEdgeInsets.init(top: 10, left: 14, bottom: 10, right: 14)
        view.layer.borderColor = UIColor.adapterColor("#C1C1C1").cgColor
        view.si.viewRadius(4)
        view.layer.borderWidth = 0.5
        return view
    }()
    
    lazy var limitLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = UIColor.x999999
        view.numberOfLines  = 1
        view.text = "0/200"
        view.si.lineHeight(20.fit)
        return view
    }()
}
