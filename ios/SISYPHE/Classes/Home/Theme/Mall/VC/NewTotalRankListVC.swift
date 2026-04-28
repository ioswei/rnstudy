//
//  NewTotalRankListVC.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen

import UIKit
import Kingfisher
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit
// import GrowingAutoTrackKit

enum RankSectionType: Int {
    case banner = 0 // 头部
    case follow // 关注榜单
    case new // 新书榜单
    case categroy // 分类榜单
    case theme // 主题榜单
}

class NewTotalRankListVC: SBaseViewController {

    let viewModel = NewTotalRankViewModel()
    /// 分享模型
    lazy var shareModel = ShareModel()
    override func viewDidLoad() {
        super.viewDidLoad()
     
        customRightIcon = EFIconFontSisypheTool.imageShareBlackIcon()
        customTitle = "西西弗榜单"
        
        setupUI()
        bind()
        refreshData(showLoading: true)
        
        self.customNavBarView.rightButton.isEnabled = false
    }
    
    private func refreshData(showLoading:Bool) {
        viewModel.fetchRankAllData(isLoading: showLoading) { [weak self] in
            guard let self = self else { return }
            self.tableView.si.closeLoading()
            self.tableView.si.reloadData(self.viewModel.eptyState)
        }
    }
    
    private func setupUI() {
        self.view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.bottom.equalToSuperview()
        }
        tableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.refreshData(showLoading: true)
        }
    }
    
    /// 分享
    override func rightAction() {
        self.shareModel.desc = self.shareModel.subtitle
        ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] (eventType, _, flag) in
                                            if flag && eventType != .savePhotos {
                                                self?.view.makeToast("分享成功")
                                            }
                                           })
    }
    
    func bind() {
        self.viewModel.fetchShareInfo() { [weak self] in
            guard let self = self else { return }
            self.customNavBarView.rightButton.isEnabled = true
            self.shareModel = self.viewModel.shareModel
        }
        
        self.tableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.refreshData(showLoading: false)
        }
        
//        self.viewModel.bannersRelay.skip(1).subscribe(onNext: { [weak self] _ in
//            guard let self = self else { return }
//            self.tableView.reloadRows(at: [IndexPath.init(row: RankSectionType.banner.rawValue, section: 0)], with: .none)
//        }).disposed(by: rx.disposeBag)
//
//        self.viewModel.rankHotsRelay.skip(1).subscribe(onNext: { [weak self] _ in
//            guard let self = self else { return }
//            self.tableView.reloadRows(at: [IndexPath.init(row: RankSectionType.follow.rawValue, section: 0)], with: .none)
//        }).disposed(by: rx.disposeBag)
//
//        self.viewModel.rankNewsRelay.skip(1).subscribe(onNext: { [weak self] _ in
//            guard let self = self else { return }
//            self.tableView.reloadRows(at: [IndexPath.init(row: RankSectionType.new.rawValue, section: 0)], with: .none)
//        }).disposed(by: rx.disposeBag)
//
//        self.viewModel.rankCategoryRelay.skip(1).subscribe(onNext: { [weak self] _ in
//            guard let self = self else { return }
//            self.tableView.si.closeLoading()
//            self.tableView.reloadRows(at: [IndexPath.init(row: RankSectionType.categroy.rawValue, section: 0)], with: .none)
//        }).disposed(by: rx.disposeBag)
//
//        self.viewModel.rankThemeRelay.skip(1).subscribe(onNext: { [weak self] _ in
//            guard let self = self else { return }
//            self.tableView.si.closeLoading()
//            self.tableView.reloadRows(at: [IndexPath.init(row: RankSectionType.theme .rawValue, section: 0)], with: .none)
//        }).disposed(by: rx.disposeBag)
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.clipsToBounds = false
        tableView.si.tableViewDefault(false)
        tableView.layer.masksToBounds = true
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom , right: 0)
        tableView.showsVerticalScrollIndicator = false
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: RankBannerCell.self)
        tableView.register(cellWithClass: RankFollowCell.self)
        tableView.register(cellWithClass: RankNewCell.self)
        tableView.register(cellWithClass: RankCategroyCell.self)
        tableView.register(cellWithClass: RankThemeCell.self)
        tableView.register(cellWithClass: IndexEmptyCell.self)
        tableView.backgroundColor = .xF7F7F7
    }
}

extension NewTotalRankListVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        if self.viewModel.bannersRelay.value.imgUrl.isEmpty &&
            self.viewModel.rankHotsRelay.value.isEmpty &&
            self.viewModel.rankNewsRelay.value.isEmpty &&
            self.viewModel.rankCategoryRelay.value.isEmpty &&
            self.viewModel.rankThemeRelay.value.isEmpty {
            return 0
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 5
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let type = RankSectionType(rawValue: indexPath.row)
        switch type {
        case .banner:
            if !self.viewModel.bannersRelay.value.imgUrl.isEmpty {
                let cell = tableView.dequeueReusableCell(withClass: RankBannerCell.self)
                cell.banner = [self.viewModel.bannersRelay.value]
                return cell
            }
        case .follow:
            let cell = tableView.dequeueReusableCell(withClass: RankFollowCell.self)
            cell.rankList = self.viewModel.rankHotsRelay.value
            return cell
        case .new:
            let cell = tableView.dequeueReusableCell(withClass: RankNewCell.self)
            cell.rankList = self.viewModel.rankNewsRelay.value
            return cell
        case .categroy:
            let cell = tableView.dequeueReusableCell(withClass: RankCategroyCell.self)
            cell.rankList = self.viewModel.rankCategoryRelay.value
            return cell
        case .theme:
            let cell = tableView.dequeueReusableCell(withClass: RankThemeCell.self)
            cell.rankList = self.viewModel.rankThemeRelay.value
            return cell
        case .none:
            return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        }
        return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let type = RankSectionType(rawValue: indexPath.row)
        switch type {
        case .banner:
            if !self.viewModel.bannersRelay.value.imgUrl.isEmpty {
                return RankBannerCell.fetchCellHeight() + 20 + 10
            }
        case .follow:
            if !self.viewModel.rankHotsRelay.value.isEmpty {
                return RankFollowCell.fetchCellHeight()
            }
        case .new:
            if !self.viewModel.rankNewsRelay.value.isEmpty {
                return RankNewCell.fetchCellHeight()
            }
        case .categroy:
            if !self.viewModel.rankCategoryRelay.value.isEmpty {
                return RankCategroyCell.fetchCellHeight(cellCount: self.viewModel.rankCategoryRelay.value.count)
            }
        case .theme:
            if !self.viewModel.rankThemeRelay.value.isEmpty {
                return RankThemeCell.fetchCellHeight(cellCount: self.viewModel.rankThemeRelay.value.count)
            }
        case .none:
            return UITableView.automaticDimension
        }
        return 0.01
    }
    
}
