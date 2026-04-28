//
//  UGCReviewDetailModuleView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class UGCReviewDetailModuleView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        addSubview(commentTitleLabel)
        addSubview(commentInfoLabel)
        
        commentTitleLabel.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        commentInfoLabel.snp.makeConstraints { make in
            make.top.equalTo(commentTitleLabel.snp.bottom).offset(6)
            make.left.bottom.right.equalToSuperview()
        }
    }
    
    func configData(model: ReviewModel) {
        
        if model.reviewTitle.count > 0 {
            commentInfoLabel.snp.remakeConstraints { make in
                make.top.equalTo(commentTitleLabel.snp.bottom).offset(6)
                make.left.bottom.right.equalToSuperview()
            }
            
            commentTitleLabel.text = model.reviewTitle
            commentTitleLabel.si.lineHeight(23, kern: 0, isUgcContent: true)
            
            commentInfoLabel.text = model.reviewContext
            commentInfoLabel.si.lineHeight(22, kern: 0.3, isUgcContent: true)
        } else {
            commentInfoLabel.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
            
            commentTitleLabel.text = ""
            commentInfoLabel.text = model.reviewContext
            commentInfoLabel.si.lineHeight(22, kern: 0.3, isUgcContent: true)
        }
    }
    
    private let commentTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(15)
        label.text = ""
        label.numberOfLines = 0
        label.textColor = .black
        return label
    }()
    
    private let commentInfoLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = ""
        label.numberOfLines = 0
        label.textColor = .x333333
        return label
    }()
}
