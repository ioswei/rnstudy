//
//  AuthorExtensionHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import typealias SiSYPHEBase.Function
import UIKit


class AuthorExtensionHeaderView: UIView {
    var moreClickBlock: Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.titleLabel)
        self.addSubview(self.lineView)
        self.addSubview(self.completeButton)
        
        self.lineView.snp.makeConstraints { maker in
            maker.left.right.top.equalToSuperview()
            maker.height.equalTo(8)
        }
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalTo(lineView.snp.bottom).offset(16)
            maker.left.equalTo(16)
        }
        self.completeButton.snp.makeConstraints { maker in
            maker.right.equalTo(-16)
            maker.centerY.equalTo(titleLabel)
            maker.width.equalTo(100)
        }
        self.completeButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }

    var sectionTitle: String? {
        didSet {
            self.titleLabel.text = self.sectionTitle
        }
    }
    var additionalTitle: String? {
        didSet {
            if let additionalTitle = self.additionalTitle {
                self.completeButton.isHidden = false
                self.completeButton.setTitle(additionalTitle, for: .normal)
                self.completeButton.si.imagePosition(at: .right, space: 4)
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.top.equalTo(lineView.snp.bottom).offset(16)
                    maker.left.equalTo(16)
                }
            } else {
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.bottom.equalToSuperview().offset(4)
                }
            }
        }
    }

    lazy var lineView: UIView = {
        let lineView = UIView()
        lineView.backgroundColor = .xFAFAFA
        return lineView
    }()

    lazy var titleLabel: UILabel = {
        let titleLabel = UILabel()
        titleLabel.font = .xSemibold(16)
        titleLabel.textColor = .black
        titleLabel.textAlignment = .left
        titleLabel.text = "图书"
        return titleLabel
    }()

    lazy var completeButton:  UIButton = {
        let completeButton = UIButton()
        completeButton.titleLabel?.font = .xRegular(12)
        completeButton.setTitleColor(UIColor.adapterColor("#1E120A"), for: .normal)
        completeButton.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.adapterColor("#1E120A")), for: .normal)
        completeButton.contentVerticalAlignment = .center
        completeButton.contentHorizontalAlignment = .right
        completeButton.isHidden = true
        completeButton.addTarget(self, action: #selector(moreAction), for: .touchUpInside)
        return completeButton
    }()

    // MARK: - func
    @objc func moreAction() {
        self.moreClickBlock?()
    }
}
