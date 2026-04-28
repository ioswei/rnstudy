//
//  ChildrenSelectMenu.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

/// 菜单table类型
enum MenuTableViewType: Int {
    case left = 1001
    case middle = 1002
    case right = 1003
}

let leftTableWith: CGFloat = 92.fit
let kTableMenuHeight: CGFloat = 250

class ChildrenSelectMenu:  UIView {
    
    var categroyHandyTuple: ([ChildrenCategoryModel], String)? {
        didSet {
            /// 插入全部cell，以及查找，传入的category分类
            if let tuple = categroyHandyTuple {
                let list = tuple.0
                let categroyCode = tuple.1
                var isFound = false
                for (index, item) in list.enumerated() {
                    // 插入2级全部
                    item.childList.insert(setupAllCategroyModel(item: item), at: 0)
                    // 查找选择目录
                    if !isFound && categroyCode == item.categoryCode {
                        isFound = true
                        leftSelectedIndexPath = IndexPath(row: index, section: 0)
                        middleSelectedIndexPath = IndexPath(row: 0, section: 0)
                    }
                    
                    for (childIndex, childItem) in item.childList.enumerated() { // 插入三级全部
                        childItem.childList.insert(setupAllCategroyModel(item: childItem), at: 0)
                        // 查找选择目录
                        if !isFound && categroyCode == childItem.categoryCode {
                            isFound = true
                            leftSelectedIndexPath = IndexPath(row: index, section: 0)
                            middleSelectedIndexPath = IndexPath(row: childIndex, section: 0)
                            rightSelectedIndexPath = IndexPath(row: 0, section: 0)
                        }
                        
                        /// 查找第三级
                        for (lastIndex, lastItem) in childItem.childList.enumerated() {
                            if isFound {
                                break
                            }else{
                                if categroyCode == lastItem.categoryCode {
                                    isFound = true
                                    leftSelectedIndexPath = IndexPath(row: index, section: 0)
                                    middleSelectedIndexPath = IndexPath(row: childIndex, section: 0)
                                    rightSelectedIndexPath = IndexPath(row: lastIndex, section: 0)
                                }
                            }
                        }
                    }
                    
                }
                leftDataArray = list
                leftTableView.reloadData()
                self.updateSelectedUI()
            }
        }
    }
    
    /// 是否是三级(用户第二集cell的标题是否居中)
    var isThreeLevel = false
    
    var leftDataArray: [ChildrenCategoryModel] = []
    var middleDataArray: [ChildrenCategoryModel] = []
    var rightDataArray: [ChildrenCategoryModel] = []
    
    /// 当前选中cell
    var leftSelectedIndexPath: IndexPath?
    var middleSelectedIndexPath: IndexPath?
    var rightSelectedIndexPath: IndexPath?
    
    lazy var leftTableView = UITableView().then { tableView in
        tableView.tag = MenuTableViewType.left.rawValue
        tableView.delegate = self
        tableView.dataSource = self
        tableView.backgroundColor = .white
        tableView.showsVerticalScrollIndicator = false
        tableView.separatorStyle = .none
        tableView.register(cellWithClass: ThemeTableCell.self)
    }
    
    lazy var middleTableView = UITableView().then { tableView in
        tableView.tag = MenuTableViewType.middle.rawValue
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.register(cellWithClass: ChildrenTableMiddleCell.self)
        tableView.showsVerticalScrollIndicator = false
        tableView.isHidden = true
        tableView.backgroundColor = .white
        tableView.clipsToBounds = true
    }
    
    lazy var rightTableView = UITableView().then { tableView in
        tableView.tag = MenuTableViewType.right.rawValue
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.backgroundColor = .white
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: ThemeTableSubCell.self)
        tableView.isHidden = true
    }
    
    var selectedBlcok: ((ChildrenCategoryModel) -> Void)?
    
    func layoutUI() {
        addSubviews([leftTableView, middleTableView, rightTableView])
        
        leftTableView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(leftTableWith)
        }
        
        let leftLineView = UIView().then { lineView in
            lineView.backgroundColor = .xF0F0F0
        }
        addSubview(leftLineView)
        leftLineView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.right.equalTo(leftTableView)
            make.width.equalTo(1)
        }
        
        middleTableView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(leftTableView.snp.right)
            //            make.width.equalTo(leftTableWith)
            make.right.equalToSuperview()
        }
        let rightLineView = UIView().then { lineView in
            lineView.backgroundColor = .xF0F0F0
        }
        addSubview(rightLineView)
        rightLineView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.right.equalTo(middleTableView)
            make.width.equalTo(1)
        }
        
        rightTableView.snp.makeConstraints { make in
            make.top.right.bottom.equalToSuperview()
            make.left.equalTo(middleTableView.snp.right)
        }
        
        let lineView = UIView().then { lineView in
            lineView.backgroundColor = .xF0F0F0
        }
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.right.left.bottom.equalToSuperview()
            make.height.equalTo(1)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = true
        backgroundColor = .white
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 初始化生成全部模型
    /// - Parameter item: 父模型
    /// - Returns: 生成的全部模型
    func setupAllCategroyModel(item: ChildrenCategoryModel) -> ChildrenCategoryModel {
        let temp = ChildrenCategoryModel()
        temp.categoryName = "全部"
        temp.categoryCode = item.categoryCode
        temp.isChildenCategory = item.isChildenCategory
        //        temp.memo = item.memo
        return temp
    }
    
    func showTable(_ animation: Bool = true) {
        if animation == false {
            self.height = kTableMenuHeight
            self.alpha = 1.0
            self.layoutIfNeeded()
        }else{
            UIView.animate(withDuration: 0.25) {
                self.height = kTableMenuHeight
                self.alpha = 1.0
                self.layoutIfNeeded()
            }
        }
    }
    
    func dismissTable() {
        UIView.animate(withDuration: 0.25) {
            self.height = 0
            self.alpha = 0
            self.layoutIfNeeded()
        }
    }
    
    /// 判断当前index是否是选中状态
    /// - Parameters:
    ///   - selectedIndexPath: 当前选中的Cell
    ///   - indexPath: 当前渲染IndePath
    /// - Returns: true 选中   false未选中
    func jugeCellSelectStatus(_ selectedIndexPath: IndexPath?, _ indexPath: IndexPath) -> Bool {
        if let selIndexPath = selectedIndexPath {
            if indexPath.row == selIndexPath.row {
                return true
            } else {
                return false
            }
        }
        return false
    }
    
    /// 标题
    var firstTitle = ""
    var lastTitle = ""
    /// 获取展示分类名称
    /// - Returns: 拼接好的名称
    func fetchContentTitle() -> String {
        var title = ""
        if let index = leftSelectedIndexPath {
            if leftDataArray.count > index.row {
                title = leftDataArray[index.row].categoryName
                firstTitle = title
            }
        }
        
        if let index = middleSelectedIndexPath {
            if middleDataArray.count > index.row {
                title = "\(title)/\(middleDataArray[index.row].categoryName)"
            }
            
        }
        
        if let index = rightSelectedIndexPath {
            if rightDataArray.count > index.row {
                title = "\(title)/\(rightDataArray[index.row].categoryName)"
            }
        }
        let categoryNames = title.components(separatedBy: "/")
        self.lastTitle = categoryNames.last ?? ""
        if self.lastTitle == "全部" {
            let lastIndex = categoryNames.count - 2
            if lastIndex < categoryNames.count {
                self.lastTitle = categoryNames[lastIndex]
            }
        }
        return title
    }
    
    /// 更新选中Cell
    func updateSelectedUI() {
        guard let leftIndexPath = leftSelectedIndexPath,let middleIndexPath = middleSelectedIndexPath else { return }
        var item = leftDataArray[leftIndexPath.row]
        let cateList = item.childList
        isThreeLevel = false
        middleDataArray = cateList
        middleTableView.isHidden = false
        rightTableView.isHidden = true
        middleTableView.reloadData()
        middleTableView.snp.updateConstraints { make in
            make.right.equalToSuperview()
        }
        
        
        item = middleDataArray[middleIndexPath.row]
        if item.childList.count <= 1 { // 没有三级，只有二级  /// 直接选中当前
            isThreeLevel = false
            middleTableView.snp.updateConstraints { make in
                make.right.equalToSuperview()
            }
        } else {
            let cateList = item.childList
            isThreeLevel = true
            rightDataArray = cateList
            rightTableView.isHidden = false
            rightTableView.reloadData()
            middleTableView.snp.updateConstraints { make in
                make.right.equalToSuperview().offset(-191.fit)
            }
            
        }
        
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now()+0.05) {[weak self] in
            guard let self = self else { return }
            self.leftTableView.scrollToRow(at: leftIndexPath, at: .middle, animated: false)
            self.middleTableView.scrollToRow(at: middleIndexPath, at: .middle, animated: false)
            if let rightIndexPath = self.rightSelectedIndexPath {
                if self.rightDataArray.count > 0 {
                    self.rightTableView.scrollToRow(at: rightIndexPath, at: .middle, animated: false)
                }
            }
        }
    }
}

extension ChildrenSelectMenu: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let type = MenuTableViewType(rawValue: tableView.tag)
        switch type {
        case .left:
            return leftDataArray.count
        case .middle:
            return middleDataArray.count
        case .right:
            return rightDataArray.count
        default:
            return 0
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 50
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let type = MenuTableViewType(rawValue: tableView.tag) ?? MenuTableViewType.left
        switch type {
        case .left:
            let cell = tableView.dequeueReusableCell(withClass: ThemeTableCell.self)
            let item = leftDataArray[indexPath.row]
            cell.titleLabel.text = item.categoryName
            cell.isChildenCategory = item.isChildenCategory
            cell.isSelectedCell = jugeCellSelectStatus(leftSelectedIndexPath, indexPath)
            return cell
        case .middle:
            let cell = tableView.dequeueReusableCell(withClass: ChildrenTableMiddleCell.self)
            let item = middleDataArray[indexPath.row]
            cell.item = item
            cell.isChildenCategory = item.isChildenCategory
            cell.isSelectedCell = jugeCellSelectStatus(middleSelectedIndexPath, indexPath)
            cell.isThreeLevel = isThreeLevel
            return cell
        case .right:
            let cell = tableView.dequeueReusableCell(withClass: ThemeTableSubCell.self)
            let item = rightDataArray[indexPath.row]
            cell.isChildenCategory = item.isChildenCategory
            cell.titleLabel.text = item.categoryName
            cell.isSelectedCell = jugeCellSelectStatus(rightSelectedIndexPath, indexPath)
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let type = MenuTableViewType(rawValue: tableView.tag)
        switch type {
        case .left:
            leftSelectedIndexPath = indexPath
            middleSelectedIndexPath = nil
            rightSelectedIndexPath = nil
            leftTableView.reloadData()
            
            let item = leftDataArray[indexPath.row]
            let cateList = item.childList
            isThreeLevel = false
            middleDataArray = cateList
            middleTableView.isHidden = false
            rightTableView.isHidden = true
            middleTableView.reloadData()
            middleTableView.snp.updateConstraints { make in
                make.right.equalToSuperview()
            }
            
        case .middle:
            middleSelectedIndexPath = indexPath
            rightSelectedIndexPath = nil
            middleTableView.reloadData()
            let item = middleDataArray[indexPath.row]
            if item.childList.count <= 1 { // 没有三级，只有二级  /// 直接选中当前
                isThreeLevel = false
                middleTableView.snp.updateConstraints { make in
                    make.right.equalToSuperview()
                }
                selectedBlcok?(item)
            } else {
                let cateList = item.childList
                isThreeLevel = true
                rightDataArray = cateList
                rightTableView.isHidden = false
                rightTableView.reloadData()
                middleTableView.snp.updateConstraints { make in
                    make.right.equalToSuperview().offset(-191.fit)
                }
                
            }
        case .right:
            rightSelectedIndexPath = indexPath
            rightTableView.reloadData()
            let item = rightDataArray[indexPath.row]
            selectedBlcok?(item)
        default:
            break
        }
    }
}

