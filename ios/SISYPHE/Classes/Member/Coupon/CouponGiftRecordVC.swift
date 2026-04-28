//
//  CouponGiftRecordVC.swift
//  SISYPHE
//
//  Created by blank on 2024/3/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import UIKit

class CouponGiftRecordVC: SBaseViewController {
    override func viewDidLoad() {
        super.viewDidLoad()
        layoutUI()
        bind()
    }

    // MARK: - layoutUI

    private func layoutUI() {
        customTitle = "我的赠送记录"
        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
       
        customTableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.couponList(false)
        }
        
        customTableView.si.addInfiniteScrolling  { [weak self] in
            self?.viewModel.couponList(true)
        }
        sharePopView.shareBlock = { [weak self] shareModel in
            self?.viewModel.shareToWX(model: shareModel)
        }
    }

    // MARK: - bind

    private func bind() {
        viewModel.dataList.asDriver().drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.customTableView.si.reloadData()
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.asObservable().subscribe(
            onNext: { [weak self] status in
                switch status {
                case .failed:
                    self?.customTableView.si.reloadDataWithStyle()
                case .lost:
                    self?.customTableView.si.reloadDataWithStyle()
                default:
                    break
                }
            }).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] status in
                switch status {
                case .endHeaderRefresh:
                    self?.customTableView.si.closeLoading(false, false)
                case .endFooterRefresh:
                    self?.customTableView.si.closeLoading()
                case .noMoreData:
                    self?.customTableView.si.closeLoading(true, false)
                default:
                    break
                }
            }).disposed(by: rx.disposeBag)
        viewModel.refreshObject.asObservable().subscribe(
            onNext: { [weak self] model in
                if let type = model as? CouponGiftRecordViewModelAction {
                    switch type {
                    case .dismissHud:
                        self?.view.dismissHud()
                    case let .reload(index):
                        self?.customTableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
                    }
                }
            }).disposed(by: rx.disposeBag)
        reloadData()
    }

    // MARK: - Method

    override func baseLoginSucessDataRefresh() {
        viewModel.couponList()
    }

    private func reloadData() {
        view.addHud()
        viewModel.couponList()
    }

    private func cancel(model: CouponGiftRecordModel) {
        let alertController = CommonAlertView(title: "是否取消本次赠送？",
                                              message: nil)
        let cancelAction = CommonAlertAction(title: "不取消", type: .cancel)
        let confirmAction = CommonAlertAction(title: "确认取消", handler: { [weak self] in
            self?.viewModel.cancelGift(model: model)
        })
        alertController.actions = [cancelAction, confirmAction]
        alertController.show()
    }

    private func share(model: CouponGiftRecordModel) {
        sharePopView.shareModel = model
        sharePopView.show()
    }

    // MARK: - lazy properties

    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.si.bottomView()
        view.separatorStyle = .none
        view.dataSource = self
        view.delegate = self
        view.backgroundColor = .xF7F7F7
        view.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        view.register(cellWithClass: CouponGiftRecordCell.self)
        return view
    }()

    private lazy var viewModel: CouponGiftRecordViewModel = {
        let view = CouponGiftRecordViewModel()
        return view
    }()

    private lazy var sharePopView: CouponGiftRecordSharePopView = {
        let view = CouponGiftRecordSharePopView()
        return view
    }()
}

extension CouponGiftRecordVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataList.value.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CouponGiftRecordCell.self, for: indexPath)
        cell.model = viewModel.dataList.value[indexPath.row]
        cell.cancleBlock = { [weak self] model in
            self?.cancel(model: model)
        }
        cell.shareBlock = { [weak self] model in
            self?.share(model: model)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
    }
}
