//
//  ElectronicTicketSubCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ElectronicTicketSubCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.contentView.addSubview(disNameLabel)
        self.contentView.addSubview(valueLabel)
        setUpUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    // MARK: - lazy setUpUI
    
    private func setUpUI() {
        disNameLabel.snp.makeConstraints { make in
            make.top.equalTo(contentView.snp.top).offset(2)
            make.bottom.equalTo(contentView.snp.bottom).offset(-2)
            make.left.equalTo(contentView.snp.left).offset(40)
            make.right.equalTo(90)
        }
        valueLabel.snp.makeConstraints { make in
            make.centerY.equalTo(disNameLabel)
            make.right.equalTo(contentView).offset(-24)
        }
    }
    
    // MARK: - lazy properties

    /// 显示标题
    lazy var disNameLabel: UILabel = {
        let label = UILabel()
        label.text = "充值订单"
        label.textColor = .black
        label.numberOfLines = 0
        label.font = .sMedium14
        return label
    }()
    
    /// 值
    lazy var valueLabel: UILabel = {
        let label = UILabel()
        label.text = "12.00"
        label.textColor = .black
        label.font = .sBold14
        return label
    }()
}
