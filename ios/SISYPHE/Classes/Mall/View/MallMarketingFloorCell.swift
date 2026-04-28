//
//  MallMarketingFloorCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QNotification
import UIKit
import let SiSYPHEBase.QWidthScreen

/// 促销活动楼层
class MallMarketingFloorCell: MallBaseCell {
    
    class func getCellHeight() -> CGFloat {
        return ceil(16.fit) + MallMarketingFloorGoodsCell.height + 5 + 7
    }
    
    var selectedItemClosure: ((MallPromotionFloorGoodsModel) -> Void)?
    
    var dataModel: MallPromotionFloorModel = MallPromotionFloorModel() {
        didSet {
            titleLabel.isHidden = dataModel.phaseDifferenceTimeStamp <= 0 ? true : false
            if dataModel.floorBackgroundStyle == .CUSTOM_COLOR {
                self.bgImageView.image = nil
                self.bgImageView.backgroundColor = .adapterColor(dataModel.floorColorValue)
            } else {
                self.bgImageView.backgroundColor = .white
                self.bgImageView.si.loadImagePath(path: dataModel.floorBackgroundImage)
            }
            if oldValue == dataModel {
                return
            }
            self.titleLabel.textColor = dataModel.fontColor.color
            self.titleLabel.text = dataModel.floorTitle
            refreshTime()
            self.collectionView.reloadData()
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        QNotification.addObserver(self, selector: #selector(timeNotification), name: QNotificationKey.MallHomePromotionFloorRefrsh.name, object: nil)
        contentView.addSubviews([bgImageView, titleLabel, timeMarkLabel, countDownView, arrowImageView, collectionView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(bgImageView.snp.left).offset(12)
            make.top.equalTo(13)
            make.height.equalTo(ceil(16.fit))
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalTo(bgImageView.snp.right).offset(-8)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        countDownView.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left).offset(-4)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        timeMarkLabel.snp.makeConstraints { make in
            make.right.equalTo(countDownView.snp.left).offset(-3)
            make.centerY.equalTo(countDownView.snp.centerY)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.equalTo(bgImageView.snp.left)
            make.right.equalTo(bgImageView.snp.right)
            make.height.equalTo(MallMarketingFloorGoodsCell.height)
            make.top.equalTo(titleLabel.snp.bottom).offset(7)
            make.bottom.equalTo(-5)
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        bgImageView.frame = CGRect(x: MallEdgeSpacing, y: 0, width: QWidthScreen - MallEdgeSpacing * 2, height: contentView.height - 5)
    }
    
    @objc func timeNotification() {
        if Thread.isMainThread {
            refreshTime()
        } else {
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.refreshTime()
            }
        }
    }
    
    private func refreshTime() {
        countDownView.showData(day: dataModel.dayString, hour: dataModel.hourString, minute: dataModel.minuteString, second: dataModel.secondString)
    }
    
    lazy var bgImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.si.viewRadius(4)
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(16.fit)
        label.textColor = .black
        label.text = "每日优惠"
        label.si.viewRadius(2)
        return label
    }()
    
    lazy var arrowImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = MallArrowImage?.si.imageWithTintColor(color: .x333333)
        return view
    }()
    
    lazy var timeMarkLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionSubTitleFont
        label.textColor = .adapterColor("#C50000")
        label.text = "距活动结束仅剩"
        return label
    }()
    
    lazy var countDownView: MallCountDownView = {
        let view = MallCountDownView(frame: .zero)
        return view
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.itemSize = MallMarketingFloorGoodsCell.cellSize
        layout.minimumLineSpacing = 10
        layout.minimumInteritemSpacing = 10
        layout.sectionInset = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = true
        collectionView.register(cellWithClass: MallMarketingFloorGoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.backgroundColor = .clear
        return collectionView
    }()
    
    // MARK: - deinit
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension MallMarketingFloorCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataModel.goodsInfoList.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallMarketingFloorGoodsCell.self, for: indexPath)
        cell.dataModel = dataModel.goodsInfoList[indexPath.row]
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectedItemClosure?(dataModel.goodsInfoList[indexPath.row])
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if dataModel.goodsInfoList[indexPath.row].spuType == 3 {
            return CGSize(width: MallMarketingFloorGoodsCell.goodsHeight, height: MallMarketingFloorGoodsCell.height)
        } else {
            return MallMarketingFloorGoodsCell.cellSize
        }
    }
}

// MARK: - 单个商品图

class MallMarketingFloorGoodsCell: UICollectionViewCell {
    static let width: CGFloat = 76.0
    static let goodsHeight: CGFloat = 112.0
    static let height: CGFloat = MallMarketingFloorGoodsCell.goodsHeight + 17.fit + 11.fit + 4 + 2 + 8
    static let cellSize: CGSize = CGSize(width: MallMarketingFloorGoodsCell.width, height: MallMarketingFloorGoodsCell.height)
    
    var dataModel: MallPromotionFloorGoodsModel = MallPromotionFloorGoodsModel() {
        didSet {
            self.goodsImageView.exp_loadImagePath(path: dataModel.appImgUrl)
            priceLabel.si.setPrice(price: dataModel.discountPrice, symbolFont: UIFont.xMedium(9.fit), priceFont: .xMedium(12.fit))
            self.setOriginalPrice(price: dataModel.standardPrice)
            if dataModel.spuType == 3 {
                goodsImageView.style = ShadowLayerType(radius: 4, shadowColor: .adapterColor("#000000", 0.4), offsetSize: CGSize(width: 2.fit, height: 2.fit), shadowRadius: 2.fit, opacity: 1)
            } else {
                goodsImageView.style = ShadowLayerType(radius: 0, shadowColor: .adapterColor("#000000", 0.25), offsetSize: CGSize(width: 1.fit, height: 2.fit), shadowRadius: 3.fit, opacity: 1)
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.backgroundColor = .clear
        backgroundColor = .clear
        contentView.addSubviews([goodsImageView, priceBgView, originalPriceLabel])
        
        goodsImageView.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
            make.height.equalTo(MallMarketingFloorGoodsCell.goodsHeight)
        }
        
        priceBgView.snp.makeConstraints { make in
            make.top.equalTo(goodsImageView.snp.bottom).offset(4)
            make.height.equalTo(17.fit)
            make.left.right.equalTo(goodsImageView)
        }
        
        priceBgView.addSubviews([priceTagLabel, priceLabel])
        
        priceLabel.snp.makeConstraints { make in
            make.centerY.left.equalToSuperview()
            make.right.equalTo(priceTagLabel.snp.left)
        }
        
        priceTagLabel.snp.makeConstraints { make in
            make.width.height.equalTo(priceBgView.snp.height)
            make.right.equalToSuperview()
        }
        
        originalPriceLabel.snp.makeConstraints { make in
            make.top.equalTo(priceLabel.snp.bottom).offset(2)
            make.height.equalTo(11.fit)
            make.centerX.equalTo(priceLabel)
            make.left.greaterThanOrEqualTo(3)
            make.right.lessThanOrEqualTo(-3)
        }
        
        // 底部8
        priceLabel.si.setPrice(price: 0.00, symbolFont: UIFont.xMedium(9.fit), priceFont: .xMedium(12.fit))
        setOriginalPrice(price: 0.00)
    }
    
    private func setOriginalPrice(price: Float) {
        let string = String(format: "¥%.2f", price)
        let attributedPrice = NSMutableAttributedString(string: string)
        attributedPrice.addAttribute(.font, value: UIFont.xRegular(7.fit), range: NSRange(location: 0, length: 1))
        originalPriceLabel.attributedText = attributedPrice
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var goodsImageView = ImageShadowBaseView().then { view in
        view.style = ShadowLayerType(radius: 0, shadowColor: .adapterColor("#000000", 0.25), offsetSize: CGSize(width: 1.fit, height: 2.fit), shadowRadius: 3.fit, opacity: 1)
    }
    
    lazy var priceBgView = UIView().then { view in
        view.si.viewRadius(2)
        view.layer.borderColor = UIColor.adapterColor("#F95C5C").cgColor
        view.layer.borderWidth = 0.5
        view.backgroundColor = .white.withAlphaComponent(0.85)
    }
    
    lazy var priceTagLabel = UILabel().then { label in
        label.font = .xMedium(12.fit)
        label.textColor = .adapterColor("#FF0101")
        label.textAlignment = .center
        label.backgroundColor = .adapterColor("#FC7B63", 0.2)
        label.text = "抢"
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .xMedium(12.fit)
        label.textColor = .adapterColor("#FF0101")
        label.textAlignment = .center
        label.text = "￥0.00"
    }
    
    lazy var originalPriceLabel = DeleteLabel().then { label in
        label.font = .xRegular(9.fit)
        label.textColor = .adapterColor("#979797")
        label.textAlignment = .center
        label.text = "￥0.00"
    }
}

// MARK: - 删除线价格

class DeleteLabel: UILabel {
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(-3)
            make.right.equalTo(3)
            make.centerY.equalToSuperview()
            make.height.equalTo(0.8)
        }
        clipsToBounds = false
    }
    
    public required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = .adapterColor("#999999")
    }
}
