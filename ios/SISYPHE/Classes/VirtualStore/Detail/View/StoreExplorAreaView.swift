//
//  StoreExplorAreaView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit


class StoreExplorAreaView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.contentView.layer.shadowPath = UIBezierPath(rect: self.contentView.bounds).cgPath
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    var model: StoreInfoLayoutItemModel? {
        didSet {
            self.titleLabel.text = model?.title
            self.desLabel.text = model?.subTitle
            self.dataUpdate()
            self.model?.isUIRefresh.bind { [weak self] (flag) in
                guard let self = self else { return }
                if flag {
                    self.model?.isUIRefresh.accept(false)
                    DispatchQueue.main.async {
                        self.dataUpdate()
                    }
                }
            }.disposed(by: self.rx.disposeBag)
        }
    }
    
    func dataUpdate() {
        self.leftGoodsTitleLabel.isHidden = true
        self.rightGoodsTitleLabel.isHidden = true
        
        if let goodsList = self.model?.goodsList {
            if goodsList.count >= 2 {
                self.leftGoodsTitleLabel.isHidden = false
                self.rightGoodsTitleLabel.isHidden = false
                
                let leftGoodsModel = goodsList[0]
                self.leftGoodsImageView.si.loadBookImagePath(path: leftGoodsModel.appImgUrl,
                                                             placeholder: R.image.store_goods_pld(), true)
                self.leftGoodsTitleLabel.text = leftGoodsModel.appShowName
                
                
                let rightGoodsModel = goodsList[1]
                self.rightGoodsImageView.si.loadBookImagePath(path: rightGoodsModel.appImgUrl,
                                                              placeholder: R.image.store_goods_pld(), true)
                self.rightGoodsTitleLabel.text = rightGoodsModel.appShowName
                
            } else {
                self.leftGoodsTitleLabel.isHidden = false
                
                let leftGoodsModel = goodsList.first
                self.leftGoodsImageView.si.loadBookImagePath(path: leftGoodsModel?.appImgUrl ?? "",
                                                             placeholder: R.image.store_goods_pld(), true)
                self.leftGoodsTitleLabel.text = leftGoodsModel?.appShowName
            }
        }
    }
    
    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.contentView)
        self.addSubview(self.titleBackgoundImageView)
        self.contentView.addSubview(self.desLabel)
        ///左
        self.contentView.addSubview(self.leftGoodsImageView)
        self.contentView.addSubview(self.leftGoodsTitleLabel)
        ///右
        self.contentView.addSubview(self.rightGoodsImageView)
        self.contentView.addSubview(self.rightGoodsTitleLabel)
        
        self.contentView.insertSubview(self.leftGoodsShadowImageView, belowSubview: self.leftGoodsImageView)
        self.contentView.insertSubview(self.rightGoodsShadowImageView, belowSubview: self.rightGoodsImageView)
        
        self.titleBackgoundImageView.snp.makeConstraints { maker in
            maker.top.centerX.equalToSuperview()
            maker.height.equalTo(36)
        }
        self.contentView.snp.makeConstraints { maker in
            maker.top.equalTo(self.titleBackgoundImageView.snp.centerY)
            maker.left.right.bottom.equalToSuperview()
        }
        ///标题
        self.desLabel.snp.makeConstraints { (maker) in
            maker.right.equalTo(self.rightGoodsShadowImageView.snp.right)
            maker.height.equalTo(12)
            maker.left.equalTo(leftGoodsImageView.snp.left)
            maker.top.equalTo(28)
        }
        self.leftGoodsImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.desLabel.snp.bottom).offset(12)
            maker.right.equalTo(self.snp.centerX).offset(-12)
            maker.size.equalTo(CGSize.init(width: 56.fit, height: 83.fit))
        }
        self.leftGoodsTitleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(leftGoodsImageView.snp.bottom).offset(4)
            maker.bottom.equalTo(-20)
            maker.height.equalTo(10)
            maker.left.right.equalTo(leftGoodsImageView)
            maker.centerX.equalTo(leftGoodsImageView.snp.centerX)
        }
        
        self.leftGoodsShadowImageView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(leftGoodsImageView)
            maker.width.equalTo(10)
            maker.left.equalTo(leftGoodsImageView.snp.right).offset(-3)
        }
        
        self.rightGoodsImageView.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.snp.centerX).offset(5)
            maker.size.equalTo(CGSize.init(width: 53.fit, height: 83.fit))
            
        }
        self.rightGoodsTitleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(rightGoodsImageView.snp.bottom).offset(4)
            maker.bottom.equalTo(-20)
            maker.height.equalTo(10)
            maker.left.right.equalTo(rightGoodsImageView)
            maker.centerX.equalTo(rightGoodsImageView.snp.centerX)
        }
        
        self.rightGoodsShadowImageView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(rightGoodsImageView)
            maker.width.equalTo(10)
            maker.left.equalTo(rightGoodsImageView.snp.right).offset(-3)
        }
        
    }
    // MARK: Properties
    ///左商品
    lazy var leftGoodsImageView = ImageCommodityView().then { (maker) in
        maker.cornerRadius = 4
        maker.layer.borderWidth = 0.5
        maker.layer.borderColor = UIColor.adapterColor("#C0C0C0").withAlphaComponent(0.6).cgColor
        maker.image = R.image.store_goods_pld()
    }
    lazy var leftGoodsTitleLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.x666666
        maker.font = .xRegular(10)
        maker.numberOfLines = 1
        maker.textAlignment = .center
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "猎人笔记"
    }
    lazy var leftGoodsShadowImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFit
        maker.image = R.image.store_area_goods_shadow()
    }
    ///右商品
    lazy var rightGoodsImageView = ImageCommodityView().then { (maker) in
        maker.cornerRadius = 4
        maker.layer.borderWidth = 0.5
        maker.layer.borderColor = UIColor.adapterColor("#C0C0C0").withAlphaComponent(0.6).cgColor
        maker.image = R.image.store_goods_pld()
    }
    lazy var rightGoodsTitleLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.x666666
        maker.font = .xRegular(10)
        maker.numberOfLines = 1
        maker.textAlignment = .center
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "猎人笔记"
    }
    lazy var rightGoodsShadowImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFit
        maker.image = R.image.store_area_goods_shadow()
    }
    
    ///大标题+描述
    ///标题
    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.white
        maker.font = .xMedium(14)
        maker.numberOfLines = 1
        maker.textAlignment = .center
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "新书区"
    }
    
    lazy var titleBackgoundImageView = UIImageView().then { (maker) in
        maker.image = R.image.store_subject_tag()
        maker.contentMode = .scaleAspectFill
        maker.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { titleMaker in
            titleMaker.centerY.equalToSuperview().offset(-2)
            titleMaker.left.equalTo(15)
            titleMaker.right.equalTo(-15)
        }
    }
    
    lazy var contentView = UIView().then { maker in
        maker.layer.borderWidth = 0.5
        maker.layer.borderColor = UIColor.adapterColor("#E2E2E2").cgColor
        maker.backgroundColor = .white
        maker.si.add(cornerRadius: 8,
                     shadowColor: UIColor.adapterColor("#DFDFDF").withAlphaComponent(0.3),
                     shadowOffset: CGSize.init(width: 0, height: 6),
                     shadowRadius: 8)
    }
    
    lazy var desLabel = UILabel().then { (maker) in
        maker.textColor = .x999999
        maker.font = .xRegular(12)
        maker.numberOfLines = 1
        maker.textAlignment = .center
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "这段话是这的副标题文字"
    }
}

