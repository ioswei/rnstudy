//
//  RankListContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/7/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class RankListContentView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model:[ArticleGoodsDTO]? {
        didSet{
            collectionView.reloadData()
        }
    }
    
    /// 是否是首页月度榜单
    var isHomeScrollCell = false
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
//        layout.minimumInteritemSpacing = 0
//        layout.minimumLineSpacing = 0
//        layout.itemSize = IndexRankGoodsCell.size
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.isUserInteractionEnabled = false
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.contentInset = UIEdgeInsets(top: 12, left: 0, bottom: 2, right: 0)
        collectionView.register(cellWithClass: IndexRankGoodsCell.self)
        collectionView.register(cellWithClass: RankListSmallCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
}

extension RankListContentView: UICollectionViewDataSource,UICollectionViewDelegate,UICollectionViewDelegateFlowLayout {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return min(3, self.model?.count ?? 0)
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell: IndexRankBaseCell
        if isHomeScrollCell {
            cell = collectionView.dequeueReusableCell(withClass: RankListSmallCell.self, for: indexPath)
        }else{
            cell = collectionView.dequeueReusableCell(withClass: IndexRankGoodsCell.self, for: indexPath)
        }
        
        if let goodsModel = self.model?[indexPath.row] {
            cell.tagImageView.image = UIImage.init(named: "rank_\(indexPath.row + 1)")
            cell.config(model: goodsModel)
        } else {
            cell.tagImageView.image = nil
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if isHomeScrollCell {
            return RankListSmallCell.size
        }else{
            return IndexRankGoodsCell.size
        }
    }
}
