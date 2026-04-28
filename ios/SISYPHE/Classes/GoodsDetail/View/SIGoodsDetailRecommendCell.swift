//
//  SIGoodsDetailRecommendCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIGoodsDetailRecommendCell: SIGoodsDetailBaseCell {
    
    class func cellHeight(_ spuType: Int) -> CGFloat {
        return ceil(UIFont.font_title_04_500().slineHeight + SpacingMacro.spacing_s*4) + SIGoodsDetailBookCell.recommendCellSize(spuType).height
    }
    
    var infoModel: [SimilarBook] = [] {
        didSet {
            DispatchQueue.main.async {[weak self] in
                self?.collectionView.reloadData()
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SICardBaseModel {
                titleLabel.text = model.title
            }
        }
    }
    
    override var spuType: Int {
        didSet {
            if oldValue != spuType {
                layout.itemSize = SIGoodsDetailBookCell.cellSize(spuType)
                collectionView.snp.updateConstraints { make in
                    make.height.equalTo(SIGoodsDetailBookCell.recommendCellSize(spuType).height)
                }
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.addSubviews([titleLabel, collectionView])
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
        }
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(SIGoodsDetailBookCell.recommendCellSize(1).height)
        }
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_04_500(), textColor: .color_text_icon_black_1, text: "相关推荐")
        return label
    }()
    
    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIGoodsDetailBookCell.cellSize(1).width * 3 + SpacingMacro.spacing_s * 3
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = SpacingMacro.spacing_s
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s)
        layout.itemSize = SIGoodsDetailBookCell.recommendCellSize(1)
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIGoodsDetailBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
}

extension SIGoodsDetailRecommendCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return infoModel.count
    }
    
    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIGoodsDetailBookCell.self, for: indexPath)
        cell.showSpuType = spuType
        cell.model = infoModel[indexPath.row]
        return cell
    }
    
    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let keyItem = infoModel[indexPath.row]
        let goodModel = GoodsLinkModel()
        goodModel.spuCode = keyItem.spuCode
        goodModel.spuType = 1
        QLink.linkGoodsVC(from: goodModel)
    }
}
