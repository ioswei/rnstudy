//
//  CouponGiftChooseVC.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/14.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol SiSYPHEBase.BaseCellDelegate
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit

private let kBottomHeight: CGFloat = 169
class CouponGiftChooseVC: SBaseViewController {
    var type = QCouponType.nomarl
    let viewModel = QCouponVModel()
    
    var selCoupon: QCouponModel = QCouponModel()
    var selIndex: IndexPath = IndexPath.init(row: 0, section: 0)

    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .xF7F7F7
        self.customTitle = "选择优惠券"
        viewLayout()
        bindViewModel()
        viewModel.type = type
        viewModel.couponList(false, isGift: true)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.viewModel.couponList(false,isGift: true)
    }
    
    @objc func comfirmClick() {
        let alertView = CommonAlertView(title: "温馨提示", message: "优惠券分享后不可再使用，好友24小时未领取系统自动退回至您的账户。您确定分享吗？")
        let cancelAction = CommonAlertAction(title: "取消",
                                             type: .cancel, handler: { })
        let confirmAction = CommonAlertAction(title: "确认") { [weak self] in
            self?.shareAction()
        }
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
    }
    
    /// 分享时间
    func shareAction() {
        self.viewModel.fentchCouponShareLink(couponInfoCode: selCoupon.couponCode) {[weak self] model in
            guard let self = self else { return }
            
            let couponPop = CouponGiftSharePopView()
            couponPop.giftSuccessModel = model
            couponPop.show()
            
            self.viewModel.couponList(false,isGift: true)
            self.bottomView.confirmButton.isEnabled = false
            self.bottomView.confirmButton.setTitle("请选择赠送的优惠券", for: .normal)
            NotificationCenter.default.post(name: QNotificationKey.couponRefreshKey.name, object: nil)
        }
    }
    
    // MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: ChoseNewCouponCell.self)
        customTableView.si.addPullToRefresh {  [weak self] in
            guard let self = self else { return }
            self.viewModel.couponList(false,isGift: true)
            self.bottomView.confirmButton.isEnabled = false
            self.bottomView.confirmButton.setTitle("请选择赠送的优惠券", for: .normal)
        }
        customTableView.si.addInfiniteScrolling {  [weak self] in
            self?.viewModel.couponList(true,isGift: true)
        }
        customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.couponList(false, isGift: true)
        }
        self.viewModel.dataList.asDriver().drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.customTableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无可赠送优惠券")
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.customTableView.si.reloadData(.lost)
            case .failed:
                self.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                switch status {
                case .endHeaderRefresh:
                    self?.customTableView.si.closeLoading(false, false)
                case .endFooterRefresh:
                    self?.customTableView.si.closeLoading()
                case .noMoreData:
                    self?.customTableView.si.closeLoading(true, false)
                default:
                    break
                }}).disposed(by: rx.disposeBag)
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.customTableView)
        self.view.addSubview(self.bottomView)
        self.customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(NavBarHeight)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-kBottomHeight)
        }
    }

    // MARK: - lazy properties
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.si.bottomView()
        view.separatorStyle = .none
        view.dataSource = self
        view.delegate = self
        view.backgroundColor = .xF7F7F7
        view.contentInset = UIEdgeInsets.init(top: 16, left: 0, bottom: 16, right: 0)
//        view.tableHeaderView = headerView
        view.emptyDataSetView { view in
            view.isHidden = false
        }
        return view
    }()

    lazy var bottomView = ChoseCouponBottomView().then { view in
        view.frame = CGRect.init(x: 0, y: QHeightScreen-kBottomHeight, width: QWidthScreen, height: kBottomHeight)
        view.backgroundColor = .xFAFAFA
        view.confirmButton.addTarget(self, action: #selector(comfirmClick), for: .touchUpInside)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
    }

}
extension CouponGiftChooseVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let count = self.viewModel.dataList.value.count
        return count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = self.viewModel.dataList.value[indexPath.row]
        let cell = tableView.dequeueReusableCell(withClass: ChoseNewCouponCell.self)
        cell.delegate = self
        cell.selectionStyle = .none
        if self.type == .nomarl {
        } else if self.type == .used {
            cell.tagView.image = R.image.ic_coupon_used()
        } else if self.type == .over {
            cell.tagView.image = R.image.ic_coupon_overdue()
        }
        cell.couponActivityModel = model
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        selCoupon.isChose = false
        
        let preCell = tableView.cellForRow(at: selIndex) as? ChoseNewCouponCell ?? ChoseNewCouponCell()
        preCell.choseButton.isEnabled = false
        
        let cell = tableView.cellForRow(at: indexPath) as? ChoseNewCouponCell ?? ChoseNewCouponCell()
        cell.choseButton.isEnabled = true
        
        let item = self.viewModel.dataList.value[indexPath.row]
        item.isChose = true
        selCoupon = item
        selIndex = indexPath
        
        self.bottomView.confirmButton.isEnabled = true
        self.bottomView.confirmButton.setTitle("下一步", for: .normal)
    }
}

extension CouponGiftChooseVC: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? QNewCouponCell,
            let indexPath = self.customTableView.indexPath(for: cell) {
            let couponActivityModel = self.viewModel.dataList.value[indexPath.row]
            couponActivityModel.isExpand = !couponActivityModel.isExpand
            self.customTableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无可赠送优惠券")
        }
    }
}
