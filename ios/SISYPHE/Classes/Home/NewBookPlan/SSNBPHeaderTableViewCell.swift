//
//  SSNBPHeaderTableViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class SSNBPHeaderTableViewCell: BaseCell {

    override var model: Any? {
        didSet {
            if let headerTitle = model as? String {
                self.titleL.text = headerTitle
            }
        }
    }
    
    // MARK: - viewLayout
    override func viewLayout() {
        self.backgroundColor = UIColor.clear
        self.addSubviews([self.leftView, self.titleL])
        self.leftView.snp.makeConstraints { make in
            make.top.equalTo(1)
            make.left.equalTo(16)
            make.bottom.equalToSuperview().inset(19)
            make.width.equalTo(4)
            make.height.equalTo(20)
        }
        
        self.titleL.snp.makeConstraints { make in
            make.left.equalTo(self.leftView.snp.right).offset(6)
            make.centerY.equalTo(self.leftView)
        }
    }
    
    lazy var leftView = UIView().then { view in
        view.backgroundColor = .x046626
    }
    
    lazy var titleL: UILabel = {
        let label = UILabel.label(.sBold(18.fit), textColor: .black, text: "书单分类")
        return label
    }()
}
