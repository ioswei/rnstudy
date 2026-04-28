//
//  GoodsResultItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class GoodsResultItemCell: UICollectionViewCell {

    static let sapce:CGFloat = 10.0
    static let culturalSapce:CGFloat = 7.0

    private var goodModel:GoodsResultModel = GoodsResultModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        
        containerView.cartClosure = {[weak self] in
            guard let self = self else { return }
            self.cartClosure?(self)
        }
        
        contentView.backgroundColor = .white
        
        contentView.snp.makeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets.zero)
            maker.width.equalTo(QWidthScreen)
        }
        
        contentView.addSubview(containerView)
        containerView.addSubview(redeemButton)

        containerView.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(kMargin)
            maker.right.equalToSuperview().offset(-kMargin)
            maker.top.equalToSuperview().offset(GoodsResultItemCell.sapce)
            maker.bottom.equalToSuperview().offset(-GoodsResultItemCell.sapce)
        }
    
        redeemButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 56, height: 24))
            maker.centerY.equalTo(self.containerView.priceLabel.snp.centerY)
            maker.right.equalTo(self.containerView.titleLabel.snp.right)
        }

        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
        
    }
    
    /// 数据处理
    /// - Parameters:
    ///   - model: 数据
    ///   - isSearch: 搜索页面 作者与出版社 UI样式不同，需要判断
    func config(model: GoodsResultModel, isSearch: Bool = false) {
        self.goodModel = model
        self.containerView.config(model: model)
        
        /// 是否是组合商品
        if model.isCombo {
            self.containerView.authorLabel.text = ""
            self.containerView.pressLabel.text = "共\(model.comboProductNum)件"
            self.containerView.pressLabel.textColor = .x7A7A7A
            self.containerView.updateComboLayout()
        } else {
            self.containerView.pressLabel.textColor = .x7A7A7A
        }
        
        if model.spuType == 1 || model.spuType == 4 {
            let authorStr = model.authorDisplayText
            let pressStr = model.pressInfo?.pressName ?? (model.pressName ?? "")
            if isSearch {
                if pressStr.count > 0 && authorStr.count > 0 {
                    self.containerView.authorLabel.text = "\(authorStr) | \(pressStr)"
                } else {
                    if authorStr.count > 0 {
                        self.containerView.authorLabel.text = authorStr
                    }
                    if pressStr.count > 0 {
                        self.containerView.authorLabel.text = pressStr
                    }
                }
                self.containerView.pressLabel.text = ""
            }
        }
    }

    // MARK: Action

    /// 去兑换
    @objc func redeemButtonClicked() {
        self.redeemClosure?(self)
    }
    
    // MARK: Properties

    lazy var containerView:GoodsListContainerView = {
        let view = GoodsListContainerView.init(frame: .zero)
        return view
    }()
    
    /// 兑换按钮（积分使用，暂时没有使用，需求被砍）
    lazy var redeemButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("去兑换", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.cornerRadius = 12
        button.si.backgroundColor(.white, for: .normal)
        button.si.backgroundColor(.white, for: .disabled)
        button.borderColor = UIColor.x046626
        button.borderWidth = 1
        button.isHidden = true
        button.addTarget(self, action: #selector(redeemButtonClicked), for: .touchUpInside)
    }

    var hiddenRedeemButtonView: Bool = false {
        didSet {
            redeemButton.isHidden = hiddenRedeemButtonView
            self.containerView.cartButton.isHidden = !hiddenRedeemButtonView
        }
    }
    
    /// 是否只是文创
    var isOnlyCultural:Bool = false {
        didSet {
            if oldValue == isOnlyCultural {
                return
            }
            if isOnlyCultural {
                self.containerView.type = .cultural
                self.containerView.snp.updateConstraints { maker in
                    maker.top.equalToSuperview().offset(GoodsResultItemCell.culturalSapce)
                    maker.bottom.equalToSuperview().offset(-GoodsResultItemCell.culturalSapce)
                }
            } else {
                self.containerView.type = .combined
                self.containerView.snp.updateConstraints { maker in
                    maker.top.equalToSuperview().offset(GoodsResultItemCell.sapce)
                    maker.bottom.equalToSuperview().offset(-GoodsResultItemCell.sapce)
                }
            }
        }
    }
    
    var cartClosure: ((GoodsResultItemCell) -> Void)?

    var redeemClosure: ((GoodsResultItemCell) -> Void)?

    class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: GoodsListContainerView.bookCoverSize.height+GoodsResultItemCell.sapce*2)
    }
    
    class func cellCombinedSize(spuType: Int) -> CGSize {
        if spuType == 1 || spuType == 4 {
            return CGSize(width: QWidthScreen, height: GoodsListContainerView.bookCoverSize.height+GoodsResultItemCell.sapce*2)
        } else {
            return CGSize(width: QWidthScreen, height: GoodsListContainerView.culturalCoverSize.height+GoodsResultItemCell.sapce*2)
        }
    }

    class func cellOnlyCulturalSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: GoodsListContainerView.onlyCulturalCoverrSize.height+GoodsResultItemCell.culturalSapce*2)
    }
    
}

internal class GoodsResultCubeItemCell: UICollectionViewCell {
    var cartClosure: (() -> Void)? {
        didSet {
            goodsCollectionView.cartClosure = cartClosure
        }
    }
    
    lazy var goodsCollectionView = GoodsCollectionContainerView()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.contentView.addSubview(goodsCollectionView)
        goodsCollectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        goodsCollectionView.isNeedCart = true
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(model: GoodsResultModel) {
        goodsCollectionView.config(model: model)
    }
}
