//
//  AuthorNationalityCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class AuthorNationalityCell: BaseCell {
    
    override func viewLayout() {
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.nationalityLabel)
        self.nationalityLabel.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.top.equalTo(2)
            maker.height.equalTo(20)
            maker.bottom.equalToSuperview()
        }
    }

    override var model: Any? {
        didSet {
            if let nationality = self.model as? String {
                self.nationalityLabel.text = nationality
            }
        }
    }

    lazy var nationalityLabel: UILabel = {
        let nationalityLabel = UILabel()
        nationalityLabel.font = .sRegular(12)
        nationalityLabel.textColor = .white
        nationalityLabel.textAlignment = .left
        nationalityLabel.text = ""
        nationalityLabel.lineBreakMode = .byTruncatingTail

        return nationalityLabel
    }()
}


