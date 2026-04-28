//
//  ShareTool.swift
//  SISYPHE
//
//  Created by awl on 2024/7/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Kingfisher
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes
import RxCocoa
import SiSJSBridge
import SiSYPHEUIKit

class ShareTool: NSObject {
    
    static let share = ShareTool()
    
    lazy var shareViewKit = ImageViewShareKit()
    /// 网页网址,用于分享
    lazy var url = ""

    func shareShow(queryParam: [String : Any]?) {
        
        if let query = queryParam, let model = SIConversionTool<SIAppShareInfo>().parseDic(query) {

            if model.pageType == .DEFAULT { //通用分享
                
                self.showDefaultShare(model: model)
   
            } else if model.pageType == .BLUE_LOCK_RANK { //蓝色禁区-投票 - 排行榜
                if let renderData = model.renderData as? [String : Any] {
                    if let subModel = SIConversionTool<SIBLRankListShareModel>().parseDic(renderData) {
                        model.renderData = subModel
                        self.showRankListShare(model: model)
                    }
                }
            } else if model.pageType == .BLUE_LOCK_PARTNER { //蓝色禁区-搭档
                if let renderData = model.renderData as? [String : Any] {
                    if let subModel = SIConversionTool<SISharePartnerModel>().parseDic(renderData) {
                        model.renderData = subModel
                        self.showPartnerShare(model: model)
                    }
                }
            } else if model.pageType == .BADGE { //蓝色禁区-勋章
                if let renderData = model.renderData as? [String : Any] {
                    if let subModel = SIConversionTool<SIBlueBageShareModel>().parseDic(renderData) {
                        model.renderData = subModel
                        self.showBlueBageShareModelShare(model: model)
                    }
                }
            }

        }
        
    }
    
    ///排行榜分享
    func showRankListShare(model: SIAppShareInfo) {

        if let rederModel = model.renderData as? SIBLRankListShareModel, let rankList = rederModel.rankList {
            QLoadActivity.share.loading()
            ///先加载人员图片
            let group = DispatchGroup()
            for item in rankList {
                group.enter()
                UIImageView().si.loadImagePath(path: item.roleInfo?.first?.img) { img in
                    group.leave()
                }
                group.enter()
                UIImageView().si.loadImagePath(path: item.roleInfo?.last?.img) { img in
                    group.leave()
                }
            }
            group.notify(queue: .main) {
                rankListShare(model: model, rederModel: rederModel)
            }
            
        }

        func rankListShare(model: SIAppShareInfo, rederModel: SIBLRankListShareModel) {
            let shareViewKit = ImageViewShareKit().then { kit in
                    kit.shareViewStyle = .readActivityCardShareChannal
                }
            self.shareViewKit = shareViewKit
            let shareModel = ShareModel()
            shareModel.shareUrl = model.shareUrl
            shareModel.blueLockListModel = rederModel
            self.shareViewKit.shareModel = shareModel
            self.shareViewKit.showCardType(cardType: .blueLockRank)
            QLoadActivity.share.dismiss()
        }
        
    }
    
    ///搭档分享
    func showPartnerShare(model: SIAppShareInfo) {

        if let partnerModel = model.renderData as? SISharePartnerModel {
            
            self.si.getCurrentVC()?.view.si.addHud()
            
            QNetworking.downLoadNetworkPicture(partnerModel.getAllRoleImages()) {
                partnerShare(model: model, partnerModel: partnerModel)
            } completionHandler: {object in
                partnerShare(model: model, partnerModel: partnerModel)
            }

            func partnerShare(model: SIAppShareInfo, partnerModel: SISharePartnerModel) {
                
                self.si.getCurrentVC()?.view.si.dismissHud()
                
                let shareViewKit = ImageViewShareKit().then { kit in
                        kit.shareViewStyle = .readActivityCardShareChannal
                    }
                self.shareViewKit = shareViewKit
                let shareModel = ShareModel()
                shareModel.shareUrl = model.shareUrl
                shareModel.partnerModel = partnerModel
                
                self.shareViewKit.shareModel = shareModel
                self.shareViewKit.showCardType(cardType: .bluePartner)
            }

        }

    }
    
    /// 蓝色勋章分享
    /// - Parameter model: 数据
    private func showBlueBageShareModelShare(model: SIAppShareInfo) {
        guard let renderModel = model.renderData as? SIBlueBageShareModel, let info = renderModel.badgeInfo else { return }
        self.si.getCurrentVC()?.view.si.addHud()
        //下载缩略图
        QNetworking.downLoadNetworkPicture([model.shareImg]) {
            showBlueBage(image: nil)
        } completionHandler: {object in
            showBlueBage(image: object[model.shareImg])
        }
        func showBlueBage(image: UIImage?) {
            self.si.getCurrentVC()?.view.si.dismissHud()
            let shareModel = ShareModel()
            shareModel.title = model.shareTitle
            shareModel.desc = model.shareDescribe
            shareModel.coverImage = model.shareImg
            shareModel.posterImg = model.posterImg
            shareModel.noBottomCode = model.noBottom
            /// 外部分享网址
            shareModel.shareUrl = model.shareUrl.count > 0 ? model.shareUrl : self.url
            /// 私信分享网址
            shareModel.simShareUrl = self.url
            
            shareModel.shareType = 3
            shareModel.squareImgUrl = model.shareSquareImg
            let viewStyle = ImageShareViewStyle.yearsActivityH5LinkShareChannal
            if let image = image {
                shareModel.thumbImage = image.compressed(quality: 0.02)
            }
            shareModel.infoModel = info
            ImageShareActionView.initWithStyle(viewStyle: viewStyle,
                                               show: true,
                                               actionEventBlock: { eventType, _ in
                                                   /// 通知h5 finish
                                                   QNotification.post(name: QNotificationKey.shareClickResultKey.name, object: eventType)
                                                   if eventType == .makerPosterType {
                                                       self.si.getCurrentVC()?.view.si.addHud()
                                                       QNetworking.downLoadNetworkPicture([info.badgeBgImage, info.badgeBgImage]) {
                                                           self.si.getCurrentVC()?.view.si.dismissHud()
                                                           showPoster(eventType: eventType)
                                                       } completionHandler: {object in
                                                           self.si.getCurrentVC()?.view.si.dismissHud()
                                                           showPoster(eventType: eventType)
                                                       }
                                                   }
                                               },
                                               shareModel: shareModel,
                                               shareSuccessBlock: { eventType, _, flag in
                                                   if flag && eventType != .savePhotos {
                                                       SIToast.makeToast("分享成功")
                                                   } else if flag {
                                                   }
                                               })
            func showPoster(eventType: ImageShareActionEventType) {
                let shareViewKit = ImageViewShareKit()
                shareViewKit.shareViewStyle = .blueBage
                shareViewKit.shareModel = shareModel
                shareViewKit.shareModel = shareModel
                shareViewKit.showCardType(cardType: .blueBage)
                shareViewKit.actionEventBlock = { eventType, _ in
                    /// 通知h5 finish
                    QNotification.post(name: QNotificationKey.shareClickResultKey.name, object: eventType)
                }
                self.shareViewKit = shareViewKit
                shareViewKit.shareSuccessBlock = { eventType, _, flag in
                    if flag && eventType != .savePhotos {
                        SIToast.makeToast("分享成功")
                    } else if flag {
                    }
                }
            }
        }
    }
    
    /// 分享通用
    func showDefaultShare(model: SIAppShareInfo) {
        /// 持有,避免被释放
        let defaultKit = ImageViewShareKit()
        defaultKit.shareViewStyle = .activityH5LinkShareChannal
        self.shareViewKit = defaultKit
        self.si.getCurrentVC()?.view.si.addHud()
        QNetworking.downLoadNetworkPicture([model.shareImg]) { [weak self] in
            self?.si.getCurrentVC()?.view.si.dismissHud()
            showShare(image: nil)
        } completionHandler: { [weak self] object in
            self?.si.getCurrentVC()?.view.si.dismissHud()
            showShare(image: object[model.shareImg])
        }

        func showShare(image: UIImage?) {
            let shareModel = ShareModel()
            if let image = image {
                shareModel.thumbImage = image.compressed(quality: 0.02)
            }
            shareModel.title = model.shareTitle
            shareModel.desc = model.shareDescribe
            shareModel.coverImage = model.shareImg
            shareModel.posterImg = model.posterImg
            shareModel.noBottomCode = model.noBottom
            /// 外部分享网址
            shareModel.shareUrl = model.shareUrl.count > 0 ? model.shareUrl : self.url
            /// 私信分享网址
            shareModel.simShareUrl = self.url

            shareModel.shareType = 3
            shareModel.squareImgUrl = model.shareSquareImg
            let viewStyle = ImageShareViewStyle.yearsActivityH5LinkShareChannal


            ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: true,
                                               actionEventBlock: { eventType, _ in
                                                   /// 通知h5 finish
                                                   QNotification.post(name: QNotificationKey.shareClickResultKey.name, object: eventType)
                                                   if eventType == .makerPosterType {
                                                       QNetworking.downLoadNetworkPicture([model.posterImg]) {
                                                           handelaPoster()
                                                       } completionHandler: { object in
                                                           handelaPoster()
                                                       }
                                                       func handelaPoster() {
                                                           defaultKit.shareModel = shareModel
                                                           defaultKit.showCardType(cardType: .h5ReadActivity)
                                                           defaultKit.actionEventBlock = { eventType, _ in
                                                               /// 通知h5 finish
                                                               QNotification.post(name: QNotificationKey.shareClickResultKey.name, object: eventType)
                                                               if eventType != .makerPosterType && eventType != .savePhotos {
                                                               }
                                                           }
                                                           defaultKit.shareSuccessBlock = { eventType, _, flag in
                                                               if flag && eventType != .savePhotos {
                                                                   SIToast.makeToast("分享成功")
                                                               } else if flag {
                                                               }
                                                           }
//                                                           self?.shareViewKit = defaultKit
                                                       }
                                                   } else if eventType != .savePhotos {
                                                   }
                                               },
                                               shareModel: shareModel,
                                               shareSuccessBlock: { eventType, _, flag in
                                                   if flag && eventType != .savePhotos {
                                                       SIToast.makeToast("分享成功")
                                                   } else if flag {
                                                   }
                                               })
        }
    }

    
}

