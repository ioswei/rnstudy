//
//  CardUserRuleCell.swift
//  SISYPHE
//
//  Created by Link on 2022/7/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class CardUseRuleCell: UITableViewCell {

    
    var ruleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x7A7A7A)
        label.numberOfLines = 0
        label.si.lineHeight(20)
    }
    

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.clipsToBounds = true
        contentView.addSubview(ruleLabel)
        ruleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(28)
            make.right.equalToSuperview().offset(-28)
            make.top.equalToSuperview().offset(6)
        }
    }
    

}
