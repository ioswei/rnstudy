//
//  MyAfterOrderTotolPriceBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderTotolPriceBaseCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.clipsToBounds = true
        self.selectionStyle = .none
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    // MARK: - viewLayout
    
    private func viewLayout() {
        self.contentView.addSubview(self.priceLabel)
        self.contentView.addSubview(self.titleLabel)
        self.priceLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(self.titleLabel.snp.centerY).offset(-1)
            make.right.equalTo(-16)
        }
        
        self.titleLabel.snp.makeConstraints { (make) in
            make.right.equalTo(self.priceLabel.snp.left).offset(-2)
            make.top.equalTo(10)
            make.bottom.equalTo(-16)
        }
    }
    
    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold(16)
        view.textColor = .xC50000
        view.numberOfLines  = 1
        view.setContentCompressionResistancePriority(.required, for: .horizontal)
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = "退款金额："
        view.textColor = .black
        view.numberOfLines  = 1
        return view
    }()
    
}
