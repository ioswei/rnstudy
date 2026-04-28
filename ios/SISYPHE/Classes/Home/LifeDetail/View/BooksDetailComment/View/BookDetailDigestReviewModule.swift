//
//  BookDetailDigestReviewModule.swift
//  SISYPHE
//
//  Created by Link on 2023/1/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class BookDetailDigestReviewModule: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var replyLabel: UILabel = {
        let view = UILabel.init(frame: CGRect.zero)
        view.font = .xRegular(14)
        view.textColor = .x333333
        view.numberOfLines = 2
        view.isUserInteractionEnabled = false
        return view
    }()

    let lineView = UIView()
    
    func setupUI() {
        lineView.backgroundColor = .xF0F0F0
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.height.equalTo(1)
            make.top.left.right.equalToSuperview()
        }
        
        addSubview(replyLabel)
        replyLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(7.5.fit)
            make.bottom.left.right.equalToSuperview()
        }
    }
}
