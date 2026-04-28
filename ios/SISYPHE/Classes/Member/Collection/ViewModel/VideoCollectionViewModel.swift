//
//  VideoCollectionViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/8/31.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import UIKit
import SiSYPHEUIKit

class VideoCollectionViewModel: QViewModel {
    var videoList = [MoreRecommendVideo]()
    
    var userCode: String?
    
    func loadCollectedVideoList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.videoList.count - 1) / 20 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "pageSize": 20]
        if showsLoading {
            parameters.updateValue(showsLoading, forKey: "showsLoading")
        }
        
        parameters.updateValue(false, forKey: "onlyRelease")
        if let code = self.userCode, code != SiSYPHEAuth.userModel?.userCode {
            parameters.updateValue(code, forKey: "userCode")
            parameters.updateValue(true, forKey: "onlyRelease")
        }
        QNetworking.request(ArticleApi.getCollectionVideoList(params: parameters).mapi) { (response) in
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [MoreRecommendVideo].deserialize(from: listModel?.list)
                as? [MoreRecommendVideo] ?? [MoreRecommendVideo]()
                if refresh {
                    self.videoList.removeAll()
                }
                self.videoList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))
                
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 20 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.videoList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取视频列表失败"))
            }
        }
    }
    
    
    func deleteVideo(at index: Int) {
        let videoId = self.videoList[index].videoId
        QNetworking.request(VideoDetailApi.refreshVideoCollectionNum(parameters:  ["videoId": videoId, "oprType": "2"]).mapi) { model in
            if model.code == .success {
                self.resultObject.onNext(.refresh(index))
            } else {
                SIToast.makeToast(model.message ?? "取消收藏失败", .failure)
            }
        }
    }
}
