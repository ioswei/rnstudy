//
//  MyOrderOfflineBookCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class MyOrderOfflineBookCell: UICollectionViewCell {
    var model: OfflineGoodsModel = OfflineGoodsModel() {
        didSet {
            if model.showStyleType == .life {
                self.shadowView.style = ImageShadowConfig.orderCultural
            } else {
                self.shadowView.style = ImageShadowConfig.orderBook
            }
            self.shadowView.exp_loadImagePath(path: model.imgUrl, placeholder: model.placHolderImage)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        contentView.addSubview(shadowView)

        shadowView.snp.makeConstraints { make in
            make.left.top.right.bottom.equalTo(contentView)
            make.width.equalTo(MyOrderOfflineGoodsType.normal.size.width)
            make.height.equalTo(MyOrderOfflineGoodsType.normal.size.height)
        }
    }

    // MARK: - UI

    lazy var shadowView = ImageShadowBaseView().then { shadowView in
        shadowView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowView.addSubviews([self.advanceBuyLabel])
    }

    /// 预售标签
    private let advanceBuyLabel = UILabel.advanceBuyLabel()
}
