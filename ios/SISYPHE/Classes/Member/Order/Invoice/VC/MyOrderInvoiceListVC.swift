//
//  MyOrderInvoiceListVC.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import SiSYPHEUIKit
import SiSYPHEUrlRoutes

import UIKit


class MyOrderInvoiceListVC: SBaseViewController {
    private var invoiceViewModel = InvoiceOrderViewModel()
    var orderCode = ""
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .xFAFAFA
        viewLayout()
        bindViewModel()
    }

    private func bindViewModel() {
        invoiceViewModel.invoiceDetailRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.invoiceViewModel.invoiceDetailRelay.value.hasCancelInvoice {
                self.customNavBarView.rightTitle = "取消开票"
                self.customNavBarView.rightButton.setTitleColor(.x046626, for: .normal)
                self.customNavBarView.rightButton.isHidden = false
            } else if self.invoiceViewModel.invoiceDetailRelay.value.hasReplaceInvoice {
                self.customNavBarView.rightTitle = "换开发票"
                self.customNavBarView.rightButton.setTitleColor(.x046626, for: .normal)
                self.customNavBarView.rightButton.isHidden = false
            } else {
                self.customNavBarView.rightButton.isHidden = true
            }
            if !self.invoiceViewModel.invoiceDetailRelay.value.hasReadInvoiceIngShowText.isEmpty {
                self.topView.noticeLabel.text = self.invoiceViewModel.invoiceDetailRelay.value.hasReadInvoiceIngShowText
                self.topView.isHidden = false
                self.tableView.snp.remakeConstraints { make in
                    make.leading.trailing.bottom.equalToSuperview()
                    make.top.equalTo(self.topView.snp.bottom)
                }
            } else {
                self.topView.isHidden = true
                self.tableView.snp.remakeConstraints { make in
                    make.leading.trailing.bottom.equalToSuperview()
                    make.top.equalTo(NavBarHeight)
                }
            }
            self.tableView.reloadData()
        }).disposed(by: rx.disposeBag)
        invoiceViewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.dismissHud()
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        invoiceViewModel.cancelSuccObject.subscribe(onNext: { [weak self] (isSucc) in
            guard let self = self else { return }
            if isSucc {
                self.navigationController?.popViewController(animated: true)
                QNotification.post(name: QNotificationKey.orderFresh.name, object: self.orderCode)
            } else {
                self.invoiceViewModel.getOrderInvoiceDetail(orderCode: orderCode)
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        invoiceViewModel.getOrderInvoiceDetail(orderCode: orderCode)
    }

    private func viewLayout() {
        customTitle = "西西弗发票服务"
        view.backgroundColor = .xFAFAFA

        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.equalToSuperview()
            make.height.equalTo(RegionLimitedView.height)
        }

        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
    }

    // MARK: - Action

    override func rightAction() {
        if invoiceViewModel.invoiceDetailRelay.value.hasCancelInvoice {
            // 取消开票
            let alertController = CommonAlertView(title: "是否取消开票申请？",
                                                  message: nil)
            let cancelAction = CommonAlertAction(title: "不取消", type: .cancel)
            let confirmAction = CommonAlertAction(title: "取消开票", handler: {
                self.view.addHud()
                self.invoiceViewModel.invoiceCancel(orderCode: self.invoiceViewModel.invoiceDetailRelay.value.orderCode ?? "")
            })
            alertController.actions = [cancelAction, confirmAction]
            alertController.show()
        } else {
            // 换开
            let view = InvoicePopView()
            view.orderCode = orderCode
            view.code = invoiceViewModel.invoiceDetailRelay.value.code ?? ""
            view.popType = .replaceInvoice
            view.resultBlock = { [weak self] model, _ in
                guard let self = self else { return }
                if model != nil {
                    self.invoiceViewModel.getOrderInvoiceDetail(orderCode: self.orderCode)
                }
            }
            view.whetherNeedInvoice.accept(true)
            view.show()
        }
    }

    // MARK: - Getter

    private lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: MyOrderInvoiceListCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.scrollIndicatorInsets = UIEdgeInsets.zero
        tableView.estimatedRowHeight = 500
        tableView.contentInset = UIEdgeInsets(top: 16, left: 0, bottom: QHeightBottom, right: 0)
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        return tableView
    }()

    private lazy var topView = RegionLimitedView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FEF4F4")
        view.noticeLabel.textColor = .xC50000
        view.noticeLabel.font = .xRegular(12)
        view.icon.image = R.image.orderConfirmLimited()?.si.imageWithTintColor(color: .xC50000)
        view.isHidden = true
    }
}

extension MyOrderInvoiceListVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MyOrderInvoiceListCell.self, for: indexPath)
        let model = invoiceViewModel.invoiceDetailRelay.value
        cell.model = model
        cell.invoiceClosure = { [weak self] _ in
            guard let self = self else { return }
            if model.infoDTOList[indexPath.section].invoiceFileUrl.isEmpty {
                SIToast.makeToast("发票预览文件暂未生成，请稍后查看", .prompt)
                return
            }
            routeToURL(SiSYPHEURLPathMap.invoicePreview.rawValue, ["orderNo":  self.orderCode, "mediaUrl": model.infoDTOList[indexPath.section].invoiceFileUrl])
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 16
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
    }
}
