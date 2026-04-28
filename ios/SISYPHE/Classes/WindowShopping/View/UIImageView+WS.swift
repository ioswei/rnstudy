//
//  SIWSRecImageView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

extension SIWrapper where Base: UIImageView {
    
    /// 设置图片吸色
    /// - Parameter urlString: 图片加载链接
    /// - Parameter spuType: spuType类型 文创才会吸色
    func setColorAbsorption(_ urlString: String, _ spuType: Int) {
        base.backgroundColor = .white
        if spuType == 3 {
            if QData.isFindNewProdctDetailbackColor(url: urlString) {
                self.base.backgroundColor = .adapterColor(QData.fetchNewProdctDetailbackColor(url: urlString))
            } else {
                self.base.si.loadImagePath(path: urlString, type: .book, false, isAddPercentEncoding: true, .scaleAspectFit) {[weak base] image in
                    guard let base = base else { return }
                    if let image = image {
                        let color = QTools.newBookDetailGetTintColor(image: image)
                        QData.insertNewProdctDetailbackColor(url: urlString, adapterColor: color)
                        base.backgroundColor = .adapterColor(color)
                    } else {
                        self.base.backgroundColor = .adapterColor("#FAFAFA")
                    }
                }
            }
        } else {
            //图书不吸色
            self.base.si.loadImagePath(path: urlString, type: .book)
        }
    }
}
