//
//  StoreAdvantagesAreaCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit


enum AdvantagesAreaCellStyle {
    case children
    case creative
}
class StoreAdvantagesAreaCell: BaseCell {
    
    override func mounted() {
        self.gesturesMaskView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            if let layoutItemModel = self?.itemModel {
                self?.delegate?.action?(model: layoutItemModel)
            }
        }).disposed(by: rx.disposeBag)
        self.moreLabelView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            if let layoutItemModel = self?.itemModel {
                self?.delegate?.action?(model: layoutItemModel)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    var cellStyle: AdvantagesAreaCellStyle = .children {
        didSet {
            if self.cellStyle == .children {
                self.bgChildImageView.image = R.image.store_area_children_child()
                self.gesturesMaskView.backgroundColor = UIColor.adapterColor("#FFF4DB")
            } else {
                self.bgChildImageView.image = R.image.store_area_creative_child()
                self.gesturesMaskView.backgroundColor = UIColor.adapterColor("#EDF6F1")
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let itemModel = model as? StoreInfoLayoutItemModel {
                self.cellStyle = itemModel.cellStyle
                self.itemModel = itemModel
            }
        }
    }
    
    private var itemModel: StoreInfoLayoutItemModel? {
        didSet {
            
            self.titleLabel.text = itemModel?.title
            self.desLabel.text = itemModel?.subTitle
            if let itemModel = itemModel {
                if itemModel.type == 2 && itemModel.refCode == "BR" {//文创
                    self.layout.sectionInset = UIEdgeInsets.init(top: 0, left: 12, bottom: 0, right: 12)
                } else {
                    self.layout.sectionInset = UIEdgeInsets.init(top: 0, left: 18, bottom: 0, right: 18)
                }
            }
            
            self.collectionView.reloadData()
            bind()
        }
    }
    
    override func bind() {
        self.itemModel?.isUIRefresh.bind { [weak self] (flag) in
            guard let self = self else { return }
            if flag {
                DispatchQueue.main.async {
                    self.collectionView.reloadData()
                }
                self.itemModel?.isUIRefresh.accept(false)
            }
        }.disposed(by: self.rx.disposeBag)
    }
    
    override func viewLayout() {
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubview(self.bgImageView)
        self.bgImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(15)
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.bottom.equalToSuperview()
        }
        
        self.bgImageView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(18)
            maker.height.equalTo(24)
            maker.top.equalTo(33)
        }
        
        self.bgImageView.addSubview(self.arrowRightImageView)
        self.arrowRightImageView.snp.makeConstraints { maker in
            maker.left.equalTo(titleLabel.snp.right).offset(6)
            maker.centerY.equalTo(titleLabel.snp.centerY)
            maker.height.width.equalTo(16)
        }
        
        self.bgImageView.addSubview(self.desLabel)
        self.desLabel.snp.makeConstraints { maker in
            maker.left.equalTo(18)
            maker.height.equalTo(24)
            maker.top.equalTo(titleLabel.snp.bottom).offset(2)
            maker.right.equalTo(-6)
        }
        
        self.bgImageView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.gesturesMaskView.snp.bottom).offset(16)
            maker.left.right.equalToSuperview()
            maker.height.equalTo(202)
        }
        
        self.bgImageView.addSubview(moreLabelView)
        self.moreLabelView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(self.collectionView.snp.bottom)
            maker.height.equalTo(24)
            maker.bottom.equalTo(-20)
        }
        
        bgImageView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#C9C9C9", 0.6), radius: 8, corner: 4, offset: CGSize(width: 2, height: 6), opacity: 1.0)
        
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
    }
    
    lazy var titleLabel = SISLabel().then { (maker) in
        maker.setContentHuggingPriority(.required, for: .horizontal)
        maker.textColor = .black
        maker.font = .xMedium(16)
        maker.numberOfLines = 1
        maker.textAlignment = .left
        maker.verticalAlignment = .VerticalAlignmentMiddle
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "不二生活"
    }
    
    lazy var desLabel = SISLabel().then { (maker) in
        maker.textColor = .x7A7A7A
        maker.font = .xRegular(12)
        maker.numberOfLines = 1
        maker.verticalAlignment = .VerticalAlignmentMiddle
        maker.textAlignment = .left
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "给生活多一点文化和创意"
    }
    
    lazy var arrowRightImageView: UIImageView = {
        let view = UIImageView.init()
        view.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .x7A7A7A)
        return view
    }()
    
    lazy var bgImageView: UIImageView = {
        let view = UIImageView.init()
        view.backgroundColor = UIColor.white
        view.contentMode = .scaleToFill
        view.isUserInteractionEnabled = true
        view.addSubview(self.gesturesMaskView)
        view.addSubview(self.bgChildImageView)
        self.gesturesMaskView.snp.makeConstraints { maker in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(110)
        }
        self.bgChildImageView.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(22)
            maker.right.equalTo(-20)
        }
        return view
    }()
    
    lazy var bgChildImageView: UIImageView = {
        let view = UIImageView.init()
        view.clipsToBounds = true
        view.isUserInteractionEnabled = true
        view.contentMode = .scaleToFill
        return view
    }()
    
    lazy var gesturesMaskView: UIView = {
        let view = UIView.init()
        view.backgroundColor = .clear
        return view
    }()
    
    lazy var moreLabelView: StoreLabelMoreView = {
        let moreLabelView = StoreLabelMoreView()
        return moreLabelView
    }()
    
    lazy var layout: UICollectionViewFlowLayout = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
        layout.sectionInset = UIEdgeInsets.init(top: 0, left: 18, bottom: 0, right: 18)
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: StoreDetailSubGoodCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = UIColor.clear
        return collectionView
    }()
}

extension StoreAdvantagesAreaCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return min(3, self.itemModel?.goodsList?.count ?? 0)
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreDetailSubGoodCell.self, for: indexPath)
        if let goodsModels = self.itemModel?.goodsList {
            cell.config(model: goodsModels[indexPath.item])
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        guard let itemModel = itemModel else { return (QWidthScreen-32-36-80*3)/2.0 }
        if itemModel.type == 2 && itemModel.refCode == "BR" {//文创
            return 12
        }
        return (QWidthScreen-32-36-80*3)/2.0
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodsModels = self.itemModel?.goodsList {
            let goodsModel = goodsModels[indexPath.row]
            
            let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "镜像店常规店店铺页", stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        guard let itemModel = itemModel else { return CGSize(width: 80, height: 202) }
        if itemModel.type == 2 && itemModel.refCode == "BR" {//文创
            return CGSize(width: (QWidthScreen-16*2-4*12)/3.0, height: 202 - abs((QWidthScreen-16*2-4*12)/3.0-80))
        } else {
            return CGSize(width: 80, height: 202)
        }
    }
}


class StoreDetailSubGoodCell: UICollectionViewCell {
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
    }
    
    lazy var describeView = UIView().then { view in
        view.backgroundColor = UIColor.x666666.withAlphaComponent(0.4)
        view.si.viewRadius(4)
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "唐朝穿越指南"
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
    }
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow1
    }
    
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.addSubviews([self.coverImageView, self.describeView])
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.coverImageView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(120.0 / 80.0)
        }
        self.describeView.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView).offset(4)
            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
            maker.height.equalTo(22)
        }
        
        self.contentView.addSubviews([self.titleLabel, self.priceLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(14)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(2)
        }
        
        self.contentView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.coverImageView)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(4)
        }
        
    }
    
    func config(model: GoodsResultModel) {
        self.describeView.isHidden = true
        self.describeLabel.text = model.operatorAdvertise ?? ""
        self.titleLabel.text = model.appShowName
        if model.spuType == 1 || model.spuType == 4{
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
            let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
            attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attributedPrice
        } else {
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            let price = "¥ \(model.minSalePrice.priceString)"
            let attributedPrice = NSMutableAttributedString(string: price)
            attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attributedPrice
        }
        
        self.coverImageView.snp.remakeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            if model.spuType == 1 || model.spuType == 4 {
                maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(120.0 / 80.0)
            } else {
                maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(1)
            }
        }
        
        self.activityDisplayLableView.models = model.goodsActivityDTOS
        if let activityCount = self.activityDisplayLableView.models?.count, activityCount > 0 {
            self.activityDisplayLableView.isHidden = false
        } else {
            self.activityDisplayLableView.isHidden = true
        }
    }
}
