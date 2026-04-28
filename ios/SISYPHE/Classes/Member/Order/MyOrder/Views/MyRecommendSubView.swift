//
//  MyRecommendSubView.swift
//  SISYPHE
//
//  Created by AWL on 2020/11/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QWidthScreen
import UIKit


class MyRecommendSubView: UIView {

    var model: LifeModel? {
        didSet {
            guard let model = model else { return }

            self.advanceSaleLabel.isHidden = model.spuAdvanceSale == 0
            self.nameLabel.text = model.appShowName
            if model.spuType == 1 || model.spuType == 4{
                self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                self.priceLabel.text =  String(format: "%0.2f", model.salePrice)
            } else {
                self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
                self.priceLabel.text =  String(format: "%0.2f", model.minSalePrice)
            }

            self.activityDisplayLableView.models = model.goodsActivityDTOS
            if let activityCount = self.activityDisplayLableView.models?.count, activityCount > 0 {
                self.activityDisplayLableView.isHidden = false
            } else {
                self.activityDisplayLableView.isHidden = true
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.placeSubviews()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func placeSubviews() {
        self.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.left.top.right.equalToSuperview()
            maker.height.equalTo(coverImageView.snp.width).multipliedBy(144/96.0)
        }

        self.addSubview(self.nameLabel)
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(coverImageView.snp.bottom).offset(8)
        }

        self.addSubview(self.siymobelLabel)
        self.siymobelLabel.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview()
            maker.top.equalTo(nameLabel.snp.bottom).offset(5)
        }

        self.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (make) in
            make.left.equalTo(siymobelLabel.snp.right).offset(6)
            make.firstBaseline.equalTo(siymobelLabel)
        }

        self.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.coverImageView)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(4)
        }

        addSubview(clickBtn)
        clickBtn.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

    }

    // MARK: Properties
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.addSubview(self.advanceSaleLabel)
    }

    lazy var nameLabel = UILabel().then { (label) in
        label.text = "西西弗艺术家作家杯马克杯第"
        label.textAlignment = .left
        label.font = PFFont.pingFangSCRegular.of(size: 12)
        label.textColor = .x7A7A7A
    }
    lazy var siymobelLabel = UILabel().then { (label) in
        label.text = "¥"
        label.font = .sBold12
        label.textColor = .xE91331
    }
    lazy var priceLabel = UILabel().then { (label) in
        label.text = "23.00"
        label.font = .sBold14
        label.textColor = .xE91331
    }

    lazy var advanceSaleLabel = UILabel.advanceBuyLabel()

    lazy var clickBtn = UIButton().then { (btn) in
        btn.backgroundColor = .clear
        btn.addTarget(self, action: #selector(pushClick), for: .touchUpInside)
    }

    @objc func pushClick() {

        guard let model = model else { return }
        
        let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "订单详情页")
        QLink.linkGoodsVC(from: vcModel)


    }

    // MARK: Size
    static var cellSize: CGSize = {
        //(QWidthScreen - kMargin*2 - 28*2) / 3
        let width = QWidthScreen / 3 - 29.33
        
        //(QWidthScreen - kMargin*2 - 28*2) / 3
        
        let height = width * 1.5 + 68
        return CGSize(width: width, height: height)
    }()
}
