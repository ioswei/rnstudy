//
//  QColor.swift
//  SISYPHE
//
//  Created by Link on 2023/3/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

// red,blue,yellow,purple,green,default
enum ColorType: String, HandyJSONEnum {
    case none = "default"
    case red = "red"
    case blue = "blue"
    case yellow = "yellow"
    case purple = "purple"
    case green = "green"
    
    /// ugc专用,可以同none默认色一起处理
    case gray = "gray" // 新增灰色，非后台用
    
    /// UGC颜色
    func getUGCBookColorString() -> String {
        switch self {
        case .none:
            return "#FAF5E7"
        case .red:
            return "#F6EEEE"
        case .blue:
            return "#E0EAF3"
        case .yellow:
            return "#FBF3E7"
        case .purple:
            return "#F3EEF6"
        case .green:
            return "#E9F5EB"
        case .gray:
            return "#EBEBEB"
        }
    }
    
    /// 榜单分类畅销颜色
    func getRankCategoryBookcCgcolor() -> [CGColor] {
        switch self {
        case .none,.gray:
            return [UIColor.adapterColor("#B6B6B6").cgColor, UIColor.adapterColor("#000000",0.84).cgColor]
        case .red:
            return [UIColor.adapterColor("#5A0500").cgColor, UIColor.adapterColor("#000000",1.0).cgColor]
        case .blue:
            return [UIColor.adapterColor("#002661").cgColor, UIColor.adapterColor("#000000",1.0).cgColor]
        case .yellow:
            return [UIColor.adapterColor("#774406").cgColor, UIColor.adapterColor("#000000",1.0).cgColor]
        case .purple:
            return [UIColor.adapterColor("#593B6A").cgColor, UIColor.adapterColor("#000000",1.0).cgColor]
        case .green:
            return [UIColor.adapterColor("#3A4E40").cgColor, UIColor.adapterColor("#000000",1.0).cgColor]
        }
    }
    
    /// 榜单头部颜色
    func getRankDetailTopColorString() -> [String] {
        switch self {
        case .none,.gray:
            return ["#FAF5E7"]
        case .red:
            return ["#FAF5E7"]
        case .blue:
            return ["#FAF5E7"]
        case .yellow:
            return ["#FAF5E7"]
        case .purple:
            return ["#FAF5E7"]
        case .green:
            return ["#FAF5E7"]
        }
    }
    
    /// UGC广场背景颜色
    func getUGCBookBackImage() -> UIImage {
        switch self {
        case .none:
            return DigestBookBackManager.single.defaultImage ?? UIImage()
        case .red:
            return DigestBookBackManager.single.redImage ?? UIImage()
        case .blue:
            return DigestBookBackManager.single.blueImage ?? UIImage()
        case .yellow:
            return DigestBookBackManager.single.yellowImage ?? UIImage()
        case .purple:
            return DigestBookBackManager.single.purpleImage ?? UIImage()
        case .green:
            return DigestBookBackManager.single.greenImage ?? UIImage()
        case .gray:
            return DigestBookBackManager.single.grayImage ?? UIImage()
        }
    }
    
    /// 榜单头部颜色
    func getKeyNewBookColorString() -> String {
        switch self {
        case .none,.gray:
            return "#494C4E"
        case .red:
            return "#793735"
        case .blue:
            return "#1B4F71"
        case .yellow:
            return "#A98713"
        case .purple:
            return "#524B62"
        case .green:
            return "#3E604F"
        }
    }
}
