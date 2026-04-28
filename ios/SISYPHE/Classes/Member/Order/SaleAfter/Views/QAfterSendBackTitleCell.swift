//
//  QAfterSendBackTitleCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QAfterSendBackTitleCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(tipsLabel)
        self.tipsLabel.snp.makeConstraints { (make) in
            make.top.equalToSuperview().offset(16)
            make.left.equalTo(16)
            make.bottom.equalToSuperview()
        }
    }

    // MARK: - lazy properties
    lazy var tipsLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textColor = .black
        view.text = "寄回商品"

        return view
    }()
}

