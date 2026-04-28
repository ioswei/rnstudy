//
//  RankFollowCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import class SiSYPHEBase.BaseCell
import UIKit

let kRankSectionMargin:CGFloat = 8
class RankFollowCell: BaseCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16).fit
        label.textColor = .black
        label.text = "热门关注榜"
    }
    
    private let graySectionView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF7F7F7
        return view
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = HomePageFlowLayout()
        let itemSize = RankFollowListCell.fetchSize()
        layout.scrollPageWidth = itemSize.width + 12.fit
        layout.scrollDirection = .horizontal
        layout.itemSize = itemSize
        layout.minimumInteritemSpacing = 12.fit
        layout.minimumLineSpacing = 12.fit
        layout.sectionInset = UIEdgeInsets(top: 10, left: 16, bottom: 20, right: 16).fit
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: RankFollowListCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    var rankList = [RankHotEumeModel]() {
        didSet {
            if oldValue == rankList {
                return
            }
            self.collectionView.reloadData()
        }
    }
    
    var selectedItemClosure: ((Int) -> Void)?
    
    override func mounted() {
        backgroundColor = .white
        clipsToBounds = true
    }
    
    override func viewLayout() {
        self.contentView.addSubviews([self.titleLabel, self.collectionView, graySectionView])
        
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16.fit)
            make.top.equalToSuperview().offset(16.fit)
            make.height.equalTo(22.fit)
        }

        self.collectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom)
            make.bottom.equalTo(self.graySectionView.snp.top)
        }
        
        self.graySectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(kRankSectionMargin)
        }
    }
    
    class func fetchCellHeight() -> CGFloat {
        return 317.fit + kRankSectionMargin
    }
}

extension RankFollowCell: UICollectionViewDelegate, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int)
    -> Int {
        return self.rankList.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath)
    -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: RankFollowListCell.self, for: indexPath)
        let model = self.rankList[indexPath.row]
        cell.goodsList = model.goodsList
        cell.titleLabel.text = model.label
        cell.colorStyle = indexPath.row
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = self.rankList[indexPath.row]
        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                   ["code": model.code.rawValue, "type": model.code])
    }
}
