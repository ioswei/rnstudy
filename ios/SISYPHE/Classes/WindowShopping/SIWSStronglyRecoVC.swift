//
//  SIWSStronglyRecoVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QNotification
import class SiSYPHEBase.SIRefreshFooter

class SIWSStronglyRecoVC: SBaseViewController {
    
    private lazy var topView: SIWSStronglyRecoTopView = {
        let view = SIWSStronglyRecoTopView()
        view.delegate = self
        return view
    }()
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.register(cellWithClass: SIWSStronglyRecoCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SIWSListSkeletonView = {
        let view = SIWSListSkeletonView(frame: .zero, image: UIImage.init(named: "ws_rec_skeleton"))
        return view
    }()
    
    var stationCode: String = ""
    
    private let viewModel = SIWSStronglyRecoViewModel()
    
    private var needRefresh: Bool = false
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        customNavBarView.isHidden = true
        viewLayout()
        bind()
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil,
                                  queue: OperationQueue.main) { [weak self] _ in
            guard let self = self else { return }
            if self.isVisible {
                self.refresh()
            } else {
                self.needRefresh = true
            }
        }
        
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name,
                                  object: nil,
                                  queue: OperationQueue.main) { [weak self] _ in
            self?.tableView.reloadData()
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if needRefresh {
            needRefresh = false
            self.refresh()
        }
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "逛店重磅推荐页"])
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, "重磅推荐")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_white_1))
        navView.navBar.titleColor = .color_text_icon_white_1
        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(40.sfit)
        }
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        
        SIWindowShoppingManager.instance.collectRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self, let value = value else { return }
            for (index, item) in self.viewModel.dataArray.enumerated() {
                if item.spuCode == value.spuCode && self.stationCode == value.staionCode {
                    item.collected = value.collect
                    self.tableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
                }
            }
        }).disposed(by: rx.disposeBag)
        
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        tableView.si.addInfiniteScrolling(type: .white, footerType: .bottomTip, handler: {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        })
        
        if let footer = tableView.mj_footer as? SIRefreshFooter {
            footer.leftLineView.backgroundColor = .color_text_icon_white_3
            footer.rightLineView.backgroundColor = .color_text_icon_white_3
            footer.bottomTipLabel.textColor = .color_text_icon_white_3
        }
        
        tableView.si.addPullToRefresh(type: .white, handler: {[weak self] in
            guard let self = self else { return }
            self.view.si.addHud()
            self.viewModel.getData(true)
        })
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let message):
                SIToast.makeToast(message, .failure)
            case .refresh(let refresh):
                if let refresh = refresh as? Bool, refresh == true, self.tableView.contentOffset.y > 0 {
                    self.tableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
                }
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.empty)
            case .lost:
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            self.view.si.dismissHud()
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        viewModel.stationCode = stationCode
        refresh(false)
    }
    
    // MARK: - Method
    
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        viewModel.getData(true)
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSStronglyRecoVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIWSStronglyRecoCell.self)
        cell.model = (viewModel.dataArray[safe: indexPath.row], stationCode)
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = viewModel.dataArray[safe: indexPath.row] else { return }
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店重磅推荐页",
                                   "Component": "逛店重磅推荐页—商品列表卡片",
                                   "SortNo": indexPath.row + 1,
                                   "EntityType": "商品SPU",
                                   "EntityName": model.title,
                                   "EntityCode": model.spuCode,
                                   "JumpType": "商品SPU",
                                   "JumpName": model.title,
                                   "JumpCode": model.spuCode])
        let vc = SIWSStronglyGoodsInfoVC()
        vc.spuCode = model.spuCode
        vc.stationCode = stationCode
        vc.sourcePage = "重磅推荐"
        vc.sourceComponent = "逛店重磅推荐页—商品列表卡片"
        QLink.link(vc)
    }
}

// MARK: - SIWSStronglyRecoTopViewDelegate 顶部条件筛选

extension SIWSStronglyRecoVC: SIWSStronglyRecoTopViewDelegate {
    
    func searchGoodsTypeChange(_ type: String?, _ sort: String?) {
        viewModel.orderField = type
        viewModel.orderDirection = sort
        refresh()
    }
}

// MARK: - BaseCellProtocol cell

extension SIWSStronglyRecoVC: BaseCellDelegate {
    
    func action(model: Any?) {
        guard let model = model as? SIWSGoodsListModel else { return }
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
//        self.view.si.addHud()
        SIWindowShoppingManager.collect(model.spuCode, model.collected, stationCode) { _ in
//            guard let self = self else { return }
//            self.view.si.dismissHud()
        }
    }
}

