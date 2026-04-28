//
//  SearchMarqueeCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewCell
import UIKit
import class SiSYPHEUIKit.FSPagerView

class SearchMarqueeCell: FSPagerViewCell {
    
    var snpBottom = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        // 设置这个，是消除FSPagerViewCell自带的阴影
        self.contentView.layer.shadowColor = UIColor.clear.cgColor
        
        contentView.backgroundColor = .clear
        contentView.addSubview(titleLabel)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: 数据填充
    func config(_ model: ShadingWordModel) {
        titleLabel.text = model.shadingKey
    }

    // MARK: 布局
    override func layoutSubviews() {
        super.layoutSubviews()

        titleLabel.snp.makeConstraints { make in
            if snpBottom {
                make.bottom.equalToSuperview()
            } else {
                make.centerY.equalToSuperview()
            }
            make.left.equalToSuperview()
        }
    }

    // MARK: 控件
    lazy var titleLabel : UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.text = "搜索"
        return label
    }()
}
