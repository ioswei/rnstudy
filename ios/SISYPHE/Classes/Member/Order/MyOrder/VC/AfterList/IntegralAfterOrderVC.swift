//
//  IntegralAfterOrderVC.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit

import UIKit

class IntegralAfterOrderVC: UIViewController {
    var orderCode = "" {
        didSet {
            viewModel.sourceOrderCode = orderCode
        }
    }

    private let viewModel = IntegralAfterOrderViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        // Do any additional setup after loading the view.
    }

    private func viewLayout() {
        view.backgroundColor = .white
        customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.afterRecordList(isLoadMore: true)
        }
        view.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(QHeightStatus)
            make.height.equalTo(44)
        }

        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.top.equalTo(customNav.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        customTableView.emptyView.backgroundColor = .white
        customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
    }

    private func bindViewModel() {
        viewModel.sourceOrderCode = orderCode

        viewModel.afterList.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.si.dismissHud()
            self.customTableView.si.reloadData()
        }).disposed(by: rx.disposeBag)

        viewModel.toastStateObject.subscribe(onNext: { (string, state) in
            SIToast.makeToast(string, state)
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case let .refresh(result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.refresh()
                }
            case .lost:
                self?.view.si.dismissHud()
                self?.customTableView.si.reloadData(.lost)
            case .failed:
                self?.view.si.dismissHud()
                self?.customTableView.si.reloadData(.faild)
            case .next:
                self?.scrollToOrderTop()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        refresh()
    }

    @objc func refresh() {
        view.si.addHud()
        viewModel.afterRecordList()
    }

    private func scrollToOrderTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }

    // MARK: - Lazy

    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .color_line_gray_2
        view.contentInset = UIEdgeInsets.zero
        view.register(cellWithClass: IntegralAfterOrderInfoCell.self)
        view.register(cellWithClass: IntegralAfterOrderStateCell.self)
        view.register(cellWithClass: IntegralAfterOrderGoodsCell.self)
        return view
    }()

    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "售后详情"
        navBar.titleColor = .adapterColor("#000000")
        navBar.backgroundColor = .clear
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
    }

    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))
}

extension IntegralAfterOrderVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.afterList.value.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.afterList.value[section].items.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel = viewModel.afterList.value[indexPath.section]
        let rowModel = sectionModel.items[indexPath.row]
        switch rowModel.0 {
        case .state:
            let cell = tableView.dequeueReusableCell(withClass: IntegralAfterOrderStateCell.self)
            if let model = rowModel.1 as? IntegralAfterOrderModel {
                cell.model = model
            }
            return cell
        case .goods:
            let cell = tableView.dequeueReusableCell(withClass: IntegralAfterOrderGoodsCell.self)
            cell.isFirst = indexPath.row == 0 ? true : false
            if let model = rowModel.1 as? IntegralAfterDetailListModel {
                cell.model = model
            }
            return cell
        case .oddNumbers,
             .time,
             .returnIntegral,
             .returnMoney,
             .expire,
             .open:
            let cell = tableView.dequeueReusableCell(withClass: IntegralAfterOrderInfoCell.self)
            cell.rowType = rowModel.0
            if let model = rowModel.1 as? IntegralAfterOrderModel {
                cell.model = model
            }
            cell.isLast = indexPath.row == sectionModel.items.count - 1 ? true : false
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return SpacingMacro.spacing_s
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.0
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sectionModel = viewModel.afterList.value[indexPath.section]
        let rowModel = sectionModel.items[indexPath.row]
        if rowModel.0 == .open {
            viewModel.updateOpenStae(at: indexPath.section)
        }
        if rowModel.0 == .goods {
        }
    }
}
