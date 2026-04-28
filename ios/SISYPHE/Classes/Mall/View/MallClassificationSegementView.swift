//
//  MallClassificationSegementView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

class MallClassificationSegementView: UIView {
    class func getHeight(isOpen: Bool, dataArray: [MallCategoryFloorModel]) -> CGFloat {
        var height = 0.0
        if isOpen {
            height = height + 8 + 6
            var widthArray: [CGFloat] = []
            for index in 0 ..< dataArray.count {
                let width = dataArray[index].categoryFloorStyleConfig.name.si.widthForComment(font: UIFont.xMedium(13.fit))
                widthArray.append(max(24, width))
            }
            let itmeHeight = 13.fit + 12
            let itmeSpace = 22.0
            let maxEnd = QWidthScreen - MallEdgeSpacing - Self.openWidth
            var xEnd = 0.0
            for index in 0 ..< dataArray.count {
                if index == 0 {
                    height = height + itmeHeight
                }
                if xEnd + widthArray[index] > maxEnd {
                    xEnd = 0 // 重置x
                    height = height + itmeHeight
                }
                xEnd = widthArray[index] + xEnd + itmeSpace
            }
        } else {
            height = height + 4 + MallClassificationSegementView.collectionHeight + 6
        }
        return height
    }
    
    /// 右边展开的按钮宽度
    static let openWidth: CGFloat = 36.0
    /// 收缩高度 collection =13 文 + 底部6   顶部  14 底部8
    static let contractHeight = MallClassificationSegementView.collectionHeight + 8 + 8
    static let collectionHeight = 13.fit + 12
    
    private var widthArray: [CGFloat] = []
    
    var selectedOpenClosure: ((Bool) -> Void)?
    var selectedClassificationClosure: ((MallCategoryFloorModel) -> Void)?
    var dataArray: [MallCategoryFloorModel] = [MallCategoryFloorModel]() {
        didSet {
            if oldValue == dataArray {
                return
            }
            dataArray = dataArray.filter { $0.type != .ADVERT }
            reoladData(with: dataArray) {
                if self.dataArray.count > 0 {
                    self.selectIndex(index: 0)
                }
            }
        }
    }
    
    /// 是否为吸顶样式，吸顶样式背景颜色随banner配置，字体颜色白色，不吸顶背景颜色白色，字体颜色绿色
    var isCeiling: Bool = false {
        didSet {
            if oldValue == isCeiling {
                return
            }
            collectionLineView.backgroundColor = isCeiling ? .white : .x046626
            menusLineView.backgroundColor = isCeiling ? .white : .x046626
            reoladOpenButton()
            collectionView.reloadData()
            menusView.subviews.forEach { view in
                if let button = view as? NoHighlightButton {
                    button.setTitleColor(isCeiling ? .white : .x046626, for: .selected)
                    button.setTitleColor(isCeiling ? .white : .adapterColor("#4C4C4C"), for: .normal)
                }
            }
        }
    }
    
    var isOpen: Bool = false {
        didSet {
            if oldValue == isOpen {
                return
            }
            reoladOpenButton()
            if isOpen {
                collectionView.isHidden = true
                menusView.isHidden = false
                collectionView.snp.remakeConstraints { maker in
                    maker.left.equalTo(MallTitleEdgeSpacing)
                    maker.right.equalTo(menuButton.snp.left)
                    maker.top.equalTo(4)
                    maker.height.equalTo(Self.collectionHeight)
                }
                menusView.snp.remakeConstraints { maker in
                    maker.left.equalTo(MallTitleEdgeSpacing)
                    maker.right.equalTo(menuButton.snp.left)
                    maker.bottom.equalTo(-6)
                    maker.top.equalTo(8)
                }
            } else {
                collectionView.isHidden = false
                menusView.isHidden = true
                menusView.snp.remakeConstraints { maker in
                    maker.left.equalTo(MallTitleEdgeSpacing)
                    maker.right.equalTo(menuButton.snp.left)
                    maker.top.equalTo(8)
                }
                collectionView.snp.remakeConstraints { maker in
                    maker.left.equalTo(MallTitleEdgeSpacing)
                    maker.right.equalTo(menuButton.snp.left)
                    maker.top.equalTo(4)
                    maker.height.equalTo(Self.collectionHeight)
                    maker.bottom.equalTo(-6)
                }
            }
            layoutIfNeeded()
        }
    }
    
    private var selectIndex: Int?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubview(menuButton)
        menuButton.snp.makeConstraints { maker in
            maker.right.equalToSuperview()
            maker.height.equalTo(Self.contractHeight)
            maker.width.equalTo(Self.openWidth)
            maker.bottom.equalToSuperview()
        }
        
        addSubview(collectionView)
        collectionView.snp.updateConstraints { maker in
            maker.left.equalTo(MallTitleEdgeSpacing)
            maker.right.equalTo(menuButton.snp.left)
            maker.top.equalTo(4)
            maker.height.equalTo(Self.collectionHeight)
            maker.bottom.equalTo(-6)
        }
        
        collectionView.addSubview(collectionLineView)
        collectionLineView.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.width.equalTo(4)
        }
        addSubview(menusView)
        menusView.addSubview(menusLineView)
    }
    
    /// 重置数据
    /// - Parameter array: 数据
    func reoladData(with array: [MallCategoryFloorModel], _ completion: @escaping () -> Void) {
        dataArray = array
        menusLineView.isHidden = dataArray.count == 0 ? true : false
        collectionLineView.isHidden = dataArray.count == 0 ? true : false
        widthArray.removeAll()
        menusView.subviews.forEach { button in
            if let button = button as? NoHighlightButton {
                button.removeFromSuperview()
            }
        }
        for index in 0 ..< array.count {
            let width = dataArray[index].categoryFloorStyleConfig.name.si.widthForComment(font: UIFont.xMedium(13.fit))
            widthArray.append(max(24, width))
        }
        
        if dataArray.count > 0 {
            selectIndex = 0
        }
        setUpMenuButton()
        collectionView.reloadData {
            if self.dataArray.count > 0 {
                self.collectionLineView.isHidden = false
                self.reloadMenuButtonSelectState()
                self.collectionView.selectItem(at: IndexPath(row: 0, section: 0), animated: true, scrollPosition: .centeredHorizontally)
                self.moveCollectionLineView(false)
            } else {
                self.collectionLineView.isHidden = true
            }
            completion()
        }
    }
    
    func selectIndex(index: Int) {
        if index == selectIndex && selectIndex ?? 0 > dataArray.count - 1 && dataArray.count > 0 {
            return
        }
        selectIndex = index
        reloadMenuButtonSelectState()
        if index < collectionView.numberOfItems(inSection: 0) {
            collectionView.selectItem(at: IndexPath(row: index, section: 0), animated: true, scrollPosition: .centeredHorizontally)
        }
        moveCollectionLineView(isOpen ? false : true)
    }
    
    /// 刷新箭头
    private func reoladOpenButton() {
        let image: UIImage? = isOpen ? R.image.mall_classification_upper() : R.image.mall_classification_down()
        if isCeiling {
            menuButton.setImage(image?.si.imageWithTintColor(color: .white), for: .normal)
        } else {
            menuButton.setImage(image, for: .normal)
        }
    }
    
    /// 展开按钮
    private func setUpMenuButton() {
        var lastButton: NoHighlightButton?
        let height = 13.fit + 12
        let itmeSpace = 22.0
        let lineSpace = 3.00
        let maxEnd = QWidthScreen - MallEdgeSpacing - Self.openWidth
        var xEnd = 0.0
        
        for index in 0 ..< dataArray.count {
            let button = NoHighlightButton()
            button.addTarget(self, action: #selector(menuButtonAction(button:)), for: .touchUpInside)
            button.setTitle(dataArray[index].categoryFloorStyleConfig.name, for: .normal)
            button.setTitleColor(isCeiling ? .white : .x046626, for: .selected)
            button.setTitleColor(isCeiling ? .adapterColor("#FFFFFF", 0.7) : .adapterColor("#4C4C4C"), for: .normal)
            button.titleLabel?.font = .xRegular(13.fit)
            button.backgroundColor = .clear
            button.tag = 100 + index
            menusView.addSubview(button)
            button.snp.makeConstraints { make in
                if let lastButton = lastButton {
                    if xEnd + widthArray[index] > maxEnd {
                        // 需要换行
                        make.left.equalToSuperview()
                        make.top.equalTo(lastButton.snp.bottom).offset(lineSpace)
                        xEnd = 0 // 重置x
                    } else {
                        make.left.equalTo(lastButton.snp.right).offset(itmeSpace)
                        make.top.equalTo(lastButton.snp.top)
                    }
                } else {
                    // 第一个
                    make.left.top.equalToSuperview()
                }
                if index == dataArray.count - 1 {
                    // 最后一个
                    make.bottom.equalToSuperview()
                }
                make.width.equalTo(widthArray[index])
                make.height.equalTo(height)
            }
            xEnd = widthArray[index] + xEnd + itmeSpace
            lastButton = button
        }
    }
    
    /// 刷新分了选择状态
    private func reloadMenuButtonSelectState() {
        guard let selectIndex = selectIndex, let selectButton = menusView.viewWithTag(100 + selectIndex) else { return }
        menusLineView.snp.remakeConstraints { make in
            make.width.equalTo(24)
            make.height.equalTo(2)
            make.bottom.equalTo(selectButton.snp.bottom).offset(0)
            make.centerX.equalTo(selectButton)
        }
        menusView.bringSubviewToFront(menusLineView)
        menusView.subviews.forEach { view in
            if let btn = view as? NoHighlightButton {
                if btn.tag - 100 == selectIndex {
                    btn.isSelected = true
                    btn.titleLabel?.font = .xMedium(13.fit)
                } else {
                    btn.isSelected = false
                    btn.titleLabel?.font = .xRegular(13.fit)
                }
            }
        }
    }
    
    private func moveCollectionLineView(_ animate: Bool = true) {
        guard let selectIndex = selectIndex else { return }
        if selectIndex > widthArray.count - 1 {
            return
        }
        var width = 0.0
        for index in 0 ..< selectIndex {
            width = width + widthArray[index] + 10
        }
        let x = width + (widthArray[selectIndex] - 24) / 2
        if animate {
            UIView.animate(withDuration: 0.2) {
                self.collectionLineView.snp.remakeConstraints { make in
                    make.left.equalTo(x)
                    make.width.equalTo(24)
                    make.bottom.equalTo(MallClassificationSegementView.collectionHeight - 1)
                    make.height.equalTo(2)
                }
                self.layoutIfNeeded()
            } completion: { _ in
            }
        } else {
            collectionLineView.snp.remakeConstraints { make in
                make.left.equalTo(x)
                make.width.equalTo(24)
                make.bottom.equalTo(MallClassificationSegementView.collectionHeight - 1)
                make.height.equalTo(2)
            }
            layoutIfNeeded()
        }
    }
    
    // MARK: -  @objc func
    
    /// 分类按钮
    @objc func menuButtonAction(button: NoHighlightButton) {
        if selectIndex == button.tag - 100 {
            return
        }
        // 点击分类收起
        openAction()
        selectIndex = button.tag - 100
        if let selectIndex = selectIndex {
            selectedClassificationClosure?(dataArray[selectIndex])
            collectionView.selectItem(at: IndexPath(row: selectIndex, section: 0), animated: false, scrollPosition: .centeredHorizontally)
            // 移动水平滑动线条
            moveCollectionLineView(false)
            reloadMenuButtonSelectState()
        }
    }
    
    /// 展开收缩按钮
    @objc func openAction() {
        isOpen = !isOpen
        selectedOpenClosure?(isOpen)
    }
    
    // MARK: - lazy
    
    lazy var layout: UICollectionViewFlowLayout = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 10
        layout.minimumInteritemSpacing = 10
        layout.scrollDirection = .horizontal
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: MallClassificationSegementItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    lazy var menuButton: NoHighlightButton = {
        let menuButton = NoHighlightButton()
        menuButton.backgroundColor = .clear
        menuButton.addTarget(self, action: #selector(openAction), for: .touchUpInside)
        menuButton.setImage(R.image.mall_classification_down(), for: .normal)
        //        menuButton.imageEdgeInsets = UIEdgeInsets(top: 0, left: 32, bottom: 0, right: -32)
        return menuButton
    }()
    
    lazy var menusView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.isHidden = true
        return view
    }()
    
    lazy var menusLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .x046626
        view.si.viewRadius(1)
        return view
    }()
    
    lazy var collectionLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .x046626
        view.si.viewRadius(1)
        return view
    }()
}

extension MallClassificationSegementView: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataArray.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallClassificationSegementItemCell.self, for: indexPath)
        cell.titleLabel.text = dataArray[indexPath.item].categoryFloorStyleConfig.name
        cell.isCeiling = isCeiling
        if let selectIndex = selectIndex {
            cell.isSelected = indexPath.row == selectIndex
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.row == selectIndex {
            return
        }
        selectIndex = indexPath.row
        selectedClassificationClosure?(dataArray[indexPath.row])
        if let cell = collectionView.cellForItem(at: indexPath) {
            cell.isSelected = true
        }
        if let selectIndex = selectIndex, let cell = collectionView.cellForItem(at: IndexPath(row: selectIndex, section: 0)) {
            cell.isSelected = false
        }
        reloadMenuButtonSelectState()
        collectionView.scrollToItem(at: indexPath, at: .centeredHorizontally, animated: true)
        moveCollectionLineView()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: widthArray[indexPath.item], height: MallClassificationSegementView.collectionHeight)
    }
}

class MallClassificationSegementItemCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.right.centerY.equalToSuperview()
            make.height.equalTo(13.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var isCeiling = false
    override var isSelected: Bool {
        didSet {
            if isSelected {
                titleLabel.textColor = isCeiling ? .white : .x046626
                titleLabel.font = .xMedium(13.fit)
            } else {
                titleLabel.textColor = isCeiling ? .adapterColor("#FFFFFF", 0.7) : .adapterColor("#4C4C4C")
                titleLabel.font = .xRegular(13.fit)
            }
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(13.fit)
        label.textColor = .adapterColor("#4C4C4C")
        label.text = "推理悬疑"
        return label
    }()
}
