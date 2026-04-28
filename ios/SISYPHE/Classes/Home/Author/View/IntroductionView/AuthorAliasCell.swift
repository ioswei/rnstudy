//
//  AuthorAliasCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import UIKit


class AuthorAliasCell: BaseCell {
    
    override func viewLayout() {
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.aliasLabel)
        self.aliasLabel.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.top.equalTo(25)
            maker.bottom.equalToSuperview()
        }
    }

    override var model: Any? {
        didSet {
            if let desStr = self.model as? String {
                self.aliasLabel.text = desStr
                self.aliasLabel.si.lineHeight(12, .justified, lineBreakMode: .byTruncatingTail)
            }
        }
    }

    lazy var aliasLabel: SISLabel = {
        let aliasLabel = SISLabel()
        aliasLabel.font = .sRegular(12)
        aliasLabel.textColor = .white
        aliasLabel.textAlignment = .left
        aliasLabel.numberOfLines = 2
        aliasLabel.text = ""
        aliasLabel.si.lineHeight(12)
        aliasLabel.lineBreakMode = .byTruncatingTail
        aliasLabel.verticalAlignment = .VerticalAlignmentTop
        return aliasLabel
    }()
}
