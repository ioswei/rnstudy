//
//  EFIconFontSisypheTool.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import EFIconFont

@objcMembers class EFIconFontSisypheTool: NSObject {
    /// 获取图片
    class func imageIconFont(_ iconFontName: EFIconFontSisyphe,
                             _ imageSize: CGFloat,
                             _ foregroundColor: UIColor? = nil,
                             _ backgroundColor: UIColor? = nil) -> UIImage {
        return iconFontName.image(size: CGSize.init(width: imageSize, height: imageSize), foregroundColor: foregroundColor, backgroundColor: backgroundColor)!
    }
    /// 获取返回icon
    class func imageBackColor(_ color : UIColor = .white) -> UIImage {
        return self.imageIconFont(.iconArrowLeft, 24, color, nil)
    }
    /// 获取分享黑色icon
    class func imageShareBlackIcon(_ normal: Bool = true) -> UIImage {
        if normal == true {
            return ImageFromViewManager.instance.shareBlack
        } else {
            return ImageFromViewManager.instance.shareIconColor(color: UIColor.black.withAlphaComponent(0.3))
        }
    }
    /// 获取分享白色icon
    class func imageShareWhiteIcon(_ normal: Bool = true) -> UIImage {
        if normal == true {
            return ImageFromViewManager.instance.shareWhite
        } else {
            return ImageFromViewManager.instance.shareIconColor(color: UIColor.white.withAlphaComponent(0.3))
        }
    }

    class func shareIcon(color: UIColor = .black, size: CGFloat = 24) -> UIImage {
        return ImageFromViewManager.instance.shareIconColor(color: color)
    }

    /// 获取右箭头图片
    /// - Parameters:
    ///   - color: 箭头颜色
    ///   - size: 箭头图片大小
    /// - Returns: 右箭头图片
    class func imageArrowRight(color: UIColor = .black, size: CGFloat = 16) -> UIImage {
        return self.imageIconFont(.iconArrowRight, size, color)
    }

    /// 获取IM-Icon
    class func imageIMIcon(_ normal: Bool = true) -> UIImage {
        if normal == true {
            //return self.imageIconFont(.iconCustomerService, 24, UIColor.black, nil)
            return R.image.iconCustomerService_black()!
        } else {
            //return self.imageIconFont(.iconCustomerService, 24, UIColor.white, nil)
            return R.image.iconCustomerService_white()!
        }
    }

    /// 获取下箭头图片
    /// - Parameters:
    ///   - color: 箭头颜色
    ///   - size: 箭头图片尺寸
    /// - Returns: 下箭头图片
    class func arrowDown(color: UIColor = .black, size: CGFloat = 16) -> UIImage {
        return self.imageIconFont(.iconArrowDown, size, color)
    }
    
    class func arrowUp(color: UIColor = .black, size: CGFloat = 16) -> UIImage {
        return self.imageIconFont(.iconArrowUp, size, color)
    }
    
    class func arrowLeft(color: UIColor = .black, size: CGFloat = 16) -> UIImage {
        return self.imageIconFont(.iconArrowLeft, size, color)
    }
}
