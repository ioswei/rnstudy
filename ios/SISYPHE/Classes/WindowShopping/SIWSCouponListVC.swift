//
//  SIWSCouponListVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/17.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import JXSegmentedView
import let SiSYPHEBase.QNotification

class SIWSCouponListVC: SBaseViewController {
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_s, left: 0, bottom: 0, right: 0)
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.register(cellWithClass: SIWSCouponCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    var stationCode: String = ""

    private let viewModel = SIWSCouponListViewModel()
    
    /// 定时器 Timer
    private var timer: DispatchSourceTimer?
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        viewLayout()
        bind()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, "优惠券")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_black_1))
        navView.navBar.titleColor = .color_text_icon_black_1
        
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom)
            make.left.right.equalToSuperview()
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        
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
            self.refresh()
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
                self.resume()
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
    
    // MARK: - Timer

    /// 启用定时器
    private func resume() {
        stop()
        if viewModel.dataArray.count == 0 {
            return
        }
        createTimer()
    }

    /// 停止定时器
    private func stop() {
        if timer != nil {
            timer?.cancel()
            timer = nil
        }
    }

    /// 创建定时器
    private func createTimer() {
        // 设置定时器
        timer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
        timer?.schedule(wallDeadline: .now(), repeating: DispatchTimeInterval.seconds(1))
        timer?.setEventHandler { [weak self] in
            guard let self = self else { return }
            self.calculateCurrentDate()
        }
        timer?.resume()
    }

    /// 定时器计时事件
    private func calculateCurrentDate() {
        if viewModel.dataArray.count > 0 {
            for index in 0 ..< viewModel.dataArray.count {
                if let model = viewModel.dataArray[safe: index] {
                    model.countdown()
                    QNotification.post(name: QNotificationKey.storeShoppingCouponCountdownRefresh.name, object: nil)
                }
            }
        }
    }

    // MARK: - deinit

    deinit {
        stop()
        QNotification.removeObserver(self)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSCouponListVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIWSCouponCell.self)
        cell.model = viewModel.dataArray[safe: indexPath.row]
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = viewModel.dataArray[safe: indexPath.row] else { return }
        let sheetView = SIWSDiscountsSheetView()
        sheetView.activityType = .COUPON
        sheetView.model = model
        sheetView.stationCode = stationCode
        sheetView.show(self.view)
    }
}

// MARK: - SIWSGoodsInfoCouponCellDelegate

extension SIWSCouponListVC: SIWSCouponCellDelegate {
    
    /// 使用优惠券
    /// - Parameter model: 活动信息
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel) {
        let vc = SIWSCommodityRngeVC()
        vc.discountsModel = model
        vc.stationCode = stationCode
        QLink.link(vc)
    }
    
}
