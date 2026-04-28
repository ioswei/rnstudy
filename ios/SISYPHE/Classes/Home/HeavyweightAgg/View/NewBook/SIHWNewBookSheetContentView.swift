//
//  SIHWNewBookSheetContentView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class SIHWNewBookSheetContentView: UIView {
    
    /// 选中结果回调
    public var seletedComplete: (((Category, Category?)?) -> Void)?
    
    /// 内容
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    /// 一级列表
    lazy var secondTable = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.register(cellWithClass: SIHWNewBookSheetContentCell.self)
    }
    
    /// 二级列表
    lazy var threeTable = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.register(cellWithClass: SIHWNewBookSheetContentCell.self)
    }
    
    /// 分割线
    lazy var hline = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    /// 分割线
    lazy var hBottomLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    /// 分割线
    lazy var vline = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    /// 重置
    lazy var resetButton = SIOutlineButton(type: .color, size: .XL).then { button in
        let titleLabel = UILabel(text: "重置")
        titleLabel.font = .font_label_01_500()
        titleLabel.textColor = .color_text_icon_brand_primary
        button.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        button.addTarget(self, action: #selector(resetAll), for: .touchUpInside)
    }
    
    /// 确定
    lazy var sureButton = SIBoxButton(type: .solid, size: .L).then { button in
        let titleLabel = UILabel(text: "确定")
        titleLabel.font = .font_label_01_500()
        titleLabel.textColor = .color_text_icon_white_1
        button.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        button.isEnabled = false
        button.addTarget(self, action: #selector(sureButtonPressed), for: .touchUpInside)
    }
    
    /// 选中的一级分类
    var firstCategory: Category?
    
    /// 当前选中的二级分类
    var secondCategory: Category? {
        didSet{
            if oldValue == secondCategory {
                return
            }
            threeCategory = nil
        }
    }
    
    /// 当前选中的三级分类
    var threeCategory: Category?
    
    //MAKR: - init funs
    override init(frame: CGRect) {
        super.init(frame: frame)
        mounted()
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func mounted() {
        backgroundColor = .xBlack(0.5)
    }
    
    func viewLayout() {
        addSubviews([contentView, resetButton, sureButton])
        resetButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        sureButton.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
            make.bottom.width.height.equalTo(resetButton)
            make.left.equalTo(resetButton.snp.right).offset(SpacingMacro.spacing_s)
        }
        
        contentView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(resetButton.snp.top).offset(-SpacingMacro.spacing_s)
        }
        
        contentView.addSubviews([secondTable, threeTable, hline, vline, hBottomLine])
        hline.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(1)
        }
        vline.snp.makeConstraints { make in
            make.width.equalTo(1)
            make.top.centerX.equalToSuperview()
            make.bottom.equalToSuperview()
        }
        hBottomLine.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(1)
        }
        secondTable.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.right.equalTo(vline.snp.left).inset(SpacingMacro.spacing_xs)
            make.top.bottom.equalToSuperview()
        }
        
        threeTable.snp.makeConstraints { make in
            make.left.equalTo(vline.snp.left).offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_xs)
            make.top.bottom.equalToSuperview()
        }
        
    }
    
    func bind() {
        
        
    }

    ///更新当前分类
    public func updateCurrentFirstCategory(_ category: Category) {
        firstCategory = category
        secondTable.reloadData {
            if self.secondCategory == nil {
                self.tableView(self.secondTable, didSelectRowAt: IndexPath(row: 0, section: 0))
            }
        }
        
    }
    
    ///更新当前二级分类
    public func updateCurrentSecondCategory(_ category: Category) {
        secondCategory = category
        selectedSecondCategory(category)
    }
    
    ///更新当前三级分类
    public func updateCurrentThreeCategory(_ category: Category) {
        threeCategory = category
        selectedThreeCategory(category)
    }
    
    ///重置
    @objc func resetAll() {
        seletedComplete?(nil)
    }
    
    ///确定
    @objc func sureButtonPressed() {
        if let second = secondCategory {
            seletedComplete?((second, threeCategory))
            return
        }
        seletedComplete?(nil)
    }
    
   class func conetnetHeight() -> CGFloat {
        return 348.sfit + SpacingMacro.spacing_s * 2.0
    }
    
}

extension SIHWNewBookSheetContentView: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if tableView == secondTable {
            return (firstCategory?.childList.count ?? 0) + 1
        } else {
            ///如果选中的是一级分类全部，则不显示右侧列表
            if firstCategory?.categoryCode == secondCategory?.categoryCode || secondCategory == nil {
                return 0
            }
            return (secondCategory?.childList.count ?? 0) + 1
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return SIHWNewBookSheetContentCell.cellHeight()
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIHWNewBookSheetContentCell.self)
        cell.selectionStyle = .none
        ///全部
        if indexPath.row == 0 {
            if let firstCategory = firstCategory, tableView == secondTable {
                ///二级列表
                let category = Category()
                category.categoryCode = firstCategory.categoryCode
                category.categoryName = "全部\(firstCategory.categoryName)"
                cell.updateModel(category)
                cell.setSelectedIndex(category.categoryCode == secondCategory?.categoryCode)
            } else if let secondCategory = secondCategory {
                ///三级
                let category = Category()
                category.categoryCode = secondCategory.categoryCode
                category.categoryName = "全部\(secondCategory.categoryName)"
                cell.updateModel(category)
                cell.setSelectedIndex(category.categoryCode == threeCategory?.categoryCode)
            }
            return cell
        }
        
        ///正常数据
        if let category = firstCategory?.childList[safe: indexPath.row - 1], tableView == secondTable {
            ///二级列表
            cell.updateModel(category)
            cell.setSelectedIndex(category.categoryCode == secondCategory?.categoryCode)
        } else if let category = secondCategory?.childList[safe: indexPath.row - 1] {
            ///三级
            cell.updateModel(category)
            cell.setSelectedIndex(category.categoryCode == threeCategory?.categoryCode)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        ///全部
        if indexPath.row == 0 {
            if let category = firstCategory, tableView == secondTable {
                ///二级选中
                selectedSecondCategory(category)
            } else if let category = secondCategory {
                ///三级
                selectedThreeCategory(category)
            }
            return
        }
        ///其他
        if let category = firstCategory?.childList[safe: indexPath.row - 1], tableView == secondTable {
            ///二级选中
            selectedSecondCategory(category)
        } else if let category = secondCategory?.childList[safe: indexPath.row - 1] {
            ///三级
            selectedThreeCategory(category)
        }
    }
    
    func selectedSecondCategory(_ category: Category) {
        secondCategory = category
        secondTable.reloadData()
        threeTable.reloadData()
        sureButton.isEnabled = false
        ///如果选中的是一级分类全部
        if firstCategory?.categoryCode == secondCategory?.categoryCode {
            sureButton.isEnabled = true
        } else {
            ///如果当前有三级
            tableView(threeTable, didSelectRowAt: IndexPath(row: 0, section: 0))
        }
    }
    
    func selectedThreeCategory(_ category: Category) {
        threeCategory = category
        threeTable.reloadData()
        sureButton.isEnabled = true
    }
    
}
