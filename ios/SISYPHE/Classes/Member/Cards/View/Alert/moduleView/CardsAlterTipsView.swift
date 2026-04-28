//
//  CardsAlterTipsView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
/// 前面有绿色竖线标题
class CardsAlterTipsView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubview(titleLabel)
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 4, height: 15))
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.lineView.snp.right).offset(9)
            make.centerY.equalTo(self.lineView.snp.centerY)
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .black
        label.textAlignment = .left
        label.font = .xRegular(14)
        return label
    }()
    
    lazy var lineView: UIView = {
        let lineView = UIView()
        lineView.backgroundColor = .x046626
        return lineView
    }()
}

/// 内容是绿色的标题
class CardsAlterContentTitleView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubview(titleLabel)
        addSubview(contentLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.centerY.equalToSuperview()
        }
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(9)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .black
        label.textAlignment = .left
        label.font = .xRegular(13)
        label.setContentHuggingPriority(.required, for: .horizontal)
        return label
    }()
    
    lazy var contentLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x046626
        label.textAlignment = .left
        label.font = .xRegular(13)
        return label
    }()
}
