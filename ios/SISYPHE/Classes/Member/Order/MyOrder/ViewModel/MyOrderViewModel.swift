//
//  QOrderVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseViewModel
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes

import Differentiator

import RxCocoa
import RxDataSources
import class RxSwift.PublishSubject
import UIKit

class MyOrderViewModel: OrderDetailBaseViewModel {
    var dataList = BehaviorRelay(value: [SectionModel<String, OrderListModel>]())
    var afterDataList = BehaviorRelay(value: [SectionModel<String, OrderListDetailModel>]())
    var index: Int = 1
    var pageSize = 10

    var orderDetailModel = BehaviorRelay(value: ([MyOrderDetailCellItem](), 0, MyOrderModel()))

    var isOrderNetScuccess = false // 监听接口请求是否成功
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
            routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": actionModel.orderNo])
        case .pay, .detailPay: // 立即支付
            self.orderDetailNet(actionModel.orderNo, action: actionModel)
        case .delete, .detailDelete: // 删除订单

            CommonAlertView.exp_show("确认删除该订单？", nil, "取消", "确认") { cancel in
                if cancel {
                    self.orderDeleteNet(actionModel.orderNo, actionModel: actionModel)
                }
            }

        case .oldAddTicket: // 老订单发票
            CommonAlertView.exp_show("当前订单暂无法自主开票，若需开具发票请联系客服，请谅解", nil, nil, "确定") { _ in
            }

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

            CommonAlertView.exp_show("确认收货？", nil, "取消", "确认") { cancel in
                if cancel {
                    self.orderConfirmNet(actionModel.orderNo)
                }
            }

        case .addTime: // 延长收货

            CommonAlertView.exp_show("确认延长收货？", nil, "取消", "确认") { cancel in
                if cancel {
                    self.orderAddTimeNet(actionModel.orderNo)
                }
            }

        case .cancel: // 取消订单

            self.fetchFailedOrderInfo(orderCode: actionModel.orderNo) { [weak self] model in
                guard let self = self else { return }
                if let item = model, !item.copywriting.isEmpty {
                    let alertView = CommonAlertView(title: item.copywriting, message: "")
                    alertView.hightString = item.highlight
                    let cancelAction = CommonAlertAction(title: "残忍取消", type: .cancel) {
                        self.cancelOrder(actionModel: actionModel)
                    }
                    let confirmAction = CommonAlertAction(title: "我再想想", handler: {})
                    alertView.actions = [cancelAction, confirmAction]
                    alertView.show()
                } else {
                    let alertView = CommonAlertView(title: "本单已享质量保障，有任何质量问题可包邮退换货。确定继续取消订单？", message: "")
                    alertView.titleAttributes = [.font: UIFont.xRegular(14),
                                                 .foregroundColor: UIColor.x333333]
                    let cancelAction = CommonAlertAction(title: "残忍取消", type: .cancel) {
                        self.cancelOrder(actionModel: actionModel)
                    }
                    let confirmAction = CommonAlertAction(title: "我再想想", handler: {})
                    alertView.actions = [cancelAction, confirmAction]
                    alertView.show()
                }
            }

        case .record: // 售后记录
            let afterRecordVC = MyAfterRecordListVC()
            afterRecordVC.viewModel.sourceOrderCode = actionModel.orderNo
            QLink.link(afterRecordVC)

        case .batchRefund:
            let salesVC = QAfterGoodsListVC()

//                //部分发货下未发货商品不展示
//                if orderModer.orderMainInfoDTO.orderStatus == .partSend {
//                    let list = actionModel.afterSalesgoods.filter({$0.deliveryStatus == 1})
//                    salesVC.goodsList = list
//                } else {
//                    salesVC.goodsList = actionModel.afterSalesgoods
//                }

            // 过滤 > 0 && 重置数据
            let modelGoods = actionModel.afterSalesgoods.filter({ $0.deliverAvailableAfterSaleAmount > 0 })
            modelGoods.forEach { childGoods in
                childGoods.isBatchSalesSelected = false
                childGoods.userSelectAmount = 1
            }
            salesVC.goodsList = modelGoods
            salesVC.orderNo = actionModel.orderNo
            QLink.link(salesVC)
        default:
            break
        }
    }

    /// 取消订单
    func cancelOrder(actionModel: MyActionModel) {
        self.afterCancelReason { [weak self] models in
            guard let self = self else { return }
            let view = QCancelOrderView()
            view.models = models
            view.showRestoreCart = self.cancelInfoModel?.showRestoreCart ?? false
            view.noticeString = self.cancelInfoModel?.quickTips ?? "限时优惠活动、预售、秒杀等资格可能失效订单一旦取消，无法恢复"
            view.resultBlock = { result in
                self.orderCancelReasonNet(actionModel.orderNo, restoreCart: result.isAddCart, reason: result.reason)
            }
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailCancelOrder.rawValue, properties: clickPrams)
        }
    }
}

extension MyOrderViewModel {
    func orderList(_ type: QOrderState, _ isLoadMore: Bool = false) {
        if type == .replace {
            self.afterList(isLoadMore)
            return
        }
        if !isLoadMore {
            index = 1
            isOrderNetScuccess = false
        }
        var params = [String: Any]()
        // orderStatus: 订单状态 0:待付款;1:待发货;2:待收货;3:已完成;4:已取消; ,
        if type != .all {
            params["orderStatus"] = type.rawValue
        }
        params["pageNum"] = index
        params["pageSize"] = pageSize
        QNetworking.request(QOrderApi.orderList(params: params, verification: "\(type.rawValue)").mapi) { model in
            if model.code == .netLost {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(.lost)
                return
            }
            if model.code == .success {
                self.isOrderNetScuccess = true
                var isScrollTop = false
                var items = self.dataList.value
                if (items.count > self.pageSize) && self.index == 1 { // 当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }

                if let array = model.transform(type: OrderListModel.self, data: model.data?["records"] as? [Any]) {
                    let models = array.map { model -> SectionModel<String, OrderListModel> in
                        SectionModel(model: "", items: [model, model])
                    }
                    items.append(contentsOf: models)
                }

                self.dataList.accept(items)
                let pages = model.data?["pages"] as? Int
                if self.index == pages || pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }

                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }

            } else {
                self.resultObject.onNext(.refresh(false))
                if model.code != .cancle {
                    self.resultObject.onNext(.toast(model.message ?? "订单获取失败"))
                }
                self.resultObject.onNext(.failed)
            }
        }
    }

    func orderSearchList(_ keyWord: String?, _ isLoadMore: Bool = false) {
        guard let keyWord = keyWord else { return }
        if keyWord.count == 0 { return }
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["keyWord"] = keyWord
        params["pageNum"] = index
        params["pageSize"] = pageSize
        QNetworking.request(QOrderApi.orderList(params: params, verification: "search").mapi) { model in
            if model.code == .netLost {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(.lost)
                return
            }
            if model.code == .success {
                var isScrollTop = false
                var items = self.dataList.value
                if (items.count > self.pageSize) && self.index == 1 { // 当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }
                if let array = model.transform(type: OrderListModel.self, data: model.data?["records"] as? [Any]) {
                    let models = array.map { model -> SectionModel<String, OrderListModel> in
                        SectionModel(model: "", items: [model, model])
                    }
                    items.append(contentsOf: models)
                }

                self.dataList.accept(items)

                let pages = model.data?["pages"] as? Int
                if self.index == pages || pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }
                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }
            } else {
                self.resultObject.onNext(.refresh(false))
                self.resultObject.onNext(.failed)
                if model.code != .cancle {
                    self.resultObject.onNext(.toast(model.message ?? "订单获取失败"))
                }
            }
        }
    }

    func afterList(_ isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        QNetworking.request(QOrderApi.afterList(params: params).mapi) { model in
            if model.code == .netLost {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                return
            }
            if model.code == .success {
                if self.index == 1 {
                    self.afterDataList.accept([SectionModel(model: "", items: [])])
                }
                var items = self.afterDataList.value
                if let array = model.transform(type: OrderListDetailModel.self, data: model.data?["records"] as? [Any]) {
                    let models = array.map { model -> SectionModel<String, OrderListDetailModel> in
                        SectionModel(model: "", items: [model])
                    }
                    items.append(contentsOf: models)
                }
                if self.index == model.pages || model.pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }
                self.afterDataList.accept(items)
            } else {
                self.resultObject.onNext(.toast(model.message ?? "订单获取失败"))
            }
        }
    }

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
                self.resultObject.onNext(.toast(model.message ?? "确认收货成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "确认收货失败"))
            }
        }
    }

    /// 删除订单
    func orderDeleteNet(_ orderNo: String, actionModel: MyActionModel) {
        QNetworking.request(QOrderApi.orderClientDelete(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                self.resultObject.onNext(.toast(model.message ?? "订单删除成功"))
                if actionModel.orderActionType == .delete {
                    self.resultObject.onNext(.refresh(nil))
                } else if actionModel.orderActionType == .detailDelete {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    QLink.dismiss()
                }

            } else {
                self.resultObject.onNext(.toast(model.message ?? "订单删除失败"))
            }
        }
    }

    /// 延长收货
    func orderAddTimeNet(_ orderNo: String) {
        QNetworking.request(QOrderApi.orderExtendReceiptTime(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                if let currentVC = (self.si.getCurrentVC() as? MyOrderDetailVC), currentVC.isKind(of: MyOrderDetailVC.self) {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil) // 订单详情
                } else {
                    self.resultObject.onNext(.refresh(nil))
                }

                self.resultObject.onNext(.toast(model.message ?? "延长收货成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "延长收货失败"))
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
                // 测试数据
//                let detail = self.orderModer
//                detail.orderMainInfoDTO.canceling = true
//                let allPackage = detail.orderLogisticsV2DTOS.count + (detail.unDeliverOrderDetail.count > 0 ? 1 : 0) + (detail.unDeliverCancelOrderDetail.count > 0 ? 1 : 0)
//                self.orderDetailModel.accept((self.configOrderDetail(detail), allPackage, detail))// 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
            }
        }
    }

    func updateOrderCancelStyle() {
        let detail = self.orderModer
        detail.orderMainInfoDTO.canceling = true
        self.orderDetailModel.accept((self.configOrderDetail(detail), 0, detail)) // 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
    }

    func orderDetailNet(_ orderNo: String?, action: MyActionModel? = nil) {
        QNetworking.request(QOrderApi.orderDetail(params: ["orderCode": orderNo ?? ""]).mapi) { model in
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
                            cashierVC.entranceType = actionType == .pay ? .orderList : .orderDetail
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
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if NetwrokMonitor.shared.status.value == .reachable {
                    self.resultObject.onNext(.toast(model.message ?? "获取订单详情失败"))
                }
                if action == nil {
                    self.resultObject.onNext(.next(QResp.fail))
                    return
                }
            }
        }
    }

    func cancelRefundList(_ dataList: [MyOrderGoodsModel], _ orderCode: String, _ reason: String, _ pageType: OrderPageEnum = .detail) {
        var paramsArray = [[String: Any]]()
        var paramsDic = [String: Any]()
        var skuCodes = [String]()
        for itemModel in dataList {
            var tempDic = [String: Any]()
            tempDic["deliverStatus"] = "WAIT_DELIVER"
            tempDic["orderDetailId"] = itemModel.orderDetailId
            tempDic["quantity"] = itemModel.dynamicUnDeliverAmount
            tempDic["refundAmount"] = itemModel.price.priceString
            tempDic["skuCode"] = itemModel.skuCode
            paramsArray.append(tempDic)
            skuCodes.append(itemModel.skuCode ?? "")
        }
        paramsDic["details"] = paramsArray
        paramsDic["orderCode"] = orderCode
        paramsDic["reason"] = reason
        QNetworking.request(QOrderApi.unDeliverApplyRefund(params: paramsDic).mapi) { model in
            if model.code == .success {
                QToast(message: model.message ?? "商品已取消")
                if pageType == .afterGoods {
                    QLink.dismiss()
                }
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
            } else {
                QToast(message: model.message ?? "商品取消失败")
            }
        }

        let clickPrams = ["skuCodes": skuCodes.joined(separator: ",")] as [String: Any]
        Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailCancelconfirm.rawValue, properties: clickPrams)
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

        // 换购
        let redemptionModel = MyOrderDetailCellItem()
        redemptionModel.identifyType = .redemption
        redemptionModel.orderType = orderModel.orderMainInfoDTO.orderType
        redemptionModel.datas = orderModel.orderDetailV2DTOList.filter({ $0.replaceGood == true })
        dataList.append(redemptionModel)

        // 持有发票模型(通过接口请求),当有数据的时候显示,无数据的不显示
        let ticketModel = MyOrderDetailCellItem()
        ticketModel.identifyType = .ticket
        ticketModel.datas.append(orderModel)
        dataList.append(ticketModel)

        if orderModel.orderMainInfoDTO.orderType != .PAY_DIFFERENCE {
            // 订单备注信息(订单没有备注的时候，订单详情页不展示该字段)
            if let orderMemo = orderModel.orderMainInfoDTO.memo?.trimmingCharacters(in: .whitespacesAndNewlines), orderMemo.count > 0 {
                let orderNoteModel = MyOrderDetailCellItem()
                orderNoteModel.identifyType = .orderNote
                orderNoteModel.datas.append(orderModel)
                dataList.append(orderNoteModel)
            }
        }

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
            if let payTime = orderModel.orderPayInfoV2DTO.payTime {
                if !payTime.isEmpty {
                    let payTimeModel = SubMyOrderDetailCellItem()
                    payTimeModel.subIdentifyType = .payTime
                    array.append(payTimeModel)
                }
            }
            array.first?.isFirst = true
            array.last?.isLast = true
            return array
        }()

        let payInfoModel = MyOrderDetailCellItem()
        payInfoModel.identifyType = .payInfo
        dataList.append(payInfoModel)
        payInfoModel.datas = {
            // 支付方式
            let payTypeModel = SubMyOrderDetailCellItem()
            payTypeModel.subIdentifyType = .payType
            // 商品原价 // 应付金额
            let goodsPriceModel = SubMyOrderDetailCellItem()
            goodsPriceModel.subIdentifyType = .goodsPrice
            // 运费
            let expressModel = SubMyOrderDetailCellItem()
            expressModel.subIdentifyType = .express
            // 邮费优惠金额
            let expressDiscountModel = SubMyOrderDetailCellItem()
            expressDiscountModel.subIdentifyType = .expressDiscountPrice
            // 优惠金额
            let discountModel = SubMyOrderDetailCellItem()
            discountModel.subIdentifyType = .discountPrice
            // 券优惠金额
            let couponsDiscountModel = SubMyOrderDetailCellItem()
            couponsDiscountModel.subIdentifyType = .couponsiscountPrice
            // 需支付(只在待付款出现)
            let needPayModel = SubMyOrderDetailCellItem()
            needPayModel.subIdentifyType = .needPay

            let orderInfoModel = orderModel.orderMainInfoDTO
            // 优惠金额
            var totalDiscountAmount = 0.0
            orderModel.orderDiscountInfoDTO.forEach({
                totalDiscountAmount += $0.discountAmount
            })
            orderModel.comboDiscountInfos.forEach({
                totalDiscountAmount += $0.totalDiscountAmount
            })
            totalDiscountAmount += orderInfoModel.freightPeculiarDiscount
            totalDiscountAmount += orderInfoModel.productPeculiarDiscount
            // 券活动优惠金额
            var totalCouponsDiscountAmount = 0.0
            orderModel.orderCouponInfoDTO.forEach({
                totalCouponsDiscountAmount += $0.discountAmount
            })

            // 运费优惠金额
            var expresssDiscountAmount = 0.0
            orderModel.orderFreightInfoDTO.forEach({
                expresssDiscountAmount += $0.discountAmount
            })
            var modelArray = [SubMyOrderDetailCellItem]()
            // 有支付方式
            if orderModel.orderMainInfoDTO.payMethodName != nil {
                modelArray.append(payTypeModel)
            }
            if totalDiscountAmount == 0.0 {
                modelArray.append(contentsOf: [goodsPriceModel, expressModel])
            } else {
                modelArray.append(contentsOf: [goodsPriceModel, discountModel, expressModel])
            }
            // 运费优惠金额
            if expresssDiscountAmount > 0.0 {
                modelArray.append(expressDiscountModel)
            }
            // 券活动优惠金额
            if totalCouponsDiscountAmount > 0.0 {
                modelArray.append(couponsDiscountModel)
            }
            if orderModel.orderMainInfoDTO.orderStatus == .unpay {
                modelArray.append(needPayModel)
            }

            modelArray.first?.isFirst = true
            modelArray.last?.isLast = true
            return modelArray

        }()

        if orderModel.orderMainInfoDTO.payMethodName != nil && orderModel.orderMainInfoDTO.orderType != .PAY_DIFFERENCE { // 有支付信息,//补差价 代付款 已取消 退款中  没有支付信息
            let scoreModel = MyOrderDetailCellItem()
            scoreModel.identifyType = .score
            scoreModel.datas.append(orderModel.orderMainInfoDTO)
            dataList.append(scoreModel)

            scoreModel.datas = {
                let tradeModel = SubMyOrderDetailCellItem()
                tradeModel.subIdentifyType = .tradeAccount
                tradeModel.isFirst = true
                let subScoreModel = SubMyOrderDetailCellItem()
                subScoreModel.subIdentifyType = .subScore
                tradeModel.isLast = true
                return [tradeModel, subScoreModel]
            }()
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
