//
//  VideoDetailRelatedGoodsCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit


class VideoDetailRelatedGoodsCell: UITableViewCell {
    
    static let cellHeight = 161
    
    var disposeBag = DisposeBag()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
    
        contentView.clipsToBounds = false
        self.clipsToBounds = false
        
        contentView.addSubview(bgView)
        bgView.addSubview(bookIcon)
        bgView.addSubview(titleLabel)
        bgView.addSubview(nameLabel)
        bgView.addSubview(publishLabel)
        bgView.addSubview(activityDisplayLableView)
        bgView.addSubview(moneyLabel)
        bgView.addSubview(stateLabel)
        bgView.addSubview(cartButton)
        bookIcon.addSubview(advanceBuyLabel)
    }
    
    func configData(model: ArticleGoodsModel) {
        titleLabel.text = model.appShowName
        self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        self.cartButton.setImage(ImageFromViewManager.instance.cartMediumGreen, for: .normal)
        self.cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        self.stateLabel.isHidden = true
        self.cartButton.isHidden = false
        
        if model.ifExpired {
            self.stateLabel.isHidden = false
            self.cartButton.isHidden = true
            self.stateLabel.text = "已下架"
        } else {
            self.stateLabel.text = "缺货"
            if model.stockAmount <= 0 || model.ifSoldOut {
                self.stateLabel.isHidden = false
                self.cartButton.isHidden = true
            } else {
                if model.spuAdvanceSale == 0 && model.onSaleStatus != 0 {
                    self.stateLabel.isHidden = true
                    self.cartButton.isHidden = false
                } else {
                    self.stateLabel.isHidden = true
//                    self.cartButton.isHidden = true
                    self.cartButton.isHidden = false
                }
            }
        }
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.bookIcon.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            self.publishLabel.text = model.pressName
            self.nameLabel.text = model.authorDisplayText

            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.moneyLabel.attributedText = attributedPrice
   
            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.nameLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.publishLabel.snp.bottom).offset(4)
            }
            bookIcon.snp.updateConstraints { make in
                make.height.equalTo(121)
            }
        } else {
            bookIcon.snp.updateConstraints { make in
                make.height.equalTo(80)
            }
            // 非书商品
            self.publishLabel.text = ""
            self.nameLabel.text = ""
            self.bookIcon.exp_loadImagePath(path: model.appImgUrl)
            if model.minSalePrice < model.maxSalePrice {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.moneyLabel.attributedText = attributedPrice
            } else {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.minSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.moneyLabel.attributedText = attributedPrice
            }

            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.nameLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            }
        }

        self.activityDisplayLableView.models = model.goodsActivityDTOS
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
//        bgView.snp.makeConstraints { make in
//            make.center.equalToSuperview()
//            make.left.equalToSuperview().offset(16)
//            make.top.equalToSuperview().offset(8)
//        }
        
        bgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview()
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-12)
        }
        
        bookIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
            make.width.equalTo(80)
            make.height.equalTo(121)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIcon.snp.right).offset(12)
            make.right.equalToSuperview().offset(-12)
            make.top.equalTo(bookIcon.snp.top).offset(-1)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(titleLabel.snp.bottom).offset(5)
        }
        
        publishLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(nameLabel.snp.bottom).offset(3)
        }
        
        activityDisplayLableView.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.height.equalTo(14)
            make.top.equalTo(publishLabel.snp.bottom).offset(6)
        }
        
        moneyLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.left)
            make.bottom.equalTo(bookIcon.snp.bottom)
        }
     
        cartButton.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview().offset(-9)
            maker.right.equalToSuperview().offset(-10)
        }

        stateLabel.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 48, height: 24))
            maker.trailing.equalToSuperview().offset(-12)
            maker.bottom.equalTo(bookIcon.snp.bottom)
        }
    }
    
    //MARK: 控件
    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F7F7F7")
        view.cornerRadius = 8.0
        return view
    }()
    
    
    lazy var bookIcon = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
    }
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(14)
        label.textColor = .black
        label.text = "寂寞猎人"
        label.numberOfLines = 0
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let nameLabel: UILabel = {
        let label = UILabel()
        label.font = .sRegular(12)
        label.textColor = .lightGray
        label.text = "[英]李俊杰"
        return label
    }()
    
    private let publishLabel: UILabel = {
        let label = UILabel()
        label.font = .sRegular(12)
        label.textColor = .lightGray
        label.text = "江西凤凰文艺出版社"
        return label
    }()
    
    private let moneyLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(14)
        label.textColor = .adapterColor("#C50000")
        label.text = "68.50"
        return label
    }()
    
    private let stateLabel = UILabel().then { label in
        label.backgroundColor = .xDFDFDF
        label.font = .sBold12
        label.textColor = .white
        label.textAlignment = .center
        label.si.viewRadius(2)
        label.text = "缺货"
        label.isHidden = true
    }
    
    // 营销标签
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
    }
    
    // 购物车按钮
    lazy var cartButton = QButton()

    // 左上角预售标签
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
