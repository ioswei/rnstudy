//
//  QCouponVC.swift
//  
//
//  Created by 西西弗文化传播有限公司 on 2019/11/11.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxSwift.Observable
import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

import RxCocoa
import RxDataSources
import JXSegmentedView


enum QCouponType: Int, HandyJSONEnum {
    case used = 0
    case nomarl = 1
    case over = 2
}

class QCouponVC: SBaseViewController {
    var type = QCouponType.nomarl
    let viewModel = QCouponVModel()

    lazy var headerView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 40)
        view.addSubview(ruleButton)
        ruleButton.snp.makeConstraints { make in
            make.right.equalTo(-15)
            make.centerY.equalToSuperview()
            make.height.equalTo(40)
            make.width.equalTo(74)
        }
        ruleButton.si.imagePosition(at: .right, space: 4)
    }
    
    lazy var ruleButton = UIButton().then { button in
        button.isHidden = true
        button.qk.setProperty(font: .xRegular(14), title: "规则说明", fontColor: .xBlack(1.0))
        button.setImage(UIImage.init(named: "coupe_change_icon"), for: .normal)
        button.addTarget(self, action: #selector(ruleJumpTo), for: .touchUpInside)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .xFAFAFA
        viewLayout()
        bindViewModel()
        viewModel.type = type
        viewModel.couponList(false)
        
        NotificationCenter.default.addObserver(self, selector: #selector(refreshList), name: QNotificationKey.couponRefreshKey.name, object: nil)
    }
    
    @objc func refreshList() {
        self.viewModel.couponList(false)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.viewModel.couponList(false)
    }
    
    @objc func ruleJumpTo() {
        let webVC = QWebVC()
        webVC.naviTitle = R.string.localizable.userCouponsRuleTitle()
        webVC.urlString = QWebUrl.couponRuleAgreement
        self.navigationController?.pushViewController(webVC, animated: true)
    }
    
    // MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: QNewCouponCell.self)
        customTableView.si.addPullToRefresh {  [weak self] in
            self?.viewModel.couponList(false)
        }
        customTableView.si.addInfiniteScrolling {  [weak self] in
            self?.viewModel.couponList(true)
        }
        customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.couponList(false)
        }
        
        self.viewModel.dataList.asDriver().drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.customTableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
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
        self.isHiddenCustomNavBarView = true
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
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
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        view.tableHeaderView = headerView
        view.emptyDataSetView { view in
            view.isHidden = false
        }
        return view
    }()

    lazy var detailView: QBarCodeView = {
        let view = QBarCodeView()

        return view
    }()

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
    }
}

extension QCouponVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let count = self.viewModel.dataList.value.count
        ruleButton.isHidden = count == 0
        return count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = self.viewModel.dataList.value[indexPath.row]
        let cell = tableView.dequeueReusableCell(withClass: QNewCouponCell.self)
        cell.delegate = self
        cell.selectionStyle = .none
        if self.type == .nomarl {
            cell.isOverdue = false
        } else if self.type == .used {
            cell.tagView.image = R.image.ic_coupon_used()
            cell.isOverdue = true
        } else if self.type == .over {
            cell.tagView.image = R.image.ic_coupon_overdue()
            cell.isOverdue = true
        }
        cell.couponActivityModel = model
        cell.useBlock = {(couponActivityModel) in
            let activityDetailVC = GoodsActivityDetailVC()
            let model = ProductActivityModel()
            model.couponInfoCode = couponActivityModel.couponCode
            model.startDate = couponActivityModel.startTime ?? ""
            model.endDate = couponActivityModel.endTime ?? ""
            model.activityCode = couponActivityModel.couponActivityCode
            if couponActivityModel.conditionActivityType == .EXCHANGE {
                activityDetailVC.goodsVC.source = GoodsActivityDetailListVC.GoodsActivityDetailSource.exchange
            }
            activityDetailVC.activityModel = model
            QLink.link(activityDetailVC)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let item = self.viewModel.dataList.value[indexPath.row]
        if item.couponStatus == .nomarl {
            self.detailView.code = item.couponCode
            self.detailView.message = "使用说明:\n\(item.couponMemo)"
            self.detailView.show()
        }
    }
}

extension QCouponVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

extension QCouponVC: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? QNewCouponCell,
            let indexPath = self.customTableView.indexPath(for: cell) {
            let couponActivityModel = self.viewModel.dataList.value[indexPath.row]
            couponActivityModel.isExpand = !couponActivityModel.isExpand
            self.customTableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
        }
    }
}
