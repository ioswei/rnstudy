//
//  SSNBookModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

class SSNBookModel: HandyJSON, Equatable {
    static func == (lhs: SSNBookModel, rhs: SSNBookModel) -> Bool {
        return lhs.frontCategoryCode == rhs.frontCategoryCode &&
            lhs.name == rhs.name
    }

    /// 分类查询标签code
    var frontCategoryCode = ""

    /// 前端展示名称
    var name = ""

    required init() {}
}

class SSNGoodsResultModel: HandyJSON {
    /// 总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 当前页面条数
    var pageSzie: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [SSNGoodsModel]?
    /// 是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< list <-- "records"
        mapper <<< pageNum <-- "current"
        mapper <<< pageSzie <-- "size"
    }

    func didFinishMapping() {
        isLastPage = !hasNextPage
    }

    required init() {}
}

class SSNGoodsModel: GoodsResultModel {
    /// 上新标签的图片
    private lazy var newTypeQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage(named: "nb_item_today")
        attachment.bounds = CGRect(x: 0, y: -3, width: 48, height: 16)
    }

    /// 上新标签
    private lazy var newImageString = NSAttributedString(attachment: newTypeQute)

    private lazy var maxLineAtt = NSAttributedString(attachment: maxQute)

    /// 大间距
    private lazy var maxQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage()
        attachment.bounds = CGRect(x: 0, y: 0, width: 4.5, height: 16)
    }

    var priceAttributedString: NSAttributedString = NSAttributedString()

    var titleAttributedString = NSMutableAttributedString(string: "")

    var cellHeight: CGFloat = 0.0

    required init() {}

    override func didFinishMapping() {
        super.didFinishMapping()
        cellHeight = SSNewBookListItemCell.cellSize.width

        // 标题
        let p = NSMutableParagraphStyle()
        p.lineSpacing = (16 - UIFont.xRegular(14).lineHeight)
        p.lineBreakMode = .byTruncatingTail
        if timeTag?.count ?? 0 > 0 {
            // 上新标签 和 预售标识
            if timeTag?.count ?? 0 > 0 {
                // 上新标签
                if let imgName = timeTag?.lowercased() {
                    newTypeQute.image = UIImage(named: "nbk_item_\(imgName)")
                    newTypeQute.bounds = CGRect(x: 0, y: -3, width: timeTag == "THREEDAYS" ? 54 : 48, height: 16)
                    titleAttributedString.append(newImageString)
                    titleAttributedString.append(maxLineAtt)
                }
            }
        }
        titleAttributedString.append(NSAttributedString(string: appShowName))
        titleAttributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, titleAttributedString.length))
        titleAttributedString.addAttribute(.font, value: SSNewBookListItemCell.titleFont as Any, range: NSMakeRange(0, titleAttributedString.length))

        cellHeight += labelHeightForComment(font: SSNewBookListItemCell.titleFont, width: SSNewBookListItemCell.cellSize.width - SSNewBookListItemCell.titleMargin * 2) + SSNewBookListItemCell.titleTop

        // 价格
        var price = ""
        if spuType == 3 { // 文创
            if minSalePrice == maxSalePrice {
                price = "￥\(String(format: "%.2f", minSalePrice))"
            } else {
                price = "￥\(String(format: "%.2f", minSalePrice))-\(String(format: "%.2f", maxSalePrice))"
            }
        } else {
            price = "￥\(String(format: "%.2f", salePrice))"
        }

        let attributedPrice = NSMutableAttributedString(
            string: price)
        attributedPrice.addAttribute(
            .font, value: SSNewBookListItemCell.priceSymbolFont, range: NSRange(location: 0, length: 1))
        attributedPrice.addAttribute(
            .font, value: SSNewBookListItemCell.priceFont, range: NSRange(location: 1, length: price.count - 1))
        priceAttributedString = attributedPrice
        cellHeight = cellHeight + heightOfAttributedString(priceAttributedString) + SSNewBookListItemCell.priceTop

        if goodsActivityDTOS?.count ?? 0 > 0 || spuAdvanceSale > 0 {
            cellHeight += SSNewBookListItemCell.activityDisplayHieght + SSNewBookListItemCell.activityDisplayTop
            cellHeight += SSNewBookListItemCell.bottomShowActivity
        }

        if goodsActivityDTOS?.count ?? 0 == 0 && spuAdvanceSale == 0 {
            cellHeight += SSNewBookListItemCell.bottomNoActivity
        }
    }

    private func labelHeightForComment(font: UIFont, width: CGFloat) -> CGFloat {
        let label = UILabel()
        label.font = font
        label.frame = CGRect(x: 0, y: 0, width: width, height: CGFloat(MAXFLOAT))
        label.attributedText = titleAttributedString
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 0
        label.sizeToFit()
        return label.height > 37 ? 37 : label.height
    }

    // 计算富文本的高度
    func heightOfAttributedString(_ attributedString: NSAttributedString) -> CGFloat {
        let height = attributedString.boundingRect(with: CGSize(width: SSNewBookListItemCell.cellSize.width - 2 * SSNewBookListItemCell.titleMargin, height: CGFloat(MAXFLOAT)), options: [.usesLineFragmentOrigin, .usesFontLeading], context: nil).height
        return ceil(height)
    }
}
