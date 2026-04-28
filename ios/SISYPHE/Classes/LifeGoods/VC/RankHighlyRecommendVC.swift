//
//  RankHighlyRecommendVC.swift
//  SISYPHE
//
//  Created by Link on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

class RankHighlyRecommendVC: SBaseViewController {
    var viewModel = HighlyRecommendViewModel()
    
    var playCell: HighlyRecommendCell? /// 当前播放的cell
    
    var jumpDetailCell: HighlyRecommendCell? /// 跳转详情的cell
    var jumpModel: LifeModel?
    
    let videoWidth:CGFloat = QWidthScreen-16
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.contentInset = UIEdgeInsets.init(top: 6, left: 0, bottom: 0, right: 0)
        view.decelerationRate = .normal
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.register(cellWithClass: HighlyRecommendCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customTitle = "重点推荐"
        customNavBarView.barRightStyle = .iconCart
        customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        view.backgroundColor = .xFAFAFA
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        tableView.emptyTapBlock = {[weak self] in
            self?.viewModel.fetchRecommendList(true,showsLoading: true)
        }
        bind()
        viewModel.fetchRecommendList(true,showsLoading: true)
    }
    
    override func rightAction() {
        routeToURL(URLPathMap.routeOrderShoppingCart)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
        /// 刷新当前cell的pv
        if let jumpModel = jumpModel {
            debugPrint("spucode:\(jumpModel.spuCode)")
            self.viewModel.fetchGoodsPv(spuCode: jumpModel.spuCode) {[weak self] pv in
                guard let self = self else { return }
                if pv != jumpModel.pv {
                    self.jumpDetailCell?.goodPv = pv
                }
                self.jumpDetailCell = nil
                self.jumpModel = nil
            }
        }
        
        if let cell = self.playCell {
            if !cell.videoView.videoContentView.playerView.isPlaying {
                cell.starPlayVideo()
            }
        }
    }
    
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        if let cell = self.playCell {
            cell.stopPlayVideo()
        }
    }
    
    func bind() {
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .next(_):
                self.tableView.si.reloadData()
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
            default:
                break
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
        
        
        
        self.tableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.playCell?.stopPlayVideo()
            self.viewModel.fetchRecommendList(true)
        }
        self.tableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.fetchRecommendList()
        }
    }
    
}

extension RankHighlyRecommendVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: HighlyRecommendCell.self)
        let lifeModel = self.viewModel.dataList[indexPath.row]
        cell.model = lifeModel
        if indexPath.row == 0 && playCell == nil {
            if lifeModel.videos.count > 0 {
                cell.starPlayVideo()
                playCell = cell
            }
        }
        
        weak var weekCell = cell
        cell.playVideoCellClick = { [weak self] in
            guard let self = self else { return }
            self.playCell = weekCell
        }
        
        
        cell.lifeAddCartBlock = {
            //            guard let self = self else { return }
            //            SKUComponent.show(from: nil, spuCode: lifeModel.spuCode, actionStyle: .cart)
            SKUSheet.show(spuCode: lifeModel.spuCode,
                          usageChannel: .CART,
                          snapshotModel: getSnapshotModel())
        }
        cell.lifeBuyBlock = {
            //            guard let self = self else { return }
            //            SKUComponent.show(from: nil, spuCode: lifeModel.spuCode, actionStyle: .buy)
            SKUSheet.show(spuCode: lifeModel.spuCode,
                          usageChannel: .BUY_NOW,
                          snapshotModel: getSnapshotModel())
        }
        
        func getSnapshotModel() -> SKUInfoModel {
            let snapshotModel = SKUInfoModel()
            snapshotModel.spuName = lifeModel.appShowName ?? ""
            snapshotModel.imgUrl = lifeModel.appImgUrl ?? ""
            snapshotModel.salePrice = "\(lifeModel.salePrice)"
            snapshotModel.authorName = lifeModel.authorDisplayText
            snapshotModel.pressName = lifeModel.pressDisplayText
            snapshotModel.spuType = lifeModel.spuType
            return snapshotModel
        }
        
        cell.jumpToDetailBlock = { [weak self] in
            guard let self = self else { return }
            self.jumpDetailCell = cell
            let goods = lifeModel
            self.jumpModel = goods
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "重磅推荐")
            QLink.linkGoodsVC(from: vcModel)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        jumpDetailCell = tableView.cellForRow(at: indexPath) as? HighlyRecommendCell ?? HighlyRecommendCell()
        let goods = self.viewModel.dataList[indexPath.row]
        jumpModel = goods
        let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "重磅推荐")
        QLink.linkGoodsVC(from: vcModel)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let visibleCells = self.tableView.visibleCells
        for item in visibleCells {
            if let cell = item as? HighlyRecommendCell {
                let currentY = item.y - scrollView.contentOffset.y
                let minY = videoWidth*0.33
                let maxY = (QHeightScreen - NavBarHeight - videoWidth - 16)
                if currentY < -minY { /// 移除屏幕停止播放
                    if playCell == cell {
                        cell.stopPlayVideo()
                    }
                } else if currentY < maxY {
                    if playCell != cell {
                        playCell?.stopPlayVideo()
                        cell.starPlayVideo()
                        playCell = cell
                    } else { // 当前播放视频未在播放，重新播放
                        if !cell.videoView.videoContentView.playerView.isPlaying {
                            cell.starPlayVideo()
                        }
                    }
                }
                debugPrint("cellSize：\(currentY)")
            }
        }
    }
}
