//
//  ThemeCategrayModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ThemeCategroyModel: HandyJSON {
    /// 类目编码
    var categoryCode = ""
    /// 类目名称
    var categoryName = ""
    /// 子类目
    var children: [ThemeCategroyModel]?
    /// 类目层级
    var level = 0
    /// 类目描述
    var memo = ""
    /// 父类目编码
    var parentCategoryCode = ""
    /// 序号
    var sort = 0
    /// 编码路径
    var codePath = ""
    
    var cellSize = CGSize(width: 0, height: 0)

    required init() {}
    
    func didFinishMapping() {
        cellSize = self.calculatedCellSize()
    }
    
    private func calculatedCellSize() -> CGSize {
        let titleWidth = NSString(string: self.categoryName).boundingRect(
            with: CGSize(width: .greatestFiniteMagnitude, height: 22.0),
            options: [.usesFontLeading, .usesLineFragmentOrigin],
            attributes: [.font: UIFont.xRegular(14)],
            context: nil
        ).width
        return CGSize(width: titleWidth + 44, height: 38)
    }
}
