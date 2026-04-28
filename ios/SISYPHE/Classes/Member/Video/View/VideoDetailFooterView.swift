//
//  VideoDetailFooterView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class VideoDetailFooterView: UITableViewHeaderFooterView {
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white
        
        contentView.addSubview(lineView)
        contentView.addSubview(sectionView)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
   
        lineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(0.5)
            make.centerY.equalToSuperview()
        }
        
        sectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(8)
        }
    }
    
    //MARK: 控件
    let sectionView: UIView = {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        return view
    }()
    
    //MARK: 控件
    let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()

}
