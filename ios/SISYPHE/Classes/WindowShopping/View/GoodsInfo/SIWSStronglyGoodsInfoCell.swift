//
//  SIWSStronglyGoodsInfoCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import Kingfisher
import UIKit

protocol SIWSStronglyGoodsInfoCelllDelegate: BaseCellDelegate {
    
    /// 跳转到线上商城
    /// - Parameter model: 商品信息
    func goToOnlineMall(_ model: SIWSGoodsInfoModel)
    
    /// 查看店内位置
    /// - Parameter model: 商品信息
    func viewInStoreLocation(_ model: SIWSGoodsInfoModel)
    
    /// 跳转到榜单
    /// - Parameter model: 商品信息
    func goToRank(_ model: SIWSGoodsInfoModel)
}

class SIWSStronglyGoodsInfoCell: BaseCell {
    
    weak var baseDelegate: SIWSStronglyGoodsInfoCelllDelegate? {
        delegate as? SIWSStronglyGoodsInfoCelllDelegate
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIWSGoodsInfoModel {
                bookImageView.si.loadImagePath(path: model.appImageUrl, type: model.spuType == 3 ? .cultural : .book)
                nameLabel.text = model.title
                authorLabel.text = model.author.isEmpty ? model.pressName : "\(model.author) | \(model.pressName)"
                positionTitleLabel.text = "店内位置：\(model.storeLocation)"
                outStockLabel.isHidden = model.showStatus == nil
                if let showStatus = model.showStatus {
                    outStockLabel.text = showStatus == .NOT_FOR_SALE ? "不可销售" : "暂无库存"
                }
                if model.storeLocation.isEmpty {
                    positionView.isHidden = true
                    positionView.snp.removeConstraints()
                    bookImageView.snp.remakeConstraints { make in
                        make.top.equalTo(SpacingMacro.spacing_s + NavBarHeight)
                        make.left.equalTo(SpacingMacro.spacing_s)
                        make.width.equalTo(100.sfit)
                        make.height.equalTo(SIImageType.book.getHeight(100.sfit))
                        make.bottom.equalToSuperview()
                    }
                } else {
                    positionView.isHidden = false
                    positionView.snp.remakeConstraints { make in
                        make.top.equalTo(bookImageView.snp.bottom).offset(SpacingMacro.spacing_s)
                        make.left.equalTo(SpacingMacro.spacing_s)
                        make.right.equalTo(-SpacingMacro.spacing_s)
                        make.height.equalTo(40.sfit)
                        make.bottom.equalToSuperview()
                    }
                    bookImageView.snp.remakeConstraints { make in
                        make.top.equalTo(SpacingMacro.spacing_s + NavBarHeight)
                        make.left.equalTo(SpacingMacro.spacing_s)
                        make.width.equalTo(100.sfit)
                        make.height.equalTo(SIImageType.book.getHeight(100.sfit))
                    }
                }
                rankView.isHidden = model.label.labelType == nil || model.label.labelType != .RANK
                desLabel.isHidden = model.label.labelType == nil || model.label.labelType == .RANK
                rankLabel.text = model.label.label
                desLabel.text = model.label.label
                updateWith(spuType: model.spuType)
                if QData.isFindNewProdctDetailbackColor(url: model.appImageUrl) {
                    updateBackgoundColors(color: .adapterColor(QData.fetchNewProdctDetailbackColor(url: model.appImageUrl)))
                } else {
                    if let url = URL(string: model.appImageUrl) {
                        KingfisherManager.shared.retrieveImage(with: url) { [weak self] result in
                            guard let self = self else { return }
                            switch result {
                            case let .success(imageResult):
                                let color = QTools.newBookDetailGetTintColor(image: imageResult.image)
                                QData.insertNewProdctDetailbackColor(url: model.appImageUrl, adapterColor: color)
                                self.updateBackgoundColors(color: .adapterColor(color))
                            default:
                                break
                            }
                        }
                    } else {
                        updateBackgoundColors(color: .adapterColor("#FAFAFA"))
                    }
                }
                priceLabel.attributedText = formatPrice(model.salePrice)
            }
        }
    }
    
    /// 背景底纹背景图片
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.image = UIImage(named: "ws_goodsInfo_top_bg")
        return view
    }()
    
    private lazy var bookImageView: UIImageView = {
        let view = UIImageView()
        view.backgroundColor = .white
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
        return view
    }()
    
    private lazy var outStockLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_white_1
        label.text = "暂无库存"
        label.backgroundColor = .black.withAlphaComponent(0.5)
        label.textAlignment = .center
        return label
    }()
    
    private lazy var nameLabel: SILabel = {
        let label = SILabel()
        label.numberOfLines = 2
        label.font = .font_title_serif_02_600()
        label.textColor = .color_text_icon_black_1
        label.text = "名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称"
        return label
    }()
    
    private lazy var authorLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = "作者"
        return label
    }()
    
    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_2
        label.text = "简介"
        label.isHidden = true
        return label
    }()
    
    private lazy var rankView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_brand_secondary_2
        view.cornerRadius = .radius_s
        view.addSubviews([rankImageView,
                          rankLabel,
                          chevronRightImageView])
        rankImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
        rankLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(rankImageView.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        chevronRightImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(rankLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
        return view
    }()
    
    private lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_brand_secondary)
        return view
    }()
    
    private lazy var rankImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_rank")
        return view
    }()
    
    private lazy var rankLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_secondary
        label.text = "文学畅销榜第60名"
        return label
    }()
    
    private lazy var priceLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_04_600(), textColor: .color_text_icon_brand_tertiary, text: "￥0.0000000000")
        return label
    }()
    
    private lazy var priceMarkLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_05_400(), textColor: .color_text_icon_brand_tertiary, text: "￥")
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return label
    }()
    
    private lazy var positionView: UIView = {
        let positionView = UIView()
        positionView.cornerRadius = .radius_s
        positionView.layer.borderColor = UIColor.adapterColor("#68A37D").cgColor
        positionView.layer.borderWidth = 1
        positionView.addSubviews([positionIconImageView,
                                  positionTitleLabel,
                                  positionButton])
        
        positionIconImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.centerY.equalToSuperview()
        }
        positionTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(positionIconImageView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
        }
        positionButton.snp.makeConstraints { make in
            make.left.equalTo(positionTitleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 72, height: 24).sfit)
        }
        positionView.setContentHuggingPriority(.defaultLow, for: .horizontal)
        positionView.cornerRadius = .radius_s
        return positionView
    }()
    
    private lazy var positionIconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.local_circular).si.imageWithTintColor(color: .color_text_icon_brand_primary)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    private lazy var positionTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_brand_primary
        label.text = "店内位置：重磅活动.X.001重磅活动.X.001重磅活动.X.001重磅活动.X.001"
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    private lazy var positionArrowImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    private lazy var positionButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .S, block: true)
        button.setTitle("查看位置", .normal, .center)
        button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        return button
    }()
    
    private lazy var viewOnlineButton: SIButton = {
        let button = SIButton(type: .text, size: .S, customSpacing: SpacingMacro.spacing_xxs)
        button.append("去线上商城查看商品", UIColor.color_text_icon_black_3, .normal)
        button.append(UIImage.kitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_3), .normal)
        button.addTarget(self, action: #selector(viewOnlineAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        return button
    }()
    
    private lazy var gradientLayer = CAGradientLayer().then { (layer) in
        layer.startPoint = CGPoint(x: 0.5, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 1)
        layer.locations = [0, 1]
    }
    
//    private lazy var bottomGradientLayer = CAGradientLayer().then { (layer) in
//        layer.startPoint = CGPoint(x: 0.5, y: 0)
//        layer.endPoint = CGPoint(x: 0.5, y: 1)
//        layer.locations = [0, 0.75]
//    }
    
    private lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.layer.addSublayer(gradientLayer)
        contentView.addSubview(bgImageView)
//        contentView.layer.addSublayer(bottomGradientLayer)
        
        contentView.addSubviews([bookImageView,
                                 outStockLabel,
                                 nameLabel,
                                 authorLabel,
                                 rankView,
                                 desLabel,
                                 priceMarkLabel,
                                 priceLabel,
                                 positionView,
                                 viewOnlineButton])
        
        bgImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(bookImageView.snp.bottom)
        }
        
        outStockLabel.snp.makeConstraints { make in
            make.bottom.equalTo(bookImageView.snp.bottom)
            make.left.right.equalTo(bookImageView)
            make.height.equalTo(28.sfit)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s + NavBarHeight)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.width.equalTo(100.sfit)
            make.height.equalTo(SIImageType.book.getHeight(100.sfit))
        }
        
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.top)
            make.left.equalTo(bookImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        rankView.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.height.equalTo(22.sfit)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_s)
        }
        
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        priceMarkLabel.snp.makeConstraints { make in
            make.bottom.equalTo(priceLabel.snp.bottom)
            make.left.equalTo(nameLabel.snp.left)
        }
        
        priceLabel.snp.makeConstraints { make in
            make.bottom.equalTo(bookImageView.snp.bottom)
            make.left.equalTo(priceMarkLabel.snp.right)
        }
        
        viewOnlineButton.snp.makeConstraints { make in
            make.left.greaterThanOrEqualTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(bookImageView.snp.bottom)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        positionView.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(40.sfit)
            make.bottom.equalToSuperview()
        }
        rankView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            guard let model = model as? SIWSGoodsInfoModel else { return }
            self.baseDelegate?.goToRank(model)
        }).disposed(by: rx.disposeBag)
        
        bookImageView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, let model = model as? SIWSGoodsInfoModel else { return }
            let photoVC = PhotoBrowserController(index: 0, picURLs: [model.appImageUrl], type: .single)
            photoVC.modalPresentationStyle = .custom
            photoVC.transitioningDelegate = photoBrowserAnimator
            photoVC.placeholderImage = model.spuType == 3 ? SIImageType.cultural.placeholderImage : SIImageType.book.placeholderImage
            self.si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
        }).disposed(by: rx.disposeBag)
    }
    
    @objc private func positionAction() {
        guard let model = model as? SIWSGoodsInfoModel else { return }
        self.baseDelegate?.viewInStoreLocation(model)
    }
    
    @objc private func viewOnlineAction() {
        guard let model = model as? SIWSGoodsInfoModel else { return }
        self.baseDelegate?.goToOnlineMall(model)
    }
    
    private func updateBackgoundColors(color: UIColor) {
        //        self.gradientLayer.colors = [color.cgColor, color.cgColor]
        //        self.bottomGradientLayer.colors = [UIColor.clear.cgColor, UIColor.color_background_gray_1.cgColor]
        self.gradientLayer.colors = [color.cgColor, UIColor.color_background_gray_1.cgColor]
        self.setNeedsLayout()
    }
    
    private func updateWith(spuType: Int) {
        guard let model = model as? SIWSGoodsInfoModel else { return }
        var lastView: UIView
        if spuType == 3 || (model.pressName.isEmpty && model.author.isEmpty) {
            authorLabel.isHidden = true
            lastView = nameLabel
        } else {
            authorLabel.isHidden = false
            lastView = authorLabel
        }
        if spuType == 3 {
            /// 文创
            bookImageView.snp.updateConstraints { make in
                make.height.equalTo(SIImageType.cultural.getHeight(100.sfit))
            }
            bookImageView.si.boderColor(.clear, boderWidth: 0)
            bookImageView.layer.cornerRadius = .radius_s
            self.gradientLayer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: SIImageType.cultural.getHeight(100.sfit) + NavBarHeight + SpacingMacro.spacing_s)
//            self.bottomGradientLayer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: SIImageType.cultural.getHeight(100.sfit) + NavBarHeight + SpacingMacro.spacing_s)
        } else {
            bookImageView.snp.updateConstraints { make in
                make.height.equalTo(SIImageType.book.getHeight(100.sfit))
            }
            bookImageView.si.boderColor(.color_line_gray_2, boderWidth: 1)
            bookImageView.layer.cornerRadius = 0
            self.gradientLayer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: SIImageType.book.getHeight(100.sfit) + NavBarHeight + SpacingMacro.spacing_s)
//            self.bottomGradientLayer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: SIImageType.book.getHeight(100.sfit) + NavBarHeight + SpacingMacro.spacing_s)
        }
        rankView.snp.remakeConstraints { make in
            make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.height.equalTo(22.sfit)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_s)
        }
        desLabel.snp.remakeConstraints { make in
            make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalToSuperview()
        }
    }
    
    private func formatPrice(_ price: String) -> NSAttributedString {
        let attributed = NSMutableAttributedString(string: price)
        // 查找小数点位置
        if let dotRange = price.range(of: ".") {
            let integerPartRange = NSRange(price.startIndex..<dotRange.lowerBound, in: price)
            let decimalPartRange = NSRange(dotRange.lowerBound..<price.endIndex, in: price)
            
            // 整数部分
            attributed.addAttribute(.font, value: UIFont.font_price_04_600(), range: integerPartRange)
            
            // 小数部分
            attributed.addAttribute(.font, value: UIFont.font_price_05_600(), range: decimalPartRange)
        } else {
            // 没有小数点，就整体
            attributed.addAttribute(.font, value: UIFont.font_price_04_600(), range: NSRange(location: 0, length: price.count))
        }
        return attributed
    }
    
}
