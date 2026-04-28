//
//  UserReportAskDesCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import UIKit

class UserReportAskDesCell: UITableViewCell {

    var disposeBag = DisposeBag()
    var actionClosure: ((UserReportAskDesCell) -> Swift.Void)?
    var model: UserReportModel?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
        self.textView.rx.didChange.asObservable().subscribe { [weak self](_) in
            guard let self = self else { return }
            guard self.textView.markedTextRange?.isEmpty ?? true else {
                self.placeholdLabel.isHidden = true
                return
            }
            if var text = self.textView.text {
                if text.count > 100 {
                    text = text[safe: 0..<100] ?? ""
                    self.textView.text = text
                }
            }
            let length = self.textView.text!.count
            self.placeholdLabel.isHidden = length == 0 ? false:true
            self.limitLabel.text = "\(length)/100"
            self.limitLabel.textColor = length == 0 ? UIColor.adapterColor("#BABABA"):UIColor.adapterColor("#333333")
            self.textView.layer.borderColor = length == 0 ? UIColor.adapterColor("#CCCCCC").cgColor:UIColor.adapterColor("#333333").cgColor
            self.model?.reportDes = self.textView.text.trim()
        }.disposed(by: rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    func viewLayout() {
        self.backgroundColor = .white
        self.selectionStyle = .none

        self.contentView.addSubview(self.textView)
        self.textView.snp.makeConstraints { (make) in
            make.top.equalToSuperview()
            make.left.equalTo(16)
            make.height.equalTo(150)
            make.right.equalTo(-16)
        }

        self.textView.addSubview(self.placeholdLabel)
        self.placeholdLabel.snp.makeConstraints { (make) in
            make.top.left.equalTo(12)
            make.right.equalTo(-10.fit)
        }

        self.contentView.addSubview(self.limitLabel)
        self.limitLabel.snp.makeConstraints { (make) in
            make.top.equalTo(textView.snp.bottom).offset(4)
            make.height.equalTo(17)
            make.bottom.equalTo(-16)
            make.right.equalTo(-16)
        }
    }

    lazy var placeholdLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = UIColor(hex: 0xC1C1C1)!
        view.numberOfLines  = 1
        view.text = "请补充出现问题类型及位置等详细信息"

        return view
    }()

    lazy var textView: UITextView = {
        let view = UITextView()
        view.font = .xRegular(14)
        view.backgroundColor = .white
        view.textColor = UIColor.black
        view.textContainerInset = UIEdgeInsets.init(top: 10.fit, left: 10.fit, bottom: 10.fit, right: 10.fit)
        view.layer.borderColor = UIColor.adapterColor("#C1c1c1").cgColor
        view.si.viewRadius(8)
        view.layer.borderWidth = 0.5
        return view
    }()

    lazy var limitLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textColor = UIColor.adapterColor("#7A7A7A")
        view.numberOfLines  = 1
        view.text = "0/100"
        return view
    }()
}
