//
//  VirtualStoreNewsListCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class VirtualStoreNewsListCell: UICollectionViewCell {
    
    lazy var goodCollectView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 30
        layout.sectionInset = UIEdgeInsets.zero
        layout.scrollDirection = .horizontal
        let view = UICollectionView(frame: .zero, collectionViewLayout: layout)
        view.backgroundColor = .white
        view.showsHorizontalScrollIndicator = false
        view.register(cellWithClass: VirtualStoreNewsListSubCell.self)
        view.isScrollEnabled = false
        view.dataSource = self
        view.delegate = self
        return view
    }()
    var sectionIndex: Int = 0
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = UIColor.white
        contentView.addSubview(goodCollectView)
        goodCollectView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var modelArray = [GoodsResultModel]() {
        didSet {
            goodCollectView.reloadData()
        }
    }
    
}

extension VirtualStoreNewsListCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return modelArray.count
        
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: VirtualStoreNewsListSubCell.self, for: indexPath)
        cell.model = modelArray[indexPath.row]
        return cell
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        
        return VirtualStoreNewsListSubCell.cellSize(model: modelArray[indexPath.row])
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: 21, bottom: 0, right: 21)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let goods = modelArray[indexPath.item]
        
        let model = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店动态页",stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: model)
        
        
        //埋点
        let params = ["cardIndex": "\(self.sectionIndex)", "spuCode": goods.spuCode, "goodsIndex": "\(indexPath.item)"]
        Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_card_goods.rawValue, properties: params)
    }
}
