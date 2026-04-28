//
//  AuthorHonorCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import UIKit


class AuthorHonorCell: BaseCell {
    
    override func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.addSubviews([self.desLabel, self.expandButton])
        self.desLabel.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.top.equalTo(0)
            maker.bottom.equalToSuperview().offset(-16)
        }

        self.expandButton.snp.makeConstraints { maker in
            maker.height.equalTo(20)
            maker.width.equalTo(80)
            maker.right.bottom.equalTo(-16)
        }
        self.expandButton.si.imagePosition(at: .right, space: 0)
        self.expandButton.si.setEnlargeEdge(top: 30, bottom: 16, left: 100, right: 16)
    }
    
    override var model: Any? {
        didSet {
            if let honorStr = self.model as? String {
                self.desLabel.text = honorStr
                self.desLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            }
        }
    }

    lazy var desLabel: SISLabel = {
        let desLabel = SISLabel()
        desLabel.font = .xRegular(14)
        desLabel.textColor = .black
        desLabel.textAlignment = .justified
        desLabel.numberOfLines = 0
        desLabel.lineBreakMode = .byTruncatingTail
        desLabel.verticalAlignment = .VerticalAlignmentTop
        return desLabel
    }()

    lazy var expandButton: NoHighlightButton = {
        let expandButton = NoHighlightButton()
        expandButton.addTarget(self, action: #selector(expandButtonAction), for: .touchUpInside)
        expandButton.setImage(R.image.icon_label_down(), for: .normal)
        expandButton.setImage(R.image.icon_label_up(), for: .selected)
        expandButton.contentHorizontalAlignment = .right
        expandButton.contentVerticalAlignment = .center
        expandButton.setTitle("展开", for: .normal)
        expandButton.setTitle("收起", for: .selected)
        expandButton.titleLabel?.font = .xRegular(15)
        expandButton.setTitleColor(UIColor.xD7A462, for: .normal)
        expandButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .normal)
        expandButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .highlighted)
        expandButton.isHighlighted = false
        return expandButton
    }()

    @objc func expandButtonAction() {
        self.delegate?.action?()
    }
}
