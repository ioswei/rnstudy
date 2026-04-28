//
//  SIWSBaseListView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

enum SIWSBaseListViewPostionType {
    case black
    case green
}

protocol SIWSBaseListViewDelegate: AnyObject {
    func goodsCollection(_ model: SIWSGoodsListModel, _ stationCode: String)
}

class SIWSBaseListView: UIView {
    
    var showWidth: CGFloat = QWidthScreen - SpacingMacro.spacing_s * 4.0
    private let postionMinWidth = 12.sfit * 2.0 + SpacingMacro.spacing_xxs * 4.0 + 10.sfit
    
    public weak var delegate: SIWSBaseListViewDelegate?

    var model: (goodsModel: SIWSGoodsListModel, stationCode: String) = (SIWSGoodsListModel(), "") {
        didSet {
            let goodsModel = model.goodsModel
            updateCollect(collected: goodsModel.collected)
            nameLabel.text = goodsModel.title
            bookImageView.si.loadImagePath(path: goodsModel.appImageUrl, type: goodsModel.spuType == 3 ? .cultural : .book)
            authorLabel.text = goodsModel.author.isEmpty ? goodsModel.pressName : "\(goodsModel.author) | \(goodsModel.pressName)"
            desLabel.text = goodsModel.label
            rankLabel.text = goodsModel.label
            
            if let labelType = goodsModel.labelType {
                rankLabel.isHidden = labelType != .RANK
                desLabel.isHidden = labelType == .RANK
            } else {
                rankLabel.isHidden = true
                desLabel.isHidden = true
            }
            positionTitleLabel.text = "店内位置：\(goodsModel.storeLocation.isEmpty ? "请咨询店员" : goodsModel.storeLocation)"
            priceLabel.attributedText = formatPrice(goodsModel.salePrice)
            updateWith(spuType: goodsModel.spuType)
            layoutIfNeeded()
//            let showMaxWidth = max(postionMinWidth, showWidth - calculateOtherWidth())
//            let width = min(showMaxWidth, calculatePosionViewWidth())
            let width = showWidth - 80.sfit - SpacingMacro.spacing_s
            positionGradientView.width = width
            let gradientLayer = CAGradientLayer()
            gradientLayer.frame = CGRect(x: 0, y: 0, width: width, height: 26.sfit)
            gradientLayer.colors = [
                       UIColor(red: 0.804, green: 0.878, blue: 0.831, alpha: 0).cgColor,
                       UIColor(red: 0.804, green: 0.878, blue: 0.831, alpha: 1).cgColor
                   ]
            gradientLayer.locations = [0, 1]
            gradientLayer.startPoint = CGPoint(x: 0.25, y: 0.5)
            gradientLayer.endPoint = CGPoint(x: 0.75, y: 0.5)
            positionGradientLayer?.removeFromSuperlayer()
            positionGradientView.layer.addSublayer(gradientLayer)
            if postionType == .green {
                gradientLayer.colors = [
                                        UIColor(red: 0.804, green: 0.878, blue: 0.831, alpha: 0).cgColor,
                                        UIColor(red: 0.804, green: 0.878, blue: 0.831, alpha: 1).cgColor
                                    ]
            } else {
                gradientLayer.colors = [
                    UIColor.adapterColor("#F7F7F7").withAlphaComponent(0).cgColor,
                    UIColor.color_background_gray_1.cgColor
                                    ]
            }
            positionGradientLayer = gradientLayer
        }
    }
    
    /// 店内位置颜色
    var postionType: SIWSBaseListViewPostionType = .green {
        didSet {
            if oldValue == postionType {
                return
            }
            if postionType == .green {
                positionIconImageView.image = UIImage.kitIcon(.local_circular).si.imageWithTintColor(color: .color_text_icon_brand_primary)
                positionTitleLabel.textColor = .color_text_icon_brand_primary
                positionArrowImageView.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
            } else {
                positionIconImageView.image = UIImage.kitIcon(.local_circular).si.imageWithTintColor(color: .color_text_icon_black_2)
                positionTitleLabel.textColor = .color_text_icon_black_2
                positionArrowImageView.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
            }
        }
    }
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    lazy var nameLabel: SILabel = {
        let label = SILabel()
        label.numberOfLines = 1
        label.font = .font_title_serif_04_600()
        label.textColor = .color_text_icon_black_1
        label.text = "名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称"
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var authorLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = "作者"
        return label
    }()
    
    lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_2
        label.text = "简介"
        label.isHidden = true
        return label
    }()
    
    lazy var rankLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_secondary
        label.text = "文学畅销榜第60名"
        return label
    }()
    
    lazy var priceLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_04_600(), textColor: .color_text_icon_brand_tertiary, text: "￥0.0000000000")
        return label
    }()
    
    lazy var priceMarkLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_05_400(), textColor: .color_text_icon_brand_tertiary, text: "￥")
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return label
    }()
    
    lazy var positionView: UIView = {
        let positionView = UIView()
        positionView.addSubviews([positionGradientView,
                                  positionIconImageView,
                                  positionTitleLabel,
                                  positionArrowImageView,
                                  positionButton])
        positionGradientView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        positionIconImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.centerY.equalToSuperview()
        }
        positionTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(positionIconImageView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
        }
        positionArrowImageView.snp.makeConstraints { make in
            make.left.greaterThanOrEqualTo(positionTitleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalTo(-SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.centerY.equalToSuperview()
        }
        positionButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        positionView.setContentHuggingPriority(.defaultLow, for: .horizontal)
        positionView.cornerRadius = .radius_s
        return positionView
    }()
    
    lazy var positionGradientView: UIView = {
        let view = UIView()
        return view
    }()
    
    private var positionGradientLayer: CAGradientLayer?
    
    lazy var positionIconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.local_circular).si.imageWithTintColor(color: .color_text_icon_brand_primary)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    lazy var positionTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_primary
        label.text = "店内位置：重磅活动.X.001重磅活动.X.001重磅活动.X.001重磅活动.X.001"
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var positionArrowImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    lazy var positionButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        return button
    }()
    
    lazy var collectButton: UIButton = {
        let button = UIButton()
        button.setImage(UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_2), for: .normal)
        button.setImage(UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_2), for: .highlighted)
        button.setImage(UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_2), for: .selected)
        button.addTarget(self, action: #selector(collectAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        return button
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        // 在布局完成后更新渐变层的大小
//         positionGradientLayer.frame = positionGradientView.bounds
    }
    
    private func viewLayout() {
        
        addSubviews([bookImageView,
                     nameLabel,
                     authorLabel,
                     rankLabel,
                     desLabel,
                     priceMarkLabel,
                     priceLabel,
                     collectButton,
                     positionView,])
        
        bookImageView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.width.equalTo(80.sfit)
            make.height.equalTo(SIImageType.book.getHeight(80.sfit))
//            make.bottom.equalToSuperview()
        }
        
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.top)
            make.left.equalTo(bookImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.lessThanOrEqualTo(collectButton.snp.left).offset(-SpacingMacro.spacing_xs)
        }
        
        collectButton.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview()
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
            make.top.equalTo(bookImageView.snp.top)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalToSuperview()
        }
        
        rankLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.lessThanOrEqualTo(0)
        }
        
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalToSuperview()
        }
        
        priceMarkLabel.snp.makeConstraints { make in
            make.bottom.equalTo(priceLabel.snp.bottom)
            make.left.equalTo(nameLabel.snp.left)
        }
        
        priceLabel.snp.makeConstraints { make in
            make.top.equalTo(rankLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(priceMarkLabel.snp.right)
            make.right.equalToSuperview()
        }
        
        positionView.snp.makeConstraints { make in
            make.bottom.lessThanOrEqualTo(0)
//            make.bottom.equalTo(rankLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.right.equalToSuperview()
//            make.right.lessThanOrEqualTo(0)
            make.left.equalTo(nameLabel.snp.left)
            make.height.equalTo(26.sfit)
            make.width.greaterThanOrEqualTo(12.sfit * 2.0 + SpacingMacro.spacing_xxs * 4.0 + 10.sfit)
            make.top.equalTo(priceLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
        }
        snp.makeConstraints { make in
            make.height.greaterThanOrEqualTo(80.sfit)
        }
    }
    
    @objc private func positionAction() {
        let mapPositionDTOModel = MapPositionDTO()
        mapPositionDTOModel.stationCode = self.model.stationCode
        mapPositionDTOModel.spuCode = self.model.goodsModel.spuCode
        // 跳转到店内找书界面，并且展示书籍信息
        FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: mapPositionDTOModel,
                                                                      hideBookDetailBtn: true,
                                                                      online: false)
    }
    
    @objc private func collectAction() {
        model.goodsModel.collected.toggle()
        updateCollect(collected: model.goodsModel.collected)
        self.delegate?.goodsCollection(model.goodsModel, model.stationCode)
    }
    
    private func updateCollect(collected: Bool) {
        var image = collected ? UIImage.kitIcon(.save_filled).si.imageWithTintColor(color: .color_background_brand_tertiary_6) : UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_2)
        if !SiSYPHEAuth.isSignIn  {
            image = UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_2)
        }
        collectButton.setImage(image, for: .normal)
        collectButton.setImage(image, for: .highlighted)
        collectButton.setImage(image, for: .selected)
    }
    
    func updateWith(spuType: Int) {
        var lastView: UIView
        if spuType == 3 || (model.goodsModel.pressName.isEmpty && model.goodsModel.author.isEmpty) {
            authorLabel.isHidden = true
            lastView = nameLabel
        } else {
            authorLabel.isHidden = false
            lastView = authorLabel
        }
        if spuType == 3 {
            /// 文创
            bookImageView.snp.updateConstraints { make in
                make.height.equalTo(SIImageType.cultural.getHeight(80.sfit))
            }
            bookImageView.si.boderColor(.clear, boderWidth: 0)
            bookImageView.layer.cornerRadius = .radius_s
            priceLabel.snp.remakeConstraints { make in
                if rankLabel.isHidden && desLabel.isHidden {
                    make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_s)
                } else {
                    make.top.equalTo(rankLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                }
                make.left.equalTo(priceMarkLabel.snp.right)
                make.right.equalToSuperview()
            }
        } else {
            priceLabel.snp.remakeConstraints { make in
                make.top.equalTo(nameLabel.snp.bottom).offset(52.sfit)
                make.left.equalTo(priceMarkLabel.snp.right)
                make.right.equalToSuperview()
            }
            bookImageView.snp.updateConstraints { make in
                make.height.equalTo(SIImageType.book.getHeight(80.sfit))
            }
            bookImageView.si.boderColor(.color_line_gray_2, boderWidth: 1)
            bookImageView.layer.cornerRadius = 0
        }
        rankLabel.snp.remakeConstraints { make in
            make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.lessThanOrEqualTo(0)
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
    
    private func calculateOtherWidth() -> CGFloat {
//        // 价格标签
//        let markPriceAttributes: [NSAttributedString.Key: Any] = [
//            .font: UIFont.font_price_05_400()
//        ]
//        
//        let size = CGSize(width: QWidthScreen, height: CGFloat.greatestFiniteMagnitude)
//        let markPriceBoundingRect = ("￥" as NSString).boundingRect(with: size,
//                                                                   options: .usesLineFragmentOrigin,
//                                                                   attributes: markPriceAttributes,
//                                                                   context: nil)
//        let attributedString = formatPrice(model.goodsModel.salePrice)
//        priceLabel.attributedText = formatPrice(model.goodsModel.salePrice)
//        
//        // 计算富文本的boundingRect
//        let priceBoundingRect = attributedString.boundingRect(with: size,
//                                                              options: .usesLineFragmentOrigin,
//                                                              context: nil)
        return 80.sfit + SpacingMacro.spacing_s
    }
    
    private func calculatePosionViewWidth() -> CGFloat {
        if model.goodsModel.storeLocation.isEmpty {
            return 0.0
        }
        let attributes: [NSAttributedString.Key: Any] = [
            .font: UIFont.font_label_03_400()
        ]
        
        let size = CGSize(width: QWidthScreen, height: CGFloat.greatestFiniteMagnitude)
        let boundingRect = ("店内位置：\(model.goodsModel.storeLocation.isEmpty ? "请咨询店员" : model.goodsModel.storeLocation)" as NSString).boundingRect(with: size,
                                                                          options: .usesLineFragmentOrigin,
                                                                          attributes: attributes,
                                                                          context: nil)
        return boundingRect.width + 12.sfit * 2.0 + SpacingMacro.spacing_xxs * 4.0
    }
    
}
