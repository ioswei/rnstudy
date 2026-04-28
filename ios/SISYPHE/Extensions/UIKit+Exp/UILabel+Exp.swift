//
//  UILabel+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/7/26.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import Kingfisher
import UIKit

enum GoodsFeatureType: Int {
    case none = -1
    case sisyphe = 0 /// 西西弗出品
    case channel /// 独家渠道
    case life /// 独家文创
}

enum GoodsOperationType: Int {
    case none = -1
    case hot /// 人气
    case new /// 新品
}

enum PopularNewProductTagType: String, HandyJSONEnum {
    case POPULARITY /// 人气
    case NEW /// 新品
    case ALL /// 人气 + 新品

    func showString() -> String {
        switch self {
        case .POPULARITY:
            return "人气"
        case .NEW:
            return "新品"
        case .ALL:
            return "人气新品"
        }
    }
}

extension UILabel {
    class func advanceBuyLabel() -> UILabel {
        let label = UILabel()
        label.text = "预售"
        label.textColor = .white
        label.textAlignment = .center
        label.backgroundColor = .xC50000
        label.font = .xRegular(10)
        label.frame = CGRect(x: 4, y: 4, width: 36, height: 16)
        label.cornerRadius = 2
        label.isHidden = true
        return label
    }

    static let newAdvanceBuyLabelSize: CGSize = .init(width: 22, height: 13)

    /// 预售标签 新样式
    class func newAdvanceBuyLabel() -> UILabel {
        let label = UILabel()
        label.backgroundColor = .adapterColor("#FFE9E9")
        label.textColor = .adapterColor("#D81616")
        label.font = .xRegular(9)
        label.text = "预售"
        label.textAlignment = .center
        label.isHidden = true
        label.cornerRadius = 1.5
        return label
    }

    /// 人气新品标签
    /// - Returns: 人气新品标签
    class func popularNewProductLabel() -> UILabel {
        let label = UILabel()
        label.text = "人气"
        label.textColor = .white
        label.textAlignment = .center
        label.backgroundColor = .adapterColor("#D81616")
        label.font = .xMedium(9)
        label.frame = CGRect(x: 0, y: 8, width: 28, height: 13)
        label.isHidden = true
        return label
    }

    /// 设置label人气新品文字
    /// - Parameter type: 人气新品类型
    func setPopularNewProductTagType(type: PopularNewProductTagType) {
        self.text = type.showString()
    }

    func addTagText(featureType: GoodsFeatureType, isPostage: Bool = false, margin: CGFloat = 4) {
        let tempFont = self.font!
        if let textContent = self.text, textContent.count > 0 {
            let attributeString = NSMutableAttributedString()
            let contentString = NSMutableAttributedString(string: textContent,
                                                          attributes: [
                                                              .font: tempFont,
                                                              .foregroundColor: self.textColor!,
                                                          ])
            if isPostage {
                let image = ImageFromViewManager.instance.postageImage
                if let image = image {
                    let attachment = NSTextAttachment()
                    attachment.image = image
                    let offsetY = (tempFont.lineHeight-image.size.height)*0.5
                    attachment.bounds = CGRect(x: 0, y: tempFont.descender+offsetY, width: image.size.width, height: image.size.height)
                    let imageString = NSAttributedString(attachment: attachment)

                    let attachmentSpacing = NSTextAttachment()
                    attachmentSpacing.image = R.image.officialSpace()
                    attachmentSpacing.bounds = CGRect(x: 0, y: 0, width: margin, height: margin)
                    let imageSpaceString = NSAttributedString(attachment: attachmentSpacing)

                    attributeString.append(imageString)
                    attributeString.append(imageSpaceString)
                }
            }

            let image = ImageFromViewManager.instance.imageFromTag(type: featureType)
            if let image = image {
                let attachment = NSTextAttachment()
                attachment.image = image
                let offsetY = (tempFont.lineHeight-image.size.height)*0.5
                attachment.bounds = CGRect(x: 0, y: tempFont.descender+offsetY, width: image.size.width, height: image.size.height)
                let imageString = NSAttributedString(attachment: attachment)

                let attachmentSpacing = NSTextAttachment()
                attachmentSpacing.image = R.image.officialSpace()
                attachmentSpacing.bounds = CGRect(x: 0, y: 0, width: margin, height: margin)
                let imageSpaceString = NSAttributedString(attachment: attachmentSpacing)

                attributeString.append(imageString)
                attributeString.append(imageSpaceString)
                attributeString.append(contentString)
                self.attributedText = attributeString
            }
        }
    }
}
