//
//  ChoicenessAPI.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/12/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum ChoicenessAPI: SNetworkingProtocol {
    ///  推荐模块运营推荐位
    case recommendSelectSeatList(_ parameters: [String: Any])
    ///  推荐模块用户推荐
    case recommendUserGoods(_ parameters: [String: Any])
    ///  榜单增加埋点数据（收藏，订单提交,分享）
    case rankingListAddBuriedPoint(_ parameters: [String: Any])
    ///  榜单获取分享id密文
    case shareIdCiphertext(_ parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case
             .recommendUserGoods,
             .rankingListAddBuriedPoint,
             .shareIdCiphertext:
            return .post
        default:
            return .get
        }
    }

    var path: String {
        switch self {
        case .recommendSelectSeatList:
            return "app-application-common-api-v2/anonymous/recommendation/seats"
        case .recommendUserGoods:
            return "app-application-common-api-v2/recommendation/user-goods"
        case .rankingListAddBuriedPoint:
            return "app-application-mall-api-v2/anonymous/annual-crunchies/add-buried-point"
        case .shareIdCiphertext:
            return "app-application-mall-api-v2/anonymous/annual-crunchies/get-share-ciphertext"
        }
    }
    var task: Task {
        switch self {
        case .recommendUserGoods(let parameter),
             .rankingListAddBuriedPoint(let parameter),
             .shareIdCiphertext(let parameter):
            return .requestData(parameter.jsonData()!)
        case .recommendSelectSeatList(let parameter):
            return .requestParameters(parameters: parameter, encoding: self.parameterEncoding)
        }
    }
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    ///显示loading
    var showLoading: Bool {
        switch self {
        case .recommendSelectSeatList,
             .recommendUserGoods,
             .rankingListAddBuriedPoint,
             .shareIdCiphertext:
            return false
        }
    }
 
}
