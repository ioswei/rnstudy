//
//  QData+Exp.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/29.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON
import UIKit

/// 商城首页颜色存储最大值
let bannerScrollbackColorMax = 18
/// 商品详情颜色存储最大值
let prodctDetilbackColorMax = 120
/// 主题颜色存储最大值
let themebackColorMax = 68
/// 通用颜色存储最大值
let bookbackColorMax = 120

// MARK: 商品详情

class QDataExtProductDetailbackColorModel: HandyJSON {
    required init() {}
    /// 颜色类别
    var colorType: Int = 0
    /// 地址
    var url: String?
    /// 通用颜色枚举
    var colorEume = ""
}

// MARK: - 商品详情背景颜色缓存

extension QData {
    
    /// 新商品详情背景颜色类型
    static func insertNewProdctDetailbackColor(url: String?, adapterColor: String) {
        if url == nil {
            return
        }
        let color = QDataExtProductDetailbackColorModel()
        color.url = url?.si.md5()
        color.colorEume = adapterColor
        let productDetailBackgoundColorskeys = QKeys.newProductDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel] {
            if colors.contains(where: { $0.url == url?.si.md5() }) {
                return
            }
            if colors.count >= prodctDetilbackColorMax {
                colors.removeFirst()
            }
            colors.append(color)
            self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        } else {
            self.cache.set(string: [color].toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        }
    }
    
    /// 新版商品详情获取颜色
    /// - Parameter url: 图片地址
    /// - Returns: 颜色 十六进制
    static func fetchNewProdctDetailbackColor(url: String?) -> String {
        let productDetailBackgoundColorskeys = QKeys.newProductDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel],
           let index = colors.firstIndex(where: { $0.url == url?.si.md5() })
        {
            let colorEume = colors[index].colorEume
            if index != colors.count - 1 {
                colors.swapAt(index, colors.count - 1)
                self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
            }
            return colorEume
        }
        return "#FAFAFA"
    }
    
    /// 新版查找新版商品详情图片颜色是否存在
    static func isFindNewProdctDetailbackColor(url: String?) -> Bool {
        let productDetailBackgoundColorskeys = QKeys.newProductDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        guard let colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel]
        else { return false }
        return colors.contains(where: { $0.url == url?.si.md5() })
    }
    
    /// 新增商品详情背景颜色类型
    static func insertProdctDetailbackColor(url: String?, type: BookDetailColorType?) {
        if url == nil || type == nil {
            return
        }
        
        let color = QDataExtProductDetailbackColorModel()
        color.url = url?.si.md5()
        color.colorType = type?.rawValue ?? 0
        
        let productDetailBackgoundColorskeys = QKeys.productDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel] {
            if colors.contains(where: { $0.url == url?.si.md5() }) {
                return
            }
            if colors.count >= prodctDetilbackColorMax {
                colors.removeFirst()
            }
            colors.append(color)
            self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        } else {
            self.cache.set(string: [color].toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        }
    }
    
    /// 获取商品详情图片颜色类型
    static func fetchProdctDetailbackColor(url: String?) -> Int {
        let productDetailBackgoundColorskeys = QKeys.productDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel],
           let index = colors.firstIndex(where: { $0.url == url?.si.md5() })
        {
            let type = colors[index].colorType
            if index != colors.count - 1 {
                colors.swapAt(index, colors.count - 1)
                self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
            }
            return type
        }
        return 0
    }
    
    /// 查找商品详情图片颜色类型
    static func isFindProdctDetailbackColor(url: String?) -> Bool {
        let productDetailBackgoundColorskeys = QKeys.productDetailImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        guard let colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel]
        else { return false }
        return colors.contains(where: { $0.url == url?.si.md5() })
    }
}

// MARK: - 主题颜色缓存

extension QData {
    /// 新增商品详情背景颜色类型
    static func insertThemebackColor(url: String?, type: BookDetailColorType?) {
        if url == nil || type == nil {
            return
        }
        
        let color = QDataExtProductDetailbackColorModel()
        color.url = url?.si.md5()
        color.colorType = type?.rawValue ?? 0
        
        let productDetailBackgoundColorskeys = QKeys.themeImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel] {
            if colors.contains(where: { $0.url == url?.si.md5() }) {
                return
            }
            if colors.count >= themebackColorMax {
                colors.removeFirst()
            }
            colors.append(color)
            self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        } else {
            self.cache.set(string: [color].toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        }
    }
    
    /// 获取商品详情图片颜色类型
    static func fetchThemebackColor(url: String?) -> Int {
        let productDetailBackgoundColorskeys = QKeys.themeImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel],
           let index = colors.firstIndex(where: { $0.url == url?.si.md5() })
        {
            let type = colors[index].colorType
            if index != colors.count - 1 {
                colors.swapAt(index, colors.count - 1)
                self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
            }
            return type
        }
        return 0
    }
    
    /// 查找商品详情图片颜色类型
    static func isFindThemebackColor(url: String?) -> Bool {
        //        return false
        let productDetailBackgoundColorskeys = QKeys.themeImageColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        guard let colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel]
        else { return false }
        return colors.contains(where: { $0.url == url?.si.md5() })
    }
}

// MARK: - 通用书本颜色缓存

extension QData {
    /// 新增商品详情背景颜色类型
    static func insertBookbackColor(url: String?, type: ColorType?) {
        if url == nil || type == nil {
            return
        }
        
        let color = QDataExtProductDetailbackColorModel()
        color.url = url?.si.md5()
        color.colorEume = type?.rawValue ?? ""
        
        let productDetailBackgoundColorskeys = QKeys.bookBackColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel] {
            if colors.contains(where: { $0.url == url?.si.md5() }) {
                return
            }
            if colors.count >= bookbackColorMax {
                colors.removeFirst()
            }
            colors.append(color)
            self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        } else {
            self.cache.set(string: [color].toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
        }
    }
    
    /// 获取商品详情图片颜色类型
    static func fetchBookbackColor(url: String?) -> ColorType {
        let productDetailBackgoundColorskeys = QKeys.bookBackColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        if var colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel],
           let index = colors.firstIndex(where: { $0.url == url?.si.md5() })
        {
            let type = colors[index].colorEume
            if index != colors.count - 1 {
                colors.swapAt(index, colors.count - 1)
                self.cache.set(string: colors.toJSONString() ?? "", forKey: productDetailBackgoundColorskeys)
            }
            return ColorType(rawValue: type) ?? .none
        }
        return ColorType.none
    }
    
    /// 查找商品详情图片颜色类型
    static func isFindBookbackColor(url: String?) -> Bool {
        let productDetailBackgoundColorskeys = QKeys.bookBackColorType.rawValue.si.md5()
        let json = self.cache.string(forKey: productDetailBackgoundColorskeys)
        guard let colors = [QDataExtProductDetailbackColorModel].deserialize(from: json) as? [QDataExtProductDetailbackColorModel]
        else { return false }
        return colors.contains(where: { $0.url == url?.si.md5() })
    }
}
