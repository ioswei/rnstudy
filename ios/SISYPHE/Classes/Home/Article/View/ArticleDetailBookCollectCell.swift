//
//  ThemeDetailBookCollectCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/31.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ArticleDetailBookCollectCell: UICollectionViewCell {
    var model: ArticleGoodsModel? {
        didSet {
            guard let model = model else { return }
            if model.ifExpired {
                self.coverImageView.coverImageView.image = R.image.store_goods_pld()
            } else {
                if model.spuType == 1 || model.spuType == 4 {
                    coverImageView.style = ImageShadowConfig.bookLight
                    self.coverImageView.coverImageView.si.loadBookImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                } else {
                    coverImageView.style = ImageShadowConfig.culturalLight
                    self.coverImageView.coverImageView.si.loadBookImagePath(path: model.appImgUrl)
                }
            }
        }
    }

    // MARK: Properties

    lazy var coverImageView = ImageShadowBaseView().then { imageView in
        imageView.addSubview(self.advanceSaleLabel)
    }

    lazy var advanceSaleLabel = UILabel.advanceBuyLabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        placeSubviews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    func placeSubviews() {
        contentView.addSubview(coverImageView)
        coverImageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    // MARK: Size

    static var cellSize: CGSize = {
        CGSize(width: 70, height: 105)
    }()
}
