//
//  VideoDetailApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum VideoDetailApi: SNetworkingProtocol {
    /// 获取视频详情
    case getVideoContentDetail(parameters: [String: Any])
    /// 获取视频热数据
    case getVideoHotData(parameters: [String: Any])
    /// 更新视频收藏数
    case refreshVideoCollectionNum(parameters: [String: Any])
    /// 更新视频点赞数
    case refreshVideoThumbUpNum(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case   .getVideoContentDetail,
                .getVideoHotData,
                .refreshVideoCollectionNum,
                .refreshVideoThumbUpNum:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .getVideoContentDetail:
            return "app-application-content-api-v2/anonymous/video/get-video-content-detail-by-id"
        case .getVideoHotData:
            return "app-application-content-api-v2/anonymous/video/get-video-content-view-hot-by-id"
        case .refreshVideoCollectionNum:
            return "app-application-content-api-v2/video/collect"
        case .refreshVideoThumbUpNum:
            return "app-application-content-api-v2/video/thumbup"
        }
    }
    
    var task: Task {
        switch self {
        case    .getVideoContentDetail(let parameters),
                .getVideoHotData(let parameters),
                .refreshVideoCollectionNum(let parameters),
                .refreshVideoThumbUpNum(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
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
        case  .getVideoContentDetail,
                .getVideoHotData,
                .refreshVideoCollectionNum,
                .refreshVideoThumbUpNum:
            return false
        }
    }
}
