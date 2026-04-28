//
//  ActivityCollectionVC.swift
//  SISYPHE
//
//  Created by Link on 2021/12/23.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import AVFoundation
import JXSegmentedView
import UIKit


class ActivityCollectionVC: SBaseViewController {
    var viewModel = ActivityCollectionViewModel()
    
    var userCode: String? {
        didSet {
            self.viewModel.userCode = self.userCode
        }
    }

    var page = 1 // 当前页
    var size = 20 // 一页多少条

    var noticeRefresh: Bool = false

    private var notificationObject: [String: Any]?

    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.contentInset = UIEdgeInsets(top: -3, left: 0, bottom: QHeightBottom + 15, right: 0)
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: ActivityCollectionCell.self)
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.backgroundColor = .xFAFAFA
    }

    func bind() {
        tableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.fetchMyActivityList(refresh: true, showsLoading: false)
        }

        tableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.fetchMyActivityList()
        }

        tableView.emptyView.emptyTapBlock = { [weak self] in
            self?.viewModel.fetchMyActivityList(refresh: true, showsLoading: true)
        }
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(sender):
                let allow = (sender as? Bool) ?? true
                self.tableView.accessibilityValue = allow ? kContentListValue : kPersonPageAuthValue
                self.tableView.si.reloadDataWithStyle()
            case .failed:
                self.tableView.si.reloadDataWithStyle(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshObject.subscribe(onNext: { [weak self] index in
            guard let self = self, let row = index as? Int else { return }
            self.viewModel.myActivityList.remove(at: row)
            self.tableView.deleteRows(at: [IndexPath(row: row, section: 0)], with: .automatic)
            if self.viewModel.myActivityList.count <= 0 {
                self.viewModel.fetchMyActivityList(refresh: true, showsLoading: false)
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        refresh()
    }

    @objc func updateCulturalList(_ notification: Notification) {
        guard let object = notification.object as? [String: Any] else {
            return
        }
        let activityId = object["activityId"] as? String
        let isCollection = object["isCollection"] as? Bool

        for item in viewModel.myActivityList {
            if item.activityId == activityId {
                item.isCollection = isCollection ?? true
            }
        }
        notificationObject = object
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        bind()

        viewLayout()

        NotificationCenter.default.addObserver(self,
                                               selector: #selector(updateCulturalList(_:)),
                                               name: QNotificationKey.collectionCultural.name,
                                               object: nil)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)

        if notificationObject != nil {
            var indexArray = [IndexPath]()
            var itemArray = [MyActivityModel]()
            for index in 0 ..< viewModel.myActivityList.count {
                let item = viewModel.myActivityList[index]
                if item.isCollection == true {
                    itemArray.append(item)
                } else {
                    indexArray.append(IndexPath(row: index, section: 0))
                }
            }
            viewModel.myActivityList = itemArray
            if indexArray.count != 0 {
                tableView.deleteRows(at: indexArray, with: .automatic)
            }

            notificationObject = nil
        }
    }

    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(tableView)
        tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    func refresh() {
        viewModel.fetchMyActivityList(refresh: true, showsLoading: true)
    }
}

extension ActivityCollectionVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.myActivityList.count
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 156
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ActivityCollectionCell.self)
        let item = viewModel.myActivityList[indexPath.row]
        cell.backgroundColor = .xFAFAFA
        cell.myActivityModal = item
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let activityVc = CulturalActivityDetailVC()
        activityVc.activityId = viewModel.myActivityList[indexPath.row].activityId
        navigationController?.pushViewController(activityVc)

        let params = ["index": "\(indexPath.row)", "activityId": viewModel.myActivityList[indexPath.row].activityId]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfgoods_book_writer.rawValue, properties: params)
    }

    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        if let code = userCode {
            return code == (SiSYPHEAuth.userModel?.userCode ?? "")
        }
        return true
    }

    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            viewModel.cancelActivityCollection(at: indexPath.row)
        }
    }

    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let action = UIContextualAction(style: .normal, title: "取消\n收藏") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        action.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [action])
        return configuration
    }
}

extension ActivityCollectionVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
