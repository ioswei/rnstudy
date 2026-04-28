//
//  IndexRankListVC.swift
//  SISYPHE
//
//  Created by awl on 2022/7/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  月度榜单

import class RxSwift.Observable
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import SwiftUI
import SiSYPHEUIKit

class IndexRankListVC: SBaseViewController {

    lazy var viewModel = IndexRankViewModel()
    var dateList = [ArticleListModel]()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.adddConstraints()
        self.bind()
    }
    
    lazy var headerView: IndexRankHeaderView = IndexRankHeaderView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height:  IndexThemeHeaderView.height)).then({view in
    })
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView(frame: CGRect(x: 0.0, y: 0, width: QWidthScreen, height: QHeightScreen), style: .grouped)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: IndexRankCell.self)
        tableView.tableHeaderView = headerView
        tableView.tableHeaderView = self.headerView
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -10
        return tableView
    }()
    
    lazy var fakeNavView = IndexThemeListNavView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: IndexThemeListNavView.height)).then { view in
        view.titleLabel.text = "月度榜单"
        view.isHidden = true
        view.rightButton.isHidden = false
        view.rightButton.setImage(EFIconFontSisypheTool.imageShareBlackIcon(), for: .normal)
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
        
        view.rightActionBlock = { [weak self] in
            guard let self = self else { return }
            self.rightAction()
            //分享
        }
    }
    
    override func rightAction() {
        let shareModel = ShareModel()
        shareModel.title = "西西弗月度榜单"
        shareModel.urlTitle = "西西弗月度榜单"
        shareModel.desc  = "每月优选最受欢迎的畅销精品图书"
        shareModel.sinaTitle = "根据西西弗书店线下实体门店真实销售数据，每月优选最受欢迎的畅销精品图书"
        shareModel.shareUrl = QWebUrl.indexRankListUrl
        shareModel.thumbImage = R.image.simAlertList()
        shareModel.shareType = 10
        ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal, show: true, actionEventBlock: nil, shareModel: shareModel, shareSuccessBlock: { (eventType, _, flag) in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        })
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        ArticleRefreshCountMgr.single.articleDataRefreshData()
    }
    
    func viewLayout()  {
        self.title = ""
        self.customNavBarView.tintColor = UIColor.white
        self.customNavBarView.backgroundColor = UIColor.clear
        self.customNavBarView.rightButton.setImage(EFIconFontSisypheTool.imageShareWhiteIcon(), for: .normal)
        view.backgroundColor = UIColor.xF7F7F7
    }
    
    func adddConstraints()  {
        
        view.addSubview(customTableView)
        self.view.addSubview(self.customNavBarView)
        view.addSubview(fakeNavView)
        
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        fakeNavView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(IndexThemeListNavView.height)
        }
        
    }
    
    func bind() {
        
        customTableView.si.addPullToRefresh {  [weak self] in
            guard let self = self else { return }
            self.viewModel.detailListNet(isLoadMore: false)
        }
        customTableView.si.addInfiniteScrolling {  [weak self] in
            guard let self = self else { return }
            self.viewModel.detailListNet(isLoadMore: true)
        }
        
        self.viewModel.dataListRelay.asDriver().skip(1).drive(onNext: { [weak self](modelList) in
            guard let self = self else { return }
            self.dateList = modelList
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                guard let self = self else { return }
                switch status {
                case .endHeaderRefresh:
                    self.customTableView.si.closeLoading()
                    self.customTableView.si.closeLoading(false, false)
                case .endFooterRefresh:
                    self.customTableView.si.closeLoading()
                case .noMoreData:
                    self.customTableView.si.closeLoading(true, false)
                default:
                    break
                }}).disposed(by: rx.disposeBag)
        
        self.viewModel.detailListNet()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if fakeNavView.isHidden == true {
            return .lightContent
        }
        return .default
    }

}

extension IndexRankListVC: UIScrollViewDelegate {

    func scrollViewDidScroll(_ scrollView: UIScrollView) {

        if self.dateList.count > 0 {
            let offsetY = scrollView.contentOffset.y
            let sectionHeaderY = NavBarHeight - customNavBarView.leftButton.bottom + 14

            if offsetY > sectionHeaderY {
                fakeNavView.isHidden = false
                self.setNeedsStatusBarAppearanceUpdate()
            } else {
                fakeNavView.isHidden = true
                self.setNeedsStatusBarAppearanceUpdate()
            }
        }
    }
}

extension IndexRankListVC: UITableViewDelegate,UITableViewDataSource {


    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.dateList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IndexRankCell.self)
        cell.model = self.dateList[indexPath.row]
        cell.isOpen = true
        cell.labelView.isHidden = true
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 14
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        // 跳转
        let model = self.dateList[indexPath.row]
        ArticleRefreshCountMgr.single.nextArticleDetail(cell: tableView.cellForRow(at: indexPath) as Any, model: model, pageName: "月度榜单文章列表页")
    }

}
