//
//  GoodsGroupSingleCell.swift
//  SISYPHE
//
//  Created by Link on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import UIKit


class GoodsGroupSingleCell: BaseCollectionCell {
    private lazy var bookBackView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 4
        view.addSubview(bookImageView)
        bookImageView.snp.makeConstraints { make in
            make.top.left.equalTo(12)
            make.bottom.right.equalTo(-12)
        }
    }

    lazy var joinImageView = UIImageView().then { imageView in
        imageView.image = R.image.life_goodsGroup_join()
    }
    lazy var advanceSaleLabel = UILabel.advanceBuyLabel()
    private lazy var bookImageView = ImageShadowBaseView().then { view in
        view.addSubview(self.advanceSaleLabel)
    }

    private lazy var bookTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "已选：是糖果秘密…", fontColor: .xBlack(0.9))
    }

    private lazy var typeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "普通版标配", fontColor: .x7A7A7A)
    }
    
    private lazy var noStockLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "缺货", fontColor: UIColor(hex: 0xC0C0C0)!)
        label.isHidden = true
    }
    
    private lazy var countLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "x1", fontColor: .x7A7A7A)
    }
    
    private lazy var tagLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "当前商品", fontColor: .x046626)
        label.textAlignment = .center
    }
    
    lazy var tagImageView = UIImageView.init(image: R.image.goods_group_tag_back()).then { imageView in
        imageView.addSubview(tagLabel)
        tagLabel.snp.makeConstraints { make in
            make.top.equalTo(3)
            make.left.equalTo(8)
        }
    }

    private lazy var changeButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "更换", fontColor: .x333333)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#979797")
        button.cornerRadius = 10
        button.addTarget(self, action: #selector(changeClick), for: .touchUpInside)
    }
    
    var groupGoodItem = GroupGoodsListModel() {
        didSet{
            if let selectedItem = groupGoodItem.currentSKU {
                bookTitleLabel.attributedText = "已选：\(selectedItem.appShowName)".masString(masString: "已选：", lineSpace: 0, color: .x7A7A7A, font: .xRegular(12))
                typeLabel.text = selectedItem.primaryProperty
                let noChange = groupGoodItem.comboGroupDetails.count <= 1
                changeButton.isHidden = groupGoodItem.comboGroupDetails.count <= 1
                countLabel.text = "x\(groupGoodItem.optionalNum)"
                if noChange && selectedItem.primaryProperty.count == 0 {
                    countLabel.snp.updateConstraints { make in
                        make.top.equalTo(bookTitleLabel.snp.bottom).offset(4)
                    }
                }else{
                    countLabel.snp.updateConstraints { make in
                        make.top.equalTo(bookTitleLabel.snp.bottom).offset(26)
                    }
                }
                noStockLabel.isHidden = !selectedItem.soldOut
                bookImageView.exp_loadImagePath(path: selectedItem.imgUrl, placeholder: R.image.store_goods_pld(), true)
                tagImageView.isHidden = !(groupGoodItem.displaySkuCode == selectedItem.skuCode)
                advanceSaleLabel.isHidden = selectedItem.advanceSale == 0
            }
        }
    }
    
    @objc func changeClick() {
        self.delegate?.actionCell?(cell: self, model: model)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    func layoutUI() {
        addSubviews([bookBackView, bookTitleLabel, typeLabel, countLabel, changeButton, tagImageView, joinImageView, noStockLabel])
        bookBackView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.right.equalTo(-4)
            make.height.equalTo(145)
        }
        
        joinImageView.snp.makeConstraints { make in
            make.left.equalTo(bookBackView.snp.right).offset(7.5)
            make.centerY.equalTo(bookBackView)
            make.size.equalTo(CGSize(width: 9, height: 9))
        }
        
        tagImageView.snp.makeConstraints { make in
            make.right.equalTo(bookBackView).offset(4)
            make.bottom.equalTo(bookBackView).offset(4)
            make.size.equalTo(CGSize(width: 58, height: 24))
        }
        
        bookTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(bookBackView)
            make.top.equalTo(bookBackView.snp.bottom).offset(12)
            make.right.equalToSuperview()
            make.height.equalTo(20)
        }
        
        typeLabel.snp.makeConstraints { make in
            make.left.equalTo(bookBackView)
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(3)
            make.right.equalToSuperview().offset(-44)
            make.height.equalTo(18)
        }
        
        countLabel.snp.makeConstraints { make in
            make.left.equalTo(bookBackView)
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(26)
            make.height.equalTo(16)
        }
        
        noStockLabel.snp.makeConstraints { make in
            make.right.equalTo(-4)
            make.centerY.equalTo(countLabel.snp.centerY)
        }
        
        changeButton.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(2)
            make.size.equalTo(CGSize(width: 40, height: 20))
        }
        changeButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
