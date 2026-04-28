//
//  CancellationRetainCardCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift

class CancellationRetainCardCell: UITableViewCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        let container = UIView()
        container.backgroundColor = .white
        container.cornerRadius = 4
        self.contentView.addSubview(container)
        container.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview().offset(-12)
        }
        let titleLabel = UILabel()
        titleLabel.font = .xMedium(14)
        titleLabel.textColor = .black
        titleLabel.text = R.string.localizable.cancellationRetainTipTitle()
        let contentLabel = UILabel()
        contentLabel.font = .xRegular(12)
        contentLabel.textColor = .x7A7A7A
        contentLabel.numberOfLines = 0
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 5
        let attributedContent = NSAttributedString(
            string: R.string.localizable.cancellationRetainTipContent(),
            attributes: [.paragraphStyle: paragraphStyle]
        )
        contentLabel.attributedText = attributedContent
        container.addSubviews([titleLabel, contentLabel])
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalToSuperview().offset(16)
            make.height.equalTo(24)
        }
        contentLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.bottom.equalToSuperview().offset(-30).priority(.high)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
