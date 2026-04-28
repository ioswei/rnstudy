//
//  ImageFromViewManager.swift
//  SISYPHE
//
//  Created by Link on 2023/5/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 图片颜色
enum IconImageColorType: NSInteger {
    case white = 0
    case black
    case green
}

/// 图片尺寸
enum IconSizeType: NSInteger {
    case small = 0
    case medium
    case large
}

/**
 专门处理view生产图片单例，全局使用
 */
class ImageFromViewManager: NSObject {
    static let instance = ImageFromViewManager()
    
    /// 购物车分享按钮
    lazy var cartLargeWhite = UIImage(named: "icon_navbar_shop") ?? UIImage()
    lazy var cartLargeBlack = cartLargeWhite.si.imageWithTintColor(color: .black)
    lazy var cartLargeGreen = cartLargeWhite.si.imageWithTintColor(color: .x046626)
    
    lazy var cartMediumWhite = cartMediumGreen.si.imageWithTintColor(color: .white)
    lazy var cartMediumBlack = cartMediumGreen.si.imageWithTintColor(color: .black)
    lazy var cartMediumGreen = UIImage(named: "icon_list_shop") ?? UIImage()
    
    lazy var cartSmallWhite = cartSmallGreen.si.imageWithTintColor(color: .white)
    lazy var cartSmallBlack = cartSmallGreen.si.imageWithTintColor(color: .black)
    lazy var cartSmallGreen = UIImage(named: "icon_navbar_shop-S") ?? UIImage()
    
    lazy var shareWhite = UIImage(named: "icon_navbar_share") ?? UIImage()
    lazy var shareBlack = shareWhite.si.imageWithTintColor(color: .black)
   
    lazy var postageImage: UIImage? = {
        let label = UILabel(frame: CGRect(x: 0, y: 0, width: 22, height: 13))
        label.textAlignment = .center
        label.borderWidth = 0.4
        label.borderColor = .adapterColor("#ED7373")
        label.cornerRadius = 2
        label.qk.setProperty(font: .xRegular(9), title: "包邮", fontColor: .adapterColor("#D44242"))
        return label.exp_swCapture()
    }()
     
    /// 特色标签系列
    lazy var sisypheTagImage: UIImage? = {
        let label = UILabel(frame: CGRect(x: 0, y: 0, width: 49, height: 13).fit)
        label.textAlignment = .center
        label.cornerRadius = 1.5
        label.backgroundColor = .adapterColor("#008A07")
        label.qk.setProperty(font: .xRegular(9.fit), title: "西西弗出品", fontColor: .adapterColor("#FFFFFF"))
        return label.exp_swCapture()
    }()

    lazy var channelTagImage: UIImage? = {
        let label = UILabel(frame: CGRect(x: 0, y: 0, width: 40, height: 13).fit)
        label.textAlignment = .center
        label.cornerRadius = 1.5
        label.backgroundColor = .adapterColor("#008A07")
        label.qk.setProperty(font: .xRegular(9.fit), title: "独家渠道", fontColor: .adapterColor("#FFFFFF"))
        return label.exp_swCapture()
    }()

    lazy var lifeTagImage: UIImage? = {
        let label = UILabel(frame: CGRect(x: 0, y: 0, width: 40, height: 13).fit)
        label.textAlignment = .center
        label.cornerRadius = 1.5
        label.backgroundColor = .adapterColor("#008A07")
        label.qk.setProperty(font: .xRegular(9.fit), title: "独家文创", fontColor: .adapterColor("#FFFFFF"))
        return label.exp_swCapture()
    }()
    
//    /// 西西弗运营标签
//    lazy var hotOperateImage: UIImage? = {
//        let label = UILabel.init(frame: CGRect(x: 0, y: 0, width: 28, height: 13))
//        label.textAlignment = .center
//        label.backgroundColor = .adapterColor("#D81616")
//        label.qk.setProperty(font: .xMedium(9), title: "人气", fontColor: .adapterColor("#FFFFFF"))
//        return label.exp_swCapture()
//    }()
//    lazy var newOperateImage: UIImage? = {
//        let label = UILabel.init(frame: CGRect(x: 0, y: 0, width: 28, height: 13))
//        label.textAlignment = .center
//        label.backgroundColor = .adapterColor("#D81616")
//        label.qk.setProperty(font: .xMedium(9), title: "新品", fontColor: .adapterColor("#FFFFFF"))
//        return label.exp_swCapture()
//    }()
    
    func imageFromTag(type: GoodsFeatureType) -> UIImage? {
        switch type {
        case .sisyphe:
            return sisypheTagImage
        case .channel:
            return channelTagImage
        case .life:
            return lifeTagImage
//        case .hot:
//            return self.hotOperateImage
//        case .new:
//            return self.newOperateImage
        case .none:
            return nil
        }
    }
    
    // 购物车图标
    func cartIcon(size: IconSizeType, color: IconImageColorType) -> UIImage {
        switch size {
        case .large:
            switch color {
            case .black:
                return cartLargeBlack
            case .white:
                return cartLargeWhite
            case .green:
                return cartLargeGreen
            }
        case .medium:
            switch color {
            case .black:
                return cartMediumBlack
            case .white:
                return cartMediumWhite
            case .green:
                return cartMediumGreen
            }
        case .small:
            switch color {
            case .black:
                return cartSmallBlack
            case .white:
                return cartSmallWhite
            case .green:
                return cartSmallGreen
            }
        }
    }
    
    // 购物车按钮
    func cartIconColor(size: IconSizeType, color: UIColor) -> UIImage {
        switch size {
        case .large:
            return cartLargeWhite.si.imageWithTintColor(color: color)
        case .medium:
            return cartMediumGreen.si.imageWithTintColor(color: color)
        case .small:
            return cartSmallGreen.si.imageWithTintColor(color: color)
        }
    }
    
    // 分享按钮
    func shareIconColor(color: UIColor) -> UIImage {
        return shareWhite.si.imageWithTintColor(color: color)
    }
}
