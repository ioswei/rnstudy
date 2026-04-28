//
//  SearchFollowCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class SearchFollowCell: UICollectionViewCell {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.coverImageView.backgroundColor = .clear
        self.addSubview(coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(135.0 / 90.0)
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)

        self.addSubview(nameLabel)
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(8)
            maker.height.equalTo(20)
        }
    }

    class func cellSize() -> CGSize {
        let width = (QWidthScreen - 32 - 72) / 3
        let height = width * (135.0 / 90.0) + 36
        return CGSize(width: width, height: height)
    }

    // MARK: Properties
    lazy var coverImageView = ImageShadowBaseView().then { (imageView) in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var nameLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = UIColor(hex: 0x434A52)
        label.text = "这里是个标签"
    }

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()

    var model: GoodsResultModel? {
        didSet {
            if model?.spuType == 1 || model?.spuType == 4{
                self.coverImageView.exp_loadImagePath(path: model?.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            } else {
                self.coverImageView.exp_loadImagePath(path: model?.appImgUrl)
            }
            self.nameLabel.text = model?.appShowName
            self.advanceBuyLabel.isHidden = (model?.spuAdvanceSale == 0)
        }
    }
}
