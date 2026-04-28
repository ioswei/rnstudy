//
//  ReadMonthTagsDetailModuleView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ReadMonthTagsDetailModuleView: UIView {

    lazy var tagLbl = UILabel().then { label in
        label.text = "# 阅读无处不在"
        label.textColor = UIColor(0x674520)
        label.font = .xMedium(12)
        label.si.viewRadius(12)
        label.si.boderColor(UIColor(0xB6A465), boderWidth: 1)
        label.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubview(tagLbl)
        tagLbl.snp.makeConstraints { make in
            make.width.equalTo(107)
            make.height.equalTo(24)
            make.top.left.bottom.equalToSuperview()
        }
        
    }
    
    func updateLabel(string: String) {
        
        tagLbl.text = string.count < 1 ? "" : "# \(string)"
        tagLbl.isHidden = string.count < 1
        let wid = tagLbl.text?.si.widthForComment(font: .xMedium(12)) ?? 83
        tagLbl.snp.updateConstraints { make in
            make.width.equalTo( CGFloat(wid) + 24)
        }
    }
    
}
