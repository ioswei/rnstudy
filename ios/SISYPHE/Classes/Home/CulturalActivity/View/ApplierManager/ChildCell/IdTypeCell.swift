//
//  IdTypeCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class IdTypeCell: UITableViewCell {
    lazy var contentTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x7A7A7A)
        label.numberOfLines = 2
    }

    let lineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#E4E4E4")
    }

    func layoutView() {
        contentView.addSubview(contentTitleLabel)
        contentTitleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(contentView).offset(11)
            make.bottom.equalTo(contentView).offset(-11)
            make.width.equalTo(85)
        }

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(12)
            make.right.equalTo(contentView).offset(-12)
            make.height.equalTo(1)
            make.bottom.equalTo(contentView)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        layoutView()
        selectionStyle = .none
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
