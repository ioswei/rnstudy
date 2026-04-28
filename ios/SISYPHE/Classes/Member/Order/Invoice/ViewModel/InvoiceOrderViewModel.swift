//
//  InvoiceOrderViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import let SiSYPHEBase.QNotification

import UIKit
import SiSYPHEUIKit


class InvoiceOrderViewModel: QViewModel {

    /// 发票模型
    var invoiceModel = BehaviorRelay<InvoiceModel>(value: InvoiceModel())
    /// 客服-发票服务列表
    var orderListRelay = BehaviorRelay<[InvoiceOrderModel]>(value: [InvoiceOrderModel]())
    /// 订单详情-订单发票详情列表
    var invoiceDetailRelay = BehaviorRelay<InvoiceDetailModel>(value: InvoiceDetailModel())
    /// 取消开票成功
    let cancelSuccObject = PublishSubject<Bool>()
    
    func loadSobotInvoiceList() {

        QNetworking.request(QOrderApi.invoiceOrderList.mapi) { (response) in
            if response.code == .success {
                if let tempModels = response.transform(type: InvoiceOrderModel.self, data: response.data as? [Any]) {
                    self.orderListRelay.accept(tempModels)
                }
            }
        }
    }

    //获取当前用户发票信息
    func getCurrentUserInvoiceInfo(_ orderCode: String) {
        var params = [String: Any]()
        if !orderCode.isEmpty {
            params["orderCode"] = orderCode
        }
        QNetworking.request(QOrderApi.getCurrentUserInvoiceInfo(params: params).mapi) { (response) in
            if response.code == .success {
                if let model = response.transform(type: InvoiceModel.self) {
                    self.invoiceModel.accept(model)
                }
            }else{
                QToast(message: response.message ?? "数据异常，请稍后再试！")
            }
        }
    }

    //获取购方信息 (不存在返回data=Null)
    func getInvoiceBuyerInfoByOrderCode(orderCode: String) {
        let parameters = ["orderCode": orderCode]
        QNetworking.request(QOrderApi.getInvoiceBuyerInfoByOrderCode(params: parameters).mapi) { (response) in
            if response.code == .success {
                if let model = response.transform(type: InvoiceModel.self) {
                    self.invoiceModel.accept(model)
                }
            }
        }
    }

    //获取订单发票详情
    func getOrderInvoiceDetail(orderCode: String) {
        let parameters = ["orderCode": orderCode]
        QNetworking.request(QOrderApi.getOrderInvoiceDetail(params: parameters).mapi) { (response) in
            if response.code == .success {
                if let tempModel = response.transform(type: InvoiceDetailModel.self) {
                    self.invoiceDetailRelay.accept(tempModel)
                }
            }
        }
    }

    //发票重新推送到邮箱
    func emailResend(orderCode: String) {
        let parameters = ["orderCode": orderCode]
        QNetworking.request(QOrderApi.emailResend(params: parameters).mapi) { (response) in
            if response.code == .success {
                CommonAlertView.exp_show("已重新发送至邮箱，请注意查收", nil, nil, "确定") { (confirm) in

                }
            } else {
                QToast(message: response.message ?? "请求失败，请稍后再试")
            }
        }
    }

    //保存或者更新用户发票信息
    func saveOrUpdateUserInvoiceInfo(model: InvoiceModel, type: MyOrderActionType) {
        guard let parameters = model.toJSON() else { return }
        QNetworking.request(QOrderApi.saveOrUpdateUserInvoiceInfo(params: parameters).mapi) { (response) in
            if response.code == .success {
//                if type == .addTicket {
//                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情
//                }
            }
        }
    }

    //新增购方信息
    func addInvoiceBuyerInfo(model: InvoiceModel, type: MyOrderActionType) {
        self.saveOrUpdateUserInvoiceInfo(model: model, type: type)
        guard let parameters = model.toJSON() else { return }
        QNetworking.request(QOrderApi.addInvoiceBuyerInfo(params: parameters).mapi) { (response) in

            if response.code == .success {
                if type == .addTicket {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情
                }

                if type == .addTicket || type == .modifyTicket {
                    SIToast.makeToast(response.message ?? "操作成功")
                }
            } else {
                SIToast.makeToast(response.message ?? "操作失败", .failure)
            }
        }
    }
    
    /// 换开发票
    func changeInvoiceInfo(model: InvoiceModel, resultBlock:(()->(Void))?) {
        guard let parameters = model.toJSON() else { return }
        QNetworking.request(QOrderApi.invoiceReplace(params: parameters).mapi) { (response) in
            if response.code == .success {
                resultBlock?()
            } else {
                SIToast.makeToast(response.message ?? "操作失败", .failure)
            }
        }
    }
    
    /// 取消开票
    /// - Parameter orderCode: 订单编码
    func invoiceCancel(orderCode: String) {
        let parameters = ["orderCode": orderCode]
        QNetworking.request(QOrderApi.invoiceCancel(params: parameters).mapi) { (response) in
            self.refreshObject.onNext(nil)
            if response.code == .success {
                self.cancelSuccObject.onNext(true)
                QToast(message: response.message ?? "已取消开票申请")
            } else {
                self.cancelSuccObject.onNext(false)
                QToast(message: response.message ?? "撤销开票申请失败")
            }
        }
    }
    
    /// 下载PDF文件
    /// - Parameter url: 下载路径
    func downLoadPDFFile(url: String, fileName: String) {
        QNetworking.request(target: QApiTarget.download(url: url, fileName: "\(fileName)_sisyphe.pdf", pathExtension: "pdf")) { progress in

        } completion: { result in
            switch result {
            case let .success(data):
                self.resultObject.onNext(.refresh(data))
            case let .failure(error):
                self.resultObject.onNext(.toast(error))
            }
        }
    }
}
