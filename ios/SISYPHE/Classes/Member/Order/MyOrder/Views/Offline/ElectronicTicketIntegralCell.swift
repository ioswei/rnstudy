//
//  ElectronicTicketIntegralCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ElectronicTicketIntegralCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.contentView.addSubview(titleNameLabel)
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
        titleNameLabel.snp.makeConstraints { make in
            make.top.equalTo(contentView.snp.top).offset(5)
            make.left.equalTo(contentView.snp.left).offset(14)
            make.right.equalTo(contentView.snp.right).offset(-24)
        }
    }
    
    // MARK: - lazy properties

    /// 显示标题
    lazy var titleNameLabel: UILabel = {
        let label = UILabel()
        label.text = "（订单完成后7天内到账）"
        label.textColor = .black
        label.font = .sBold14
        return label
    }()
    
}
