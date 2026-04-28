//
//  IndexEmptyCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/11.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class IndexEmptyCell: BaseCell {

    // MARK: - viewLayout
    override func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.addSubview(self.frameView)
        self.frameView.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.bottom.equalTo(-0.5)
        }
    }

    lazy var frameView: UIView = {
        let view = UIView.init()
        view.backgroundColor = .clear
        return view
    }()
}

