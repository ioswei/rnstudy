//
//  QInvoiceView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/12.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import UIKit

import RxCocoa


class QIntegralView: QModalView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)

        nextButton.rx.tap.subscribe(onNext: { (_) in
            self.dismiss()
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }
    
    
    //MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = 256.fit
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.font = .xRegular(14)
        self.titleLabel.textColor = .black
        self.titleLabel.text = R.string.localizable.integralExplain()
        
        backView.addSubview(detailView)
        detailView.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(24.fit)
            make.left.equalTo(16)
            make.right.equalTo(-16)
        }
        
        backView.addSubview(nextButton)
        nextButton.snp.makeConstraints { (make) in
            make.top.equalTo(detailView.snp.bottom).offset(26.fit)
            make.left.equalTo(20.fit)
            make.right.equalTo(-20.fit)
            make.bottom.equalTo(QiPhoneX ? -40:-16)
            make.height.equalTo(44)
        }
    }
    
    // MARK: - lazy properties
    lazy var detailView: UITextView = {
        let view = UITextView()
        view.text = QData.cache.string(forKey: QKeys.points.rawValue)
        view.font = .xRegular(12)
        view.si.lineHeight(20.fit)
        view.isEditable = false
        view.isSelectable = false
        view.textAlignment = .left
        view.textColor = UIColor.x7A7A7A
        return view
    }()
    
    lazy var nextButton: UIButton = {
        let view = UIButton()
        view.setTitle(R.string.localizable.knowButtonTitle(), for: .normal)
        view.setTitleColor(UIColor.white, for: .normal)
        view.titleLabel?.font = .xSemibold(14)
        view.cornerRadius = 4
        view.si.backgroundColor(UIColor.x046626, for: .normal)
        return view
    }()
}
