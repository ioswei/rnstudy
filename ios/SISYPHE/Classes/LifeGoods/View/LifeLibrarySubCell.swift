//
//  LifeLibrarySubCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.ActivityTaggingStyle
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

class LifeLibrarySubCell: UICollectionViewCell {
    var addCartBlock: ((LifeLibrarySubGoodsModel) -> Void)?

    static let cellWidth: CGFloat = (QWidthScreen - 2 * kMargin - 8) / 2

    static let imgaeHeight: CGFloat = LifeLibrarySubCell.cellWidth

    static let titleTop: CGFloat = 8

    static let titleMargin: CGFloat = 8

    static let activityDisplayTop: CGFloat = 4

    static let activityDisplayHieght: CGFloat = ActivityTaggingStyle.redBorderHeightLow.height

    static let priceTopShowActivity: CGFloat = 10

    static let priceTop: CGFloat = 3

    static let priceBottom: CGFloat = 9

    static let cellSize = CGSize(width: LifeLibrarySubCell.imgaeHeight, height: (QWidthScreen - 2 * kMargin - 8) / 2 + 98)

    static let titleFont = UIFont.xRegular(13)

    static let priceFont = UIFont.sBold15

    static let priceSymbolFont = UIFont.sBold12

    var data: LifeLibrarySubGoodsModel = LifeLibrarySubGoodsModel() {
        didSet {
            // 优化滑动不流畅问题
            if queue.operationCount >= 1 {
                queue.cancelAllOperations()
            }
            let operation = BlockOperation { [weak self] in
                guard let self = self else { return }
                self.loadData(oldValue: oldValue)
            }
            queue.addOperation(operation)
        }
    }

    private func loadData(oldValue: LifeLibrarySubGoodsModel) {
        DispatchQueue.main.async { [weak self] in
            guard let self = self else { return }
            if let label = self.data.label {
                self.tagLabel.setPopularNewProductTagType(type: label)
                self.tagLabel.isHidden = false
            } else {
                self.tagLabel.isHidden = true
            }

            self.goodImageView.si.loadBookImagePath(path: self.data.appImgUrl?.resizeImage(Self.cellWidth))
            self.titleLabel.attributedText = self.data.titleAttributedString
            self.priceLabel.attributedText = self.data.priceAttributedString
            // 活动标签
            self.activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(self.data.spuAdvanceSale == 0), goodsActivityDTOS: self.data.goodsActivityDTOS ?? [ProductActivityModel]())
            if self.activityDisplayAndAdvanceLableView.isShowTag {
                self.priceLabel.snp.remakeConstraints { make in
                    make.left.equalTo(self.titleLabel)
                    make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4)
                    make.top.equalTo(self.activityDisplayAndAdvanceLableView.snp.bottom).offset(LifeLibrarySubCell.priceTopShowActivity)
                }
            } else {
                self.priceLabel.snp.remakeConstraints { make in
                    make.left.equalTo(self.titleLabel)
                    make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4)
                    make.top.equalTo(self.titleLabel.snp.bottom).offset(LifeLibrarySubCell.priceTop)
                }
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }

    private func layoutUI() {
        si.addShadowRoundCorner(ofColor: .adapterColor("#000000", 0.2), radius: 6, corner: 8, offset: CGSize(width: 4, height: 4), opacity: 1.0)
        contentView.addSubview(bgView)

        bgView.snp.makeConstraints { make in
            make.width.equalTo(LifeLibrarySubCell.cellSize.width)
            make.edges.equalTo(UIEdgeInsets.zero)
        }

        bgView.addSubview(goodImageView)
        bgView.addSubview(tagLabel)
        bgView.addSubview(titleLabel)
        bgView.addSubview(activityDisplayAndAdvanceLableView)
        bgView.addSubview(priceLabel)
        bgView.addSubview(cartButton)

        goodImageView.snp.makeConstraints { make in
            make.height.equalTo(self.bgView.snp.width)
            make.top.left.right.equalToSuperview()
        }

        tagLabel.font = .xMedium(9.fit)
        tagLabel.size = CGSize(width: 30, height: 15)
        tagLabel.snp.makeConstraints { make in
            make.size.equalTo(self.tagLabel.size.fit)
            make.top.equalTo(12.fit)
            make.left.equalTo(self.goodImageView.snp.left)
        }

        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(LifeLibrarySubCell.titleMargin)
            make.right.equalToSuperview().offset(-LifeLibrarySubCell.titleMargin)
            make.top.equalTo(self.goodImageView.snp.bottom).offset(LifeLibrarySubCell.titleTop)
        }

        activityDisplayAndAdvanceLableView.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(LifeLibrarySubCell.activityDisplayTop)
        }

        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4)
            make.top.equalTo(self.activityDisplayAndAdvanceLableView.snp.bottom).offset(LifeLibrarySubCell.priceTopShowActivity)
        }

        cartButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-10)
            make.bottom.equalTo(self.priceLabel.snp.bottom)
        }

        cartButton.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    // MARK: - Action

    @objc func addCartAction() {
        if QLink.hasJumpLogin() {
            addCartBlock?(data)
        }
    }

    // MARK: - Lazy

    private var queue = OperationQueue().then { queue in
        // 设置最大并行操作为1
        queue.maxConcurrentOperationCount = 1
    }

    private lazy var bgView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.cornerRadius = 8
        view.layer.masksToBounds = true
    }

    private lazy var goodImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.backgroundColor = .white
        imageView.layer.cornerRadius = 8
        imageView.layer.masksToBounds = true
    }

    private lazy var tagLabel = UILabel.popularNewProductLabel()

    lazy var titleLabel = UILabel().then { label in
        label.numberOfLines = 2
        label.text = "1278378912738"
        label.textColor = .black
        label.font = LifeLibrarySubCell.titleFont
    }

    /// 活动
    private lazy var activityDisplayAndAdvanceLableView = ActivityDisplayAndAdvanceLableView().then { _ in
    }

    private lazy var priceLabel = UILabel().then { label in
        label.text = "￥23.00"
        label.textColor = .xC50000
        label.font = LifeLibrarySubCell.priceFont
    }

    lazy var cartButton = QButton().then { button in
        let image = ImageFromViewManager.instance.cartMediumGreen
        button.setImage(image, for: .normal)
        button.addTarget(self, action: #selector(addCartAction), for: .touchUpInside)
    }
}
