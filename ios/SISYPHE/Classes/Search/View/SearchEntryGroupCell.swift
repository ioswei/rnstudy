//
//  SearchEntryGroupCell.swift
//  SISYPHE
//
//  Created by awl on 2024/6/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit
import SnapKit
import SwifterSwift
import Then
import SiSYPHEUIKit

class SearchEntryGroupCell: UICollectionViewCell {
    
    static let cellSize = CGSize(width: QWidthScreen, height: SearchEntryGroupItemCell.height + SpacingMacro.spacing_m)

    // 搜索来源
    var searchSourceType:SearchSourceType = .app
    
    lazy var collectionView: UICollectionView = {
        let layout = HomePageFlowLayout()
        layout.itemSize = SearchEntryGroupItemCell.mutiCellSize
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SearchEntryGroupItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.clipsToBounds = false
        collectionView.layer.masksToBounds = false
        return collectionView
    }()
    
    var modelArray = [SearchDiscoveryModel]() {
        didSet {
            let layout = HomePageFlowLayout()
            if modelArray.count == 1 {
                layout.itemSize = SearchEntryGroupItemCell.singleCellSize
                collectionView.collectionViewLayout = layout
                
            } else {
                layout.itemSize = SearchEntryGroupItemCell.mutiCellSize
                layout.minimumLineSpacing = SpacingMacro.spacing_s
                collectionView.collectionViewLayout = layout
                
            }
            
           self.collectionView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    
    func viewLayout() {
        self.backgroundColor = .clear
        self.contentView.backgroundColor = .clear
        
        self.clipsToBounds = true
        self.contentView.addSubviews([collectionView])
        
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(SearchEntryGroupItemCell.height)
            make.bottom.equalToSuperview()
        }
    }
    
}

extension SearchEntryGroupCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.modelArray.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SearchEntryGroupItemCell.self, for: indexPath)
        let model = self.modelArray[indexPath.item]
        cell.searchSourceType = searchSourceType
        cell.model = model
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let _ = self.modelArray[indexPath.item]
//        let activityDetailVC = CulturalActivityDetailVC()
//        activityDetailVC.activityId = model.activityId
//        QLink.link(activityDetailVC)

        
    }
    
    
}
