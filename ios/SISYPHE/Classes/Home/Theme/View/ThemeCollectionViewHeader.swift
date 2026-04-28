//
//  ThemeCollectionViewHeader.swift
//  SISYPHE
//
//  Created by Link on 2022/5/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

enum ThemeListSortType: Int {
    case normal = 1
    case new = 2
    case hot = 3
}

class ThemeCollectionViewHeader: UIView {
    var selButton: UIButton?
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "共找到11个主题", fontColor: .black)
    }
    
    lazy var normalButton = UIButton().then { button in
        button.qk.setProperty(font: .xLight(14), title: "默认", fontColor: .x7A7A7A)
        button.setTitleColor(UIColor.adapterColor("#DFA450"), for: .selected)
        button.isSelected = true
        button.tag = ThemeListSortType.normal.rawValue
        button.addTarget(self, action: #selector(sortClick), for: .touchUpInside)
        self.selButton = button
    }
    
    lazy var newButton = UIButton().then { button in
        button.qk.setProperty(font: .xLight(14), title: "最新", fontColor: .x7A7A7A)
        button.setTitleColor(UIColor.adapterColor("#DFA450"), for: .selected)
        button.tag = ThemeListSortType.new.rawValue
        button.addTarget(self, action: #selector(sortClick), for: .touchUpInside)
    }
    
    lazy var hotButton = UIButton().then { button in
        button.qk.setProperty(font: .xLight(14), title: "最热", fontColor: .x7A7A7A)
        button.setTitleColor(UIColor.adapterColor("#DFA450"), for: .selected)
        button.tag = ThemeListSortType.hot.rawValue
        button.addTarget(self, action: #selector(sortClick), for: .touchUpInside)
    }

    /// 选中回调事件
    var sortSelectBlock: ((ThemeListSortType)->Void)?
    
    func layoutUI() {
        addSubviews([titleLabel, normalButton, newButton, hotButton])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(-8)
            make.height.equalTo(17)
        }
        
        normalButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-110)
            make.height.equalTo(22)
            make.width.equalTo(48)
            make.bottom.equalToSuperview().offset(-8)
        }
        
        newButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-58)
            make.height.equalTo(22)
            make.width.equalTo(48)
            make.bottom.equalToSuperview().offset(-8)
        }
        
        hotButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.height.equalTo(22)
            make.width.equalTo(48)
            make.bottom.equalToSuperview().offset(-8)
        }
    }
    
    @objc func sortClick(button: UIButton) {
        if self.selButton == button {
            return
        }
        button.isSelected = true
        self.selButton?.isSelected = false
        self.selButton = button
        self.sortSelectBlock?(ThemeListSortType.init(rawValue: button.tag) ?? .normal)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = true
        backgroundColor = .white
        layoutUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
