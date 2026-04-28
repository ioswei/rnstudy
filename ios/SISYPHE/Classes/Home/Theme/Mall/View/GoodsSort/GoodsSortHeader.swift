//
//  GoodsSortHeader.swift
//  SISYPHE
//
//  Created by Link on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class GoodsSortHeader: UIView {
    
    var thirdCategroyAction: ((UIButton) -> Void)?
    var sortAction: ((UIButton) -> Void)?
    var filterAction: Function?
    
    
    lazy var selSecondCategroy = Category()
    // 选择3级目录
    lazy var selThirdCategroy = Category() {
        didSet{
            var cateName = selThirdCategroy.categoryName
            if cateName.count > 5 {
                cateName = cateName.prefix(5)+"..."
            }
            self.thirdCategroyButton.setTitle(cateName, for: .normal)
        }
    }
    /// 组合数据（包含全部）
    lazy var dataArray = [Category]()
    
    func configSelectedCategroy(secondCategroy: Category?, thirdCategroy: Category?) {
        self.dataArray.removeAll()
        self.selSecondCategroy = secondCategroy ?? Category()
        if secondCategroy == nil || secondCategroy?.categoryName == "全部"{
            hiddenAllTitle(isHidden: true)
        }else{
            hiddenAllTitle(isHidden: false)
            let allCateItem = SecondCategroyView.fetchAllCategory(fatherCategroy: secondCategroy!)
            /// 全部+分类名称
            let cateName = allCateItem.categoryName
            if cateName == "全部" {
                allCateItem.categoryName = "全部"+selSecondCategroy.categoryName
            }
            if thirdCategroy == nil {
                self.selThirdCategroy = allCateItem
            } else{
                self.selThirdCategroy = thirdCategroy!
            }
            self.dataArray.append(allCateItem)
            self.dataArray.append(contentsOf: secondCategroy!.childList)
        }
    }
    
    func hiddenAllTitle(isHidden: Bool) {
        self.thirdCategroyButton.isHidden = isHidden
        if isHidden {
            self.thirdCategroyButton.snp.updateConstraints { make in
                make.width.equalTo(0)
            }
        } else {
            self.thirdCategroyButton.snp.updateConstraints { make in
                make.width.equalTo(QWidthScreen/3.0)
            }
        }
        self.layoutIfNeeded()
    }
    
    /// 适应文字标题位置
    func fitButtonItemSize() {
        self.layoutIfNeeded()
        self.thirdCategroyButton.layoutSubviews()
        self.thirdCategroyButton.layoutIfNeeded()
        if let titleLabel = thirdCategroyButton.titleLabel, let imageView = thirdCategroyButton.imageView {
            let titleMaxWidth = (QWidthScreen/3.0) - 30
            if titleLabel.width > titleMaxWidth {
                titleLabel.frame = CGRect(x: 6, y: titleLabel.y, width: titleMaxWidth, height: titleLabel.height)
            }else{
                titleLabel.x = imageView.x
            }
            imageView.x = titleLabel.right+4
            
            debugPrint("titleFrame: \(titleLabel.frame)  \n imageFrame:\(imageView.frame)")
        }
    }

    /// 通过目录选中分类
    func selThridCategroyByIndex(index: Int) {
        self.selThirdCategroy = self.dataArray[index]
    }
    
    /// 通过目录选选中排序
    func selSortBySortType(type: SortType) {
        self.sortButton.setTitle(type.sortName(), for: .normal)
//        self.layoutIfNeeded()
//        self.sortButton.si.imagePosition(at: .right, space: 4)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bindActions()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
//        thirdCategroyButton.si.imagePosition(at: .right, space: 4)
//        sortButton.si.imagePosition(at: .right, space: 4)
//        moreButton.si.imagePosition(at: .right, space: 4)
    }

    private func createButton() -> FilterButton {
        let button = FilterButton()
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(UIColor.xD7A462, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
//        button.titleLabel?.numberOfLines = 2
        button.setImage(R.image.good_sort_arrow_down(), for: .normal)
        button.setImage(R.image.good_sort_arrow_down_hi(), for: .selected)
        return button
    }
    
//    private func createThirdCategroyButton() -> FilterButton {
//        let button = FilterButton()
//        button.adjustsImageWhenHighlighted = false
//        button.setTitleColor(.x7A7A7A, for: .normal)
//        button.setTitleColor(UIColor.xD7A462, for: .selected)
//        button.titleLabel?.font = .xRegular(14)
//        button.titleLabel?.numberOfLines = 2
//        button.setImage(R.image.good_sort_arrow_down(), for: .normal)
//        button.setImage(R.image.good_sort_arrow_down_hi(), for: .selected)
//        return button
//    }

    func viewLayout() {
        self.backgroundColor = .xFAFAFA
        self.isSkeletonable = true
        self.addSubviews([self.thirdCategroyButton, self.sortButton, self.moreButton])
        self.thirdCategroyButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(QWidthScreen/3.0)
        }
        self.sortButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.thirdCategroyButton.snp.right)
            maker.top.bottom.equalTo(self.thirdCategroyButton)
        }
        self.moreButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.sortButton.snp.right)
            maker.top.bottom.width.equalTo(self.sortButton)
            maker.trailing.equalToSuperview()
        }
    }

    private func bindActions() {
        self.thirdCategroyButton.addTarget(self, action: #selector(thridCategroyClick), for: .touchUpInside)
        self.sortButton.addTarget(self, action: #selector(sortClick), for: .touchUpInside)
        self.moreButton.addTarget(self, action: #selector(moreClick), for: .touchUpInside)
    }

    @objc func thridCategroyClick(sender: UIButton) {
        self.thirdCategroyAction?(sender)
    }
    
    @objc func sortClick(sender: UIButton) {
        self.sortAction?(sender)
    }
    @objc func moreClick(sender: UIButton) {
        self.filterAction?()
    }
    
    /// 排序条件重置
    func resetSortFilter() {
        thirdCategroyButton.setTitle("全部", for: .normal)
        sortButton.setTitle("默认排序", for: .normal)
        moreButton.isSelected = false
    }
    
    
    lazy var thirdCategroyButton = self.createButton().then { button in
        button.setTitle("全部", for: .normal)
        button.isSelected = true
    }

    lazy var sortButton = self.createButton().then { button in
        button.setTitle("默认排序", for: .normal)
        button.setImage(R.image.sort_none(), for: .normal)
        button.isSelected = true
    }

    lazy var moreButton = self.createButton().then { button in
        button.setTitle("更多筛选", for: .normal)
    }
}

class FilterButton: UIButton {
    
    override var isHighlighted: Bool {
        get {
            return false
        }
        set {
            super.isHighlighted = false
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        if self.imageView?.x ?? 0 < self.titleLabel?.x ?? 0{
            let titleMaxWidth = (QWidthScreen/3.0) - 6
            let titleFrame = self.titleLabel?.frame ?? CGRect.zero
            if self.titleLabel?.width ?? 0 > titleMaxWidth {
                self.titleLabel?.frame = CGRect(x: 6, y: titleFrame.minY, width: titleMaxWidth, height: titleFrame.height)
            }else{
                self.titleLabel?.x = self.imageView?.x ?? 0
            }
            self.imageView?.x = (self.titleLabel?.right ?? 0) + 4
        }
    }
}
