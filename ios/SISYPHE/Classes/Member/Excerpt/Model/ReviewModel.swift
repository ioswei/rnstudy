//
//  ReviewModel.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ReviewModel: HandyJSON {
    // 时间戳
    var createTime: Double = 0.0
    var ipAddress = ""
    /// ip对应城市
    var ipRegion = ""
    /// 第几页
    var pageNum = ""
    /// 随记
    var reviewContext = ""
    /// 关联书籍信息
    var reviewGoodsInfo:ReviewRelationBookModel = ReviewRelationBookModel()
    var reviewId = ""
    /// 书摘(内容)
    var reviewTitle = ""
    /// 摘抄数量
    var abstractCount = ""
    /// 展示ip
    var showIpAddress = ""
    /// 分享地址
    var codePath: String?
    /// 背景颜色
    var picColour: ColorType = .none
    
    /// 计算书本书摘背景颜色
    var digestContentBackColor: UIColor = .adapterColor("#FFFDF5")
    /// 计算书本背景颜色
    var bookBackColor: UIColor = .adapterColor("#FAF5E7")
    
    //阅读月相关
    ///阅读动态
    /// 发布时间 时间戳
    var lastExamineTime: Double = 0.0
    /// 照片
    var trendsImage = ""
    /// 活动标题
    var activityTitle = ""
    /// 书籍信息
    var goodsInfo:ReviewRelationBookModel = ReviewRelationBookModel()
    /// 书籍信息
    var goodsInfos:[ReviewRelationBookModel] = [ReviewRelationBookModel]()
    /// 位置
    var seat = ""
    ///阅读书单
    /// 推荐语
    var remarks = ""
    /// 书单封面
    var bookListImage = ""
    /// 分享链接
    var shareUrl = ""
    
    func didFinishMapping() {
        if ipRegion.count == 0 {
            showIpAddress = ""
        }else{
            showIpAddress = "来自 " + ipRegion
        }
        bookBackColor = .adapterColor(picColour.getUGCBookColorString())
        switch picColour {
        case .red:
            digestContentBackColor = .adapterColor("#FFF9F9")
        case .blue:
            digestContentBackColor = .adapterColor("#F0F6FC")
        case .yellow:
            digestContentBackColor = .adapterColor("#FFFAF5")
        case .purple:
            digestContentBackColor = .adapterColor("#FCF9FF")
        case .green:
            digestContentBackColor = .adapterColor("#F5FBF6")
        default:
            break
        }
    }
    
    required init() {}
}

class ReviewRelationBookModel: HandyJSON {
    var appImgUrl = ""
    var appShowName = ""
    var authorName = ""
    var pressName = ""
    var spuCode = ""
    var spuType = ""
    //上架状态: 0-全部下架  1-部分下架  2-上架
    var spuPublishStatus = -1
    var displayAppShowName = ""
    
    required init() {}
    func didFinishMapping() {
        if self.appShowName.count > 10 {
            self.displayAppShowName = self.appShowName.prefix(10) + "..."
        } else {
            self.displayAppShowName = self.appShowName
        }
    }
}

class ReviewMainInfoModel: HandyJSON {
    /// 开始天数
    var beginDayCount = 0
    /// 书本总数
    var booksCount = 0
    required init() {}
}
