//
//  QafterRepalceResonCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin

/// 售后退款选择申请原因
class QafterRepalceResonCell: UITableViewCell {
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
            make.top.equalTo(20)
            make.left.equalTo(16)
            make.bottom.equalTo(-20)
        }
        contentView.addSubview(nextButton)
        nextButton.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        contentView.addSubview(desLabel)
        desLabel.snp.makeConstraints { (make) in
            make.right.equalTo(nextButton.snp.left).offset(-10)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
    }
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        return view
    }()

    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .xC1C1C1
        view.textAlignment = .right
        return view
    }()

    lazy var nextButton: UIButton = {
        let view = UIButton()
        view.isUserInteractionEnabled = false
        view.contentHorizontalAlignment = .right
        view.setImage(R.image.ic_mine_more_gray()?.si.imageWithTintColor(color: .x999999), for: .normal)
        return view
    }()
}
