//
//  BookListTitleView.swift
//  SISYPHE
//
//  Created by Link on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class BookListTitleView: UIView {
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "书单", fontColor: .black)
    }

    lazy var desLabel = UILabel().then { label in
        label.qk.setProperty(font: .xLight(12), title: "在精彩文章中发现好书", fontColor: .x7A7A7A)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([titleLabel, desLabel])

        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(4)
            make.centerX.equalToSuperview()
            make.height.equalTo(24)
        }

        desLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-5)
            make.centerX.equalToSuperview()
            make.height.equalTo(24)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
