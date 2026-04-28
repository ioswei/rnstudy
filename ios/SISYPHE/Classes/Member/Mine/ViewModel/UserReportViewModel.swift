//
//  UserReportViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/20.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import HandyJSON
import class RxRelay.BehaviorRelay

import UIKit
import SwifterSwift
import SiSYPHEUIKit

class UserReportViewModel: QViewModel {
    private let reportReasonList: BehaviorRelay<[UserReportReasonsModel]> = BehaviorRelay(value: [])
    let showReportReasonList: BehaviorRelay<[[UserReportReasonsModel]]> = BehaviorRelay(value: [[]])
    var userReportModel: UserReportModel?
    func submit(userCode: String?) {
        if let userReportModel = self.userReportModel, let userCode = userCode {
            QLoadActivity.share.loading()
            if let images = userReportModel.images, !images.isEmpty {
                QObsObject.uploadImage(images: images) { [weak self] urlStrings in
                    if !urlStrings.isEmpty {
                        self?.submitReport(urls: urlStrings, userCode: userCode)
                    }
                }
            } else {
                self.submitReport(urls: nil, userCode: userCode)
            }
        }
    }

    /// 获取举报原因
    func getReportReasons() {
        QNetworking.request(QOrderApi.afterRefundtype(params: ["type": "5"]).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: UserReportReasonsModel.self, data: model.data as? [Any]) {
                    self.reportReasonList.accept(tempModel)
                    self.updateDataSource()
                }
            }
        }
    }

    /// 提交举报
    /// - Parameters:
    ///   - urls: urls
    ///   - userCode: userCode
    private func submitReport(urls: [String]?, userCode: String?) {
        if let userReportModel = self.userReportModel, let userCode = userCode {
            var parameters = ["impeachReasons": userReportModel.reportType,
                              "impeachReasonsReplenish": userReportModel.reportDes,
                              "beImpeachUserCode": userCode] as [String : Any]
            if let urls = urls, !urls.isEmpty {
                parameters["impeachImage"] = urls
            }
            QNetworking.request(UserApi.impeach(parameters: parameters).mapi) { (model) in
                QLoadActivity.share.dismiss()
                if model.code == .netLost { return }
                if model.code == .success {
                    SIToast.makeToast("举报成功")
                    QLink.dismiss()
                } else {
                    SIToast.makeToast(model.message ?? "", .failure)
                }
            }
        }
    }

    /// 处理数据源
    func updateDataSource() {
        if self.reportReasonList.value.count > 0  {
            let items = self.reportReasonList.value
            var showItems = [[UserReportReasonsModel]]()
            items.forEach(slice: 2) { showSubItems in
                showItems.append(showSubItems)
            }
            self.showReportReasonList.accept(showItems)
        }
    }

    /// 选中
    /// - Parameter reasonModel: UserReportReasonsModel
    func selectAction(reasonModel: UserReportReasonsModel?) {
        if let reasonModel = reasonModel {
            for tempReasonModel in self.reportReasonList.value {
                tempReasonModel.selected = false
                if tempReasonModel.reportType == reasonModel.reportType {
                    tempReasonModel.selected = true
                }
            }
            self.updateDataSource()
        }
    }
}

class UserReportModel: HandyJSON {
    /// 举报类型
    var reportType: Int = -1 {
        didSet {
            self.dataSourceUpdate()
        }
    }
    /// 举报描述
    var reportDes: String = "" {
        didSet {
            self.dataSourceUpdate()
        }
    }
    /// 举报图片
    var images: [UIImage]?
    var available: BehaviorRelay<Bool> = BehaviorRelay(value: false)
    func dataSourceUpdate() {
        if reportDes.count > 0 && reportType != -1 {
            self.available.accept(true)
        } else {
            self.available.accept(false)
        }
    }
    required init() {}
}

class UserReportReasonsModel: HandyJSON {
    /// 举报类型
    var reportType: Int = -1
    /// 举报描述
    var reportDes: String = ""
    ///是否选中
    var selected: Bool = false
    required init() {}
    func mapping(mapper: HelpingMapper) {
        mapper <<<
            self.reportType <-- "id"
        mapper <<<
            self.reportDes <-- "content"
    }
}
