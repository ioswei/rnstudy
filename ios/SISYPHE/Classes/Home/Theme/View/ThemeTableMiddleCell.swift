//
//  ThemeTableMiddleCell.swift
//  SISYPHE
//
//  Created by Link on 2022/5/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ThemeTableMiddleCell: UITableViewCell {
    var item: ThemeCategroyModel? {
        didSet{
            if let model = item {
                titleLabel.text = model.categoryName
            }
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .black)
        label.textAlignment = .left
        label.numberOfLines = 2
    }

    lazy var pointView = UIView().then { view in
        view.backgroundColor = .x046626
        view.cornerRadius = 2
        view.isHidden = true
    }
    
    var isSelectedCell = false {
        didSet{
            titleLabel.font = .xRegular(12)
            if item?.children?.count ?? 0 <= 1 { // 没有三级，只有二级
                pointView.isHidden = !isSelectedCell
                if isSelectedCell {
                    titleLabel.font = .xMedium(12)
                }
            } else{
                pointView.isHidden = true
            }
            if isSelectedCell {
                titleLabel.textColor = .x046626
                backgroundColor = .white
            }else{
                titleLabel.textColor = .black
                backgroundColor = .xF7F7F7
            }
        }
    }
    
    var isThreeLevel = false {
        didSet{
            if isThreeLevel {
//                titleLabel.textAlignment = .center
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                    make.right.equalToSuperview().offset(-10)
                }
            }else{
//                titleLabel.textAlignment = .left
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                }
            }
        }
    }
    
    
    func layoutUI() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-8)
        }
        
        contentView.addSubview(pointView)
        pointView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(4)
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}


class ArticleTableMiddleCell: UITableViewCell {
    var item: ArticleBookListCategoryDTO? {
        didSet{
            if let model = item {
                titleLabel.text = model.categoryName
            }
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .black)
        label.textAlignment = .left
        label.numberOfLines = 2
    }

    lazy var pointView = UIView().then { view in
        view.backgroundColor = .x046626
        view.cornerRadius = 2
        view.isHidden = true
    }
    var isChildenCategory: Bool = false
    var isSelectedCell = false {
        didSet{
            titleLabel.font = .xRegular(12)
            if item?.childNodes?.count ?? 0 <= 1 { // 没有三级，只有二级
                pointView.isHidden = !isSelectedCell
                if isSelectedCell {
                    titleLabel.font = .xMedium(12)
                }
            } else{
                pointView.isHidden = true
            }
            if isSelectedCell {
                if self.isChildenCategory {
                    titleLabel.textColor = UIColor(hex: 0x9A5913)
                    pointView.backgroundColor = UIColor(hex: 0x9A5913)
                    backgroundColor = UIColor(hex: 0xFFE8C4)
                } else {
                    titleLabel.textColor = .x046626
                    pointView.backgroundColor  = .x046626
                    backgroundColor = .white
                }
            }else{
                titleLabel.textColor = .black
                backgroundColor = .xF7F7F7
            }
        }
    }
    
    var isThreeLevel = false {
        didSet{
            if isThreeLevel {
//                titleLabel.textAlignment = .center
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                    make.right.equalToSuperview().offset(-10)
                }
            }else{
//                titleLabel.textAlignment = .left
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                }
            }
        }
    }
    
    
    func layoutUI() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-8)
        }
        
        contentView.addSubview(pointView)
        pointView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(4)
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}


class ChildrenTableMiddleCell: UITableViewCell {
    var item: ChildrenCategoryModel? {
        didSet{
            if let model = item {
                titleLabel.text = model.categoryName
            }
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .black)
        label.textAlignment = .left
        label.numberOfLines = 2
    }

    lazy var pointView = UIView().then { view in
        view.backgroundColor = .x046626
        view.cornerRadius = 2
        view.isHidden = true
    }
    var isChildenCategory: Bool = false
    var isSelectedCell = false {
        didSet{
            titleLabel.font = .xRegular(12)
            if item?.childList.count ?? 0  <= 1 { // 没有三级，只有二级
                pointView.isHidden = !isSelectedCell
                if isSelectedCell {
                    if self.isChildenCategory {
                        titleLabel.font = .xMedium(12)
                    } else {
                        titleLabel.font = .xRegular(12)
                    }
                }
            } else{
                pointView.isHidden = true
            }
            if isSelectedCell {
                if self.isChildenCategory {
                    titleLabel.textColor = UIColor(hex: 0x9A5913)
                    pointView.backgroundColor = UIColor(hex: 0x9A5913)
                    backgroundColor = UIColor(hex: 0xFFE8C4)
                } else {
                    titleLabel.textColor = .x046626
                    pointView.backgroundColor  = .x046626
                    backgroundColor = .white
                }
            }else{
                titleLabel.textColor = .black
                if self.isChildenCategory {
                    backgroundColor = .white
                } else {
                    backgroundColor = .xF7F7F7
                }
            }
        }
    }
    
    var isThreeLevel = false {
        didSet{
            if isThreeLevel {
//                titleLabel.textAlignment = .center
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                    make.right.equalToSuperview().offset(-10)
                }
            }else{
//                titleLabel.textAlignment = .left
                titleLabel.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalToSuperview().offset(10)
                }
            }
        }
    }
    
    
    func layoutUI() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-8)
        }
        
        contentView.addSubview(pointView)
        pointView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(4)
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
