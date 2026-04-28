//
//  QAfterDetailTitleCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class QAfterDetailTitleCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(12)
            make.left.equalTo(16)
            make.bottom.equalTo(-12)
        }
        contentView.addSubview(lineLabel)
        lineLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.left.equalTo(kMargin)
            make.height.equalTo(0.3)
            make.bottom.equalTo(-0.3)
        }
    }
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        view.text = "订单信息"
        return view
    }()
    lazy var lineLabel: UILabel = {
        let view = UILabel()
        view.backgroundColor = UIColor.adapterColor("#E5E5E5")
        return view
    }()
}
