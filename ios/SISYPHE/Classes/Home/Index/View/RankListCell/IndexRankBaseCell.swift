//
//  IndexRankBaseCell.swift
//  SISYPHE
//
//  Created by Link on 2022/7/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import class SiSYPHEBase.BaseCell
import UIKit


class IndexRankBaseCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        contentView.addSubview(self.containerView)
//        containerView.addSubview(boardImageView)
        self.containerView.addSubview(self.coverImageView)
        self.containerView.addSubview(self.tagImageView)
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.coverImageView.addSubview(self.noticeLabel)
        self.containerView.addSubview(self.titleLabel)
        self.containerView.addSubview(self.authorLabel)
        containerView.addSubview(publishLabel)
        
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        self.noticeLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4.fit)
            maker.bottom.equalToSuperview().offset(-4.fit)
            maker.height.equalTo(16.fit)
        }
    }
    
    func config(model: ArticleGoodsDTO) {
        self.coverImageView.exp_loadImagePath(path: model.image)
        self.titleLabel.text = model.name
        self.titleLabel.si.lineHeight(20)
        self.publishLabel.text = model.press
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.exp_loadImagePath(path: model.image, placeholder: R.image.store_goods_pld(), true)
            self.authorLabel.text = model.authorDisplayText
        } else {
            // 非书商品
            self.coverImageView.exp_loadImagePath(path: model.image)
            self.authorLabel.text = ""
        }
    }

    // MARK: Properties
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .clear
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var noticeLabel = UILabel().then { (label) in
        label.text = " 补货中 "
        label.backgroundColor = .xBlack(0.5)
        label.textColor = .xWhite(0.85)
        label.font = PFFont.pingFangSCRegular.of(size: 10.fit)
        label.isHidden = true
        label.cornerRadius = 2
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
        label.textColor = .xBlack(1.0)
        label.font = .sMedium(14.fit)
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = UIColor.x7A7A7A
        label.font = .sRegular(11.fit)
    }
    
    lazy var publishLabel = UILabel().then { (label) in
        label.text = "XXXXXXXXXX"
        label.textColor = UIColor.x7A7A7A
        label.font = .sRegular(11.fit)
    }
    
    lazy var tagImageView = UIImageView()
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
