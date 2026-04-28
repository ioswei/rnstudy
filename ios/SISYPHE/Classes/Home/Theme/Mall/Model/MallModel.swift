//
//  MallModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit
class Banner: HandyJSON, Equatable {
    
    required init() {}
    var type = ""
    /// 上架状态(1=上架、0=下架、-1=待上架) ,
    var available = 1
    /// 上架时间
    var availableTime = ""
    /// 创建时间
    var createTime = ""
    /// id
    var id = 0
    /// 图片地址
    var imgUrlList: [String] = []
    /// banner标题
    var name = ""
    /// 页面ID
    var pageId = 0
    /// 跳转值名称
    var skipName = ""
    /// 跳转类型 1外部链接 2APP内书单详情 3APP书 4非书
//    var skipType = 1
    /// 跳转子类型（1.图书；3.文创,少儿馆）
    var subSkipType = 0
    var linkType: QNewLinkType = .NONE
    /// 跳转值 skip_type=1时为url，2、3时为id
    var skipValue = ""
    var subSkipValue = ""
    /// 上架排序
    var sort = 0
    /// 下架时间
    var unavailableTime = ""
    ///获取的图片背景
    var bannerbgColor: UIColor?
    /// 图片背景
    var backgroundColor: String?
    //字体颜色，1,"黑色" (2,"白色")
    var fontColor: Int = 2
    ///聚焦标题根据banner变化改变字体
    var segmentColor: UIColor?
    
    /// 瓦片图片
    var patchImage = ""

    /// 精选好物
    var imgUrl = ""
    /// 营销楼层图片
    var recommendImage = ""
    func didFinishMapping() {
        self.getbgColor()
    }
    // 读取图片背景主色
    private func getbgColor() {
        if self.backgroundColor?.isEmpty != nil {
            if fontColor == 2 {
                self.segmentColor = .white
            } else {
                self.segmentColor = .black
            }
            self.bannerbgColor = UIColor.init(hexString: self.backgroundColor!)
        }
    }

    static func == (lhs: Banner, rhs: Banner) -> Bool {
        return  lhs.id == rhs.id && lhs.imgUrl == rhs.imgUrl
    }
}

