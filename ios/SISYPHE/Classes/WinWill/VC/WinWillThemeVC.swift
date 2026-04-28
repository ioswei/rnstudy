//
//  WinWillThemeVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class WinWillThemeVC: SBaseViewController {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.backgroundColor = .xF5F5F5
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.allowsSelection = false
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: WinWillThemeShelfCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        
    }
    
    lazy var headerView = WinWillThemeHeaderView().then { headerView in
        headerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 112 + QHeightStatus + QHeightNavigation)
    }
    
    var index = 0
    let viewModel = WinWillThemeViewModel()
    
    lazy var shelfCurrentItem = [Int]()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    var pageTitle: String? {
        didSet {
            self.customTitle = self.pageTitle
            let attributedTitle = NSAttributedString(
                string: self.pageTitle ?? "",
                attributes: [.kern: 5]
            )
            self.headerView.titleLabel.attributedText = attributedTitle
            self.headerView.describeLabel.text = self.viewModel.category?.categoryDescription ?? ""
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .black
        self.customNavBarView.titleLabel.textColor = .clear
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.leftButton.setImage(
            R.image.global_back()?.si.imageWithTintColor(color: UIColor(hex: 0xFFF8DD)!),
            for: .normal
        )
        self.view.insertSubview(self.tableView, belowSubview: self.customNavBarView)
        self.tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        self.tableView.addObserver(self, forKeyPath: "contentOffset", options: [.new], context: nil)
        if self.viewModel.category != nil {
            self.bind()
        } else {
            self.customNavBarView.titleLabel.textColor = UIColor(hex: 0xFFF8DD)
            self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
            self.tableView.emptyDataSetView { view in
                view.superview?.backgroundColor = .xFAFAFA
            }
        }
    }
    
    func bind() {
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable && self.viewModel.subCategories.value.count == 0 {
                self.viewModel.loadCategoryInfo()
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.subCategories.skip(1).subscribe(onNext: { [weak self] categories in
            guard let self = self else { return }
            self.headerView.background.setWinWillImage("theme-header-\(self.index)")
            self.tableView.tableHeaderView = self.headerView
            self.tableView.si.reloadDataWithStyle()
            if self.viewModel.subCategories.value.isEmpty {
                self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
            } else {
                self.customNavBarView.backgroundColor = .clear
            }
            self.shelfCurrentItem = Array(repeating: 0, count: categories.count)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.goodsListSubject.subscribe(onNext: { [weak self] index in
            guard let self = self else { return }
            let indexPath = IndexPath(row: index, section: 0)
            self.tableView.reloadRows(at: [indexPath], with: .none)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.loadCategoryInfo()
    }
    
    override func leftAction() {
        super.leftAction()
        Tracker.track(event: SysAnalyticsWinWillEventName.xxftheme_back.rawValue)
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?,
                               change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
        if (object as? UITableView) == self.tableView && keyPath == "contentOffset" {
            guard let translate = (change?[.newKey] as? CGPoint)?.y,
                  self.viewModel.category != nil else { return }
            if let headerView = self.tableView.tableHeaderView as? WinWillThemeHeaderView {
                headerView.update(translate)
            }
            let threshold: CGFloat = 110
            let percent = min(1, max(0, translate / threshold))
            self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B, transparency: percent)
            self.customNavBarView.titleLabel.textColor = UIColor(hex: 0xFFF8DD)
        }
    }
    
    deinit {
        self.tableView.removeObserver(self, forKeyPath: "contentOffset")
    }
    
}

extension WinWillThemeVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.subCategories.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: WinWillThemeShelfCell.self)
        cell.roundCorner.isHidden = indexPath.row > 0
        cell.category = self.viewModel.subCategories.value[indexPath.row]
        cell.goodsList = self.viewModel.categoriesGoodsList[indexPath.row]
        cell.currentItem = self.shelfCurrentItem[indexPath.row]
        cell.reloadData()
        cell.moreClosure = { [weak self] actionCell in
            guard let self = self, let actionIndex = self.tableView.indexPath(for: actionCell)?.row else { return }
            let category = self.viewModel.subCategories.value[actionIndex]
            let goodsListVC = VirtualStoreGoodsCategoryListViewController()
            goodsListVC.firstCategory = self.viewModel.category
            goodsListVC.stationCode = self.viewModel.stationCode
            goodsListVC.selectedCategory = category
            goodsListVC.toolBarStyle = .concept
            self.navigationController?.pushViewController(goodsListVC, animated: true)
            
            let clickParams = ["categoryCode": category.categoryCode] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxftheme_subject_more.rawValue, properties: clickParams)
        }
        cell.goodsClosure = { [weak self] (actionCell, item) in
            guard let self = self, let actionIndex = self.tableView.indexPath(for: actionCell)?.row else { return }
            let model = self.viewModel.categoriesGoodsList[actionIndex][item]
            
            let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "镜像店概念店主题探索列表页",stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
            let category = self.viewModel.subCategories.value[actionIndex]
            let clickParams = ["spuCode": model.spuCode, "categoryCode": category.categoryCode, "index": actionIndex] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxftheme_subject_goods.rawValue, properties: clickParams)
        }
        cell.scrollClosure = { [weak self] (actionCell, item) in
            guard let self = self, let actionIndex = self.tableView.indexPath(for: actionCell)?.row else { return }
            self.shelfCurrentItem[actionIndex] = item
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return WinWillThemeShelfCell.height
    }
}
