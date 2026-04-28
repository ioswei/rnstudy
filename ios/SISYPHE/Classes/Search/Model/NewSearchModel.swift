//
//  NewSearchModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QWidthScreen
import Foundation

// 底纹词
class ShadingWordModel: HandyJSON, Codable, Equatable {
    static func == (lhs: ShadingWordModel, rhs: ShadingWordModel) -> Bool {
        return lhs.shadingKey == rhs.shadingKey
    }

    /// 词条
    var shadingKey = ""
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let shadingKey = try? container.decode(String.self, forKey: CodingKeys.shadingKey) {
            self.shadingKey = shadingKey
        }
    }
    
    required init() {}
}

// 联想词
class AssociateWordModel: HandyJSON {
    /// 是否被限制，如果被限制，表示当前输入内容包含违禁词 false是限制
    var restricted = true
    /// 响应结果
    var result: [ConnectWord]?
   
    required init() {}
}

// 联想词子model
class ConnectWord: HandyJSON {
    
    /// 联想词编码，如果是点击词条进行搜索，需要携带当前参数
    var associationKey = ""
    /// 带高亮的联想词
    var associationalTag = [String]()
    /// 联想词 , 在实际搜索时传递此字段
    var associationalWord = ""
   
    required init() {}
}

// 搜索基本信息
class SearchBaseInfoModel: HandyJSON {
    /// 搜索历史
    var searchHistory: [String]?
    /// 搜索发现
    var discovery: [SearchDiscoveryModel]?
   
    required init() {}
}

class SearchDiscoveryModel: HandyJSON {
    /// 词条组
    var detailList: [Discovery] = []
    /// 词条组标题
    var discoveryGroupTitle = ""
   
    required init() {}
}

class Discovery: HandyJSON {
    // 词条
    var discoveryKey = ""
    // 商品组id
    var goodsGroupId = ""
    // 商品组名称
    var goodGroupsName = ""
    // 商品id
    var goodsId = 0
    // 商品spu
    var goodsSpu = ""
    // 是否显示热标记
    var hotTag = false
    // 跳转类型
    var linkType: QNewLinkType = .NONE
    var linkResourceId = "" // 跳转关联ID
    var linkResourceName = "" // 跳转关联名称
    // 当linkType = ACTIVITY_LINK,取这个值
    var skipValue = "" //跳转链接
    // 埋点用
    var skipName = ""
    
    // 商品类型 1:图书 2:咖啡 3:文创
    var goodType = 0
    // 词条标签
    var tagName = ""
    // 词条颜色浅色：lightColor、深色：darkColor
    var tagColor = ""
    /// =====本地字段
    var index = 0
    
    required init() {}
}

/// 搜索结果 --- 一级
class SearchResult: HandyJSON {
    // 是否被限制，如果被限制，表示当前输入内容包含违禁词 false是限制
    var restricted = true
    // 商品页结果 - 兼容 少儿 文创
    var good = Good()
    // 链路
    var trace = ""
    
    //2.7.0
    /// 是否有下页
    var hasNext = true
    ///结果列表
    var results = [NewSResultModel]()
    // 是否被限制，如果被限制，表示当前输入内容包含违禁词 true是限制
    var restrict = false
    ///当前页数
    var pageNum = 0
    ///分页数量
    var pageSize = 10
    
    required init() {}
}

class Good: HandyJSON {
    
    var goodsPage = SearchGoodsData()
    
    required init() {}
}

class UGCSearchRecommendModel: HandyJSON {
    /// 近期热门 , 可能为空集合
    var hots = [GoodsResultModel]()
    /// 可能会选择 , 可能为空集合
    var maybeChoice = [GoodsResultModel]()
    /// 历史记录
    var history = [String]()
    
//    /// ugc历史模型
//    var historyModel = UGCSearchHistroyModel()
//
//    func didFinishMapping() {
//
//    }
    
    static func calculateHistoryFrame(history: [String], isOpen: Bool) -> UGCSearchHistroyModel {
        let ugcModel = UGCSearchHistroyModel()
        ugcModel.isOpen = isOpen
        var x:CGFloat = 16
        var y:CGFloat = 0
        let height:CGFloat = 30
        var line = 0
        
        var array = [UGCHistroyViewModel]()
        for wordString in history {
            let viewModel = UGCHistroyViewModel()
            viewModel.history = wordString
            let titleWidth = NSString(string: wordString).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: 22.fit),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xLight(14)],
                context: nil
            ).width
            var width = titleWidth+25
            if width > QWidthScreen - 32 {
                width = QWidthScreen - 32
            }
            let maxX = x + width
            if maxX > QWidthScreen - 16 {
                line = line + 1
                if line > 1 { // 超过2行
                    ugcModel.isCanOpen = true
                    if !isOpen { // 非展开的情况,只展示2行，抛弃其他行数，并且展示展开按钮
                        break
                    }
                }
                
                x = 16
                y = y + height + 12
            }
            viewModel.wordFrame = CGRect(x: x, y: y, width: width, height: height)
            x = x + width + 12
            array.append(viewModel)
        }
        
        if ugcModel.isCanOpen { // 展开情况按钮位置
            let width = height
            let maxX = x + width
            if maxX > QWidthScreen - 16 {
                x = 16
                y = y + height + 12
            }
            ugcModel.actionFrame = CGRect(x: x, y: y, width: width, height: height)
        }
        
        ugcModel.history = array
        
        return ugcModel
    }
    
    required init() {}
}

class UGCSearchHistroyModel: HandyJSON {
    /// 历史记录
    var history = [UGCHistroyViewModel]()
    /// 是否可以展开
    var isCanOpen = false
    /// 是否是展开状态
    var isOpen = false
    
    /// 开关按钮frame，当isCanOpen = true
    var actionFrame: CGRect = .zero
    
    required init() {}
}

class UGCHistroyViewModel: HandyJSON, Equatable {
    static func == (lhs: UGCHistroyViewModel, rhs: UGCHistroyViewModel) -> Bool {
        return lhs.history == rhs.history
    }
    
    var history = ""
    var wordFrame: CGRect = .zero
    required init() {}
}

class BestMatchModel: HandyJSON {
    ///搜索广告位
    var advertisementRespDTO = AdvertisementRespDTO()
    ///作者
    var author: BestAuthorModel?
    ///商品最佳匹配
    var bestMatchFofGoods: GoodsResultModel?
    ///文章最佳匹配
    var bestMatchForArticle: ArticleListModel?
    ///出版社
    var press: BestPressModel?
    ///主题标签
    var tagList = [BestTagListModel]()
    ///是否运营干预,true表示最高优先级展示
    var intervention = false
    ///是否被限制，如果被限制，表示当前输入内容包含违禁词 false是限制
    var restricted = true
    ///搜索工具栏模型
    var featureModel: SearchFeatureModel?
    
    required init() {}
}

class AdvertisementRespDTO: HandyJSON {
    ///广告位图片
    var advertisementImgUrl = ""
    ///跳转枚举字符
    var linkType: QNewLinkType = .NONE
    ///跳转页面名称
    var skipName = ""
    ///跳转页面值（跳转值）
    var skipValue = ""
    ///跳转子类型（1：文创，3：商品）
    var subSkipType = 0
    ///跳转值子参数 如主题标签页的分类编码
    var subSkipValue = ""
    
    required init() {}
}

class BestAuthorModel: HandyJSON {
    
    var uuid = UUID()
    ///作者编码
    var authorCode = ""
    ///作者
    var authorName = ""
    ///作者类型,直接中文展示: 1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释
    var authorType = 1
    ///代表作
    var masterpiece = ""

    required init() {}
}

class BestPressModel: HandyJSON {
    var uuid = UUID()
    ///查询所属出版社的图书关键词
//    var pressName = ""
    ///搜索展示名称
    var pressSearchName = ""
    ///搜索展示品牌
    var pressSearchType = ""

    required init() {}
}

class BestTagListModel: HandyJSON {
    ///包含商品数量
    var amount = ""
    ///商品封面图片
    var appImgUrl = [String]()
    ///一级分类编码
    var firstCategoryCode = ""
    ///标签编码
    var tagCode = ""
    ///标签名称
    var tagName = ""

    required init() {}
}


//MARK: - 2.7.0 通用搜索结果
class NewSResultModel: HandyJSON, Equatable {
    
    /// 推荐词
    var recommendInfo = ""
    /// 书封展示导购类标签:独家,新品,人气
    var guideTag = ""
    /// 滚动的决策引导文案（多个）
    var rollingCopyList = [String]()
    /// 排行榜
    var rankInfo = ""
    /// 价格
    var price: Double = 0.0
    var priceFormat = ""
    /// spu编码
    var spuCode = ""
    /// 类型
    var spuType = 1
    /// 营销类标签（多个）
    var marketingTagList = [String]()
    /// 标题
    var title = ""
    /// 书封
    var imgUrl = ""
    /// 是否预售
    var presale = false
    /// 是否售罄 true:卖完了,false:可以加入购物车
    var soldOut = false
    /// 图书：作者和出版社，文创：暂无
    var goodsInfo = ""
    
    static func == (lhs: NewSResultModel, rhs: NewSResultModel) -> Bool {
        return lhs.spuCode == rhs.spuCode
    }
    
    func didFinishMapping() {
        priceFormat = String(format: "%.2f", price)
    }
    
    required init() {}
}

//MARK: - 2.7.0 通用搜索 最佳匹配
class NewBestMatchModel: HandyJSON {
    ///搜索广告位
    var advertisementRespDTO = AdvertisementRespDTO()
    ///作者
    var author: BestAuthorModel?
    ///商品最佳匹配
    var bestMatchFofGoods: NewSResultModel?
    ///文章最佳匹配
    var bestMatchForArticle: ArticleListModel?
    ///出版社
    var press: BestPressModel?
    ///主题标签
    var tagList = [BestTagListModel]()
    ///是否运营干预,true表示最高优先级展示
    var intervention = false
    ///是否被限制，如果被限制，表示当前输入内容包含违禁词 true是限制
    var restrict = false
    ///搜索工具栏模型
    var featureModel: SearchFeatureModel?
    
    required init() {}
}
