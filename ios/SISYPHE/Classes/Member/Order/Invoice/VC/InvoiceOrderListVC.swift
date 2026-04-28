//
//  InvoiceOrderListVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/26.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUrlRoutes

import UIKit

enum InvoiceListStatus {
    case already
    case not
    case apply
}

class InvoiceOrderListVC: SBaseViewController {
    lazy var orderCollectionView: UICollectionView = {
        let flowLayout = UICollectionViewFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: flowLayout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .xFAFAFA
        collectionView.dataSource = self
        collectionView.alwaysBounceVertical = true
        collectionView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.delegate = self
        collectionView.register(cellWithClass: InvoiceOrderCell.self)
        collectionView.accessibilityValue = kShopOrderListValue
        if self.status != .not {
            collectionView.emptyDataSetView { view in
                view.isHidden = false
            }
        }

        return collectionView
    }()

    lazy var status = InvoiceListStatus.already

    var viewModel = InvoiceOrderViewModel()

    var orderList = [InvoiceOrderModel]()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
    }

    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(orderCollectionView)
        orderCollectionView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        orderCollectionView.si.reloadDataWithStyle()
    }
}

extension InvoiceOrderListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return orderList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: InvoiceOrderCell.self, for: indexPath)
        let model = orderList[indexPath.item]
        cell.config(model)

        cell.invoiceClosure = { [weak self] invoiceCell in
            guard let self = self else { return }
            let statue = MyOrderActionType(rawValue: invoiceCell.actionButton.tag)!

            switch statue {
            case .oldAddTicket: // 老订单发票
                CommonAlertView.exp_show("当前订单暂无法自主开票，若需开具发票请联系客服，请谅解", nil, nil, "确定") { _ in
                }
            case .detailTicket: // 发票详情//
                // 跳转查看发票详情
                routeToURL(SiSYPHEURLPathMap.invoiceList.rawValue, ["orderNo": model.orderMainInfoDTO.orderCode ?? ""])
            case .addTicket: // 添加发票
                // 请调orderAddTiketNet 接口
                if model.orderMainInfoDTO.tradeAmount == 0.00 {
                    QToast(message: "可开票金额为0，均不可开具发票")
                    return
                }
                let view = InvoicePopView()
                view.orderCode = model.orderMainInfoDTO.orderCode ?? ""
                view.popType = .addTicket
                view.resultBlock = { model, isNeedBtnClick in
                    if let model = model {
                        if !isNeedBtnClick {
                            self.viewModel.addInvoiceBuyerInfo(model: model, type: .addTicket)
                        }
                    }
                }
                view.whetherNeedInvoice.accept(true)
                view.show()

            case .modifyTicket: // 修改发票
                // 请调orderModifyTiketNet 接口
                let view = InvoicePopView()
                view.orderCode = model.orderMainInfoDTO.orderCode ?? ""
                view.popType = .modifyTicket
                view.resultBlock = { model, _ in
                    if let model = model {
                        self.viewModel.addInvoiceBuyerInfo(model: model, type: .modifyTicket)
                    }
                }
                view.whetherNeedInvoice.accept(false)
                view.show()

            default:
                break
            }
        }

        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = orderList[indexPath.item]
        return InvoiceOrderCell.cellSize(model)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 8
    }
}

extension InvoiceOrderListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
