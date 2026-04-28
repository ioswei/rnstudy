//
//  StoreDetailHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import SwifterSwift
import Then


class StoreDetailHeaderView: UIView {
    
    static let contentHeight: CGFloat = 228 + StoreDetailHeaderView.contentBottomViewH + 8
    static let contentBottomViewH: CGFloat = StoreItemCell.cellSize.height + StoreSubItemCell.cellSize.height + 40
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        contentBottomView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#000000", 0.05), radius: 12, corner: 8 ,offset: CGSize(width: 0, height: 0))
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([
            self.contentBottomImageView, self.contentView, self.headerTopView,
            self.contentLogoView, self.contentBottomView
        ])
        self.headerTopView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(20)
        }
        self.contentView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.headerTopView.snp.bottom).offset(-3)
            make.height.equalTo(218)
        }
        
        self.contentLogoView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(6)
        }
        self.contentBottomView.snp.makeConstraints { make in
            make.top.equalTo(self.contentView.snp.bottom)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(StoreDetailHeaderView.contentBottomViewH)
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
        
        self.contentView.addSubviews([
            self.storeNameLabel, self.storeLabelView,
            self.addressIconImageView, self.addressLabel
        ])
        self.storeNameLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(48)
            make.size.equalTo(CGSize(width: 270.fit, height: 28.fit))
        }
        self.storeLabelView.snp.makeConstraints { make in
            make.centerX.equalTo(self.storeNameLabel)
            make.top.equalTo(self.storeNameLabel.snp.bottom).offset(10)
            make.leading.trailing.equalToSuperview()
            make.height.equalTo(22)
        }
        self.addressLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(5.5)
            make.width.lessThanOrEqualTo(182.fit)
            make.top.equalTo(self.storeLabelView.snp.bottom).offset(14)
        }
        self.addressIconImageView.snp.makeConstraints { make in
            make.top.equalTo(self.addressLabel).offset(2)
            make.right.equalTo(self.addressLabel.snp.left).offset(-5)
            make.size.equalTo(CGSize(width: 10, height: 13))
        }
        
        self.contentView.subviews.forEach { subview in
            subview.isHidden = true
        }
        
    }
    
    var toolBarStyle: StoreToolBarStyle = .conventional
    var contentOffsetY: CGFloat = 0 {
        didSet {
            if self.contentOffsetY >= 0 {
                self.headerTopView.snp.remakeConstraints { maker in
                    maker.left.right.top.equalToSuperview()
                    maker.height.equalTo(18.0)
                }
            } else {
                self.headerTopView.snp.remakeConstraints { maker in
                    maker.left.right.equalToSuperview()
                    maker.top.equalToSuperview().offset(self.contentOffsetY)
                    maker.height.equalTo(18.0+abs(self.contentOffsetY))
                }
            }
        }
    }
    var stationType: StoreLogoType = .green {
        didSet {
            var padding = 0
            var suffix = ""
            var color: UIColor?
            switch self.stationType {
            case .red:
                padding = 1
                suffix = "red"
                color = UIColor(hex: 0x710C00)
            case .black:
                padding = 4
                suffix = "black"
                color = .black
            default:
                padding = 2
                suffix = "green"
                color = UIColor(hex: 0x055621)
            }
            self.contentLogoView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(padding)
            }
            self.headerTopView.backgroundColor = color
            self.contentBottomImageView.image = UIImage(named: "kingkong_bg_\(suffix)")
            self.contentView.si.setOSSImage("store_logo_\(suffix)")
            self.contentLogoView.image = UIImage(named: "store_logo_\(suffix)_icon")
            
        }
    }
    lazy var model: StoreInfoModel = StoreInfoModel() {
        didSet {
            let info = model
            self.contentView.subviews.forEach({ $0.isHidden = false })
            self.storeLabelView.model = info
            self.storeNameLabel.text = info.showName
            self.storeNameLabel.font = .xMedium(info.showName.count > 10 ? 18 : 20)
            let address = info.cityAddressName + info.areaAddressName + info.addressDetail
            self.addressLabel.text = address
            self.addressLabel.si.lineHeight(16, .center, lineBreakMode: .byTruncatingTail)
            
        }
    }
    
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsCommon = [WinWillLayoutItemModel]()
    
    var kingKongModel = WinWillLayoutModel() {
        didSet {
            let count = kingKongModel.kingKongItemsV2.count
            if count == 2 {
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
        iconImageView.image = R.image.kingkong_adress_convent()
        iconImageView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    lazy var addressLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.adapterColor("#412600")
        maker.font = .xRegular(12.fit)
        maker.numberOfLines = 3
        maker.textAlignment = .center
        maker.text = "中山北路3300号地上四层L4155、L4256号"
        maker.si.lineHeight(16)
        
        maker.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var storeNameLabel = UILabel().then { storeNameLable  in
        storeNameLable.textAlignment = .center
        storeNameLable.font = .xMedium(20)
        storeNameLable.text = "上海月星环球港店"
        storeNameLable.textColor = .black
    }
    
    private lazy var storeLabelView = StoreLabelView().then { (maker) in
        maker.type = .detail
    }
    
    private lazy var headerTopView: UIView = {
        let headerTopView = UIView()
        return headerTopView
    }()
    
    private lazy var contentView = UIImageView().then { contentView  in
        contentView.contentMode = .scaleToFill
        contentView.isUserInteractionEnabled = true
    }
    
    private lazy var contentLogoView = UIImageView().then { contentLogoView  in
        contentLogoView.contentMode = .scaleAspectFill
    }
    
    private lazy var contentBottomView = UIView().then { contentBottomView  in
        contentBottomView.backgroundColor = .white
    }
    
    lazy var contentBottomImageView = UIImageView().then { contentLogoView  in
        contentLogoView.contentMode = .scaleToFill
    }
}
extension StoreDetailHeaderView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView.tag == 0 {
            
            return kingKongItemsV2.count
        } else {
            return kingKongItemsCommon.count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        var typeStr = ""
        
        if self.toolBarStyle == .conventional {
            
            if self.stationType == .red {
                typeStr = "_red"
            } else if self.stationType == .black {
                typeStr = "_black"
            } else {
                typeStr = "_green"
            }
            
        } else if self.toolBarStyle == .concept {
            typeStr = "_winwill"
        } else if self.toolBarStyle == .travelCustom {
            typeStr = "_travel"
        }
        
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
