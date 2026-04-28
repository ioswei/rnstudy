//
//  MyAfterOrdeNoBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrdeNoBaseCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    // MARK: - viewLayout
    
    private func viewLayout() {
        // 售后单号
        contentView.addSubview(saleAfterLabel)
        saleAfterLabel.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.top.equalTo(12)
        }
        // 退款 || 退款
        contentView.addSubview(saleTypeLabel)
        saleTypeLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(saleAfterLabel)
            make.right.equalTo(-16)
        }

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.top.equalTo(39.5)
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(1)
        }
    }

    // MARK: - lazy properties
    
    lazy var saleAfterLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.text = "售后单号：535312345"
        view.textColor = .x7A7A7A
        return view
    }()

    lazy var saleTypeLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.text = "退款"
        view.textColor =  UIColor.x7A7A7A
        return view
    }()

    lazy var lineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)
        return view
    }()
}
