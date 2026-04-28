//
//  AuthorDesCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import UIKit


class AuthorDesCell: BaseCell {
    
    override func viewLayout() {
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.desLabel)
        self.desLabel.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.top.equalTo(25)
            maker.bottom.equalToSuperview().offset(-16)
        }
    }

    override var model: Any? {
        didSet {
            if let desStr = self.model as? String {
                self.desLabel.text = desStr
                self.desLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            }
        }
    }

    lazy var desLabel: SISLabel = {
        let desLabel = SISLabel()
        desLabel.font = .xRegular(14)
        desLabel.textColor = .white
        desLabel.textAlignment = .justified
        desLabel.numberOfLines = 0
        desLabel.text = ""
        desLabel.lineBreakMode = .byTruncatingTail
        desLabel.verticalAlignment = .VerticalAlignmentTop

        return desLabel
    }()

}
