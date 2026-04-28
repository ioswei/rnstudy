//
//  VirtualStoreNewsListSubCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/19.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class VirtualStoreNewsListSubCell: UICollectionViewCell {
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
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
        label.text = ""
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .black
        label.text = ""
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold14
        label.textColor = .xC50000
        label.text = ""
    }
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
    }
    
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    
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
        self.contentView.addSubviews([self.coverImageView, self.describeView])
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.coverImageView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(121.0 / 80.0)
        }
        self.describeView.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView).offset(4)
            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
            maker.height.equalTo(22)
        }
        
        self.contentView.addSubviews([self.titleLabel, self.priceLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(8)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(2)
        }
        
        self.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.coverImageView)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(4)
        }
    }
    
    var model = GoodsResultModel() {
        didSet {
            let sizeW = QWidthScreen/3.0
            if model.spuType == 1 || model.spuType == 4{
                self.coverImageView.exp_loadImagePath(path: model.appImgUrl?.resizeImage(sizeW), placeholder: R.image.store_goods_pld(), true)
            } else {
                self.coverImageView.exp_loadImagePath(path: model.appImgUrl?.resizeImage(sizeW))
            }
            self.describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
            self.describeLabel.text = model.operatorAdvertise ?? ""
            self.titleLabel.text = model.appShowName
            //镜像店不展示预售标签
            //self.advanceBuyLabel.isHidden = model.spuAdvanceSale == 0
            if model.spuType == 1 || model.spuType == 4{
                let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
                attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            } else {
                let price = "¥ \(model.minSalePrice.priceString)"
                let attributedPrice = NSMutableAttributedString(string: price)
                attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            }
            
            self.activityDisplayLableView.models = model.goodsActivityDTOS
            if let activityCount = self.activityDisplayLableView.models?.count, activityCount > 0 {
                self.activityDisplayLableView.isHidden = false
            } else {
                self.activityDisplayLableView.isHidden = true
            }
        }
    }
    
    class func cellSize(model: GoodsResultModel) -> CGSize {
        let width = (QWidthScreen - 37 * 2 - 30 * 2) / 3
        var height = Int(width * (121.0 / 80.0)) + 50
        if model.groupIsActivity {
            height += 22
        }
        return CGSize(width: width, height: height.cgFloat)
    }
}
