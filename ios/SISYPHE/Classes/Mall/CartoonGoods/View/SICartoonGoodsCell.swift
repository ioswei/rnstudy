//
//  SICartoonGoodsCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SICartoonGoodsCell: SICGBaseCollectionCell {
    private static let cellWidth: CGFloat = floor((QWidthScreen - SpacingMacro.spacing_s * 2 - SpacingMacro.spacing_xs) / 2)

    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SICartoonProductInfoModel {
                bookCoverImageView.isHidden = data.imgType == 1 ? false : true
                gradientView.isHidden = data.imgType == 1 ? false : true
                bookContainerView.isHidden = data.imgType == 2 ? false : true
                bookImageView.contentMode = .scaleAspectFit
                bookImageView.si.loadImagePath(path: data.imgUrl.resizeImage(100.sfit), placeholder: UIImage(named: "cartoon_goods_empty_image"), imageBack: { image in
                    if let image = image {
                        let size = image.size
                        if size.width >= size.height {
                            self.bookImageView.contentMode = .scaleAspectFit
                        } else {
                            self.bookImageView.contentMode = .scaleAspectFill
                        }
                    } else {
                        self.bookImageView.contentMode = .scaleAspectFill
                    }
                })

                bookCoverImageView.si.loadImagePath(path: data.imgUrl.resizeImage(SICartoonGoodsCell.cellWidth), placeholder: UIImage(named: "cartoon_cover_empty_image"))
                bookNameLabel.text = data.spuName
                bookNameLabel.textColor = .adapterColor(data.frontColor)
                gradientView.backgroundColor = data.imgType == 1 ? .adapterColor(data.backgroundColor) : .white
                setupTags(data)
            }
        }
    }

    override func viewLayout() {
        contentView.backgroundColor = .white
        contentView.layer.cornerRadius = SpacingMacro.radius_m
        containerView.layer.cornerRadius = SpacingMacro.radius_m

        contentView.addSubview(containerView)
        containerView.addSubview(bookCoverImageView)
        containerView.addSubview(bookContainerView)
        bookContainerView.addSubview(bookImageView)
        containerView.addSubview(gradientView)
        containerView.addSubview(bookNameLabel)
        containerView.addSubview(tagsModuleView)

        containerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        bookCoverImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SICartoonGoodsCell.cellWidth)
        }

        bookContainerView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(containerView.snp.width)
        }
        bookImageView.snp.makeConstraints { make in
            make.width.equalTo(100.sfit)
            make.height.equalTo(SIImageType.book.getHeight(100.sfit))
            make.center.equalToSuperview()
        }
        gradientView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(bookCoverImageView.snp.bottom)
        }
        bookNameLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.top.equalTo(gradientView.snp.top).offset(SpacingMacro.spacing_xs)
        }
        bookNameLabel.numberOfLines = 1
        tagsModuleView.snp.makeConstraints { make in
            make.top.equalTo(bookNameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.height.equalTo(14.sfit)
        }
        layoutIfNeeded()
    }

    /// 设置底部标签
    private func setupTags(_ model: SICartoonProductInfoModel) {
        tagsModuleView.removeSubviews()
        if model.frontCategory.count == 0 {
            return
        }
        var lastLabel: PaddingLabel?
        model.frontCategory.forEach { item in
            let tagLabel = PaddingLabel(text: "\(item) ")
            tagLabel.font = .font_label_05_400()
            tagLabel.textAlignment = .center
            if model.imgType == 1 {
                // 封面
                tagLabel.textColor = model.frontColor == "#000000" ? .color_text_icon_black_2 : .white.withAlphaComponent(0.7)
                tagLabel.backgroundColor = model.frontColor == "#000000" ? .white.withAlphaComponent(0.6) : .white.withAlphaComponent(0.1)
            } else {
                // 普通图书
                tagLabel.textColor = .adapterColor("#0B9DD8")
                tagLabel.backgroundColor = .adapterColor("#0B9DD8", 0.1)
            }
            tagLabel.textInsets = UIEdgeInsets(horizontal: SpacingMacro.spacing_xxxs, vertical: 0)
            tagLabel.si.viewRadius(SpacingMacro.radius_xs)
            tagsModuleView.addSubview(tagLabel)
            let tagWidth = item.si.widthForComment(font: .font_label_05_400()) + SpacingMacro.spacing_xxxs * 2.0
            if let last = lastLabel {
                tagLabel.frame = CGRect(x: last.frame.maxX + SpacingMacro.spacing_xxs, y: 0, width: min(tagWidth, SICartoonGoodsCell.cellWidth - SpacingMacro.spacing_xs * 2), height: 14.sfit)
            } else {
                tagLabel.frame = CGRect(x: 0, y: 0, width: tagWidth, height: 14.sfit)
            }
            lastLabel = tagLabel
        }
        tagsModuleView.subviews.forEach({
            $0.isHidden = $0.frame.maxX > (SICartoonGoodsCell.cellWidth - SpacingMacro.spacing_xs * 2)
        })
    }

    override class func cellSize() -> CGSize {
        let width = SICartoonGoodsCell.cellWidth
        let height = width * (235.0 / 179.0)
        return CGSize(width: width, height: height)
    }

    private lazy var containerView = UIView().then { view in
        view.clipsToBounds = true
    }

    private lazy var bookContainerView = UIView().then { _ in
    }

    private lazy var bookCoverImageView = UIImageView().then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
    }

    private lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
    }

    private lazy var gradientView = UIView().then { view in
        view.backgroundColor = .clear
    }

    private lazy var bookNameLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_02_400(), textColor: .color_text_icon_black_1, text: "")
        return label
    }()

    /// 部标签列表
    private lazy var tagsModuleView = UIView().then { view in
        view.backgroundColor = .clear
    }
}
