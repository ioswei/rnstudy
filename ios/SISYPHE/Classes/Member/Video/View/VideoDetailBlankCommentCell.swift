//
//  VideoDetailBlankCommentCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  无评论cell

import UIKit

class VideoDetailBlankCommentCell: UITableViewCell {
    
    static let cellHeight = 50
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white

        contentView.addSubview(infoLabel)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        infoLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(10)
            make.left.equalToSuperview().offset(16)
        }
    }
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.numberOfLines = 1
        label.text = "暂无评论，快来分享吧～"
        return label
    }()
}
