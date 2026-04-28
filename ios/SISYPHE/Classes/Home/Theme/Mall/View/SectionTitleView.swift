//
//  SectionTitleView.swift
//  SISYPHE
//
//  Created by Link on 2022/12/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit


let kMallSectionTitleFont: UIFont = .sBold(20)

class SectionTitleView: UIView {
    static let height: CGFloat = 16.fit * 2 + 20.fit

    var allClosure: Function?

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: kMallSectionTitleFont, title: "", fontColor: .black)
    }

    private lazy var describeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x7A7A7A)
    }

//    private lazy var lineView = UIView().then { view in
//        view.backgroundColor = .x046626
//    }

    lazy var allButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12.fit)
        button.setTitleColor(.x999999, for: .normal)
        button.setTitle("全部", for: .normal)
        let disclosure = EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 12.fit)
        button.setImage(disclosure, for: .normal)
        button.addTarget(self, action: #selector(allButtonClicked), for: .touchUpInside)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        allButton.si.imagePosition(at: .right, space: 3.fit)
    }

    func config(title: String, subTitle: String = "") {
        titleLabel.text = title
        describeLabel.text = subTitle
//        if subTitle.isEmpty {
//            lineView.snp.updateConstraints { make in
//                make.top.equalTo(6.fit)
//                make.size.equalTo(CGSize(width: 4.fit, height: 17.fit))
//            }
//            titleLabel.snp.updateConstraints { make in
//                make.bottom.equalToSuperview().offset(0)
//            }
//        }else{
//            lineView.snp.updateConstraints { make in
//                make.top.equalTo(5.fit)
//                make.size.equalTo(CGSize(width: 4.fit, height: 38.fit))
//            }
//            titleLabel.snp.updateConstraints { make in
//                make.bottom.equalToSuperview().offset(-17.fit)
//            }
//        }
    }

    @objc func allButtonClicked() {
        allClosure?()
    }

    private func setupUI() {
        addSubviews([titleLabel, allButton])

        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(kMargin.fit)
            make.top.equalToSuperview().offset(kMargin.fit)
            make.bottom.equalToSuperview().offset(-kMargin.fit)
            make.height.equalTo(20.fit)
        }

        allButton.snp.makeConstraints { make in
            make.centerY.height.equalTo(self.titleLabel)
            make.trailing.equalToSuperview()
            make.width.equalTo(69.fit)
        }
    }
}
