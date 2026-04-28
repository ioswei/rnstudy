//
//  StoreTravelCustomHeadView.swift
//  SISYPHE
//
//  Created by AWL on 2021/10/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import UIKit
import SnapKit
import SwifterSwift
import Then
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.kMargin

class TravelCustomHeadView: UIView {
    
    static let contentTopHeigh: CGFloat = 246
    static let contentBottomHeigh: CGFloat = StoreItemCell.cellSize.height + StoreSubItemCell.cellSize.height + 40
    static let contentHeight: CGFloat = contentTopHeigh + contentBottomHeigh + topBlckHeight
    static let topBlckHeight: CGFloat = 10
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    var toolBarStyle: StoreToolBarStyle = .conventional
    override func layoutSubviews() {
        super.layoutSubviews()
        contentBottomView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#000000", 0.05), radius: 12, corner: 8 ,offset: CGSize(width: 0, height: 0))
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubview(self.contentBottomImageView)
        self.addSubview(self.contentView)
        self.addSubview(self.headerTopView)
        self.addSubview(self.contentBottomView)
        self.headerTopView.snp.makeConstraints { maker in
            maker.left.right.top.equalToSuperview()
            maker.height.equalTo(TravelCustomHeadView.topBlckHeight)
        }
        self.contentView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(headerTopView.snp.bottom)
            maker.height.equalTo(TravelCustomHeadView.contentTopHeigh)
        }
        self.contentBottomView.snp.makeConstraints { maker in
            maker.top.equalTo(contentView.snp.bottom).offset(-8)
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.height.equalTo(TravelCustomHeadView.contentBottomHeigh)
        }
        
        self.contentBottomImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(contentBottomView)
            make.bottom.equalToSuperview()
        }
        
        self.contentBottomView.addSubviews([topCollectionView, bottomCollectionView])
        topCollectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(StoreItemCell.cellSize.height)
            make.top.equalTo(16)
        }
        
        bottomCollectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(StoreSubItemCell.cellSize.height)
            make.top.equalTo(topCollectionView.snp.bottom).offset(0)
        }
        
        
        self.contentView.addSubview(self.rightIMG)
        self.rightIMG.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
        }
        
        self.contentView.addSubview(self.soloIMG)
        self.soloIMG.snp.makeConstraints { make in
            make.top.equalTo(33)
            make.left.equalTo(kMargin)
            make.height.equalTo(19)
            make.width.equalTo(177)
        }
        
        self.contentView.addSubview(self.storeNameLabel)
        self.storeNameLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(soloIMG.snp.bottom).offset(12)
            maker.left.equalTo(kMargin)
            
        }
        
        self.contentView.addSubview(self.storeLabelView)
        self.storeLabelView.snp.makeConstraints { (maker) in
            maker.top.equalTo(storeNameLabel.snp.bottom).offset(16)
            maker.left.equalTo(storeNameLabel)
            maker.height.equalTo(22)
        }
        
        self.contentView.addSubviews([self.addressIconImageView, self.addressLabel])
        self.addressIconImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(storeLabelView.snp.bottom).offset(20)
            maker.width.height.equalTo(12)
            maker.left.equalTo(storeNameLabel)
            
        }
        self.addressLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(addressIconImageView.snp.top).offset(-2)
            maker.left.equalTo(addressIconImageView.snp.right).offset(3)
            maker.width.equalTo(168.fit)
        }
        
    }
    
    var contentOffsetY: CGFloat = 0 {
        didSet {
            if self.contentOffsetY >= 0 {
                self.headerTopView.snp.remakeConstraints { maker in
                    maker.left.right.top.equalToSuperview()
                    maker.height.equalTo(TravelCustomHeadView.topBlckHeight)
                }
            } else {
                self.headerTopView.snp.remakeConstraints { maker in
                    maker.left.right.equalToSuperview()
                    maker.top.equalToSuperview().offset(self.contentOffsetY)
                    maker.height.equalTo(TravelCustomHeadView.topBlckHeight+abs(self.contentOffsetY))
                }
            }
        }
    }
    
    var model: StoreInfoModel = StoreInfoModel() {
        didSet {
            let storeInfo = model
            
            self.storeLabelView.model = storeInfo
            self.addressLabel.text = "\(storeInfo.cityAddressName + storeInfo.areaAddressName + storeInfo.addressDetail)"
            self.addressLabel.si.lineHeight(16, .left, lineBreakMode: .byTruncatingTail)
            self.storeNameLabel.text = storeInfo.showName
            
        }
    }
    
    lazy var addressLabel = SISLabel().then { (maker) in
        maker.textColor = UIColor.adapterColor("#787878")
        maker.font = .xRegular(12)
        maker.si.lineHeight(16)
        maker.verticalAlignment = .VerticalAlignmentTop
        maker.numberOfLines = 3
        maker.textAlignment = .left
        maker.text = "中山北路3300号地上四层L4155、L4256号"
        
        maker.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var storeNameLabel = UILabel().then { storeNameLable  in
        storeNameLable.textAlignment = .left
        storeNameLable.font = .xMedium(20)
        storeNameLable.text = "上海月星环球港店"
        storeNameLable.textColor = .black
    }
    
    private lazy var storeLabelView = StoreLabelView().then { (maker) in
        maker.type = .travelCustom
    }
    
    private lazy var headerTopView = UIView().then { view in
        view.backgroundColor = .black
    }
    
    private lazy var contentView = UIView().then { view  in
        view.backgroundColor = .xF0F0F0
    }
    
    private lazy var rightIMG = UIImageView().then { imageView  in
        contentView.contentMode = .scaleAspectFill
        contentView.isUserInteractionEnabled = true
        imageView.image = R.image.store_travel_header_right()
    }
    
    private lazy var soloIMG = UIImageView().then { imageView  in
        contentView.contentMode = .scaleAspectFill
        contentView.isUserInteractionEnabled = true
        imageView.image = R.image.store_travel_header_solo()
    }
    
    private lazy var contentBottomView = UIView().then { contentBottomView  in
        contentBottomView.backgroundColor = .white
    }
    
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsCommon = [WinWillLayoutItemModel]()
    
    var kingKongModel = WinWillLayoutModel() {
        didSet {
            //            let count = kingKongModel.kingKongItemsV2.count
            if kingKongModel.kingKongItemsV2.count == 2 {
                let layout = UICollectionViewFlowLayout()
                layout.scrollDirection = .horizontal
                layout.sectionInset = UIEdgeInsets(top: 0, left: 80, bottom: 0, right: 80)
                layout.itemSize = StoreItemCell.cellSize
                layout.minimumLineSpacing = (QWidthScreen - 80 * 2 - 32 - StoreItemCell.cellSize.width * 2)
                topCollectionView.collectionViewLayout = layout
            }
            self.kingKongItemsV2 = kingKongModel.kingKongItemsV2
            self.kingKongItemsCommon = kingKongModel.kingKongItemsCommon
            self.topCollectionView.reloadData()
            self.bottomCollectionView.reloadData()
        }
    }
    
    let kTopCollectLeft: CGFloat = 28
    let kBottomCollectLeft: CGFloat = 16
    
    lazy var topCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: kTopCollectLeft, bottom: 0, right: kTopCollectLeft)
        layout.itemSize = StoreItemCell.cellSize
        layout.minimumLineSpacing = (QWidthScreen - kTopCollectLeft * 2 - 32 - StoreItemCell.cellSize.width * 3) / 2
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = false
        collectionView.register(cellWithClass: StoreItemCell.self)
        collectionView.register(cellWithClass: StoreSubItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.tag = 0
        return collectionView
    }()
    
    lazy var bottomCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: kBottomCollectLeft, bottom: 0, right: kBottomCollectLeft)
        layout.itemSize = StoreSubItemCell.cellSize
        layout.minimumLineSpacing = (QWidthScreen - kBottomCollectLeft * 2 - 32 - StoreSubItemCell.cellSize.width * 5) / 4
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = false
        collectionView.register(cellWithClass: StoreItemCell.self)
        collectionView.register(cellWithClass: StoreSubItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.tag = 1
        return collectionView
    }()
    
    lazy var addressIconImageView = UIImageView().then { iconImageView in
        iconImageView.contentMode = .center
        iconImageView.image = R.image.kingkong_adress_travel()
        iconImageView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    lazy var contentBottomImageView = UIImageView(image: R.image.kingkong_bg_travel()).then { contentLogoView  in
        contentLogoView.contentMode = .scaleAspectFill
    }
    
}

extension TravelCustomHeadView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView.tag == 0 {
            
            return kingKongItemsV2.count
        } else {
            return kingKongItemsCommon.count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        let typeStr = "_travel"
        
        if collectionView.tag == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: StoreItemCell.self, for: indexPath)
            cell.toolBarStyle = self.toolBarStyle
            
            let model = self.kingKongItemsV2[indexPath.item]
            let name = model.imageName + typeStr
            cell.icon.image = UIImage.init(named: name)
            cell.titleLabel.text = model.title
            cell.subTitleLabel.text = model.subTitle
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: StoreSubItemCell.self, for: indexPath)
            cell.toolBarStyle = self.toolBarStyle
            
            let model = self.kingKongItemsCommon[indexPath.item]
            let name = model.imageName + typeStr
            cell.icon.image = UIImage.init(named: name)
            cell.titleLabel.text = model.title
            return cell
        }
        
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        if collectionView.tag == 0 {
            let model = self.kingKongItemsV2[indexPath.item]
            self.jumpClick(itemModel: model)
        } else {
            let model = self.kingKongItemsCommon[indexPath.item]
            self.jumpClick(itemModel: model)
        }
        
    }
    
    func jumpClick(itemModel: WinWillLayoutItemModel) {
        let model = KingKongLinkModel()
        model.itemModel = itemModel
        model.shopModel = self.model
        model.storeStyle = self.toolBarStyle
        QLink.linkStoreKingKong(from: model)
    }
}
