//
//  SIWSCommodityRngeVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import protocol SiSYPHEBase.BaseCellDelegate

class SIWSCommodityRngeVC: SBaseViewController {
    
    /// 活动信息 主要是数据 code 起止时间 活动说明
    var discountsModel: SIWSGoodsInfoDiscountsModel?
    
    var stationCode: String = ""
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_xxs, left: 0, bottom: 0, right: 0)
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.register(cellWithClass: SIWSCommodityRngeCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    private lazy var activityView: SIWSCommodityRngeActivityView = {
        let view = SIWSCommodityRngeActivityView()
        return view
    }()
    
    private lazy var filtView: SIWSCommodityRngeFiltView = {
        let view = SIWSCommodityRngeFiltView()
        view.delegate = self
        return view
    }()
    
    private lazy var searchView: SIWSSearchView = {
        let view = SIWSSearchView()
        view.delegate = self
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    private let viewModel = SIWSCommodityRngeViewModel()
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .color_background_gray_1
        customNavBarView.isHidden = true
        viewLayout()
        bind()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, "")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_black_1))
        navView.navBar.titleColor = .color_text_icon_black_1
        
        navView.navBar.addSubview(searchView)
        searchView.snp.makeConstraints { make in
            make.left.equalTo(navView.leftButton.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
            make.height.equalTo(32.sfit)
        }
        searchView.cornerRadius = 32.sfit / 2.0
        view.addSubviews([activityView,
                          filtView,
                          tableView])
        
        activityView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_xs)
//            make.height.equalTo(58.sfit)
        }
        
        filtView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(activityView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(40.sfit)
        }
        
        tableView.snp.makeConstraints { make in
            make.top.equalTo(filtView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(filtView.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        activityView.discountsModel = discountsModel
        
        activityView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self , let discountsModel = self.discountsModel else { return }
            let sheetView = SIWSDiscountsSheetView()
            sheetView.activityType = discountsModel.activityType
            sheetView.stationCode = stationCode
            sheetView.model = discountsModel
            sheetView.show(self.view)
        }).disposed(by: rx.disposeBag)
        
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
        
        tableView.si.addInfiniteScrolling(type: .green, footerType: .bottomTip, handler: {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        })
        
        tableView.si.addPullToRefresh(type: .green, handler: {[weak self] in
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
        viewModel.activityCode = discountsModel?.activityCode ?? ""
        refresh(false)
    }
    
    // MARK: - Method
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        refresh()
    }
    
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        viewModel.getData(true)
    }
    
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSCommodityRngeVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIWSCommodityRngeCell.self)
        cell.model = (viewModel.dataArray[safe: indexPath.row], stationCode)
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = viewModel.dataArray[safe: indexPath.row] else { return }
        let vc = SIWSStronglyGoodsInfoVC()
        vc.stationCode = stationCode
        vc.spuCode = model.spuCode
        vc.sourcePage = "本店优惠（商品范围）"
        vc.sourceComponent = "逛店本店优惠—活动列表卡片"
        QLink.link(vc)
    }
}

// MARK: - SIWSStronglyRecoTopViewDelegate 顶部条件筛选

extension SIWSCommodityRngeVC: SIWSCommodityRngeFiltViewDelegate {
    
    func searchGoodsTypeChange(_ type: String?, _ sort: String?) {
        viewModel.orderField = type
        viewModel.orderDirection = sort
        refresh()
    }
}

// MARK: - SIWSSearchViewDelegate 搜索

extension SIWSCommodityRngeVC: SIWSSearchViewDelegate {
    
    func textFieldDidEndEditing(_ text: String) {
        if viewModel.keyword == text {
            return
        }
        viewModel.keyword = text
        refresh()
    }
}

// MARK: - BaseCellProtocol cell

extension SIWSCommodityRngeVC: BaseCellDelegate {
    
    func action(model: Any?) {
        guard let model = model as? SIWSGoodsListModel else { return }
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
//        self.view.si.addHud()
        SIWindowShoppingManager.collect(model.spuCode, model.collected, self.stationCode) { _ in
//            guard let self = self else { return }
//            self.view.si.dismissHud()
        }
    }
}
