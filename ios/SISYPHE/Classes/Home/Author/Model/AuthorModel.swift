//
//  AuthorModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

///作者名称类型
enum AuthorNameType: Int, HandyJSONEnum {
    case NAME = 0              /*名称*/
    case NICKNAME = 1          /*别名/曾用名*/
    case TRANSLATION = 2       /*译名*/
    case FOREIGN_NAME = 3      /*外文名*/
    case DOMESTIC_NAME = 4     /*国内惯称*/
}
///国籍类型
enum AuthorCountryType: String, HandyJSONEnum {
    case COUNTRY        /*国籍*/
    case DYNASTY        /*朝代*/
}
///作者模型
class AuthorModel: HandyJSON {
    /// 评论数
    var commentNum: Int = 0
    var commentNumStr: String {
        return commentNum < 1000 ? "\(commentNum)" : "999+"
    }
    ///作者简介
    var authorBrief = ""
    ///作者编码
    var authorCode = ""
    ///作者名称
    var authorName = ""
    ///作者类型 会有多个 1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释
    var authorType: Int = 1
    ///国籍
    var nationality: String?
    /// 代表作
    var masterpiece = ""
    ///作者名称类型
    var authorNameType: AuthorNameType = .NICKNAME
    ///笔名
    var authorPenName: String?
    ///状态(0:正常 1:停用)
    var authorStatus: Int = 0
    ///国籍简写
    var nationalityShortName: String?
    ///作者详情
    ///国籍
    var countryRes: AuthorCountryModel?
    ///作者名称集合（别名，曾用名，外文名，中文名）
    var authorNames: [AuthorSubModel]?
    ///性别 0:男 1:女
    var gender: Int = 0
    ///是否国外作者 1:是 0 不是
    var isForeigner: Bool = false
    ///作者英文名称
    var englishName: String?
    ///作者别名曾用名
    var alias: String?
    ///作者封面图
    var imgUrl: String?
    ///获奖记录
    var honor: String?
    ///生日
    var birthday: String?
    ///去世日期
    var deathDate: String?
    ///分享url
    var shareUrl: String?
    var showBookAuthorName: String = ""
    func didFinishMapping() {
        var name = ""
        if let nationality = self.nationality, nationality.count > 0 {
            name += "[\(nationality)]"
        }
        name += self.authorName
        self.showBookAuthorName = name
        
        
        if let nationalityShortName = self.nationalityShortName, nationalityShortName.count > 0 {
            self.nationality = nationalityShortName //订单模块的国籍简写字段不一样
        }

        if let nameModel = self.authorNames?.first(where: {$0.authorNameType == .NICKNAME}) {
            self.alias = nameModel.authorName
        }
        if let nameModel = self.authorNames?.first(where: {$0.authorNameType == .FOREIGN_NAME}) {
            self.englishName = nameModel.authorName
        }
    }
    func mapping(mapper: HelpingMapper) {
        mapper <<<
            shareUrl <-- "h5Url"
        mapper <<<
            imgUrl <-- "coverImgAddress"
        mapper <<<
            birthday <-- "birthDate"
        mapper <<<
            honor    <-- "awardRecord"
    }


    /// 过滤作译者
    /// - Parameter authors: [AuthorModel]
    /// - Returns: [AuthorModel]
    class func filterAuthors(at authors: [AuthorModel]?) -> [AuthorModel] {
        if let authors = authors {
            return authors
        }
        return [AuthorModel]()
    }
    /// 1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释
    class func filterAuthorTitle(at author: AuthorModel?) -> String {
        if let author = author {
            if author.authorType == 1 {
                return "作　者："
            }else if author.authorType == 4 {
                return "绘　者："
            }else if author.authorType == 3 {
                return "编　者："
            }else if author.authorType == 2 {
                return "译　者："
            }else if author.authorType == 7 {
                return "校　注："
            }else if author.authorType == 8 {
                return "注　释："
            }
        }
        return ""
    }

    /// 作译者拼接
    /// - Parameter authors: [AuthorModel]
    /// - Returns: String?
    class func joinedAuthorName(at authors: [AuthorModel], _ hasShowAuthorType:Bool = true) -> String {
        var nameArray = [String]()
        for (index,model) in authors.enumerated() {
            var name = ""
            if let nationality = model.nationality, nationality.count > 0 {
                name += "[\(nationality)]"
            }
            name += model.authorName
            if index == authors.count - 1 {
                if model.authorType == 1 {
                    /// 作者不展示著
//                    if hasShowAuthorType {
//                        name += " 著"
//                    } else {
//                        name += " "
//                    }
                    name += ""
                } else if model.authorType == 2 {
                    name += " 译"
                } else if model.authorType == 3 {
                    name += " 编"
                } else if model.authorType == 4 {
                    name += " 绘"
                } else if model.authorType == 7 {
                    name += " 校注"
                } else if model.authorType == 8 {
                    name += " 注"
                }
            }
            nameArray.append(name)
        }
        return nameArray.joined(separator: " ")
    }
    
    /// 作译者拼接
    /// - Parameter authors: [AuthorModel]
    /// - Returns: String?
    class func joinedAuthorNamePart1(at authors: [AuthorModel], _ hasShowAuthorType:Bool = true) -> String {
        let arr0 = authors.filter { $0.authorType == 1 }
        if arr0.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr0)
        }
        
        let arr2 = authors.filter { $0.authorType == 4 }
        if arr2.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr2)
        }
        
        let arr1 = authors.filter { $0.authorType == 3 }
        if arr1.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr1)
        }
        
        
        return ""
    }
    
    /// 作译者拼接
    /// - Parameter authors: [AuthorModel]
    /// - Returns: String?
    class func joinedAuthorNamePart2(at authors: [AuthorModel], _ hasShowAuthorType:Bool = true) -> String {
        let arr0 = authors.filter { $0.authorType == 2 }
        if arr0.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr0)
        }
        
        let arr1 = authors.filter { $0.authorType == 7 }
        if arr1.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr1)
        }
        
        let arr2 = authors.filter { $0.authorType == 8 }
        if arr2.count != 0 {
            return AuthorModel.joinedAuthorName(at: arr2)
        }
        return ""
    }
    
    required init() {}
}

class AuthorSubModel: HandyJSON {
    ///作者名称
    var authorName = ""
    ///作者名称类型
    var authorNameType: AuthorNameType = .NICKNAME
    required init() {}
}

class  AuthorCountryModel: HandyJSON {
    ///国籍编码
    var configCountryCode = ""
    ///国籍名称
    var configCountryName = ""
    ///国籍简称
    var configCountryShortName = ""
    ///国籍类型
    var configCountryType: AuthorCountryType = .COUNTRY
    required init() {}
}

///作者商品模型
class AuthorGoodsModel: HandyJSON, Equatable {
    static func == (lhs: AuthorGoodsModel, rhs: AuthorGoodsModel) -> Bool {
        return lhs.spuCode == rhs.spuCode
    }
    required init() {}
    /// 作家信息
//    var authors: [AuthorModel]?
    var authorAdapter: [AuthorModel]?
    var showAuthor = [AuthorModel]()  //展示作者信息(有作者展示作者，没有作者展示译者),
    /// 是否过期
    var ifExpired = false
    /// 商品上架状态：0.全部下架；1.部分下架；2上架；
    var spuPublishStatus = 0
    /// SPU状态：0正常1下架2缺货3已删除 ,
    var spuStatus: Int = 0  //
    /// 价格
    var price = 0.0
    /// 商品spuCode
    var spuCode = ""
    /// 商品名称
    var spuName = ""
    ///是否是预售
    var spuAdvanceSale: Int = 0
    /// 图书
    var spuType: Int = 1
    /// 作者信息
    var authorName = ""
    /// 商品图片
    var appImgUrl: String?
    /// 出版社名称
    var pressName: String?
    /// 是否售罄
    var ifSoldOut = false
    /// sku信息
    ///  当前作者书本参与的类型  译者 参与翻译   校注 参与校注   注释 参与注释
    var goodsRelatedAuthorType = 0
    var showGoodsRelatedTitle = ""
    ///商品开售状态：0.未开售；1.全部SKU开售；2.部分SkU开售"
    var onSaleStatus: Int = 1
    var lifeModel: LifeModel?
    var authorDisplayText: String {
        if self.showAuthor.count <= 0 {
            return ""
        }
        return AuthorModel.joinedAuthorName(at: self.showAuthor)
    }
    /// 商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    
    /// 商品打标 - 1.15.0
    var spuSubjectTag: GoodsTagModel = GoodsTagModel()
    
    func convertToGoodsResultModel()->GoodsResultModel {
        let goodsModel:GoodsResultModel = GoodsResultModel()
        goodsModel.spuType = spuType
        goodsModel.appShowName =  spuName
        goodsModel.spuAdvanceSale = spuAdvanceSale
        goodsModel.onSaleStatus = onSaleStatus
        goodsModel.salePrice = price
        goodsModel.minSalePrice = price
        goodsModel.maxSalePrice = price
        goodsModel.spuAdvanceSale = spuAdvanceSale
        goodsModel.goodsActivityDTOS = goodsActivityDTOS
        goodsModel.appImgUrl = appImgUrl
        goodsModel.showAuthor = showAuthor
        goodsModel.authorName = authorName
        goodsModel.pressName = pressName
        goodsModel.spuSubjectTag = spuSubjectTag
        return goodsModel
    }

    func didFinishMapping() {
        
        self.showAuthor = AuthorModel.filterAuthors(at: self.authorAdapter)
        
        var title = ""
        if self.goodsRelatedAuthorType == 2 {
            title = "参与翻译"
        }else if self.goodsRelatedAuthorType == 7 {
            title = "参与校注"
        }else if self.goodsRelatedAuthorType == 8 {
            title = "参与注释"
        }
        self.showGoodsRelatedTitle = title
    }
}

//商品列表
class AuthorGoodsListData: HandyJSON {

    required init() {}
    ///总条数
    var total: Int = 0
    /// 总页数
    var pages: Int = 0
    /// 当前页
    var pageNum: Int = 0
    /// 是否有下一页
    var hasNextPage: Bool = false
    /// 是否有上一页
    var hasPreviousPage: Bool = false
    /// 数据列表
    var list: [AuthorGoodsModel]?
    ///是否是最后一页
    var isLastPage: Bool = false
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.list <-- "records"
        mapper <<< self.pageNum <-- "current"
    }
    func didFinishMapping() {
        self.isLastPage = !self.hasNextPage
    }
}


extension AuthorModel {
    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.authorCode = self.authorCode
        shareModel.title = self.authorName
        shareModel.urlTitle = self.authorName
        shareModel.desc = self.authorBrief
        shareModel.avatarUrl = self.imgUrl ?? ""
        shareModel.shareUrl = self.shareUrl
        return shareModel
    }
}

