//
//  WriteOffLblProtocol.swift
//  SISYPHE
//
//  Created by AWL on 2021/6/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

protocol WriteOffLblProtocol {
    var writeOffLbl: PaddingLabel { get set }
    func getWriteOffLbl() -> PaddingLabel
}

extension WriteOffLblProtocol {
    func getWriteOffLbl() -> PaddingLabel {
        let label = PaddingLabel()
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.backgroundColor = UIColor.clear
        label.text = "用户已注销"
        label.borderColor = UIColor.adapterColor("#C1C1C1")
        label.backgroundColor = UIColor.adapterColor("#F0F0F0")
        label.borderWidth = 0.5
        label.layer.cornerRadius = 2.0
        label.clipsToBounds = true
        label.isHidden = true
        label.textInsets = UIEdgeInsets(top: 2, left: 4, bottom: 2, right: 4)
        return label
    }
}
