//
//  ReviewDetailBookFooterView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/29.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ReviewDetailBookFooterView: UITableViewHeaderFooterView {

    static let height:CGFloat = 24
    
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.top.bottom.equalTo(0)
            make.right.lessThanOrEqualTo(self.snp.right)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.text = "  # 那些对你影响深远的书  "
        view.font = .xMedium(12)
        view.textColor = .adapterColor("#674520")
        view.layer.cornerRadius = ReviewDetailBookFooterView.height/2
        view.layer.borderColor = UIColor.adapterColor("#B6A465").cgColor
        view.layer.borderWidth = 1
        return view
    }()

}
