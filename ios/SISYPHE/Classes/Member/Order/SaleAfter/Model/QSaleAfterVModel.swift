//
//  QSaleAfterVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/10.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification


import UIKit
import RxCocoa
import RxDataSources
class QSaleAfterVModel: QViewModel {
    let inputObject = BehaviorRelay(value: MySaleAfterInputModel())
    var userSaleAfterAmountRelay = BehaviorRelay(value: 1)//填写售后信息用户选择售后
    var afterId: String?
    let afterModel = BehaviorRelay<QAfterSalesDetailModel?>(value: nil)
    let saveTap = BehaviorRelay(value: false)
    let expressObject = BehaviorRelay(value: [[String: Any]]())
    let afterGoodsListObject = BehaviorRelay(value: [MyOrderGoodsModel]())
    let afterSelectRefundTypeObject = BehaviorRelay(value: MyAfterRefundtypeModel())
    let afterSelectRefundTypeList = BehaviorRelay(value: [MyAfterRefundtypeModel]())
    let giftsModelListRelay = BehaviorRelay(value: [QAfterGiftsModel]())
    var predictRefundAmount: Double = 0.0
    let shipmentModelRelay = BehaviorRelay(value: QAfterSalesShipmentModel())
    /// 修改退款金额
    var changeRefundAmount: Double = 0.0

    var editApplyRefundAmountSwitch = false
    
    override init() {
        super.init()

        saveTap.subscribe(onNext: { (flag) in
            if flag {
                let input = self.inputObject.value
                var imgs = [String]()
                let images = self.inputObject.value.images.filter { (unit) -> Bool in
                    if unit is UIImage {
                        return true
                    } else if let url = unit as? String {
                        if url.isValidUrl {
                            var paths = url.pathComponents
                            paths.remove(at: 0)
                            paths.remove(at: 0)
                            imgs.append(paths.joined(separator: "/"))
                        }
                    }
                    return false
                }
                input.imgs = imgs.joined(separator: ",")
                self.inputObject.accept(input)
                if images.count != 0 {
                    if let imageArray = images as? [UIImage] {
                        self.uploadImage(imageArray)
                    }
                } else {
                    self.afterRequest()
                }
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    func action(type: QOrderActionType) {
        switch type {
        case .aftercancel:
            CommonAlertView.exp_show("确认取消？", nil, "取消", "确认") { (cancel) -> () in
                if cancel {
                    self.afterCancel()
                }
            }
        case .post:
            let postInfoVC = QPostInfoVC()
            postInfoVC.afterId = afterId
            QLink.link(postInfoVC)
        case .afterlook:
            let afterDetailVC = QAfterDetailVC()
            afterDetailVC.afterId = afterId
            QLink.link(afterDetailVC)
        default:
            break
        }
    }
}

extension QSaleAfterVModel {

    func afterGoodsList(afterSaleOrderCode: String!) {
        var params = [String: Any]()
        params["orderCode"] = afterSaleOrderCode
        QNetworking.request(QOrderApi.afterGoodsList(params: params).mapi) { (model) in
            if model.code == .success {
                if let dict = model.data as? NSDictionary, let list =  dict["detailList"] {
                    if let tempModel = model.transform(type: MyOrderGoodsModel.self, data: list as? [Any]) {
                        self.afterGoodsListObject.accept(tempModel)
                    }
                }
                return
            } else {
                self.refreshStatus.accept(.endHeaderRefresh)
            }
        }
    }

    func uploadImage(_ images: [UIImage]) {
        QObsObject.uploadImage(images: images) { urlStrings in
            if !urlStrings.isEmpty {
                let input = self.inputObject.value
                var imageURLStrings = input.imgs.components(separatedBy: ",")
                imageURLStrings.append(contentsOf: urlStrings)
                input.imgs = imageURLStrings.joined(separator: ",")
                self.inputObject.accept(input)
                self.afterRequest()
            }
        }
    }

    func afterRequest() {
        var params = [String: Any]()
        params["orderCode"] = inputObject.value.orderNo
        params["description"] = inputObject.value.reason
        params["reasonCode"] = afterSelectRefundTypeObject.value.code
        params["reason"] = afterSelectRefundTypeObject.value.content
        if inputObject.value.imgs.count > 0 {
            var array: Array = inputObject.value.imgs.components(separatedBy: ",")
            array.removeFirst()
            params["evidenceImageUrls"] = array
        }
        var goodsDeteils = [Any]()
        for afterGoodsModel in inputObject.value.afterGoodsModel {
            var details = [String: Any]()
//            if afterGoodsModel.deliveryStatus == 2 {
//                details["deliverStatus"] = "WAIT_DELIVER"
//            } else {
//                details["deliverStatus"] = "COMPLETE_DELIVER"
//            }
            details["deliverStatus"] = "COMPLETE_DELIVER"
            details["orderDetailId"] = afterGoodsModel.orderDetailId
            details["refundAmount"] = afterGoodsModel.price.priceString
            if inputObject.value.afterRefundTypes == .singleRefund {
                if afterGoodsModel.gifts == 1 {
                    details["quantity"] = "\(afterGoodsModel.userSelectAmount)"
                } else {
                    details["quantity"] = "\(userSaleAfterAmountRelay.value)"
                }
                
            } else {
                details["quantity"] = "\(afterGoodsModel.userSelectAmount)"
            }
            details["skuCode"] = afterGoodsModel.skuCode
            goodsDeteils.append(details)
        }
        params["details"] = goodsDeteils

        if inputObject.value.type == .refund {
            var type = "1"
            switch inputObject.value.goodsStatus {
            case .received:
                type = "1"
            case .unReceived:
                type = "2"
            case .lost:
                type = "3"
            default:
                type = "1"
            }
            params["receiveStatus"] = type
            if self.editApplyRefundAmountSwitch {
                params["applyReturnAmount"] = self.changeRefundAmount.priceString
            }
            QNetworking.request(QOrderApi.afterApplyRefundRequest(params: params).mapi) { (model) in
                if model.code == .netLost { return }
                if model.code == .success {
                    self.resultObject.onNext(.next(model.data))
                } else {
                    self.resultObject.onNext(.toast(model.message ?? "售后申请失败"))
                }
            }
        } else if inputObject.value.type == .returned {
            if self.editApplyRefundAmountSwitch {
                params["applyReturnAmount"] = self.changeRefundAmount.priceString
            }
            QNetworking.request(QOrderApi.afterApplyReturnGoodsRequest(params: params).mapi) { (model) in
                if model.code == .netLost { return }
                if model.code == .success {
                    self.resultObject.onNext(.next(model.data))
                } else {
                    self.resultObject.onNext(.toast(model.message ?? "售后申请失败"))
                }
            }
        } else {
            QNetworking.request(QOrderApi.afterApplyReplaceRequest(params: params).mapi) { (model) in
                if model.code == .netLost { return }
                if model.code == .success {
                    self.resultObject.onNext(.next(model.data))
                } else {
                    self.resultObject.onNext(.toast(model.message ?? "售后申请失败"))
                }
            }
        }
    }

    /// type = 1 退款 type = 2 退货 3 评论举报 6 退款（退回商品）原因 7 换货
    func afterCancelReason(type: Int = 1) {
        var params = [String: Any]()
        params["type"] = type
        QNetworking.request(QOrderApi.afterRefundtype(params: params).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: MyAfterRefundtypeModel.self, data: model.data as? [Any]) {
                    self.afterSelectRefundTypeList.accept(tempModel)
                }
            } else {
                self.afterSelectRefundTypeList.accept([MyAfterRefundtypeModel]())
            }
        }
    }

    func afterCancel() {
        var params = [String: Any]()
        params["afterSaleOrderCode"] = afterId
        params["cancelReason"] = "无"
        params["cancelType"] = "MEMBER"
        QNetworking.request(QOrderApi.afterCancel(params: params).mapi) { (model) in
            if model.code == .success {
                self.resultObject.onNext(.refresh(nil))
                QNotification.post(name: QNotificationKey.afterOperationRefresh.name, object: nil)
                self.resultObject.onNext(.toast(model.message ?? "售后取消成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "售后取消失败"))
            }
        }
    }
    
    func afterConfirm() {
        var params = [String: Any]()
        params["afterSaleOrderCode"] = afterId
        QNetworking.request(QOrderApi.afterConfirm(params: params).mapi) { (model) in
            if model.code == .success {
                self.resultObject.onNext(.refresh(nil))
                QNotification.post(name: QNotificationKey.afterOperationRefresh.name, object: nil)
                self.resultObject.onNext(.toast(model.message ?? "售后取消成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "售后取消失败"))
            }
        }
    }
    
    func shipmentNet() {
        var params = [String: Any]()
        params["afterSaleOrderCode"] = afterId
        QNetworking.request(QOrderApi.orderShipment(params: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                if let detail = model.transform(type: QAfterSalesShipmentModel.self) {
                    self.shipmentModelRelay.accept(detail)
                }
            }
        }
    }

    func afterDetail() {
        var params = [String: Any]()
        params["afterSaleOrderCode"] = afterId
        QNetworking.request(QOrderApi.afterDetail(params: params).mapi) { (model) in
            if model.code == .netLost {
                self.resultObject.onNext(.lost)
                return
            }
            if model.code == .success {
                if let detail = model.transform(type: QAfterSalesDetailModel.self) {
                    if detail.orderStatus == .partSend || detail.orderStatus == .unrecive || (detail.orderStatus == .sucess && detail.afterSaleType == .replace) {
                        self.shipmentNet()
                    }
                    self.afterModel.accept(detail)
                    
                }
            } else {
                self.resultObject.onNext(.failed)
                if self.afterModel.value == nil {
                    self.afterModel.accept(nil)
                }
                self.resultObject.onNext(.toast(model.message ?? "售后详情获取失败"))
            }
        }
    }

    func expressList() {
        QNetworking.request(QOrderApi.expressList.mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                if let array = model.data as? [[String: Any]] {
                    self.expressObject.accept(array)
                }
            } else {
                self.resultObject.onNext(.toast(model.message ?? "物流公司获取失败"))
            }
        }
    }

    func afterPost(number: String, afterId: String, expressId: String) {
        QNetworking.request(QOrderApi.afterPost(params: ["logisticsCompanyCode": expressId, "packageInfoNo": number, "afterSaleOrderCode": afterId]).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                QNotification.post(name: QNotificationKey.afterOperationRefresh.name, object: nil)
                self.resultObject.onNext(.next(nil))
                self.resultObject.onNext(.toast(model.message ?? "操作成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "提交失败"))
            }
        }
    }

    func afterSaleReversedCalculatePrice(orderDetailId: String,
                                         quantity: Int = 0,
                                         orderCode: String,
                                         afterRefundTypes: OrderAfterRefundTypes = .singleRefund,
                                         goodsList: [MyOrderGoodsModel]? = nil,
                                         type: QAfterSalesType = .returned) {
        var calculatePriceDetailList = [Any]()
        if afterRefundTypes == .singleRefund {
            let afterSaleDetailGoods = ["orderDetailId": orderDetailId, "quantity": quantity] as [String : Any]
            calculatePriceDetailList.append(afterSaleDetailGoods)
        } else {
            goodsList?.forEach({ childGoods in
                let afterSaleDetailGoods = ["orderDetailId": childGoods.orderDetailId ?? "", "quantity": childGoods.userSelectAmount] as [String : Any]
                calculatePriceDetailList.append(afterSaleDetailGoods)
            })
        }
        var params = [String: Any]()
        params["afterSaleDetailList"] = calculatePriceDetailList
        params["orderCode"] = orderCode

        QNetworking.request(QOrderApi.afterSaleReversedCalculatePrice(parameters: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                
                if let detail = model.transform(type: QAfterGiftsTotalModel.self) {
                    let giftsModels = detail.detailList
                    self.predictRefundAmount = detail.predictRefundAmount
                    self.changeRefundAmount = detail.predictRefundAmount
                    self.editApplyRefundAmountSwitch = detail.editApplyRefundAmountSwitch
                    var filterGiftsModels = [QAfterGiftsModel]()
                    if type == .returned { //赠品 + 激励(退款退货)
   
                        filterGiftsModels = giftsModels.filter({
                            
                            ($0.productType == .REACH_GIFT || $0.productType == .EACH_REACH_GIFT) && ($0.returnableAmount > 0 && $0.currentReturnAmount > 0)
                            || ($0.productType == .COUPON && $0.currentReturnAmount > 0)
                            
                        })
                    } else if type == .refund { //激励 (退款)
                        
                        filterGiftsModels = giftsModels.filter({
                             ($0.productType == .COUPON && $0.currentReturnAmount > 0)
                        })
                    }

                    self.giftsModelListRelay.accept(filterGiftsModels)
                } else {
                    self.giftsModelListRelay.accept([QAfterGiftsModel]())
                }
                
            } else {
                self.giftsModelListRelay.accept([QAfterGiftsModel]())
            }
        }
    }
}
