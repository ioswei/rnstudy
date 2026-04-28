//
//  MyAfterGoodsInfoCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift

import Then
import RxCocoa


class MyAfterGoodsInfoCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var viewModel = QSaleAfterVModel()
    
    // MARK: - lazy properties
    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.text = "我是这本书的名字我有一点我是这本书的名字我有一点"
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2
        return view
    }()
    
    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = "[英]柯律格（Craig Clunas）"
        return view
    }()
    
    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = "中国出版社"
        return view
    }()
    
    lazy var priceLabel: SISLabel = {
        let view = SISLabel()
        view.font = .sBold14
        view.textColor = .xC50000
        view.numberOfLines  = 1
        view.verticalAlignment = .VerticalAlignmentBottom
        return view
    }()
    //赠品划线价
    lazy var tagPriceLabel: SISLabel = {
        let view = SISLabel()
        view.font = .sBold10
        view.textColor = .xBlack(0.20)
        view.verticalAlignment = .VerticalAlignmentBottom
        view.isHidden = true
        return view
    }()
    
    lazy var skuButton = UIButton.skuButton()
    
    lazy var tipsLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0")
        view.isHidden = true
        return view
    }()
    
    var isLastCell: Bool = false {
        didSet {
            //            self.tipsLineView.isHidden = !isLastCell
            self.tipsLineView.snp.remakeConstraints { (make) in
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(0.5)
                make.bottom.equalToSuperview()
            }
        }
    }
    
    lazy var countViewTitleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = "申请数量 "
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        return view
    }()
    
    lazy var buyCountLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.text = "购买数量: 0"
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.backgroundColor = .clear
        view.textAlignment = .center
        return view
    }()
    
    lazy var afterSaleCountLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.text = "已售后数量: 0"
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.backgroundColor = .clear
        view.textAlignment = .center
        return view
    }()
    
    lazy var applyCountLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.text = "可申请数量: 0"
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.backgroundColor = .clear
        view.textAlignment = .center
        return view
    }()
    
    lazy var countView: QCountView = {
        let view = QCountView.init()
        view.customToastMessage = false
        return view
    }()
    
    
    lazy var countBgView = UIView().then { view in
        view.layer.borderColor = UIColor.xE5E5E5.cgColor
        view.layer.borderWidth = 0.5
        view.si.viewRadius(2)
        
        let leftLineView = UIView()
        leftLineView.backgroundColor = .xE5E5E5
        view.addSubview(leftLineView)
        leftLineView.snp.makeConstraints { make in
            make.top.equalTo(4)
            make.left.equalTo((QWidthScreen-32)/3)
            make.height.equalTo(20)
            make.width.equalTo(0.5)
        }
        
        let middelLineView = UIView()
        middelLineView.backgroundColor = .xE5E5E5
        view.addSubview(middelLineView)
        middelLineView.snp.makeConstraints { make in
            make.top.equalTo(4)
            make.left.equalTo((QWidthScreen-32)/3*2)
            make.height.equalTo(20)
            make.width.equalTo(0.5)
        }
    }
    
    var goodsModel: MyOrderGoodsModel? {
        didSet {
            updateGoodsModel()
        }
    }
    
    var giftModel: QAfterGiftsModel? {
        didSet {
            updateGiftModel()
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    func bind()  {
        countView.countObject.debounce(RxTimeInterval.milliseconds(100), scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            QMainWindow?.endEditing(true)
            let amount = self.viewModel.userSaleAfterAmountRelay.value
            if amount != count{
                self.viewModel.userSaleAfterAmountRelay.accept(count)
            }
            
        }).disposed(by: self.disposeBag)
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        bind()
        
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(self.iconView)
        self.iconView.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.size.equalTo(CGSize(width: 80, height: 121))
            maker.top.equalToSuperview().offset(12)
        }
        
        self.contentView.addSubview(tipsLineView)
        self.tipsLineView.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.iconView.snp.top)
            maker.left.equalTo(self.iconView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-16)
        }
        
        self.contentView.addSubview(self.skuButton)
        self.skuButton.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
            maker.left.equalTo(self.titleLabel.snp.left)
            maker.height.equalTo(22)
            maker.width.equalTo(16)
        }
        
        self.contentView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.contentView.addSubview(self.publisherLabel)
        self.publisherLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(2)
        }
        
        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.setContentHuggingPriority(.required, for: .horizontal)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.publisherLabel.snp.left)
            maker.bottom.equalTo(self.iconView.snp.bottom)
        }
        
        self.contentView.addSubview(self.tagPriceLabel)
        self.tagPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(priceLabel.snp.right).offset(2)
            maker.centerY.equalTo(priceLabel)
        }
        self.contentView.addSubview(self.countViewTitleLabel)
        self.contentView.addSubview(self.countView)
        self.countView.snp.makeConstraints { make in
            make.width.equalTo(72)
            make.height.equalTo(24)
            make.right.equalTo(-16)
            make.bottom.equalTo(iconView.snp.bottom).offset(1)
        }
        self.countViewTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(countView.snp.left).offset(-8)
            make.width.equalTo(80)
            make.centerY.equalTo(countView)
        }
        
        self.contentView.addSubview(self.countBgView)
        self.countBgView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(28)
            make.top.equalTo(iconView.snp.bottom).offset(12)
            make.bottom.equalTo(-12)
        }
        self.countBgView.addSubviews([buyCountLabel, afterSaleCountLabel, applyCountLabel])
        
        self.buyCountLabel.snp.makeConstraints { make in
            make.left.equalTo(0)
            make.centerY.equalToSuperview()
            make.width.equalTo((QWidthScreen-32)/3)
        }
        self.afterSaleCountLabel.snp.makeConstraints { make in
            make.left.equalTo(buyCountLabel.snp.right)
            make.centerY.width.equalTo(buyCountLabel)
        }
        self.applyCountLabel.snp.makeConstraints { make in
            make.left.equalTo(afterSaleCountLabel.snp.right)
            make.centerY.width.equalTo(buyCountLabel)
        }
    }
    
    @MainActor
    func updateGoodsModel() {
        guard goodsModel != nil else { return }
        let skuWidth = (goodsModel?.skuAttribute ?? "").si.widthForComment(font: .xLight(12))
        self.publisherLabel.isHidden = false
        self.authorLabel.isHidden = false
        self.publisherLabel.text = goodsModel?.publisher ?? ""
        let authors = AuthorModel.filterAuthors(at: goodsModel?.authorAdapter)
        self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
        
        if goodsModel?.gifts == 1 {// 是否为赠品 1=是、0=否 ,
            self.tagPriceLabel.isHidden = false
            let priceText = "¥ 0.00"
            let attr = NSMutableAttributedString(string: priceText)
            attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attr
            self.tagPriceLabel.attributedText = self.goodsTagPrice("\(goodsModel?.price ?? 0.00)")
            
            
            self.iconView.exp_loadImagePath(path: goodsModel?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = !((goodsModel?.skuAttribute ?? "").isEmpty) ? 1 : 2
            
            DispatchQueue.main.async {
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.publisherLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            }
        } else {
            self.tagPriceLabel.isHidden = true
            let priceText = "¥ \(String(format: "%.2f", (goodsModel?.originalPrice)!))"
            let attr = NSMutableAttributedString(string: priceText)
            attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attr
            self.iconView.exp_loadImagePath(path: goodsModel?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = !((goodsModel?.skuAttribute ?? "").isEmpty) ? 1 : 2
            
            DispatchQueue.main.async {
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            }
        }
        
        self.skuButton.setTitle(goodsModel?.skuAttribute, for: .normal)
        self.skuButton.isHidden = (goodsModel?.skuAttribute ?? "").isEmpty
        
        self.titleLabel.text = goodsModel?.appShowName
        self.isLastCell = goodsModel?.isLastCell ?? false
        
        // 购买数量 已购买数量 可申请数量 申请数量加减控件
        self.buyCountLabel.text = "购买数量: \(goodsModel?.amount ?? 0)"
        
        let maxNumber = goodsModel!.deliverAvailableAfterSaleAmount
        self.countView.maxNumber = (maxNumber > 0 ? maxNumber : 0)
        self.countView.number = ((self.countView.maxNumber != 0) ? self.viewModel.userSaleAfterAmountRelay.value : 0)
        self.applyCountLabel.text = "可申请数量: \(self.countView.maxNumber)"
        self.afterSaleCountLabel.text = "已售后数量: \(goodsModel!.afterSaleAmount)"
        
        let buyCountattr = NSMutableAttributedString(string: self.buyCountLabel.text!)
        buyCountattr.addAttribute(.foregroundColor, value: UIColor(hex: 0xc1c1c1)!, range: NSRange.init(location: 0, length: 5))
        self.buyCountLabel.attributedText = buyCountattr
        
        let applyCountattr = NSMutableAttributedString(string: self.applyCountLabel.text!)
        applyCountattr.addAttribute(.foregroundColor, value: UIColor(hex: 0xc1c1c1)!, range: NSRange.init(location: 0, length: 6))
        self.applyCountLabel.attributedText = applyCountattr
        
        let afterSaleCountattr = NSMutableAttributedString(string: self.afterSaleCountLabel.text!)
        afterSaleCountattr.addAttribute(.foregroundColor, value: UIColor(hex: 0xc1c1c1)!, range: NSRange.init(location: 0, length: 6))
        self.afterSaleCountLabel.attributedText = afterSaleCountattr
        
        if goodsModel?.skuType == 3 {
            DispatchQueue.main.async {
                self.iconView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 80))
                }
            }
            self.publisherLabel.isHidden = true
            self.authorLabel.isHidden = true
        } else {
            DispatchQueue.main.async {
                self.iconView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 121))
                }
            }
        }
    }
    
    @MainActor
    func updateGiftModel() {
        let model = self.giftModel?.orderDetailV2DTO
        let skuWidth = (goodsModel?.skuAttribute ?? "").si.widthForComment(font: .xLight(12))
        if model?.skuType == 1 || model?.skuType == 4{
            self.publisherLabel.isHidden = false
            self.authorLabel.isHidden = false
            self.publisherLabel.text = model?.publisher ?? ""
            let authors = AuthorModel.filterAuthors(at: goodsModel?.authorAdapter)
            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            self.iconView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = !(goodsModel?.skuAttribute ?? "").isEmpty ? 1 : 2
            
            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.publisherLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
        } else {
            self.publisherLabel.isHidden = true
            self.authorLabel.isHidden = true
            self.iconView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = 2
            
            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
        }
        self.skuButton.setTitle(model?.skuAttribute, for: .normal)
        self.skuButton.isHidden = (goodsModel?.skuAttribute ?? "").isEmpty
        self.tagPriceLabel.isHidden = false
        
        self.titleLabel.text = model?.appShowName
        self.iconView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
        self.isLastCell = model?.isLastCell ?? false
        let priceText = "¥ 0.00"
        let attr = NSMutableAttributedString(string: priceText)
        attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
        self.priceLabel.attributedText = attr
        self.tagPriceLabel.attributedText = self.goodsTagPrice("\(model?.price ?? 0.00)")
    }
    
    func goodsTagPrice(_ price: String?) -> NSMutableAttributedString? {
        guard var text = price else { return nil }
        text = "¥ " + text
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }
    
}
