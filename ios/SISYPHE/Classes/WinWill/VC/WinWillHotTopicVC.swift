//
//  WinWillHotTopicVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import UIKit


class WinWillHotTopicVC: SBaseViewController {
    private let viewModel: WinWillHotTopicViewModel = WinWillHotTopicViewModel.instance
    private let goodsViewModel: StoreGoodsClassificationViewModel = StoreGoodsClassificationViewModel()
    private var group: DispatchGroup =  DispatchGroup()
    var stationCode: String = ""
    private var winwillTagList: [WinWillTagModel] = [] {
        didSet {
            self.tableView.si.reloadDataWithStyle()
            self.refresh()
        }
    }
    override func leftAction() {
        super.leftAction()
        Tracker.track(event: SysAnalyticsWinWillEventName.xxfhottopics_back.rawValue)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "热门主题"
        self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
        self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        self.customRightTitle = "全部"
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.left.right.bottom.equalToSuperview()
        }
        self.bind()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    func bind() {
        self.viewModel.fetchWinwillTag()
        self.viewModel.winwillTagList.asDriver().drive(onNext: { [weak self](tagList) in
            guard let self = self else { return }
            if self.winwillTagList != tagList {
                self.winwillTagList = tagList
            }
        }).disposed(by: rx.disposeBag)
    }
    
    func refresh() {
        for hotTagModel in self.winwillTagList {
            self.group.enter()
            self.goodsViewModel.fetchStoreGoodsList(firstPage: true,
                                                    showsLoading: false,
                                                    frontCategoryCode: nil,
                                                    stationCode: self.stationCode,
                                                    currentZoneDetail: nil,
                                                    type: 3,
                                                    pageSize: 3,
                                                    tagCode: hotTagModel.tagCode,
                                                    dataListBlock: { [weak self] (goodsListData) in
                hotTagModel.goods = goodsListData.list
                hotTagModel.isUIRefresh.accept(true)
                self?.group.leave()
            })
        }
        self.group.notify(queue: DispatchQueue.main, execute: {
            DispatchQueue.main.asyncAfter(deadline: .now()) {
                self.tableView.si.reloadDataWithStyle()
                self.tableView.si.closeLoading()
            }
        })
    }
    
    lazy var tableView: UITableView = {
        let tableView = UITableView.init(frame: .zero, style: .grouped)
        tableView.register(cellWithClass: WinWillHotTopicCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
        tableView.backgroundColor = .white
        return tableView
    }()
    
    override func rightAction() {
        let fullVC = WinWillFullTagTopicVC()
        fullVC.stationCode = self.stationCode
        self.navigationController?.pushViewController(fullVC)
        
        Tracker.track(event: SysAnalyticsWinWillEventName.xxfhottopics_all.rawValue)
    }
}

extension WinWillHotTopicVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.winwillTagList.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: WinWillHotTopicCell.self)
        cell.itemModel = self.winwillTagList[indexPath.section]
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let tagModel = self.winwillTagList[section]
        let headerView = WinWillHotTopicHeaderView()
        headerView.model = tagModel
        headerView.actionClosure = { [weak self] (tagModel) in
            let listVC = VirtualStoreGoodsCategoryListViewController()
            listVC.toolBarStyle = .concept
            listVC.winWillTagModel = tagModel
            listVC.stationCode = self?.stationCode
            self?.navigationController?.pushViewController(listVC)
            
            let clickParams = ["themeId": tagModel.tagCode] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfhottopics_subject_more.rawValue, properties: clickParams)
        }
        return headerView
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 58
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }
}

