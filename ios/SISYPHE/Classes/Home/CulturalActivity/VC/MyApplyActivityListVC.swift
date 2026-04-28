//
//  MyApplyActivityList.swift
//  SISYPHE
//
//  Created by Link on 2021/9/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class MyApplyActivityListVC: SBaseViewController {
    var viewModel = MyActivityViewModel()

    var dataArray: [MyActivityModel] = []

    var page = 1 // 当前页
    var size = 10 // 一页多少条
    
    private var notificationObject: [String: Any]?

    lazy var tableView = UITableView().then { tableView in
        tableView.frame = CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: self.view.height - NavBarHeight)
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QSafeHeightBottom(), right: 0)
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: MyNewActivityCell.self)
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.backgroundColor = .clear
    }

    func bind() {
        viewModel.myActivityRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.dataArray.append(contentsOf: model.records)
            DispatchQueue.main.async {
                self.tableView.si.reloadData(.empty, R.image.no_contentList(), "暂无内容，先看看别的吧")
                DispatchQueue.main.async {
                    self.exposureEvent()
                }
            }

            self.tableView.si.closeLoading()

            if model.records.count < self.size {
                self.tableView.si.closeLoading(true, false)
            } else {
                self.tableView.si.closeLoading()
            }
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.page = 1
            self.tableView.si.resetNoMoreData()
            self.dataArray.removeAll()
            self.refresh(hud: false)
        }

        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.page += 1
            self.refresh(hud: false)
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
      
        self.pageViewName = "我的活动页面"
        view.backgroundColor = .color_background_gray_2
        title = "我的活动"
        customRightTitle = "报名人管理"
        customNavBarView.rightButton.setTitleColor(.adapterColor("#000000"), for: .normal) 
        bind()
        view.addSubview(tableView)
        tableView.emptyTapBlock = {[weak self] in
            self?.refresh(hud: true)
        }
        NotificationCenter.default.addObserver(self,
                                               selector: #selector(updateCulturalList(_:)),
                                               name: QNotificationKey.activityApplyChange.name,
                                               object: nil)
        refresh()
    }
    
    
    @objc func updateCulturalList(_ notification: Notification) {
        guard let object = notification.object as? [String: Any] else {
            return
        }
        let activityId = object["activityId"] as? String
        let isApplied = object["isApplied"] as? Bool
        
        for item in self.dataArray {
            if item.activityId == activityId {
                item.isApplied = isApplied ?? true
            }
        }
        self.notificationObject = object
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if self.notificationObject != nil {
            var indexArray = [IndexPath]()
            var itemArray = [MyActivityModel]()
            for index in 0..<self.dataArray.count {
                let item = self.dataArray[index]
                if item.isApplied == true {
                    itemArray.append(item)
                }else{
                    indexArray.append(IndexPath(row: index, section: 0))
                }
            }
            self.dataArray = itemArray
            if indexArray.count != 0 {
                self.tableView.deleteRows(at: indexArray, with: .automatic)
            }
            self.notificationObject = nil
        }
    }
    
    /// 报名人管理
    override func rightAction() {
        QLink.link(ApplierPersonManagerVC())
    }

    func refresh() {
        self.page = 1
        self.tableView.si.resetNoMoreData()
        self.dataArray.removeAll()
        viewModel.fetchMyActivityList(pageNum: page, pageSize: size, hud: false)
    }

    func refresh(hud: Bool) {
        viewModel.fetchMyActivityList(pageNum: page, pageSize: size, hud: hud)
    }
}

extension MyApplyActivityListVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return dataArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MyNewActivityCell.self)
        let item = dataArray[indexPath.row]

        cell.myActivityModal = item
        cell.checkQrcodeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_my_enter.rawValue)
            guard let self = self else { return }
            let infoDetailVC = AppliedInfoDetailVC()
            infoDetailVC.activityId = item.activityId
            self.navigationController?.pushViewController(infoDetailVC)
        }).disposed(by: cell.disposeBag)
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let activityVc = CulturalActivityDetailVC()
        activityVc.activityId = dataArray[indexPath.row].activityId
        navigationController?.pushViewController(activityVc)

        let params = ["index": "\(indexPath.row)", "activityId": dataArray[indexPath.row].activityId]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfgoods_book_writer.rawValue, properties: params)
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func exposureEvent() {
        for cell in self.tableView.visibleCells {
            if  let indexPath = self.tableView.indexPath(for: cell) {
                let activityModel = dataArray[indexPath.row]
                let params = ["index": "\(indexPath.row)", "activityId": activityModel.activityId]
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_my_explod_card.rawValue, properties: params)
            }
        }
    }
}
