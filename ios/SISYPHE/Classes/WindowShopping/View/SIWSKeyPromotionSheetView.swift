//
//  SIWSKeyPromotionSheetView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightScreen
import class SiSYPHEBase.BaseCollectionCell
import SiSYPHEUIKit
import typealias SiSYPHEBase.Function

class SIWSKeyPromotionSheetView: QModalView {
    
    var competeBlock: (([SIWSCategoryModel]) -> Void)?
    
    var data: [SIWSCategoryModel] = []
    
    private let contentHeight = QHeightScreen - 195.sfit
    
    private lazy var layout: UICollectionViewFlowLayout = {
        let layout = UICollectionViewFlowLayout()
        layout.itemSize = CGSize(width: QWidthScreen - SpacingMacro.spacing_s * 2, height: 40.sfit)
        layout.minimumLineSpacing = SpacingMacro.spacing_xs
        layout.minimumInteritemSpacing = 0
        return layout
    }()
    
    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.translatesAutoresizingMaskIntoConstraints = false
        collectionView.backgroundColor = .color_background_gray_1
        collectionView.register(cellWithClass: SIWSKeyPromotionSheetCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.dragDelegate = self
        collectionView.dropDelegate = self
        
        // 启用拖拽功能
        collectionView.dragInteractionEnabled = true
        collectionView.reorderingCadence = .fast
        return collectionView
    }()
    
    override func viewLayout() {
        super.viewLayout()
        bind()
        backViewHeight = contentHeight
        
        let navigationBar = SITopNavigationView()
        navigationBar.title = "编辑分类"
        navigationBar.backgroundColor = .color_background_gray_1
        let right = UIButton(type: .custom)
        right.setImage(UIImage.kitIcon(.close_regular).si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        
        navigationBar.addRightButton(barButton: right) {[weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        backView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
            make.top.equalToSuperview()
        }
        
        backView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(navigationBar.snp.bottom)
        }
    }
    
    private func bind() {
    }
}

extension SIWSKeyPromotionSheetView: UICollectionViewDataSource, UICollectionViewDelegate {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return data.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIWSKeyPromotionSheetCell.self, for: indexPath) as SIWSKeyPromotionSheetCell
        cell.titleLabel.text = data[indexPath.row].categoryName
        return cell
    }
}

extension SIWSKeyPromotionSheetView: UICollectionViewDragDelegate {
    
    func collectionView(_ collectionView: UICollectionView,
                        itemsForBeginning session: UIDragSession,
                        at indexPath: IndexPath) -> [UIDragItem] {
        //        // 禁止拖拽第一个元素
        //        if indexPath.row == 0 {
        //            return [] // 不允许拖拽第一个元素
        //        }
        let item = data[indexPath.item]
        let itemProvider = NSItemProvider(object: item as NSItemProviderWriting) // 存储整个对象
        let dragItem = UIDragItem(itemProvider: itemProvider)
        dragItem.localObject = item
        return [dragItem]
    }
    
    func collectionView(_ collectionView: UICollectionView, dragPreviewParametersForItemAt indexPath: IndexPath) -> UIDragPreviewParameters? {
        let previewParameters = UIDragPreviewParameters()
        // 设置预览效果，例如预览的透明度、边框等
        previewParameters.backgroundColor = UIColor.clear
        return previewParameters
    }
}

extension SIWSKeyPromotionSheetView: UICollectionViewDropDelegate {
    
    
    /**
     实施 performDropWith
     你可以从coordinator属性中获取destinationIndexPath，如果该值不存在，则destinationPath是最后一个indexPath。
     如果使用协调器，还可以获取sourceIndexPath，并用它来实现移动。
     */
    func collectionView(_ collectionView: UICollectionView, performDropWith coordinator: UICollectionViewDropCoordinator) {
        let destinationIndexPath: IndexPath
                if let indexPath = coordinator.destinationIndexPath {
                    destinationIndexPath = indexPath
                } else {
                    let section = collectionView.numberOfSections - 1
                    let row = collectionView.numberOfItems(inSection: section)
                    destinationIndexPath = IndexPath(row: row, section: section)
                }
        
        guard coordinator.proposal.operation == .move else { return }
        move(coordinator: coordinator, destinationIndexPath: destinationIndexPath, collectionView: collectionView)
    }
    
    private func move(coordinator: UICollectionViewDropCoordinator, destinationIndexPath: IndexPath, collectionView: UICollectionView) {
        guard
            let sourceItem = coordinator.items.first,
            let sourceIndexPath = sourceItem.sourceIndexPath
        else { return }
        
        collectionView.performBatchUpdates { [weak self] in
            self?.move(sourceIndexPath: sourceIndexPath, destinationIndexPath: destinationIndexPath)
        } completion: { finish in
            self.competeBlock?(self.data)
            coordinator.drop(sourceItem.dragItem, toItemAt: destinationIndexPath)
        }
    }
    
    private func move(sourceIndexPath: IndexPath, destinationIndexPath: IndexPath) {
        let sourceItem = data[sourceIndexPath.item]
        self.data.remove(at: sourceIndexPath.item)
        self.data.insert(sourceItem, at: destinationIndexPath.item)
        DispatchQueue.main.async {
            UIView.performWithoutAnimation {
                
                self.collectionView.performBatchUpdates {
                    self.collectionView.reloadSections([0])
                    self.collectionView.reloadData()
                }
            }
        }
    }
    
    // 判断是否可以处理该拖拽操作
    func collectionView(_ collectionView: UICollectionView,
                        canHandle session: UIDropSession) -> Bool {
        //        // 检查拖动项是否是第一行，如果是，则不允许拖拽
        //        if let items = session.localDragSession?.items {
        //            for item in items {
        //                if let sourceItem = item.localObject as? SIWSCategoryModel,
        //                   let index = data.firstIndex(of: sourceItem), index == 0 {
        //                    // 如果源项是第一行，不允许拖拽
        //                    return false
        //                }
        //            }
        //        }
        return true
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        dropSessionDidUpdate session: UIDropSession,
                        withDestinationIndexPath destinationIndexPath: IndexPath?)
    -> UICollectionViewDropProposal {
        //        // 如果目标位置是第一行，阻止拖动操作
        //        if let destinationIndexPath = destinationIndexPath, destinationIndexPath.row == 0 {
        //            return UICollectionViewDropProposal(operation: .forbidden, intent: .insertAtDestinationIndexPath)
        //        }
        return UICollectionViewDropProposal(operation: .move, intent: .insertAtDestinationIndexPath)
    }
}

class SIWSKeyPromotionSheetCell: BaseCollectionCell {
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSCategoryModel else { return }
            titleLabel.text = model.categoryName
        }
    }
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_sliding_vertical")?.si.imageWithTintColor(color: .color_text_icon_black_1)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.backgroundColor = .white
        contentView.cornerRadius = .radius_s
        cornerRadius = .radius_s
        
        contentView.addSubviews([ titleLabel,
                                  iconImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_s)
        }
    }
}
