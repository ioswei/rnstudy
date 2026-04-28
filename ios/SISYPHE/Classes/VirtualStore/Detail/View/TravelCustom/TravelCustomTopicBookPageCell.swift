//
//  TravelCustomTopicBookPageCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewCell
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit
import class SiSYPHEUIKit.FSPagerView


let kTravelTopicGoodsWidth:CGFloat = 84.0

class TravelCustomTopicBookPageCell: FSPagerViewCell {
    var disposeBag = DisposeBag()
    public override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        self.viewLayout()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.contentShadowView.layer.shadowPath = UIBezierPath(rect: self.contentShadowView.bounds).cgPath
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = 23
        layout.sectionInset = UIEdgeInsets(top: 20, left: 16, bottom: 0, right: 16)
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor.white
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: StoreNewBookGoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        collectionView.si.viewRadius(8)
        
        return collectionView
    }()
    
    lazy var contentShadowView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.clear
        self.addShadow(ofColor: UIColor.adapterColor("#DFDFDF", 0.6),
                       radius: 8,
                       offset: CGSize.zero,
                       opacity: 1)
        return view
    }()
    
    lazy var moreLabelView: StoreLabelMoreView = {
        let moreLabelView = StoreLabelMoreView()
        moreLabelView.titleLabel.textColor = UIColor.black
        moreLabelView.arrowRightImageView.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.black)
        return moreLabelView
    }()
    
    func viewLayout() {
        self.contentView.layer.shadowColor = UIColor.white.cgColor
        self.contentView.addSubview(self.contentShadowView)
        self.contentView.addSubview(self.collectionView)
        self.contentView.addSubview(moreLabelView)
        self.collectionView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(12)
            maker.bottom.equalTo(-16)
        }
        self.contentShadowView.snp.makeConstraints { maker in
            maker.edges.equalTo(collectionView)
        }
        
        self.moreLabelView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            let height = StoreNewBookGoodsCell.travelCustomCellSize().height
            maker.top.equalTo(height + 50)
            maker.height.equalTo(17)
        }
        
        self.moreLabelView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            let goodsListVC = VirtualStoreGoodsCategoryListViewController()
            goodsListVC.toolBarStyle = .travelCustom
            goodsListVC.travelCustomModel = self.travelModel
            QLink.link(goodsListVC)
        }).disposed(by: rx.disposeBag)
    }
    
    var travelModel = TravelGoodsListData() {
        didSet{
            self.goodsList = travelModel.data
        }
    }
    
    var goodsList: [GoodsResultModel]? {
        didSet {
            if let goodsList = self.goodsList {
                GoodsResultModel.checkGoodsGroupIsActivity(goodsList)
            }
            var layout = UICollectionViewFlowLayout()
            if goodsList?.count == 1 {
                layout = UICollectionViewFlowLayout()
                layout.minimumInteritemSpacing = 0
                let leftMagin = (QWidthScreen - 48 - (kTravelTopicGoodsWidth.fit))/2
                layout.sectionInset = UIEdgeInsets(top: 20, left: leftMagin, bottom: 0, right: leftMagin)
            } else if goodsList?.count == 2 {
                layout = UICollectionViewFlowLayout()
                
                let leftMagin:CGFloat = 49
                let minimumInteritemSpacing = (QWidthScreen - 48 - (kTravelTopicGoodsWidth.fit) * 2 - leftMagin * 2)
                layout.minimumInteritemSpacing = minimumInteritemSpacing
                layout.sectionInset = UIEdgeInsets(top: 20, left: leftMagin, bottom: 0, right: leftMagin)
            } else {
                layout = UICollectionViewFlowLayout()
                
                let leftMagin:CGFloat = 16
                let minimumInteritemSpacing = (QWidthScreen - 48 - (kTravelTopicGoodsWidth.fit) * 3 - leftMagin * 2)/2
                layout.minimumInteritemSpacing = minimumInteritemSpacing
                
                layout.sectionInset = UIEdgeInsets(top: 20, left: leftMagin, bottom: 0, right: leftMagin)
            }
            collectionView.collectionViewLayout = layout
            self.collectionView.reloadData()
        }
    }
}

extension TravelCustomTopicBookPageCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreNewBookGoodsCell.self, for: indexPath)
        if let goodLists = self.goodsList {
            let goods = goodLists[indexPath.item]
            if goodLists.count > 1 {
                cell.config(model: goods,.left)
            } else {
                cell.config(model: goods,.center)
            }
            cell.coverImageMarkView.isHidden = true
            
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodLists = self.goodsList {
            let goods = goodLists[indexPath.item]
            
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店旅行店店铺页", stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return StoreNewBookGoodsCell.travelCustomCellSize()
    }
}

