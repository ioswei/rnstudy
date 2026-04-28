//
//  VideoDetailViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification


import Foundation
import Kingfisher

class VideoDetailViewModel: QViewModel {
    
    // 分享
    let videoShareRelay = BehaviorRelay<ShareModel>(value: ShareModel())

    // 视频详情
    let videoDetailRelay = BehaviorRelay<VideoDetailModel>(value: VideoDetailModel())
    func queryVideoContentDetail(videoId: String) {
        let parameters = ["videoId": videoId]
        QNetworking.request(VideoDetailApi.getVideoContentDetail(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: VideoDetailModel.self) {
                    self.videoDetailRelay.accept(dataList)

                    // 分享相关
                    let shareModel = self.videoShareRelay.value
                    shareModel.shareUrl = dataList.shareUrl
                    shareModel.title = dataList.videoBaseFrontDTO.videoTitle
                    shareModel.desc = dataList.videoBaseFrontDTO.videoDescribe
                    shareModel.coverImage = dataList.videoBaseFrontDTO.videoImgUrl
                    shareModel.activityId = videoId
                    shareModel.duration = QTools.dealDurationTime(time: dataList.videoBaseFrontDTO.videoDuration)
                    if let imageUrl = URL(string: dataList.videoBaseFrontDTO.videoImgUrl) {
                        KingfisherManager.shared.retrieveImage(with: imageUrl) { result in
                            switch result {
                            case let .success(imageResult):
                                shareModel.thumbImage = imageResult.image
                                shareModel.videoImage = imageResult.image
                            default:
                                break
                            }
                            self.videoShareRelay.accept(shareModel)
                        }
                    }
                }
            }
        }
    }

    // 获取视频热数据
    let videoHotDataRelay = BehaviorRelay<[VideoHotDataModel]>(value: [VideoHotDataModel]())
    func queryVideoHotData(videoId: [String]) {
        let parameters = ["videoId": videoId]
        QNetworking.request(VideoDetailApi.getVideoHotData(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: VideoHotDataModel.self, data: response.data as? [Any]) {
                    self.videoHotDataRelay.accept(dataList)
                }
            }
        }
    }

    // 视频点赞 ===  oprType 1点赞 2取消点赞
    func videoThumbUp(videoId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        let params = ["videoId": videoId, "oprType": oprType] as [String: Any]
        QNetworking.request(VideoDetailApi.refreshVideoThumbUpNum(parameters: params).mapi) { model in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }

    // 视频收藏 ===  oprType 1收藏 2取消收藏
    func videoCollection(videoId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        let params = ["videoId": videoId, "oprType": oprType] as [String: Any]
        QNetworking.request(VideoDetailApi.refreshVideoCollectionNum(parameters: params).mapi) { model in
            if model.code == .success {
                if oprType == 2 {
                    NotificationCenter.default.post(name: QNotificationKey.collectionVideoEvent.name, object: ["videoId": videoId, "isCollection":false])
                } else {
                    NotificationCenter.default.post(name: QNotificationKey.collectionVideoEvent.name, object: ["videoId": videoId, "isCollection":true])
                }
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }

}
