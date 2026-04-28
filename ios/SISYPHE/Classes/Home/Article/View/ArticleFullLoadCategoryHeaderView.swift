//
//  ArticleFullLoadCategoryHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ArticleFullLoadCategoryHeaderView: UICollectionReusableView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalTo(16)
            maker.bottom.equalTo(-12)
        }

        addSubview(countLabel)
        countLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right)
            make.centerY.equalTo(titleLabel)
        }
    }

    lazy var titleLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .black
        label.textAlignment = .left
        label.text = "二级分类"
    }

    lazy var countLabel = UILabel().then { label in
        label.font = .sBold(12)
        label.textColor = .x333333
        label.text = "（23）"
        label.isHidden = true
    }

    var insetsLeft: CGFloat = 16 {
        didSet {
            titleLabel.snp.updateConstraints { maker in
                maker.leading.equalToSuperview().offset(self.insetsLeft)
            }
        }
    }

    var tempCategory: ArticleBookListCategoryDTO? {
        didSet {
            titleLabel.text = tempCategory?.categoryName
            if let model = tempCategory {
                if model.updateQuantity > 0 {
                    countLabel.isHidden = false
                    countLabel.text = "（\(model.updateQuantity)）"
                } else {
                    countLabel.isHidden = true
                }
            }
        }
    }
}
