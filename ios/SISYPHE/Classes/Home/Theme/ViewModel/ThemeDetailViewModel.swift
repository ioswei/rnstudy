//
//  ThemeDetailViewModel.swift
//  SISYPHE
//
//  Created by awl on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay

import UIKit

enum ThemeDetailSortType: Int, HandyJSONEnum {
    case normal = 0
    case volume = 1
    case time = 2
}

class ThemeDetailViewModel: QViewModel {
    var index: Int = 1
    var pageSize = 30
    var type = ThemeDetailSortType.normal
    let dataListRelay: BehaviorRelay = BehaviorRelay<[ThemeDetailModel]>(value: [])
    let newUpdateListRelay: BehaviorRelay = BehaviorRelay<[ThemeDetailModel]>(value: [])
    var detailHeaderRelay = BehaviorRelay(value: ThemeModel())
    var tagCode = ""
    var categoryCode = ""
    
    func detailListNet(isLoadMore: Bool = false) {
        var params = [String: Any]()
        if !isLoadMore {
            self.index = 1
        }
        // 状态: 0 已使用，1 未使用，2 已过期
        params["pageNum"] = index
        params["pageSize"] = pageSize
        params["tagCode"] = tagCode
        if type == .volume || type == .time {
            params["type"] = type.rawValue
        }
        
        QNetworking.request(ThemeAPI.topicDetailPage(params: params).mapi) { (model) in
            if model.code == .success {
                guard let pageData = model.transform(type: NewTopicPageModel.self) else {
                    self.refreshStatus.accept(.noMoreData)
                    return
                }
                
                self.newUpdateListRelay.accept(pageData.newUpdateData)
                
                if let array = model.transform(type: ThemeDetailModel.self, data: pageData.pageData.list) {
                    if self.index == 1 {
                        self.dataListRelay.accept(array)
                    } else {
                        var items = self.dataListRelay.value
                        items.append(contentsOf: array)
                        self.dataListRelay.accept(items)
                    }
                    if self.index == 1 {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if self.index >= pageData.pageData.pages || pageData.pageData.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.index += 1
            } else {
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    func loadHeaderNet() {

        let parameters: [String: Any] = ["tagCode": tagCode]

        QNetworking.request(ThemeAPI.topicDetail(params: parameters).mapi) { (model) in
            if model.code == .success {
                if let model = model.transform(type: ThemeModel.self) {
                    self.detailHeaderRelay.accept(model)
                }
            }
        }

    }
    
    /// 订阅主题
    func bookingTheme() {
        let parameters: [String: Any] = ["tagCode": tagCode]
        QNetworking.request(ThemeAPI.subscribeTheme(params: parameters).mapi) { (model) in
            if model.code == .success {
                let _ = model.transform(type: BookThemeSucessModel.self)
                self.bookingSucessAlert()
                self.loadHeaderNet()
            }
        }
    }
    
    /// 取消订阅主题
    func cancelBookingTheme() {
        let parameters: [String: Any] = ["tagCode": tagCode]
        QNetworking.request(ThemeAPI.unSubscribeTheme(params: parameters).mapi) { (model) in
            if model.code == .success {
                QToast(message: model.message ?? "取消成功!")
                self.loadHeaderNet()
            }
        }
    }
    
    //订阅成功提示
    func bookingSucessAlert() {
        let alertView = CommonAlertView(title: "订阅成功", message: "1")
        alertView.imageSize = CGSize(width: 63, height: 51)
        alertView.image = R.image.theme_book_sucess()
        let attMessage = NSMutableAttributedString(string: "你可以在中查看你订阅的主题", attributes: [.foregroundColor:UIColor.x7A7A7A,.font:UIFont.xRegular(12.fit)])
        let themeTitle = NSMutableAttributedString(string: "「我的主题」", attributes: [.foregroundColor:UIColor.x333333,.font:UIFont.xRegular(12.fit)])
        attMessage.insert(themeTitle, at: 4)
        let confirmAction = CommonAlertAction(title: "我知道了") {
            alertView.dismiss()
        }
        alertView.actions = [confirmAction]
        alertView.show()
        alertView.messageAttributedString = attMessage
        alertView.iconImageView.snp.updateConstraints { make in
            make.top.equalToSuperview().offset(30)
        }
        alertView.titleLabel.font = .xRegular(16.fit)
        alertView.titleLabel.snp.updateConstraints { maker in
            maker.top.equalTo(alertView.iconImageView.snp.bottom).offset(8)
        }
    }
    
}
