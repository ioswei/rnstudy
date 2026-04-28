//
//  ReceiveVouchersBookCell.swift
//  SISYPHE
//
//  Created by awl on 2022/9/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit


class ReceiveVouchersBookCell: UICollectionViewCell {
    
    
    static let cellSize: CGSize = CGSize(width: 38, height: 10 + 1 + 13 + 5 + 58 + 10)
    
    let coverImageView = ImageShadowBaseView().then { view in
        view.style = ImageShadowBaseViewStyle.low.shadowLayerType
    }

    lazy var numberLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.text = "x3"
    }

    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(9)
        label.textColor = .xC50000
        label.text = "¥43.00"
    }
    
    lazy var stateImage = UIImageView(image: R.image.checkBoxNormal()).then { imageView in
//        button.setImage(R.image.checkBoxNormal(), for: .normal)
//        button.setImage(R.image.ic_selected_s(), for: .selected)
//        button.setImage(R.image.checkBoxDisable(), for: .disabled)
        imageView.isUserInteractionEnabled = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.contentView.addSubviews([self.coverImageView, self.numberLabel, self.priceLabel, self.stateImage])
        self.stateImage.snp.makeConstraints { make in
            make.left.top.equalTo(2)
            make.width.height.equalTo(15)
        }
        self.coverImageView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(58)
        }

        self.priceLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.coverImageView)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(5)
            make.height.equalTo(13)
        }
        
        self.numberLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.coverImageView)
            make.top.equalTo(self.priceLabel.snp.bottom).offset(1)
            make.height.equalTo(10)
        }

    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(model: MostDiscountGoodsModel) {
        if model.spuType == 1 || model.spuType == 4{
            self.coverImageView.exp_loadImagePath(path: model.goodsImage, placeholder: R.image.store_goods_pld(), true)
        } else {
            self.coverImageView.exp_loadImagePath(path: model.goodsImage)
        }
        
        self.priceLabel.text = "¥\(model.goodsPrice.priceString)"
        self.numberLabel.text = "x\(model.goodsCount)"
        if model.chooseStatus == 1 { //勾选状态：0.未选中；1.选中
            self.stateImage.image = R.image.cart_counpon_cellbtn_select()
        } else {
            self.stateImage.image = R.image.cart_counpon_cellbtn_nomal()
        }
    }

}
