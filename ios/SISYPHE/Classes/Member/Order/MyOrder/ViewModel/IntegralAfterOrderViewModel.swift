//
//  IntegralAfterOrderViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Differentiator
import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import UIKit

public enum IntegralAfterOrderRowType: String {
    case goods = "商品"
    case state = "状态"
    case oddNumbers = "售后单号"
    case time = "售后时间"
    case returnIntegral = "退回积分"
    case returnMoney = "退回钱"
    case expire = "积分到期时间"
    case open = "展开"
}

class IntegralAfterOrderViewModel: QViewModel {
    var index: Int = 1
    var pageSize = 10
    var sourceOrderCode = ""
    var afterList = BehaviorRelay(value: [SectionModel<String, (IntegralAfterOrderRowType, Any)>]())

    func afterRecordList(isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        params["sourceOrderCode"] = sourceOrderCode
        QNetworking.request(SIIntegralConfirmOrderApi.integralAfterSalesPage(params: params).mapi) { response in
            if response.code == .netLost {
                self.resultObject.onNext(.lost)
                return
            }
            if response.code == .success {
                var isScrollTop = false
                var items = self.afterList.value
                if (items.count > self.pageSize) && self.index == 1 { // 当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }
                if let array = response.transform(type: IntegralAfterOrderModel.self, data: response.data?["records"] as? [Any]) {
                    array.forEach { model in
                        var rowArray = [(IntegralAfterOrderRowType, Any)]()
                        rowArray.append((.state, model))
                        model.detailList.forEach { goodsModel in
                            rowArray.append((.goods, goodsModel))
                        }

                        rowArray.append((.oddNumbers, model))
                        rowArray.append((.time, model))
                        /// 售后订单状态 1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消;9:撤单处理中;10:售后取消中;11:售后撤回;12:待仓库收货;15:待换货审核; 16:待换货寄回; 17:待仓库发货;18:已部分发货;19:待用户收货 integer
                        if model.orderStatus == 1 || model.orderStatus == 2  || model.orderStatus == 15 || model.orderStatus == 5 {
                            // 售后取消
                            //4.预计退回积分：后台申请售后时的值，待客服审核/退款中状态下展示预计值
                            rowArray.append((.returnIntegral, model))
                            //5.预计退回运费：后台申请售后时的值，为0则不展示，待客服审核/退款中状态下展示
                            if model.applyFreightRefundAmount > 0 {
                                rowArray.append((.returnMoney, model))
                            }
                        }
                        if model.orderStatus == 6 {
                            // 售后成功
                            rowArray.append((.returnIntegral, model))
                            //售后成功后，实际退回的值，为0则不展示
                            if model.actualFreightRefundAmount > 0 {
                                rowArray.append((.returnMoney, model))
                            }
                            rowArray.append((.open, model))
                        }
                        items.append(SectionModel(model: "", items: rowArray))
                    }
                }
                self.afterList.accept(items)

                if self.index == response.pages || response.pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }
                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }
            } else {
                self.resultObject.onNext(.failed)
                self.resultObject.onNext(.refresh(false))
                self.toastStateObject.onNext((response.message ?? "订单获取失败", .failure))
            }
        }
    }

    func updateOpenStae(at section: Int) {
        var array = afterList.value
        var sectionModel = array[section]
        guard let model = sectionModel.items.first as? (IntegralAfterOrderRowType, IntegralAfterOrderModel) else { return }
        model.1.isOpen = !model.1.isOpen
        if model.1.isOpen {
            let itme: (IntegralAfterOrderRowType, Any) = (.expire, model.1)
            sectionModel.items.insert(itme, at: sectionModel.items.count - 1)
        } else {
            sectionModel.items.remove(at: sectionModel.items.count - 2)
        }
        array[section] = sectionModel
        afterList.accept(array)
    }
}
