//
//  BottomScrollView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation


class BottomScrollView: UIView {
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .white
        addSubview(backBtn)
        setUI()
    }
    
    func setUI() {
        backBtn.snp.makeConstraints { (make) in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(16)
        }
        backBtn.si.imagePosition(at: .left, space: 3)
    }
    
    lazy var backBtn = UIButton().then { (btn) in
        btn.titleLabel?.font = .xSemibold(16)
        btn.setTitle("返回", for: .normal)
        btn.setImage(R.image.mirror_horizontalScrollback(), for: .normal)
        btn.setTitleColor(.black, for: .normal)
    }
}
