////
////  IntegralOrderViewModel.swift
////  SISYPHE
////
////  Created by awl on 2024/7/24.
////  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseViewModel
import let SiSYPHEBase.QNotification
import SiSYPHEUIKit
import enum SiSYPHEUIKit.SIToastState
import SiSYPHEUrlRoutes

import Differentiator

import RxCocoa
import RxDataSources
import class RxSwift.PublishSubject
import UIKit

class IntegralOrderViewModel: OrderDetailBaseViewModel {
    var orderDetailModel = BehaviorRelay(value: ([MyOrderDetailCellItem](), 0, MyOrderModel()))
    let hudObject = PublishSubject<Any?>()

    var orderModer = MyOrderModel()
    var invoiceViewModel = InvoiceOrderViewModel()

    /// 取消订单文案
    var cancelInfoModel: FailedInfoItem?

    override init() {
        super.init()
    }

    func action(_ actionModel: MyActionModel) {
        switch actionModel.orderActionType {
        case .look: // 查看订单
            let lookVC = MyOrderDetailVC()
            lookVC.orderNo = actionModel.orderNo
            QLink.link(lookVC)

        case .pay, .detailPay: // 立即支付
            self.orderDetailNet(actionModel.orderNo, action: actionModel)
        case .delete, .detailDelete: // 删除订单
            let altert = SIDialog(title: "确认删除该订单？", content: "", true)
            let cancleAction = SiDialogAction(title: "取消", style: .cancle) {
            }
            let comfirmAction = SiDialogAction(title: "确认", style: .confirm) {
                self.orderDeleteNet(actionModel.orderNo, actionModel: actionModel)
            }
            altert.alertActions = [cancleAction, comfirmAction]
            altert.showAlert()
        case .oldAddTicket: // 老订单发票
            let altert = SIDialog(title: "当前订单暂无法自主开票，若需开具发票请联系客服，请谅解", content: "", true)
            let comfirmAction = SiDialogAction(title: "确认", style: .confirm) {
            }
            altert.alertActions = [comfirmAction]
            altert.showAlert()
        case .detailTicket: // 发票详情//
            // 跳转查看发票详情
            routeToURL(SiSYPHEURLPathMap.invoiceList.rawValue, ["orderNo": actionModel.orderNo])
        case .addTicket: // 添加发票
            // 请调orderAddTiketNet 接口
            let view = InvoicePopView()
            view.orderCode = actionModel.orderNo
            view.popType = .addTicket
            view.resultBlock = { model, isNeedBtnClick in
                if let model = model {
                    if !isNeedBtnClick {
                        self.invoiceViewModel.addInvoiceBuyerInfo(model: model, type: .addTicket)
                    }
                }
            }
            view.whetherNeedInvoice.accept(true)
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailSupplementalInvoice.rawValue, properties: clickPrams)
        case .modifyTicket: // 修改发票
            // 请调orderModifyTiketNet 接口

            let view = InvoicePopView()
            view.orderCode = actionModel.orderNo
            view.popType = .modifyTicket

            view.resultBlock = { model, _ in
                if let model = model {
                    self.invoiceViewModel.addInvoiceBuyerInfo(model: model, type: .modifyTicket)
                }
            }
            view.whetherNeedInvoice.accept(false)
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailInvoice.rawValue, properties: clickPrams)
        case .comfirm: // 确认收货
            let altert = SIDialog(title: "确认收货？", content: "", true)
            let cancleAction = SiDialogAction(title: "取消", style: .cancle) {
            }
            let comfirmAction = SiDialogAction(title: "确认", style: .confirm) {
                self.orderConfirmNet(actionModel.orderNo)
            }
            altert.alertActions = [cancleAction, comfirmAction]
            altert.showAlert()
        case .addTime: // 延长收货
            break

        case .cancel: // 取消订单

            let altert = SIDialog(title: "确定取消订单？", content: "", true)
            let comfirmAction = SiDialogAction(title: "去意已决", style: .cancle) {
                self.orderCancelReasonNet(actionModel.orderNo, restoreCart: false, reason: "其他")
            }
            let cancleAction = SiDialogAction(title: "暂不取消", style: .confirm) {
            }
            altert.alertActions = [comfirmAction, cancleAction]
            altert.showAlert()
        case .record: // 售后记录
            let afterRecordVC = IntegralAfterOrderVC()
            afterRecordVC.orderCode = actionModel.orderNo
            QLink.link(afterRecordVC)
        case .batchRefund:
            break
        default:
            break
        }
    }

//    /// 取消订单
//    func cancelOrder(actionModel: MyActionModel) {
//        self.afterCancelReason { [weak self] models in
//            guard let self = self else { return }
//            let view = QCancelOrderView()
//            view.models = models
//            view.showRestoreCart = self.cancelInfoModel?.showRestoreCart ?? false
//            view.noticeString = self.cancelInfoModel?.quickTips ?? "限时优惠活动、预售、秒杀等资格可能失效订单一旦取消，无法恢复"
//            view.resultBlock = { result in
//                self.orderCancelReasonNet(actionModel.orderNo, restoreCart: result.isAddCart, reason: result.reason)
//            }
//            view.show()
//
//            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
//            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailCancelOrder, clickPrams)
//        }
//    }
}

extension IntegralOrderViewModel {
    // 申请取消订单
    func orderCancelReasonNet(_ orderNo: String, restoreCart: Bool, reason: String) {
        MyOrderActivity.share.loading(type: .loading, title: "已为您申请取消订单，请等待")

        QNetworking.request(QOrderApi.orderCancelReason(params: ["orderCode": orderNo, "reason": reason, "restoreCart": restoreCart]).mapi) { model in
            if model.code == .success {
                if let currentVC = (self.si.getCurrentVC() as? MyOrderDetailVC), currentVC.isKind(of: MyOrderDetailVC.self) {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil) // 订单详情
                } else {
                    self.resultObject.onNext(.refresh(nil))
                }
                MyOrderActivity.share.loading(type: .success, title: model.message ?? "订单已取消", isDismiss: true)
            } else if model.code == .warn {
                MyOrderActivity.share.loading(type: .unknown, title: model.message ?? "请稍后查看", isDismiss: true)

                self.updateOrderCancelStyle()

            } else if model.code == .refresh {
                MyOrderActivity.share.loading(type: .fail, title: model.message ?? "订单取消失败", isDismiss: true)
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
            } else {
                MyOrderActivity.share.loading(type: .fail, title: model.message ?? "订单取消失败", isDismiss: true)
            }
        }
    }

    /// 确认收货
    func orderConfirmNet(_ orderNo: String) {
        QNetworking.request(QOrderApi.orderConfirm(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                if let currentVC = (self.si.getCurrentVC() as? MyOrderDetailVC), currentVC.isKind(of: MyOrderDetailVC.self) {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil) // 订单详情
                } else if let currentVC = (self.si.getCurrentVC() as? IntegralChangeRecordVC), currentVC.isKind(of: IntegralChangeRecordVC.self) {
                    QNotification.post(name: QNotificationKey.integralExchangeRecordRefresh.name, object: nil) // 积分兑换记录页
                } else {
                    self.resultObject.onNext(.refresh(nil))
                }
                self.toastStateObject.onNext((model.message ?? "确认收货成功", .success))
            } else {
                self.toastStateObject.onNext((model.message ?? "确认收货失败", .failure))
            }
        }
    }

    /// 删除订单
    func orderDeleteNet(_ orderNo: String, actionModel: MyActionModel) {
        QNetworking.request(QOrderApi.orderClientDelete(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                self.toastStateObject.onNext((model.message ?? "订单删除成功", .success))
                if actionModel.orderActionType == .delete {
                    self.resultObject.onNext(.refresh(nil))
                } else if actionModel.orderActionType == .detailDelete {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    QLink.dismiss()
                }
            } else {
                self.toastStateObject.onNext((model.message ?? "订单删除失败", .failure))
            }
        }
    }

    func orderCancelApplyNet(_ orderNo: String) {
        QNetworking.request(QOrderApi.queryAppOrderCancelApply(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                if let applyModer = model.transform(type: OrderCancelApplyDTO.self) {
                    if applyModer.orderCancelStatus == 1 { // 取消中
                        self.updateOrderCancelStyle()
                    }
                }
            }
        }
    }

    func updateOrderCancelStyle() {
        let detail = self.orderModer
        detail.orderMainInfoDTO.canceling = true
        self.orderDetailModel.accept((self.configOrderDetail(detail), 0, detail)) // 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
    }

    func orderDetailNet(_ orderNo: String?, action: MyActionModel? = nil) {
        QNetworking.request(SIIntegralConfirmOrderApi.integralOrderDetail(params: ["orderCode": orderNo ?? ""]).mapi) { model in
            self.hudObject.onNext(nil)
            if model.code == .success {
                if let detail = model.transform(type: MyOrderModel.self) {
                    self.orderModer = detail
                    ShareData.instance.orderStatus = detail.orderMainInfoDTO.orderStatus // 处理跨页面
                    self.orderDetailModel.accept((self.configOrderDetail(detail), 0, detail)) // 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
                    if detail.orderMainInfoDTO.orderStatus == .unsend {
                        self.orderCancelApplyNet(orderNo ?? "")
                    }
                    if let orderAction = action {
                        let actionType = orderAction.orderActionType
                        switch actionType {
                        case .pay, .detailPay:
                            let cashierOrderInfo = QOrderInfoModel.transform(from: detail.orderMainInfoDTO)
                            let cashierVC = CashierVC()
                            cashierVC.entranceType = .integralDetail
                            cashierVC.viewModel = CashierViewModel(orderInfo: cashierOrderInfo)
                            if detail.orderMainInfoDTO.tradeModel == "SECKILL" {
                                cashierVC.payType = .noChose
                            }
                            QLink.link(cashierVC)
                        default:
                            break
                        }
                    }
                }
            } else {
                if NetwrokMonitor.shared.status.value == .reachable {
                    self.toastStateObject.onNext((model.message ?? "获取订单详情失败", .failure))
                }
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if action == nil {
                    self.resultObject.onNext(.next(QResp.fail))
                    return
                }
            }
        }
    }

    func configOrderDetail(_ orderModel: MyOrderModel) -> [MyOrderDetailCellItem] {
        var dataList = [MyOrderDetailCellItem]()

        let topStateModel = MyOrderDetailCellItem()
        topStateModel.identifyType = .topState
        topStateModel.datas.append(orderModel.orderMainInfoDTO)
        dataList.append(topStateModel)

        let isHandlyDelivery = orderModel.orderMainInfoDTO.orderStatus == .unsend || orderModel.orderMainInfoDTO.orderStatus == .partSend || orderModel.orderMainInfoDTO.orderStatus == .unrecive || orderModel.orderMainInfoDTO.orderStatus == .success
        // 收货地址为空时，不需要显示物流信息
        if isHandlyDelivery == true && orderModel.orderMainInfoDTO.orderType != .PAY_DIFFERENCE && orderModel.orderConsigneeInfoV2DTO != nil {
            // 处理物流相关
            let logisticsModel = MyOrderDetailCellItem()
            logisticsModel.identifyType = .logistics

            if let detailsWaterModel = orderModel.currentDetailsRunningWaterDTOS {
                logisticsModel.datas.append(detailsWaterModel)
            } else if let waterModel = orderModel.appOrderDeliveryDetailsDTOS.first?.detailsRunningWaterDTOS.first {
                logisticsModel.datas.append(waterModel)
            }

            dataList.append(logisticsModel)
        }

        // 补差价
        if orderModel.orderMainInfoDTO.orderType != .PAY_DIFFERENCE, let orderConsigneeInfoV2DTO = orderModel.orderConsigneeInfoV2DTO {
            let addressModel = MyOrderDetailCellItem()
            addressModel.identifyType = .address
            addressModel.datas.append(orderConsigneeInfoV2DTO)
            dataList.append(addressModel)
        }

        // 包裹信息
        let packageModel = MyOrderDetailCellItem()
        packageModel.identifyType = .package
        packageModel.orderType = orderModel.orderMainInfoDTO.orderType
        let dataArray = orderModel.orderDetailV2DTOList.filter({ $0.replaceGood == false })
        packageModel.datas = dataArray
        dataList.append(packageModel)

        // 持有发票模型(通过接口请求),当有数据的时候显示,无数据的不显示
        let ticketModel = MyOrderDetailCellItem()
        ticketModel.identifyType = .ticket
        ticketModel.datas.append(orderModel)
        dataList.append(ticketModel)

        let timeModel = MyOrderDetailCellItem()
        timeModel.identifyType = .time
        timeModel.datas.append(orderModel.orderMainInfoDTO)
        dataList.append(timeModel)

        timeModel.datas = {
            let timeModel = SubMyOrderDetailCellItem()
            timeModel.subIdentifyType = .orderNo
            let orderItmeModel = SubMyOrderDetailCellItem()
            orderItmeModel.subIdentifyType = .orderTime
            var array: [SubMyOrderDetailCellItem] = [SubMyOrderDetailCellItem]()
            array.append(contentsOf: [timeModel, orderItmeModel])
            array.first?.isFirst = true
            array.last?.isLast = true
            return array
        }()

        let payInfoModel = MyOrderDetailCellItem()
        payInfoModel.identifyType = .payInfo
        dataList.append(payInfoModel)
        payInfoModel.datas = {
            var modelArray = [SubMyOrderDetailCellItem]()
            // 有支付方式
            if orderModel.orderMainInfoDTO.payMethodName != nil {
                // 支付方式
                let payTypeModel = SubMyOrderDetailCellItem()
                payTypeModel.subIdentifyType = .payType
                modelArray.append(payTypeModel)
            }
            // 积分订单-消耗积分
            let integralConsumePointsModel = SubMyOrderDetailCellItem()
            integralConsumePointsModel.subIdentifyType = .integralConsumePoints
            modelArray.append(integralConsumePointsModel)

            let integralExpressModel = SubMyOrderDetailCellItem()
            integralExpressModel.subIdentifyType = .integralExpress
            modelArray.append(integralExpressModel)
            if orderModel.orderMainInfoDTO.orderStatus == .unpay {
                // 待支付订单
                // 需支付(只在待付款出现)
                let needPayModel = SubMyOrderDetailCellItem()
                needPayModel.subIdentifyType = .needPay
                modelArray.append(needPayModel)
            } else {
                let integralActualPaymentModel = SubMyOrderDetailCellItem()
                integralActualPaymentModel.subIdentifyType = .integralActualPayment
                if orderModel.orderMainInfoDTO.orderStatus != .cancel {
                    // 非取消订单
                    modelArray.append(integralActualPaymentModel)
                } else {
                    // 取消订单 已经支付需要展示
                    if orderModel.orderMainInfoDTO.showRefundInfo {
                        modelArray.append(integralActualPaymentModel)
                    }
                }
            }

            modelArray.first?.isFirst = true
            modelArray.last?.isLast = true
            return modelArray
        }()

        // 是否展示退款退积分信息
        if orderModel.orderMainInfoDTO.showRefundInfo {
            let sectionModel = MyOrderDetailCellItem()
            sectionModel.identifyType = .integralActualReturn

            let integralReturnModel = SubMyOrderDetailCellItem()
            integralReturnModel.subIdentifyType = .integralReturn
            integralReturnModel.isFirst = true
            sectionModel.datas.append(integralReturnModel)

            let integralReturnPriceModel = SubMyOrderDetailCellItem()
            integralReturnPriceModel.subIdentifyType = .integralReturnPrice
            sectionModel.datas.append(integralReturnPriceModel)

            if orderModer.orderMainInfoDTO.isOpen {
                let integralOpenModel = SubMyOrderDetailCellItem()
                integralOpenModel.subIdentifyType = .integralExpire
                sectionModel.datas.append(integralOpenModel)
            }

            let integralOpenModel = SubMyOrderDetailCellItem()
            integralOpenModel.subIdentifyType = .integralOpen
            integralOpenModel.isLast = true
            sectionModel.datas.append(integralOpenModel)

            dataList.append(sectionModel)
        }

        return dataList
    }

    /// 刷新积分退回展示
    func updateIntegralReturn() {
        let detail = orderModer
        orderModer.orderMainInfoDTO.isOpen = !orderModer.orderMainInfoDTO.isOpen
        orderDetailModel.accept((configOrderDetail(detail), 0, detail))
    }

    /// 查询订单挽留文案
    func fetchFailedOrderInfo(orderCode: String, resultBlock: ((FailedInfoItem?) -> Void)?) {
        if self.cancelInfoModel != nil {
            resultBlock?(self.cancelInfoModel)
            return
        }
        let params = ["orderCode": orderCode, "type": "CANCEL_ORDER", "showsLoading": true] as [String: Any]
        QNetworking.request(QOrderApi.failedPayInfo(parameters: params).mapi) { model in
            if model.code == .success {
                if let detail = model.transform(type: FailedInfoItem.self) {
                    self.cancelInfoModel = detail
                    resultBlock?(detail)
                } else {
                    resultBlock?(nil)
                }
            } else {
                resultBlock?(nil)
            }
        }
    }
}
