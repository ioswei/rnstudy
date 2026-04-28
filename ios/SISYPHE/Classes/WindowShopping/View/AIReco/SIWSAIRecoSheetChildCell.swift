//
//  SIWSAIRecoSheetChildCell.swift
//  SISYPHE
//
//  Created by yh on 2025/5/9.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.BaseCollectionCell
import SiSYPHEUIKit

class SIWSAIRecoSheetChildCell: BaseCollectionCell {
    
    public var selectBlock: (() -> Void)?

    override var model: Any? {
        didSet {
            if let model = model as? [SIWSAIRecoTagModel] {
                data = model
                collectionView.reloadData()
            }
        }
    }
    
    private var data: [SIWSAIRecoTagModel] = []
    
    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout.init()
        layout.minimumLineSpacing = SpacingMacro.spacing_xs
        layout.minimumInteritemSpacing = SpacingMacro.spacing_xs
        layout.sectionInset = UIEdgeInsets(top: SpacingMacro.spacing_xs, left: 0, bottom: 0, right: 0)
        layout.scrollDirection = .vertical
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .color_background_gray_1
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsVerticalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_s, left: SpacingMacro.spacing_s, bottom: SpacingMacro.spacing_s, right: SpacingMacro.spacing_s)
        collectionView.register(cellWithClass: SIWSAIRecoSheetChildSubCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SIWSAIRecoSheetChildSubHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: UICollectionReusableView.self)
        collectionView.isScrollEnabled = false
        return collectionView
    }()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.backgroundColor = .color_background_gray_1
        contentView.cornerRadius = .radius_m
        cornerRadius = .radius_m
        
        contentView.addSubviews([collectionView])
        collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    class func size(_ data: [SIWSAIRecoTagModel])-> CGSize {
        if data.count == 0 {
            return .zero
        }
        let top = SpacingMacro.spacing_s
        let bottom = SpacingMacro.spacing_s
        var height = top + bottom
        for index in 0 ..< data.count {
            if index == 0 {
                height = height + UIFont.font_title_05_500().slineHeight
            } else {
                height = height + UIFont.font_title_05_500().slineHeight + SpacingMacro.spacing_m
            }
//            height = height + SpacingMacro.spacing_xs
            if data[index].children.count < 3 {
                height = 36.sfit + height
            } else {
                let rows = data[index].children.count % 3 == 0 ? data.count / 3 : Int(data[index].children.count / 3) + 1
                height = CGFloat(rows) * 36.sfit + CGFloat((rows - 1)) * SpacingMacro.spacing_s + height
            }
        }
        return CGSize(width: QWidthScreen - SpacingMacro.spacing_m * 2, height: height)
    }
}

extension SIWSAIRecoSheetChildCell: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource, UICollectionViewDelegate {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return data.count
    }
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return data[section].children.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIWSAIRecoSheetChildSubCell.self, for: indexPath)
        cell.model = data[indexPath.section].children[indexPath.row]
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: 103.sfit - 0.1, height: 36.sfit)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let headerView = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                             withClass: SIWSAIRecoSheetChildSubHeaderView.self,
                                                                             for: indexPath)
            headerView.titleLabel.text = data[indexPath.section].title
            return headerView
        }
        
        return collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        if section == 0 {
            return CGSize(width: QWidthScreen, height: UIFont.font_title_05_500().slineHeight)
        } else {
            return CGSize(width: QWidthScreen, height: UIFont.font_title_05_500().slineHeight + SpacingMacro.spacing_m)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForFooterInSection section: Int) -> CGSize {
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        // 1. 安全地拿到 sectionModel 和 model
        guard let data = model as? [SIWSAIRecoTagModel],
              let sectionModel = data[safe: indexPath.section],
              indexPath.row < sectionModel.children.count else {
            return
        }
        let model = sectionModel.children[indexPath.row]
        let selectCount = sectionModel.children.filter( { $0.checked == true}).count
        switch sectionModel.maxSelectionCount {
        case 1:
            // 单选
            if model.checked == false {
                _ = sectionModel.children.map( { $0.checked = false})
                model.checked = true
            } else {
                model.checked = false
            }
        case 0:
            // 多选且无限制：直接切换状态
            model.checked.toggle()
            
        default:
            // 限制选择几个 (>1)：
            if selectCount + 1 >= model.maxSelectionCount && model.checked == false {
                // 超出
            } else {
                model.checked = !model.checked
            }
        }
        self.selectBlock?()
        // 2. 仅在状态变化后刷新
        collectionView.reloadData()
    }
    
}

class SIWSAIRecoSheetChildSubCell: BaseCollectionCell {
    
    override var model: Any? {
        didSet {
            if let model = model as? SIWSAIRecoTagModel {
                titleLabel.text = model.title
                contentView.layer.borderColor = model.checked ? UIColor.color_line_brand_secondary.cgColor : UIColor.color_line_gray_2.cgColor
                iconImageView.isHidden = !model.checked
            }
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_2
        label.text = "女性"
        label.textAlignment = .center
        label.adjustsFontSizeToFitWidth = true
        label.minimumScaleFactor = 0.5 // 最小缩放因子
        return label
    }()
    
    lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_select_icon")
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.backgroundColor = .white
        contentView.cornerRadius = .radius_s
        cornerRadius = .radius_s
        contentView.layer.borderColor = UIColor.color_line_gray_2.cgColor
        contentView.layer.borderWidth = 1
        //        color/line/brand_secondary
        contentView.addSubviews([ titleLabel,
                                  iconImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(2.sfit)
            make.right.equalTo(-2.sfit)
            make.centerY.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
        }
    }
}
class SIWSAIRecoSheetChildSubHeaderView: UICollectionReusableView {
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_05_500()
        label.textColor = .color_text_icon_black_1
        label.text = "人群"
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.height.equalTo(UIFont.font_title_05_500().slineHeight)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
