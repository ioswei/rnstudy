//
//  ReviewDetailBookHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ReviewDetailBookHeaderView: UITableViewHeaderFooterView {
    
    static let height:CGFloat = 32
    
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(0)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.text = "书单列表 (0)"
        view.font = .xMedium(16)
        view.textColor = .black
        return view
    }()
}
