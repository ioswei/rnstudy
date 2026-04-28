//
//  DragMonthHeaderView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class DragMonthHeaderView: UICollectionReusableView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.addSubview(self.titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.left.equalToSuperview()
        }
    }
    // 14+14+12
    static let size = CGSize(width: QWidthScreen - 48, height: 40)
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.text = ""
    }
    
    var titleStr = "" {
        didSet {
            titleLabel.text = titleStr
        }
    }
    
}
