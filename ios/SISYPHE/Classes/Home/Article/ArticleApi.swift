//
//  ThemeApi.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/28.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum ArticleApi: SNetworkingProtocol {
    case getBookList(params: [String: Any])
    ///文章点赞
    case addBookListThumbs(params: [String: Any])
    ///文章收藏
    case addBookListCollection(params: [String: Any])
    case getbooklistnewShare(_ params: [String: Any]) // 分享文章成功后计次
    case getbooklistCardShare(params: [String: Any]) //分享卡片成功后计次
    ///获取书单分类
    case getArticleCategory
    ///获取书单分类过滤
    case getArticleFilterCategory
    ///书单 分类-分类
    case getFocusCategoryBookList(params: [String: Any])
    ///书单 分类-热门
    case getFocusCategoryHotBookList(params: [String: Any])
    ///获取书单分类（三四级）
    case getBookListCategory(params: [String: Any])
    ///获取书单分类（二三四级）
    case getBookListCategoryTwoThreeFour(params: [String: Any])
    ///获取专栏分类
    case getColumnCategory
    ///根据类目获取文章列表
    case getArticleList(params: [String: Any])
    ///收藏文章列表
    case getCollectionArticleList(params: [String: Any])
    ///点赞文章列表
    case getThumbArticleList(params: [String: Any])
    /// 收藏视频列表
    case getCollectionVideoList(params: [String: Any])
    /// 点赞视频列表
    case getThumbVideoList(params: [String: Any])
    ///获取商品文章推荐
    case getArticleListBySpuCode(params: [String: Any])
    ///查询文章详情
    case queryArticleAppDetail(params: [String: Any])
    ///查询文章热度
    case queryArticleAppDetailHot(params: [String: Any])
    ///查询视频热度
    case queryVideoAppDetailHot(params: [String: Any])
    var method: Moya.Method {
        switch self {
        case .getbooklistnewShare,
             .getbooklistCardShare,
             .queryArticleAppDetail,
             .queryArticleAppDetailHot,
             .getColumnCategory,
             .getArticleCategory,
             .getArticleFilterCategory:
            return .get
        default:
            return .post
        }
    }

    var path: String {
        switch self {
        case .getBookList:
            return "app-application-mall-api-v2/anonymous/goods/get-goods-by-spus"
        case .addBookListThumbs:
            return "app-application-content-api-v2/content/article/article-thumb-up"
        case .addBookListCollection:
            return "app-application-content-api-v2/content/article/article-collection"
        case .getbooklistnewShare:
            return "app-application-content-api-v2/anonymous/content/bookList/share"
        case .getbooklistCardShare:
            return "app-application-content-api-v2/anonymous/content/bookList/book-list-poster-sharing-count"
        case .getBookListCategory:
            return "app-application-content-api-v2/anonymous/content/article-category/query/query-super-position-book-categories"
        case .getBookListCategoryTwoThreeFour:
            return "app-application-content-api-v2/anonymous/content/article-category/query/query-collapse-book-categories"
        case .getColumnCategory:
            return "app-application-content-api-v2/anonymous/content/article-category/query/get-column-category"
        case .getArticleList:
            return "app-application-content-api-v2/anonymous/content/article/query/query-article-list-by-category"
        case .getCollectionArticleList:
            return "app-application-common-api-v2/anonymous/interaction/query-collection-article-list"
        case .getThumbArticleList:
            return "app-application-common-api-v2/anonymous/interaction/query-thumbs-article-list"
        case .getArticleListBySpuCode:
            return "app-application-content-api-v2/anonymous/content/article/query/query-article-list-by-spu-code"
        case .queryArticleAppDetail:
            return "app-application-content-api-v2/anonymous/content/article/query/query-article-app-detail"
        case .queryArticleAppDetailHot:
            return "app-application-content-api-v2/anonymous/content/article/query/query-article-app-detail-hot"
        case .getArticleCategory:
            return "app-application-content-api-v2/anonymous/content/article-book-catalogue/query/query-original-book-categories"
        case .getArticleFilterCategory:
            return "app-application-content-api-v2/anonymous/content/article-book-catalogue/query/query-original-filter-book-categories"
        case .getFocusCategoryBookList:
            return "app-application-content-api-v2/anonymous/content/article-book/query/level-by-category"
        case .getFocusCategoryHotBookList:
            return "app-application-content-api-v2/anonymous/content/article-book/query/hot-by-category"
        case .getCollectionVideoList:
            return "app-application-common-api-v2/anonymous/interaction/query-collection-video-content-list"
        case .getThumbVideoList:
            return "app-application-common-api-v2/anonymous/interaction/query-thumbs-video-content-list"
        case .queryVideoAppDetailHot:
            return "app-application-content-api-v2/anonymous/video/get-video-content-view-hot-by-id"
        }
    }

    var task: Task {
        switch self {
        ///post
        case .getBookList(params: let params),
             .getArticleList(params: let params),
             .getCollectionArticleList(params: let params),
             .getThumbArticleList(params: let params),
             .addBookListCollection(params: let params),
             .addBookListThumbs(params: let params),
             .getArticleListBySpuCode(params: let params),
             .getBookListCategory(params: let params),
             .getBookListCategoryTwoThreeFour(params: let params),
             .getFocusCategoryHotBookList(params: let params),
             .getFocusCategoryBookList(params: let params),
             .getCollectionVideoList(params: let params),
             .getThumbVideoList(params: let params),
             .queryVideoAppDetailHot(params: let params):
            return .requestData(params.jsonData()!)
        ///get
        case .getbooklistnewShare(let params),
             .getbooklistCardShare(let params),
             .queryArticleAppDetail(let params),
             .queryArticleAppDetailHot(let params):
            return .requestParameters(parameters: params, encoding: self.parameterEncoding)
        ///get无参数
        case .getColumnCategory,
                .getArticleCategory,
                .getArticleFilterCategory:
            return .requestPlain
        }
    }

    //请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }

        return JSONEncoding.default
    }

    ///显示loading
    var showLoading: Bool {
        switch self {
        case .getBookList(let params):
            if let showsLoading = params["showsLoading"] as? Bool {
                return showsLoading
            }
        default:
            return false
        }
        return false
    }
    
    var cachedPath: String {
        switch self {
        case .getBookListCategory,
                .getArticleFilterCategory,
                .getArticleCategory,
                .getColumnCategory:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case .getBookListCategory(let parameters):
            return parameters
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .getBookListCategory,
                .getColumnCategory:
            return 30 * 60
        case .getArticleFilterCategory:
            // 获取书单分类过滤 1d
            return 60 * 60 * 24
        case .getArticleCategory:
            // 获取书单分类 1d
            return 60 * 60 * 24
        default:
            return 0
        }
    }
}
