//
//  MallFocusImage.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class MallFocusImage: HandyJSON {
    
    /// 背景颜色图片
    var colorImg = ""
    /// 焦点图
    var focusImg = ""
    /// 跳转页面名称
    var skipName = ""

    var linkType:QNewLinkType = .NONE
    
    /// 跳转值
    var skipValue = ""
    /// 副标题
    var subtitle = ""
    /// 标题
    var title = ""
    /// 类型：0.展台式； 1.通屏式；
    var type = 1
    /// 跳转子类型
    var subSkipType = 0
    /// 顶部文字图标样式：0黑色，1白色
    var topWordIconStyle = 0

    required init() {}
}
