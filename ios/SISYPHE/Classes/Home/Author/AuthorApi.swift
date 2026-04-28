//
//  AuthorApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import Moya

enum AuthorApi: SNetworkingProtocol {
    ///获取作者相关商品(商品列表)
    case getGoodsSimpleListByAuthor(parameters: [String: Any])
    ///获取作者相关商品(作者详情列表)
    case getGoodsListByAuthor(parameters: [String: Any])
    ///获取作者相关文章
    case queryArticleByAuthorCode(parameters: [String: Any])
    ///获取作者详情
    case queryAuthorByCode(parameters: [String: Any])
    /// 请求方法
    var method: Moya.Method {
        switch self {
        case .getGoodsSimpleListByAuthor,
             .queryArticleByAuthorCode,
             .getGoodsListByAuthor:
            return .post
        default:
            return .get
        }
    }
    
    /// 请求地址
    var path: String {
        switch self {
        case .queryAuthorByCode:
            return "app-application-mall-api-v2/anonymous/author/query-author-by-code"
        case .getGoodsSimpleListByAuthor:
            return "app-application-mall-api-v2/anonymous/author/get-goods-pages-by-author"
        case .queryArticleByAuthorCode:
            return "app-application-mall-api-v2/anonymous/author/query-article-by-author-code"
        case .getGoodsListByAuthor:
            return "app-application-mall-api-v2/anonymous/author/get-goods-list-by-author-code"
        }
    }

    /// 请求任务
    var task: Task {
        switch self {
        case .queryAuthorByCode(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)

        case .queryArticleByAuthorCode(parameters: let parameter),
             .getGoodsSimpleListByAuthor(parameters: let parameter),
             .getGoodsListByAuthor(parameters: let parameter):
            return .requestData(parameter.jsonData()!)
        }
    }

    /// 参数编码方式
    var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    /// 是否显示HUD
    var showLoading: Bool {
        switch self {
        default:
            return false
        }
    }

    var cachedPath: String {
        return self.path
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case .queryAuthorByCode(let parameters),
                .getGoodsSimpleListByAuthor(let parameters),
                .queryArticleByAuthorCode(let parameters):
            return parameters
            
        default:
            return nil
        }
    }

    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .queryAuthorByCode:
            return 10 * 60
        case .getGoodsSimpleListByAuthor,
                .queryArticleByAuthorCode:
            return 30 * 60
            
        default:
            return 0
        }
    }
}
