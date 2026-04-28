//
//  SIGoodsDetailPriceCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import SiSYPHEUIKit
import UIKit

protocol SIGoodsDetailPriceCellDelegate: BaseCellDelegate {
    /// 跳转到活动详情
    /// - Parameter model: 券
    func goToActivityDetails(_ model: SIGoodsDetailLableModel)
}

class SIGoodsDetailPriceCell: SIGoodsDetailBaseCell {
    weak var baseDelegate: SIGoodsDetailPriceCellDelegate? {
        delegate as? SIGoodsDetailPriceCellDelegate
    }
    
    private var rollingCopyList: [String] = [] {
        didSet {
            if oldValue == rollingCopyList {
                return
            }
            marqueeView.automaticSlidingInterval = rollingCopyList.count > 1 ?  5 : 0.0
            marqueeView.reloadData()
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailPriceModel {
                let attributedString = NSMutableAttributedString(string: model.productPrice.minSalePrice)
                attributedString.addAttribute(.font, value: UIFont.sBold(24.sfit), range: NSRange(location: 0, length: model.productPrice.minSalePrice.count - 3))
                attributedString.addAttribute(.font, value: UIFont.sBold(12.sfit), range: NSRange(location: model.productPrice.minSalePrice.count - 3, length: 3))
                priceLabel.attributedText = attributedString
                let show = model.productPrice.minSalePrice != model.productPrice.maxSalePrice
                maxPriceLabel.isHidden = !show
                maxPriceMarkLabel.isHidden = !show
                connectionSymbol.isHidden = !show
                if model.productPrice.minSalePrice != model.productPrice.maxSalePrice {
                    let attributedString = NSMutableAttributedString(string: model.productPrice.maxSalePrice)
                    attributedString.addAttribute(.font, value: UIFont.sBold(24.sfit), range: NSRange(location: 0, length: model.productPrice.maxSalePrice.count - 3))
                    attributedString.addAttribute(.font, value: UIFont.sBold(12.sfit), range: NSRange(location: model.productPrice.maxSalePrice.count - 3, length: 3))
                    maxPriceLabel.attributedText = attributedString
                    marqueeView.snp.remakeConstraints { make in
                        make.left.equalTo(maxPriceLabel.snp.right).offset(SpacingMacro.spacing_xs)
                        make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                        make.bottom.equalTo(priceLabel.snp.bottom)
                        make.right.equalToSuperview()
                    }
                } else {
                    marqueeView.snp.remakeConstraints { make in
                        make.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xs)
                        make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                        make.bottom.equalTo(priceLabel.snp.bottom)
                        make.right.equalToSuperview()
                    }
                }
                rollingCopyList = model.rollingCopyList
                activityViewShow(model.labelList)
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.backgroundColor = contentView.backgroundColor
        containerView.addSubviews([priceMarkLabel, priceLabel, connectionSymbol, maxPriceMarkLabel, maxPriceLabel, marqueeView])
        
        priceMarkLabel.snp.makeConstraints { make in
            make.bottom.equalTo(priceLabel.snp.bottom).offset(-1)
            make.left.equalToSuperview()
        }
        
        priceLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(30.sfit)
            make.left.equalTo(priceMarkLabel.snp.right)
        }
        
        connectionSymbol.snp.makeConstraints { make in
            make.bottom.equalTo(priceLabel.snp.bottom).offset(-1)
            make.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        
        maxPriceMarkLabel.snp.makeConstraints { make in
            make.bottom.equalTo(priceLabel.snp.bottom).offset(-1)
            make.left.equalTo(connectionSymbol.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        
        maxPriceLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(30.sfit)
            make.left.equalTo(maxPriceMarkLabel.snp.right)
        }
        
        marqueeView.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.bottom.equalTo(priceLabel.snp.bottom)
            make.right.equalToSuperview()
        }
        
        contentView.addSubview(activityView)
        activityView.snp.makeConstraints { make in
            make.height.equalTo(18.sfit)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(priceLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
    }
    
    private func activityViewShow(_ datas: [SIGoodsDetailLableModel]) {
        activityView.removeSubviews()
        if datas.count == 0 {
            activityView.snp.remakeConstraints { make in
                make.height.equalTo(0)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.bottom.equalTo(-SpacingMacro.spacing_s)
                make.top.equalTo(priceLabel.snp.bottom)
            }
            return
        } else {
            activityView.snp.remakeConstraints { make in
                make.height.equalTo(ceil(18.sfit))
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.bottom.equalTo(-SpacingMacro.spacing_s)
                make.top.equalTo(priceLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            }
        }
        var lastView: UIView?
        datas.enumerated().forEach { index, model in
            var itemView: UIView
            if model.type == .COUPON {
                let view = SIGoodsDetailCouponView()
                view.showText = model.showText
                view.receive = model.receive
                activityView.addSubview(view)
                itemView = view
                
            } else {
                let view = SIGoodsDetailActivityView()
                if model.type == .PRESALE {
                    view.titleLabel.textColor = .color_text_icon_white_1
                    view.backgroundColor = .adapterColor("#D90000")
                }
                view.titleLabel.text = model.showText
                activityView.addSubview(view)
                itemView = view
            }
            itemView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.baseDelegate?.goToActivityDetails(model)
            }).disposed(by: rx.disposeBag)
            itemView.snp.makeConstraints { make in
                make.top.bottom.equalToSuperview()
                make.height.equalTo(ceil(18.sfit))
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xxs)
                } else {
                    make.left.equalToSuperview()
                }
                if index == datas.count - 1 {
                    make.right.equalTo(-SpacingMacro.spacing_s)
                }
            }
            lastView = itemView
        }
    }
    
    private lazy var priceLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_01_600(), textColor: .color_text_icon_brand_tertiary, text: "￥0.00")
        return label
    }()
    
    private lazy var priceMarkLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_05_600(), textColor: .color_text_icon_brand_tertiary, text: "￥")
        return label
    }()
    
    private lazy var connectionSymbol: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_05_600(), textColor: .color_text_icon_brand_tertiary, text: "～")
        return label
    }()
    
    private lazy var maxPriceMarkLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_05_600(), textColor: .color_text_icon_brand_tertiary, text: "￥")
        return label
    }()
    
    private lazy var maxPriceLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_price_01_600(), textColor: .color_text_icon_brand_tertiary, text: "￥0.00")
        return label
    }()
    
    private lazy var activityView: UIScrollView = {
        let view = UIScrollView()
        view.showsVerticalScrollIndicator = false
        view.showsHorizontalScrollIndicator = false
        view.alwaysBounceVertical = false
        view.alwaysBounceHorizontal = true
        return view
    }()
    
    /// 滚动
    private lazy var marqueeView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.automaticSlidingInterval = 5
        pagerView.scrollDirection = .vertical
        pagerView.isInfinite = !pagerView.isInfinite
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isScrollEnabled = false
        pagerView.register(SearchMarqueeCell.self, forCellWithReuseIdentifier: "SearchMarqueeCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.isUserInteractionEnabled = false
        pagerView.backgroundColor = .clear
        pagerView.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return pagerView
    }()
}

extension SIGoodsDetailPriceCell: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return rollingCopyList.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "SearchMarqueeCell", at: index) as! SearchMarqueeCell
        cell.backgroundColor = .clear
        cell.contentView.backgroundColor = .clear
        cell.titleLabel.font = .font_label_03_400()
        cell.snpBottom = true
        cell.titleLabel.text = rollingCopyList[index]
        cell.titleLabel.textColor = .color_text_icon_black_1
        cell.isUserInteractionEnabled = false
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didEndDisplaying cell: FSPagerViewCell, forItemAt index: Int) {
    }
}

class SIGoodsDetailActivityView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        layer.borderWidth = 1
        layer.borderColor = UIColor.adapterColor("#D90000").cgColor
        layer.cornerRadius = SpacingMacro.radius_xs
        
        addSubviews([titleLabel])
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xxs)
            make.right.equalTo(-SpacingMacro.spacing_xxs)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .adapterColor("#D90000")
        label.font = UIFont.font_label_03_400()
        return label
    }()
}

class SIGoodsDetailCouponView: UIView {
    
    var showText: String = "" {
        didSet {
            leftLabel.text = showText
            let width = showText.si.widthForComment(font: UIFont.font_label_03_400())
            leftLabel.snp.updateConstraints { make in
                make.width.equalTo(width)
            }
        }
    }
    
    var receive: Bool = false {
        didSet {
            alpha = receive ? 0.6 : 1
            rightLabel.text = receive ? "已领" : "领"
            if receive {
                rightImageView.snp.remakeConstraints { make in
                    make.top.bottom.right.equalToSuperview()
                    make.left.equalTo(leftImageView.snp.right)
                    make.width.equalTo(32.sfit)
                }
            } else {
                rightImageView.snp.remakeConstraints { make in
                    make.top.bottom.right.equalToSuperview()
                    make.left.equalTo(leftImageView.snp.right)
                    make.width.equalTo(rightImageView.snp.height)
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([leftImageView, rightImageView, leftLabel, rightLabel])
        leftImageView.snp.makeConstraints { make in
            make.top.bottom.left.equalToSuperview()
        }
        
        leftLabel.snp.makeConstraints { make in
            make.left.equalTo(leftImageView.snp.left).offset(SpacingMacro.spacing_xxs)
            make.right.equalTo(leftImageView.snp.right).offset(-SpacingMacro.spacing_xxs)
            make.width.equalTo(0)
            make.centerY.equalTo(leftImageView)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.top.bottom.right.equalToSuperview()
            make.left.equalTo(leftImageView.snp.right)
            make.width.equalTo(rightImageView.snp.height)
        }
        
        rightLabel.snp.makeConstraints { make in
            make.center.equalTo(rightImageView)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private lazy var leftImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_coupon_left")?.resizableImage(withCapInsets: UIEdgeInsets(top: 4, left: 4, bottom: 4, right: 4), resizingMode: .stretch)
        return imageView
    }()
    
    private lazy var rightImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_coupon_right")?.resizableImage(withCapInsets: UIEdgeInsets(top: 6, left: 6, bottom: 6, right: 6), resizingMode: .stretch)
        return imageView
    }()
    
    fileprivate lazy var leftLabel: UILabel = {
        let label = UILabel()
        label.textColor = .adapterColor("#FBE3BD")
        label.font = UIFont.font_label_03_400()
        return label
    }()
    
    private lazy var rightLabel: UILabel = {
        let label = UILabel()
        label.textColor = .adapterColor("#FA1916")
        label.text = "领"
        label.font = UIFont.font_label_03_400()
        return label
    }()
}
