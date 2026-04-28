//
//  SecondCategroyView.swift
//  SISYPHE
//
//  Created by Link on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class SecondCategroyView: UIScrollView {
    var choseCateAction: ((Category) -> Void)?

    // 选中的一级分类
    lazy var selFirstCategroy = Category() {
        didSet {
            // 文创
            if selFirstCategroy.hasCulture {
                setupCultureButtonsUI()
            } else {
//                cellHeightRelay.accept(52)
                setupNormalButtonsUI()
            }
        }
    }

    lazy var selSecondCategroy = Category()

    /// 组合数据（包含全部）
    lazy var dataArray = [Category]()

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        showsHorizontalScrollIndicator = false
    }

    var selButton: UIButton = UIButton()
    var allButton: [UIButton] = [UIButton]()
    // 全部分类
//    let allCategrayItem = Category.root.childList

//    // 选择分类
//    lazy var selectCategroy = Category() {
//        didSet{
//
//        }
//    }

    // 配置选中分类
    func configSelectedCategroy(firstCategroy: Category, secondCategroy: Category?) {
        let allCateItem = SecondCategroyView.fetchAllCategory(fatherCategroy: firstCategroy)
        if secondCategroy == nil {
            selSecondCategroy = allCateItem
        } else {
            selSecondCategroy = secondCategroy!
        }

        dataArray.removeAll()
        dataArray.append(allCateItem)
        dataArray.append(contentsOf: firstCategroy.childList)

        /// 包含刷新
        selFirstCategroy = firstCategroy
    }

    @objc func clickCategray(button: UIButton) {
        if button == selButton {
            return
        }
        selButtonStatus(selBtn: button)
        choseCateAction?(dataArray[button.tag])
    }

    func selButtonStatus(selBtn: UIButton) {
        if let sender = selBtn as? IconTitleView {
            let sel = selButton as? IconTitleView
            sel?.isChosed = false
            sender.isChosed = true
            selButton = sender
        } else {
            selButton.isSelected = false
            selButton.borderWidth = 0
            selButton.backgroundColor = .adapterColor("#F0F0F0")

            selBtn.isSelected = true
            selBtn.borderWidth = 0.5
            selBtn.backgroundColor = .adapterColor("#F0F7F1")
            selButton = selBtn
        }
        if contentSize.width <= QWidthScreen {
            return
        }
        /// 新增滚动效果
        var offsetX = selBtn.centerX - QWidthScreen * 0.5
        if offsetX <= 0 {
            offsetX = 0
        } else if offsetX >= contentSize.width - QWidthScreen {
            offsetX = contentSize.width - QWidthScreen
        }
        setContentOffset(CGPoint(x: offsetX, y: 0), animated: true)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    /// 获取全部数据
    static func fetchAllCategory(fatherCategroy: Category) -> Category {
        let secondItem = Category()
        secondItem.categoryName = "全部"
        secondItem.categoryCode = fatherCategroy.categoryCode
        secondItem.hasCulture = fatherCategroy.hasCulture
        secondItem.iconUrl = fatherCategroy.iconUrl
        return secondItem
    }

    /// 初始化非文创UI
    func setupNormalButtonsUI() {
        allButton.removeAll()
        removeSubviews()

        let leftMargin: CGFloat = kMargin
        let rightMargin: CGFloat = 0
        let topMargin: CGFloat = 12
        let bottomMargin: CGFloat = 12
        let space: CGFloat = 12
        let height: CGFloat = 28
        var lastView: UIButton?
        var x: CGFloat = space
        var selectBtn: UIButton?

        let contentView: UIView = UIView()
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.top.bottom.right.equalTo(0)
            make.height.equalToSuperview()
        }

        for (index, cateItem) in dataArray.enumerated() {
            let titleWidth = NSString(string: cateItem.categoryName).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: 28.0),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(14)],
                context: nil
            ).width
            let width = titleWidth + 24

            let cellButton = UIButton(frame: .zero)
            cellButton.qk.setProperty(font: .xRegular(14), title: cateItem.categoryName, fontColor: .adapterColor("#484848"))
            cellButton.backgroundColor = .adapterColor("#F0F0F0")
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)
            cellButton.cornerRadius = height * 0.5
            cellButton.borderWidth = 0
            cellButton.borderColor = .x046626
            cellButton.setTitleColor(.adapterColor("#046626"), for: .selected)

            if cateItem.categoryCode == selSecondCategroy.categoryCode {
                selectBtn = cellButton
            }

            contentView.addSubview(cellButton)
            cellButton.snp.makeConstraints { make in
                make.top.equalTo(topMargin)
                make.bottom.equalTo(-bottomMargin)
                make.height.equalTo(height)
                make.width.equalTo(width)
                if index == 0 {
                    make.left.equalTo(leftMargin)
                } else {
                    if let lastView = lastView {
                        make.left.equalTo(lastView.snp.right).offset(space)
                    }
                }
                if index + 1 == dataArray.count {
                    make.right.equalTo(-rightMargin)
                }
            }
            lastView = cellButton
            x = x + width + space
            allButton.append(cellButton)
        }
        layoutIfNeeded()
        if let selectBtn = selectBtn {
            selButtonStatus(selBtn: selectBtn)
//            if selectBtn.x > QWidthScreen * 0.6 {
//                let offsetX = selectBtn.x - QWidthScreen * 0.6
//                setContentOffset(CGPoint(x: offsetX, y: 0), animated: false)
//            }
        }
    }

    /// 初始化文创UI
    func setupCultureButtonsUI() {
        allButton.removeAll()
        removeSubviews()

        let leftMargin: CGFloat = kMargin
        let rightMargin: CGFloat = kMargin
        let topMargin: CGFloat = 0
        let bottomMargin: CGFloat = 0
        let width: CGFloat = 52
        let space: CGFloat = 20
        var lastView: IconTitleView?
        var x: CGFloat = space
        var selectView: IconTitleView?

        for (index, cateItem) in dataArray.enumerated() {
            let cellButton = IconTitleView(frame: .zero)
            cellButton.iconImageView.si.loadImagePath(path: cateItem.iconUrl, placeholder: R.image.placeHoder())
            cellButton.textLabel.text = cateItem.categoryName
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)

            /// 选中当前分类
            if cateItem.categoryCode == selSecondCategroy.categoryCode {
                selectView = cellButton
//                selButtonStatus(selBtn: cellButton)
            }

            addSubview(cellButton)
            cellButton.snp.makeConstraints { make in
                if index == 0 {
                    make.left.equalTo(leftMargin)
                    make.top.equalTo(topMargin)
                    make.bottom.equalTo(bottomMargin)
                } else {
                    if let lastView = lastView {
                        make.left.equalTo(lastView.snp.right).offset(space)
                        make.size.centerY.equalTo(lastView)
                    }
                }
                if index + 1 == dataArray.count {
                    make.right.equalTo(-rightMargin)
                    make.height.equalToSuperview().offset(topMargin + bottomMargin)
                }
                make.width.equalTo(width)
            }
            lastView = cellButton
            allButton.append(cellButton)
            x = x + width + space
        }
        layoutIfNeeded()
        if let selectView = selectView {
            selButtonStatus(selBtn: selectView)
        }
    }
}

class IconTitleView: UIButton {
    lazy var iconImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 52.0 / 2.0
        imageView.borderWidth = 0
        imageView.borderColor = .adapterColor("#046626", 0.5)
    }

    lazy var textLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x333333)
    }

    var isChosed: Bool = false {
        didSet {
            if isChosed {
                iconImageView.borderWidth = 0.8
                textLabel.textColor = .x046626
                textLabel.font = .xMedium(13)
            } else {
                iconImageView.borderWidth = 0
                textLabel.textColor = .x333333
                textLabel.font = .xRegular(13)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        isUserInteractionEnabled = true
        addSubviews([iconImageView, textLabel])
        iconImageView.snp.makeConstraints { make in
            make.width.centerX.equalToSuperview()
            make.top.equalTo(15)
            make.height.equalTo(iconImageView.snp.width)
        }
        textLabel.snp.makeConstraints { make in
            make.centerX.equalTo(iconImageView)
            make.top.equalTo(iconImageView.snp.bottom).offset(2)
            make.bottom.equalTo(-12)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
