//
//  CommentShareMarginCell.swift
//  SISYPHE
//
//  Created by Link on 2022/3/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class CommentShareMarginCell: UITableViewCell {

    // MARK: - system
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        contentView.addSubview(sysBackView)

        sysBackView.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(16)
            make.top.bottom.equalToSuperview()
        }
        self.isUserInteractionEnabled = false
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var sysBackView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")
        return view
    }()
}
