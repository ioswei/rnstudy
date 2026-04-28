//
//  QAddressCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import UIKit


class QAddressCell: UITableViewCell {
    var disposeBag = DisposeBag()

    var areaCodeClosure: ((SiSYPHEAuth.PhoneAreaCode) -> Swift.Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(self.textField)
        self.textField.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(15)
            maker.trailing.equalToSuperview().offset(-15)
            maker.top.bottom.equalToSuperview()
            maker.height.equalTo(54)
        }

        self.contentView.addSubview(self.areaCodeView)
        self.areaCodeView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.height.equalTo(54)
            maker.width.equalTo(self.areaCodeView.displayWidth())
            maker.trailing.equalToSuperview().offset(-32)
        }
    }
    
    // MARK: - lazy properties
    lazy var textField: QTextField = {
        let view = QTextField()
        view.setPlaceHolderTextColor(.xBlack(0.25))
        view.textColor = .xBlack(0.85)
        view.font = .xRegular(15)
        view.keyboardType = .default
        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.isHidden = true
        view.leftViewMode = .always
        view.beginView.textColor = .black
        view.beginView.font = .xRegular(14)
        view.leftInset = UIEdgeInsets(top: 0, left: 5.fit, bottom: 0, right: 0)
        view.beginView.si.lineHeight(15.fit)
        view.visiButton.setImage(R.image.ic_more_gray(), for: .normal)
        view.visiButton.frame = CGRect(x: 0, y: 0, width: 30.fit, height: 30.fit)
        view.showBottom = false
        return view
    }()

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.titleLabel.textColor = .black
        view.titleLabel.textAlignment = .right
        view.titleLabel.font = .xRegular(14)
        view.lineColor = .clear
        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            self?.areaCodeClosure?(code)
        }).disposed(by: self.rx.disposeBag)
    }
}
