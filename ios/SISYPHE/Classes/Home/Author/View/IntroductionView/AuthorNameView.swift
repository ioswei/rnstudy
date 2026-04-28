//
//  AuthorNameView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class AuthorNameView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubview(self.authorNameLabel)
        self.authorNameLabel.snp.makeConstraints { maker in
            maker.left.right.centerX.centerY.equalToSuperview()
        }
    }

    lazy var authorNameLabel: UILabel = {
        let authorNameLabel = UILabel()
        authorNameLabel.font = .xRegular(18)
        authorNameLabel.textColor = .white
        authorNameLabel.textAlignment = .center

        return authorNameLabel
    }()
}
