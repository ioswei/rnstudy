//
//  SIGoodsDetailSkuCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

protocol SIGoodsDetailSkuCellDelegate: BaseCellDelegate {
    
    /// 选择SKU
    /// - Parameter skuModel: 已选择的SKU
    func selectSku(_ skuModel: SIGoodsDetailSkuModel)
    
    /// 跳转到作者详情
    /// - Parameter model: 作者
    func goToAuthor(_ model: [SIGoodsDetailAuthorModel])
    
    /// 跳转到出版社
    /// - Parameter model: 出版社
    func goToPressInfo(_ model: SIGoodsDetailPressModel)
    
    /// 跳转到赠品列表
    /// - Parameter model: 商品
    func goToGiftInfo(_ model: SIGoodsDetailInfoModel)
}

class SIGoodsDetailSkuCell: SIGoodsDetailBaseCell {
    
    private weak var baseDelegate: SIGoodsDetailSkuCellDelegate? {
        delegate as? SIGoodsDetailSkuCellDelegate
    }
    
    /// 是否显示sku
    private var showSku = true
    
    /// 是否显示作者和出版社等
    private var showInfoView = true
    
    /// 是否显示赠品
    private var showGiftView = true
    
    private var baseModel: SIGoodsDetailInfoModel = SIGoodsDetailInfoModel() {
        didSet {
            showGiftView = baseModel.giftProductInfo != nil
            chooseLabel.text = "已选 \(baseModel.skuInfo.checkedSkuName)"
            showSku = baseModel.skuInfo.count < 2 ? false : true
            
            showSkuImages(baseModel.skuInfo)
            var array: [(String, String, String, Bool)] = []
            let authorNameArray = baseModel.authorList.map({$0.name})
            
            if authorNameArray.count > 0  {
                array.append(("作者", authorNameArray.joined(separator: "，"), "",baseModel.authorList.count > 1))
            }
            if !baseModel.pressInfo.name.isEmpty {
                array.append(("出版社", baseModel.pressInfo.name, "更多出版信息", true))
            }
            showInfoView = array.count > 0
            
            showSkuInfo(array)
            totalLabel.text = "共\(baseModel.skuInfo.count)个规格可选"
            updateWithSpuType()
            updateLayout()
            if let giftProductInfo = baseModel.giftProductInfo {
                giftTitleLabel.text = giftProductInfo.showText
                let width = 24.sfit + SpacingMacro.spacing_xs + 12.sfit + SpacingMacro.spacing_xs * 3 + giftProductInfo.showText.si.widthForComment(font: giftTitleLabel.font)
                giftBgGradientLayer?.removeFromSuperlayer()
                let layer = CAGradientLayer()
                layer.colors = [
                    UIColor(red: 0.988, green: 0.949, blue: 0.949, alpha: 1).cgColor,
                    UIColor(red: 0.988, green: 0.949, blue: 0.949, alpha: 0.16).cgColor
                ]
                layer.locations = [0, 1]
                layer.startPoint = CGPoint(x: 0.25, y: 0.5)
                layer.endPoint = CGPoint(x: 0.75, y: 0.5)
                layer.frame = CGRect(x: 0, y: 0, width: min(width, QWidthScreen - SpacingMacro.spacing_s*4), height: 24.sfit)
                giftBgView.layer.addSublayer(layer)
                giftBgGradientLayer = layer
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailInfoModel {
                baseModel = model
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        containerView.addSubviews([giftView, chooseSkuView, lineBgView, infoView])
        
        chooseSkuView.addSubviews([chooseLabel, chooseTitleLabel, totalLabel, arrowImageView, skuImagesView, skuButton])
        
        giftView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalToSuperview()
        }
        
        chooseSkuView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(giftView.snp.bottom)
        }
        
        chooseTitleLabel.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.width.equalTo(ceil(42.sfit))
        }
        
        chooseLabel.snp.makeConstraints { make in
            make.left.equalTo(chooseTitleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalTo(chooseTitleLabel)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.centerY.equalTo(chooseTitleLabel)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
        }
        
        totalLabel.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left).offset(-SpacingMacro.spacing_xs)
            make.left.greaterThanOrEqualTo(chooseLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalTo(chooseTitleLabel)
        }
        
        skuImagesView.snp.makeConstraints { make in
            make.top.equalTo(chooseTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(chooseLabel)
            make.height.equalTo(ceil(36.sfit))
            make.bottom.equalToSuperview()
        }
        
        skuButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        lineBgView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.top.equalTo(chooseSkuView.snp.bottom)
        }
        
        infoView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(lineView.snp.bottom)
        }
        
        giftView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.baseDelegate?.goToGiftInfo(self.baseModel)
        }).disposed(by: rx.disposeBag)
        
    }
    
    private func updateWithSpuType() {
        skuImagesView.subviews.forEach { view in
            view.snp.updateConstraints { make in
                if spuType == 1 {
                    make.width.equalTo(SIImageType.book.getWidth(36.sfit))
                } else if spuType == 3 {
                    /// 文创
                    make.width.equalTo(SIImageType.cultural.getWidth(36.sfit))
                } else {
                    /// 少儿
                    make.width.equalTo(SIImageType.children.getWidth(36.sfit))
                }
            }
        }
    }
    
    private func updateLayout() {
        chooseSkuView.isHidden = !showSku
        giftView.isHidden = !showGiftView
        lineView.isHidden = (showSku || showGiftView) && showInfoView  ? false : true
        infoView.isHidden = !showInfoView
        
        if !showSku && !showGiftView && !showInfoView {
            // 都不显示
            giftView.snp.removeConstraints()
            chooseSkuView.snp.removeConstraints()
            lineBgView.snp.removeConstraints()
            infoView.snp.removeConstraints()
            showContainer(false)
            contentView.layoutIfNeeded()
            return
        }
        
        showContainer(true)
        
        giftView.snp.remakeConstraints { make in
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalToSuperview()
            if !showGiftView {
                make.height.equalTo(0.0)
            }
        }
        
        chooseSkuView.snp.remakeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(giftView.snp.bottom)
            if !showSku {
                make.height.equalTo(0.0)
            }
        }
        
        lineBgView.snp.remakeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.top.equalTo(chooseSkuView.snp.bottom)
            if lineView.isHidden {
                make.height.equalTo(0.0)
            }
        }
        
        infoView.snp.remakeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(lineBgView.snp.bottom)
            if !showInfoView {
                make.height.equalTo(0.0)
            }
        }
        contentView.layoutIfNeeded()
        containerView.layoutIfNeeded()
    }
    
    private func showContainer(_ show: Bool) {
        if show {
            containerView.snp.remakeConstraints { make in
                make.top.equalToSuperview()
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.bottom.equalTo(-SpacingMacro.spacing_s)
            }
            containerView.isHidden = false
        } else {
            containerView.snp.remakeConstraints { make in
                make.left.right.top.bottom.equalToSuperview()
                make.height.equalTo(0.0)
            }
            containerView.isHidden = true
        }
    }
    
    @objc private func selectSkuAction() {
        self.baseDelegate?.selectSku(baseModel.skuInfo)
    }
    
    /// sku布局
    /// - Parameter skuModel: sku数据
    private func showSkuImages(_ skuModel: SIGoodsDetailSkuModel) {
        let images: [String] = skuModel.imageList
        skuImagesView.removeSubviews()
        if showSku == false {
            chooseSkuView.isHidden = true
            return
        }
        chooseSkuView.isHidden = false
        var lastView: UIImageView?
        images.enumerated().forEach { index, model in
            let imageView = UIImageView()
            imageView.si.loadGoodsImagePath(path: model, type: SIImageType.book)
            imageView.clipsToBounds = true
            imageView.si.boderColor(.color_line_gray_2, boderWidth: 1)
            skuImagesView.addSubview(imageView)
            imageView.snp.makeConstraints { make in
                make.top.bottom.equalToSuperview()
                make.width.equalTo(SIImageType.book.getWidth(36.sfit))
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xs)
                } else {
                    make.left.equalToSuperview()
                }
                if index == images.count - 1 {
                    make.right.equalToSuperview()
                }
            }
            lastView = imageView
        }
    }
    
    /// 显示作者和出版社
    /// - Parameter datas: 标题 显示内容 更多标题 是否显示更多按钮
    private func showSkuInfo(_ datas: [(String, String, String, Bool)]) {
        infoView.removeSubviews()
        var lastView: UIView?
        datas.enumerated().forEach { index, string in
            let itemView = SIGoodsDetailSkuInfoItemView()
            itemView.titleLabel.text = string.0
            itemView.contentLabel.text = string.1
            itemView.showMoreTitle(string.2)
            itemView.showMore = string.3
            if string.0 == "作者" {
                itemView.rx.tap().subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    self.baseDelegate?.goToAuthor(self.baseModel.authorList)
                }).disposed(by: rx.disposeBag)
            } else {
                itemView.rx.tap().subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    self.baseDelegate?.goToPressInfo(self.baseModel.pressInfo)
                }).disposed(by: rx.disposeBag)
            }
            infoView.addSubview(itemView)
            itemView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                if index == datas.count - 1 {
                    make.bottom.equalToSuperview()
                }
                if let lastView = lastView {
                    make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
                }
            }
            lastView = itemView
        }
    }
    
    private lazy var giftView: UIView = {
        let view = UIView()
        view.isHidden = true
        view.cornerRadius = .radius_s
        
        view.addSubviews([giftBgView, iconView, giftTitleLabel, giftArrowView])
        
        iconView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.bottom.equalToSuperview()
            make.size.equalTo(CGSize(width: 32, height: 24).sfit)
        }
        
        giftTitleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_xs)
        }
        
        giftArrowView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.centerY.equalTo(iconView)
            make.left.equalTo(giftTitleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.size.equalTo(CGSize(width: 12.sfit, height:12.sfit))
        }
        
        giftBgView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.bottom.equalToSuperview()
            make.height.equalTo(24.sfit)
            make.right.equalTo(giftArrowView.snp.right).offset(SpacingMacro.spacing_xs)
        }
        return view
    }()
    
    private lazy var giftBgView = UIView().then { view in
        view.cornerRadius = .radius_s
    }
    
    private var giftBgGradientLayer: CAGradientLayer?
    
    private lazy var giftTitleLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "赠品名称"
    }
    
    private lazy var iconView = UIImageView().then { view in
        view.image = R.image.icon_sale_gift()
        view.contentMode = .scaleAspectFill
    }
    
    private lazy var giftArrowView = UIImageView().then { view in
        view.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        view.image = SIKitIcon(.arrow_right).si.imageWithTintColor(color: .color_text_icon_brand_tertiary)
    }
    
    private lazy var chooseSkuView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var chooseTitleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_4, text: "选择")
        return label
    }()
    
    private lazy var chooseLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_2, text: "已选 XXXXXX")
        return label
    }()
    
    private lazy var totalLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_4, text: "共8个规格可选")
        label.textAlignment = .right
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        return label
    }()
    
    private lazy var arrowImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.arrow_right).withTintColor(.color_text_icon_black_4)
        return imageView
    }()
    
    private lazy var skuImagesView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var lineBgView: UIView = {
        let view = UIView()
        view.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(0.5)
        }
        return view
    }()
    
    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_2
        return view
    }()
    
    private lazy var infoView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var skuButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(selectSkuAction), for: .touchUpInside)
        return button
    }()
}

class SIGoodsDetailSkuInfoItemView: UIView {
    var showMore: Bool = true {
        didSet {
            moreLabel.isHidden = !showMore
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([titleLabel, contentLabel, arrowImageView, moreLabel])
        
        titleLabel.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(ceil(42.sfit))
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalTo(titleLabel)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalTo(titleLabel)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
        }
        
        moreLabel.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left).offset(-SpacingMacro.spacing_xs)
            make.centerY.equalTo(titleLabel)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    fileprivate func showMoreTitle(_ text: String) {
        moreLabel.text = text
        if text.isEmpty {
            contentLabel.snp.remakeConstraints { make in
                make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
                make.centerY.equalTo(titleLabel)
                make.right.equalTo(arrowImageView.snp.left).offset(-SpacingMacro.spacing_xs)
            }
        } else {
            contentLabel.snp.remakeConstraints { make in
                make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
                make.centerY.equalTo(titleLabel)
                make.right.equalTo(moreLabel.snp.left).offset(-SpacingMacro.spacing_xs)
            }
        }
    }
    
    fileprivate lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_4, text: "作者")
        return label
    }()
    
    fileprivate lazy var contentLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_2, text: "中信出版社")
        label.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
        return label
    }()
    
    private lazy var moreLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_4, text: "更多出版信息")
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return label
    }()
    
    private lazy var arrowImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.arrow_right).withTintColor(.color_text_icon_black_4)
        return imageView
    }()
}
