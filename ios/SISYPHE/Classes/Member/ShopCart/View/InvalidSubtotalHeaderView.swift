//
//  InvalidSubtotalHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/8/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class InvalidSubtotalHeaderView: UICollectionReusableView {

    static let size = CGSize(width: QWidthScreen, height: 45)

    let subtotalLabel = UILabel().then { label in
        label.textColor = .x333333
        label.font = .xRegular(12)
        label.text = "以下商品暂不可购买"
    }

    lazy var collectButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.color_text_icon_brand_primary, for: .normal)
        button.setTitle("移入收藏夹", for: .normal)
        button.titleEdgeInsets = UIEdgeInsets(top: 2, left: 0, bottom: -2, right: 0)
        button.addTarget(self, action: #selector(collectClicked), for: .touchUpInside)
    }

    lazy var deleteButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.color_text_icon_error, for: .normal)
        button.setTitle("删除商品", for: .normal)
        button.titleEdgeInsets = UIEdgeInsets(top: 2, left: 0, bottom: -2, right: 0)
        button.addTarget(self, action: #selector(deleteClicked), for: .touchUpInside)
    }

    var collectClosure: Function?
    var deleteClosure: Function?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([self.subtotalLabel, self.collectButton, self.deleteButton])
        self.subtotalLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview().offset(2)
        }
        self.deleteButton.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-16)
        }
        self.collectButton.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.right.equalTo(self.deleteButton.snp.left).offset(-16)
        }
    }

    @objc private func collectClicked() {
        self.collectClosure?()
    }

    @objc private func deleteClicked() {
        self.deleteClosure?()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
