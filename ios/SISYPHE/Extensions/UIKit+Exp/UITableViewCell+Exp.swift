//
//  UITableViewCell+Exp.swift
//  SISYPHE
//
//  Created by blank on 2024/4/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import UIKit

public extension SIWrapper where Base: UITableViewCell {
    /// 约束布局的cell，计算出cell高度
    /// - Returns: 高度
    func calculateCellHeight() -> CGFloat {
        self.base.setNeedsUpdateConstraints()
        self.base.updateConstraintsIfNeeded()
        let height = self.base.contentView.systemLayoutSizeFitting(UIView.layoutFittingCompressedSize).height as CGFloat
        return height
    }
}
