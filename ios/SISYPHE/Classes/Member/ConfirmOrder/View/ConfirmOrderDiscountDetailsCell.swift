//
//  ConfirmOrderDiscountDetailsCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class ConfirmOrderDiscountDetailsCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.clipsToBounds = true
        self.contentView.addSubviews([self.titleLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(12)
            make.bottom.equalTo(-6)
        }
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
    
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "优惠明细"
    }
    
}
