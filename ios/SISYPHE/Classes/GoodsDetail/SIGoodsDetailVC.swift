//
//  SIGoodsDetailVC.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import CoreLocation
import Differentiator
import Kingfisher
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEOCLegacy.CCColorCube
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import Combine

class SIGoodsDetailVC: SBaseViewController {
    
    /// 来源页面，埋点需要
    var sourcePage: String = ""
    
    /// 来源组件，埋点需要
    var sourceComponent: String = ""
    
    var spuCode: String = "" {
        didSet {
            viewModel.spuCode = spuCode
        }
    }
    
    /// 从门店里面进入商品详情需要传
    var stationCode: String = "" {
        didSet {
            viewModel.stationCode = stationCode
        }
    }
    
    /// 头部滚动渐变高度范围
    private let headerHeight: CGFloat = 80.sfit
    
    private let viewModel: SIGoodsDetailViewModel = SIGoodsDetailViewModel()
    
//    /// 当前选中的规格
//    private var currentSkuModel: LifeSkuModel?
    
//    /// 规格弹窗
//    private var skuComponent: SKUComponent?
    
    /// 规格弹窗
    private var skuSheet: SKUSheet? = nil
    
    /// 定位状态
    private var locationStatus: LocationManager.Status?
    
    private var headerCell: SIGoodsDetailHeaderCell?
    private var webCell: SIGoodsDetailWebCell?
    
    private var shareModel: ShareModel = ShareModel()
    
    /// 是否返回顶部
    private var goToTop: Bool = false
    
    var locationSub: Cancellable?
    
    // MARK: - Lazy
    
    /// 导航栏
    private lazy var customNav: SIGoodsDetailNavBarView = {
        let view = SIGoodsDetailNavBarView()
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.leftAction()
        }
        
        view.shareBlock = { [weak self] in
            guard let self = self else { return }
            if self.viewModel.goodsModel != nil {
                self.videoPause()
                self.share()
            }
        }
        return view
    }()
    
    private lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .color_background_gray_1
        tableView.register(cellWithClass: SIGoodsDetailHeaderCell.self)
        tableView.register(cellWithClass: SIGoodsDetailPriceCell.self)
        tableView.register(cellWithClass: SIGoodsDetailInfoCell.self)
        tableView.register(cellWithClass: SIGoodsDetailRankCell.self)
        tableView.register(cellWithClass: SIGoodsDetailSkuCell.self)
        tableView.register(cellWithClass: SIGoodsDetailLocationCell.self)
        tableView.register(cellWithClass: SIGoodsDetailOtherCell.self)
        tableView.register(cellWithClass: SIGoodsDetailBannerCell.self)
        tableView.register(cellWithClass: SIGoodsDetailWebCell.self)
        tableView.register(cellWithClass: SIGoodsDetailClassCell.self)
        tableView.register(cellWithClass: SIGoodsDetailRecommendCell.self)
        tableView.register(cellWithClass: UITableViewCell.self)
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
    }
    
    /// 底部工具栏
    private lazy var bottomToolView: SIGoodsDetailBottomToolView = {
        let view = SIGoodsDetailBottomToolView()
        view.delegate = self
        return view
    }()
    
    /// 返回顶部
    private lazy var goTopButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setImage(SIKitIcon(.to_up), for: .normal)
        button.cornerRadius = 20.sfit
        button.borderColor = .color_line_gray_2
        button.borderWidth = 1
        button.backgroundColor = .color_background_white
        button.isHidden = true
        return button
    }()
    
    /// 分享
    private lazy var shareKit = ImageViewShareCollectKit().then { kit in
        kit.shareViewStyle = .goodsCardShareChannal
    }
    
    /// 骨架屏
    private lazy var skeletionView: UIImageView = {
        let imgView = UIImageView(image: R.image.goods_page_place())
        imgView.contentMode = .scaleAspectFit
        imgView.backgroundColor = .white
        return imgView
    }()
    
    /// 已失效
    private lazy var invalidView = GoodsDetailInvalidView().then { _ in
    }
    
    /// 定位
    private lazy var locationManager: LocationManager = LocationManager()
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
    }
    
    // MARK: - viewLayout
    
    private func viewLayout() {
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.trailing.leading.equalToSuperview()
        }
        view.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(NavBarHeight)
        }
        view.addSubview(bottomToolView)
        let bottom = QSafeHeightBottom() > 0 ? 21.sfit : 0
        bottomToolView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(tableView.snp.bottom)
            make.bottom.equalTo(-bottom)
        }
        
        view.addSubview(goTopButton)
        goTopButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xl)
            make.bottom.equalTo(bottomToolView.snp.top).offset(-32.sfit)
        }
        
        view.addSubview(skeletionView)
        view.bringSubviewToFront(customNav)
        skeletionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.refresh()
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        /// 滚动到顶部
        goTopButton.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.goToTop = true
            self.tableView.reloadData {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    self.tableView.setValue(0.2, forKey: "contentOffsetAnimationDuration")
                    self.tableView.setContentOffset(.zero, animated: true)
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                        self.tableView.setContentOffset(.zero, animated: false)
                        self.goToTop = false
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
        /// 定位监听
        locationSub = locationManager.$status.sink(receiveValue: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .notDetermined:
                /// 清空赋值
                self.viewModel.latitude = nil
                self.viewModel.longitude = nil
                self.viewModel.goodsNearStoreRelay.accept([])
                if self.locationStatus != nil {
                    self.locationManager.locationManager.requestWhenInUseAuthorization()
                }
                self.locationStatus = status
            case .unauthorized: // 用户取消授权
                /// 清空赋值
                self.locationStatus = status
                self.viewModel.latitude = nil
                self.viewModel.longitude = nil
                self.viewModel.goodsNearStoreRelay.accept([])
            case .failed: // 用户有授权,但定位失败
                /// 清空赋值
                self.locationStatus = status
                self.viewModel.latitude = nil
                self.viewModel.longitude = nil
                self.viewModel.goodsNearStoreRelay.accept([])
            case .located: // 定位成功
                self.locationStatus = status
//                let coordinate2D = self.locationManager.gps84_To_Gcj02(lat: self.locationManager.latitude,
//                                                                       lon: self.locationManager.longitude)
//                let latitude = coordinate2D.latitude
//                let longitude = coordinate2D.longitude
                let latitude = locationManager.latitude
                let longitude = locationManager.longitude
                self.viewModel.queryNearStore(skuCode: self.viewModel.skuCode, latitude: latitude, longitude: longitude)
            default:
                break
            }
            self.tableView.reloadData()
        })
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(resp):
                if let resp = resp as? SIGoodsDetailModel {
                    self.setShareModel()
                    self.updateBottomViewLayout()
                    self.bottomToolView.model = resp.bottomInfo
                    if self.viewModel.goodsName.count > 10 {
                        func replaceLastCharacters(in string: String, with replacement: String, numberOfCharacters: Int) -> String {
                            let index = string.index(string.endIndex, offsetBy: -numberOfCharacters)
                            return string.replacingCharacters(in: index ..< string.endIndex, with: replacement)
                        }
                        self.customNav.customNav.title = replaceLastCharacters(in: self.viewModel.goodsName, with: "...", numberOfCharacters: self.viewModel.goodsName.count - 10)
                    } else {
                        self.customNav.customNav.title = self.viewModel.goodsName
                    }
                    Tracker.track(properties: ["EventType": "View", "Page": "商品详情页","SourcePage": self.sourcePage, "SourceComponent": self.sourceComponent, "EntityType": "商品SPU", "EntityName": self.viewModel.goodsName, "EntityCode": self.viewModel.spuCode])
                    self.tableView.si.reloadData(.empty)
                } else if let cellType = resp as? SIGoodsDetailCellEnum {
                    if cellType == .price {
                        self.tableViewReloadRow(with: .price)
                    } else if cellType == .info {
                        self.tableViewReloadRow(with: .info)
                    }
                }
            case .failed:
                self.tableView.si.reloadData(.faild)
                self.updateBottomViewLayout()
            case .lost:
                self.tableView.si.reloadData(.lost)
                self.updateBottomViewLayout()
            default:
                break
            }
            self.view.si.dismissHud()
            self.skeletionView.removeFromSuperview()
        }).disposed(by: rx.disposeBag)
        
        viewModel.toastStateObject.subscribe(onNext: { [weak self] string, state in
            guard let self = self else { return }
            self.view.si.makeToast(string, state, false, .viewController, 1.5)
        }).disposed(by: rx.disposeBag)
        
        // 已失效
        viewModel.invalidRelay.skip(1).subscribe(onNext: { [weak self] flag in
            guard let self = self else { return }
            if flag == true {
                self.view.addSubview(self.invalidView)
                self.view.bringSubviewToFront(customNav)
                self.invalidView.snp.makeConstraints { make in
                    make.edges.equalTo(UIEdgeInsets.zero)
                }
            } else {
                self.invalidView.removeFromSuperview()
            }
        }).disposed(by: rx.disposeBag)
        
        // 收藏操作请求完成刷新
        viewModel.collectRelay.skip(1).subscribe(onNext: { [weak self] flag in
            guard let self = self else { return }
            self.bottomToolView.updateCollectState(flag)
            QNotification.post(
                name: QNotificationKey.collectionGoodsEvent.name,
                object: ["spuCode": self.viewModel.goodsModel?.spuInfo.spuCode ?? "", "isCollection": flag])
        }).disposed(by: rx.disposeBag)
        
        // 推荐请求完成刷新
        viewModel.spuRelatedRecommendVariable.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableViewReloadRow(with: .recommend)
        }).disposed(by: rx.disposeBag)
        
        // 分类请求完成刷新
        viewModel.categoryRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableViewReloadRow(with: .classification)
        }).disposed(by: rx.disposeBag)
        
        // 需要显示门店库存 请求定位
        viewModel.requestStoreInventoryRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            /// 开启定位
            self.locationManager.start()
        }).disposed(by: rx.disposeBag)
        
        // 获取门店数据成功
        viewModel.goodsNearStoreRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableViewReloadRow(with: .store)
        }).disposed(by: rx.disposeBag)
        
        // 领券成功
        viewModel.getCouponRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.tableViewReloadRow(with: .price)
            if let model = model as? (SIGoodsDetailLableModel, String) {
                SIToast.makeToast(model.1, .success, false, .window)
                routeToURL(SiSYPHEURLPathMap.routeGoodsPreferentialDetailo.rawValue, ["goodsActivityCode": model.0.code, "goodsActivityStatusType": model.0.type.rawValue])
                
            }
        }).disposed(by: rx.disposeBag)
        
        refresh()
    }
    
    // MARK: - method
    
    /// 暂停视频
    private func videoPause() {
        if let headerCell = headerCell {
            headerCell.videoPause()
        }
    }
    
    /// 刷新某一行
    /// - Parameter cardID: cardID
    private func tableViewReloadRow(with cardID: SIGoodsDetailCellEnum) {
        if let goodsModel = viewModel.goodsModel, let index = goodsModel.cardList.firstIndex(where: { $0.cardID == cardID }) {
            UIView.performWithoutAnimation({
                self.tableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
            })
        }
    }
    
//    /// 获取以前旧版的商品详情信息，为了Sku弹窗做准备
//    /// - Parameter actionStyle: sku操作（为空时不弹起）
//    private func refreshOldGoodsDetailData(showWith actionStyle: SKUComponent.ActionStyle?) {
//        let viewLifeModel = LifeViewModel()
//        // 书本主要信息请求
//        viewLifeModel.loadProductInfoCompletedRelay.skip(1).subscribe(onNext: { [weak self] model in
//            guard let self = self else { return }
//            self.setUpSkuComponent(model)
//            if let actionStyle = actionStyle {
//                self.skuComponent?.show(style: actionStyle)
//            }
//        }).disposed(by: rx.disposeBag)
//        //        viewLifeModel.fetchLifeDetail("BA00000000000A6AD", stationCode: "", displaySkuCode: currentSkuModel?.skuCode ?? "")
//        viewLifeModel.fetchNewGoodsDetail(spuCode, stationCode: "", displaySkuCode: currentSkuModel?.skuCode ?? "")
//    }
//    
//    /// SkuComponent Sku规格弹窗 赋值
//    /// - Parameter model: 商品数据
//    private func setUpSkuComponent(_ model: LifeModel) {
//        if self.currentSkuModel == nil {
//            if !model.displaySkuCode.isEmpty {
//                self.currentSkuModel = model.skus.first(where: { $0.skuCode == model.displaySkuCode })
//            } else {
//                self.currentSkuModel = model.skus.first
//            }
//        }
//        if self.skuComponent == nil {
//            let skuComponent = SKUComponent(from: self, lifeModel: model) { [weak self] updateModel in
//                guard let self = self else { return }
//                self.updateSkuCode(updateModel.selectedSku?.skuCode, updateModel.selectedSku?.primaryProperty)
//            }
//            self.skuComponent = skuComponent
//            self.skuComponent?.skuPageChannel = .goodsDetail
//            /// 设置选中规格
//            if let skuModel = self.currentSkuModel {
//                self.skuComponent?.selectedSku = skuModel
//                self.skuComponent?.updatePrimaryUpdateModel() // selectionUpdated回调
//            }
//            self.skuComponent?.updatedMainInfo = { [weak self] skuUpdateModel in
//                guard let self = self else { return }
//                if let lifeSkuModel = skuUpdateModel.selectedSku, lifeSkuModel.spuCode.count > 0 {
//                    self.currentSkuModel = lifeSkuModel
//                    self.checkSkuComponentPush(lifeSkuModel: lifeSkuModel, filterSpuType: self.viewModel.goodsModel?.spuInfo.spuType ?? 1, oldSkuCode: self.viewModel.skuCode)
//                }
//            }
//        } else {
//            if model.spuAdvanceSale != 0 {
//                if model.salesDetailModel == nil {
//                    model.salesDetailModel = self.skuComponent?.lifeModel.salesDetailModel
//                }
//            }
//            self.skuComponent?.lifeModel = model
//        }
//    }
    
    /// 弹起规格选择器弹窗
    /// - Parameter usageChannel: 使用场景
    private func showSkuSheet(_ usageChannel: SkuUsageChannel) {
        if let skuSheet = skuSheet {
            skuSheet.changingUsageShow(usageChannel: usageChannel)
            return
        }

        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = viewModel.goodsName
        snapshotModel.imgUrl = viewModel.appImageUrl
        snapshotModel.salePrice = "\(viewModel.salePrice)"
        snapshotModel.authorName = viewModel.author
        snapshotModel.pressName = viewModel.press
        snapshotModel.spuType = self.viewModel.goodsModel?.spuInfo.spuType ?? 1
        skuSheet = SKUSheet.show(from: self,
                                 spuCode: viewModel.spuCode,
                                 skuCode: viewModel.skuCode,
                                 usageChannel: usageChannel,
                                 snapshotModel: snapshotModel)
        skuSheet?.skuUpdated = { [weak self] (skuModel, quantity) in
            guard let self = self, let skuModel = skuModel else { return }
            self.checkSkuComponentPush(skuModel.spuCode, skuModel.skuCode)
            self.updateSkuCode(skuModel.skuCode, skuModel.saleProperty)
        }
    }
    
    /// 刷新
    private func refresh() {
        videoPause()
        headerCell = nil
        webCell = nil
//        refreshOldGoodsDetailData(showWith: nil)
        skuSheet = nil
        view.si.addHud()
        viewModel.getInfoData()
    }
    
    ///  sku选择器切换不同类型,需要移除当前类,添加切换后新类型的类
    /// - Parameter filterSpuType: 当前vc对应SpuType的类型 GoodsDetailBaseVC
    private func checkSkuComponentPush(_ newSpuCode: String,_ newSkuCode: String) {
//        if lifeSkuModel.spuType != filterSpuType { // 文创
//            let detailVC = SIGoodsDetailVC()
//            detailVC.spuCode = lifeSkuModel.spuCode
//            detailVC.sourcePage = "商品详情"
//            detailVC.sourceComponent = "选择器切换不同类型"
//            guard var viewControllers = self.navigationController?.viewControllers else { return }
//            if let lastVC = viewControllers.last, lastVC == self {
//                viewControllers.removeLast()
//                viewControllers.append(detailVC)
//                self.navigationController?.setViewControllers(viewControllers, animated: false)
//            }
//        } else {
//            if self.spuCode == lifeSkuModel.spuCode && oldSkuCode == lifeSkuModel.skuCode {
//                return
//            } else {
//                self.tableView.contentOffset.y = 0.0
//                self.spuCode = lifeSkuModel.spuCode
//                self.viewModel.skuCode = lifeSkuModel.skuCode
//                refresh()
//            }
//        }
        if viewModel.spuCode == newSpuCode && viewModel.skuCode == newSkuCode {
            return
        } else {
            tableView.contentOffset.y = 0.0
            spuCode = newSpuCode
            viewModel.spuCode = newSpuCode
            viewModel.skuCode = newSkuCode
            refresh()
        }
    }
    
    /// 设置分享数据
    private func setShareModel() {
        guard let shareInfo = viewModel.goodsModel?.shareInfo else { return }
        shareModel.shareUrl = shareInfo.h5Url.removingPercentEncoding
        shareModel.title = shareInfo.spuShareTitle
        shareModel.desc = shareInfo.spuShareSubTitle
        shareModel.coverImage = viewModel.appImageUrl
        shareModel.posterImg = shareInfo.spuPosterImage
        shareModel.authorNationalityStr = shareInfo.author
        shareModel.blockbuster = false
        shareModel.shareType = 2
        shareModel.spuType = viewModel.goodsModel?.spuInfo.spuType ?? 1
        shareModel.spuCode = spuCode
        shareModel.priceString = "¥ \(viewModel.salePrice)"
        shareModel.press = viewModel.press
        shareModel.thumbImageUrl = shareInfo.spuShareImage
        if !shareInfo.spuPosterImage.isEmpty {
            shareModel.spuOnlyPosterImage = true
        }
        if let url = URL(string: shareInfo.spuShareImage) {
            KingfisherManager.shared.retrieveImage(with: url) { [weak self] result in
                guard let self = self else { return }
                switch result {
                case let .success(imageResult):
                    self.shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                    if QData.isFindProdctDetailbackColor(url: self.viewModel.appImageUrl) == false {
                        let colorCube: CCColorCube = .init()
                        if let tintColor = colorCube.extractColors(
                            from: imageResult.image, flags: .init(rawValue: 5), count: 4
                        )?.first {
                            let colors = QTools.bookDetailTopColors(tintColor: tintColor)
                            if colors.count >= 3, let type = colors.last as? BookDetailColorType {
                                QData.insertProdctDetailbackColor(url: self.viewModel.appImageUrl, type: type)
                            }
                        }
                    }
                default:
                    break
                }
            }
        }
    }
    
    /// 分享
    private func share() {
        guard let goodsModel = viewModel.goodsModel else { return }
        shareModel.spuName = viewModel.goodsName
        shareModel.spuCode = goodsModel.spuInfo.spuCode
        ImageShareActionView.initWithStyle(viewStyle: .goodsLinksShareChannal, show: true, actionEventBlock: { [weak self] eventType, _ in
            guard let self = self else { return }
            if eventType == .makerPosterType {
                shareModel.authorNationalityStr = self.viewModel.author
                self.shareKit.shareModel = self.shareModel
                // 海报分享，先下载海报
                if let url = URL(string: self.shareModel.posterImg ?? "") {
                    self.view.si.addHud()
                    KingfisherManager.shared.retrieveImage(with: url) { _ in
                        self.view.si.dismissHud()
                        self.shareKit.showCardType(cardType: .goods)
                    }
                } else {
                    self.shareKit.showCardType(cardType: .goods)
                }
                self.shareKit.actionEventBlock = { eventType, _ in
                    //                        guard let self = self else { return }
                    if eventType != .savePhotos {
                        //                        self.shareYearsTaskSucess()
                    }
                }
                self.shareKit.shareSuccessBlock = { eventType, _, flag in
                    //                        guard let self = self else { return }
                    shareSuccess(eventType, flag)
                }
            } else if eventType != .savePhotos {
                //                self.shareYearsTaskSucess()
            }
        }, shareModel: self.shareModel, shareSuccessBlock: { eventType, _, flag in
            //                guard let self = self else { return }
            shareSuccess(eventType, flag)
        })
        
        func shareSuccess(_ eventType: ImageShareActionEventType, _ flag: Bool) {
            if flag && eventType != .savePhotos {
                self.view.si.makeToast("分享成功", .success)
            } else if flag {
                self.view.si.makeToast("分享成功", .success)
                //                self?.shareYearsTaskSucess()
            }
        }
    }
    
    /// 更新底部约束
    private func updateBottomViewLayout() {
        func hiddenBottom() {
            tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QSafeHeightBottom(), right: 0)
            bottomToolView.snp.removeConstraints()
            tableView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
            view.layoutIfNeeded()
            bottomToolView.isHidden = true
        }
        guard let goodsModel = viewModel.goodsModel else {
            hiddenBottom()
            return
        }
        if goodsModel.bottomInfo.buttonList.count == 0 {
            hiddenBottom()
        } else {
            tableView.contentInset = .zero
            tableView.snp.remakeConstraints { make in
                make.top.trailing.leading.equalToSuperview()
            }
            let bottom = QSafeHeightBottom() > 0 ? 21.sfit : 0
            bottomToolView.snp.remakeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalTo(tableView.snp.bottom)
                make.bottom.equalTo(-bottom)
            }
            bottomToolView.isHidden = false
        }
        view.layoutIfNeeded()
    }
    
    /// 登录成功后刷新
    @objc override public func baseLoginSucessDataRefresh() {
        if viewModel.goodsModel != nil {
            self.view.si.addHud()
            self.viewModel.loginSucessDataRefresh()
        }
    }
    
    /// sku 变更
    private func updateSkuCode(_ skuCode: String?, _ skuName: String?) {
        guard let goodsModel = viewModel.goodsModel else { return }
        // 刷线sku cell显示
        if let index = goodsModel.cardList.firstIndex(where: { $0.cardID == .info }),
           let infoModel = goodsModel.cardList[index].info as? SIGoodsDetailInfoModel {
            infoModel.skuInfo.checkedSkuName = skuName ?? ""
            infoModel.skuInfo.checkedSkuCode = skuCode ?? ""
            UIView.performWithoutAnimation({
                self.tableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
            })
        }
    }
    
    /// 跳转到附近门店
    private func jumpNearStore() {
        if let storeInfo = viewModel.goodsNearStoreRelay.value.filter({ $0.stock }).first {
            let model = MapPositionDTO()
            model.stationCode = storeInfo.stationCode
            model.spuCode = viewModel.goodsModel?.spuInfo.spuCode ?? ""
            // 跳转到店内找书界面，并且展示书籍信息
            FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model, hideBookDetailBtn: true)
        }
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIGoodsDetailVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        if viewModel.goodsModel != nil {
            return 1
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if let goodsModel = viewModel.goodsModel {
            return goodsModel.cardList.count
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let goodsModel = viewModel.goodsModel else {
            let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self, for: indexPath)
            return cell
        }
        let sectionModel = goodsModel.cardList[indexPath.row]
        if let cardID = sectionModel.cardID {
            var cell: SIGoodsDetailBaseCell
            if let headerCell = headerCell, cardID == .header {
                cell = headerCell
            } else if let webCell = webCell, cardID == .web {
                cell = webCell
            } else {
                cell = tableView.dequeueReusableCell(withClass: cardID.cellClass, for: indexPath)
                if cardID == .header {
                    headerCell = cell as? SIGoodsDetailHeaderCell
                } else if cardID == .web {
                    webCell = cell as? SIGoodsDetailWebCell
                } else if cardID == .recommend, let cell = cell as? SIGoodsDetailRecommendCell {
                    cell.infoModel = viewModel.spuRelatedRecommendVariable.value
                } else if cardID == .classification, let cell = cell as? SIGoodsDetailClassCell {
                    cell.infoModel = viewModel.categoryRelay.value
                } else if cardID == .store, let cell = cell as? SIGoodsDetailLocationCell {
                    cell.locationStatus = locationStatus
                    cell.infoModel = viewModel.goodsNearStoreRelay.value
                }
                cell.spuType = self.viewModel.goodsModel?.spuInfo.spuType ?? 1
                cell.model = sectionModel.info
            }
            cell.delegate = self
            return cell
        }
        let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self, for: indexPath)
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let goodsModel = viewModel.goodsModel else { return }
        let sectionModel = goodsModel.cardList[indexPath.row]
        guard let cardID = sectionModel.cardID else { return }
        if cardID == .promise, let model = sectionModel.info as? SIGoodsDetailPromiseModel {
            let showView = GoodsExplainView()
            showView.modelArray = model.promiseInfoList.map({
                let infoModel = LifeGuardModel()
                infoModel.title = $0.title
                infoModel.content = $0.content
                infoModel.support = $0.support
                return infoModel
            })
            showView.show()
        } else if cardID == .rank, let model = sectionModel.info as? SIGoodsDetailRankModel {
            if model.categoryCode == "BR" &&  model.rankType == .category {
                /// 文创，跳转文创榜单 文创畅销榜
                routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue, ["timeType": RankDetailTimeType.week.rawValue])
                return
            }
            switch model.rankType {
            case .subject:
                routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": model.categoryCode, "type": model.rankType.rawValue, "timeType": RankDetailTimeType.week])
            case .category,
                    .year,
                    .newBook:
                routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["fatherCode": model.categoryCode, "type": model.rankType.rawValue,  "timeType": RankDetailTimeType.week])
            case .nowRank,
                    .weekRank:
                routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": model.rankType.rawValue, "type": model.rankType.rawValue,  "timeType": RankDetailTimeType.week])
            case .none:
                return
            }
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let goodsModel = viewModel.goodsModel else {
            return CGFloat.leastNonzeroMagnitude
        }
        let sectionModel = goodsModel.cardList[indexPath.row]
        if let cardID = sectionModel.cardID {
            if cardID == .classification {
                // 分类
                if viewModel.categoryRelay.value.count == 0 {
                    return CGFloat.leastNonzeroMagnitude
                } else {
                    return cardID.getCellHeight(viewModel.goodsModel?.spuInfo.spuType)
                }
            } else if cardID == .recommend {
                // 推荐
                if viewModel.spuRelatedRecommendVariable.value.count == 0 {
                    return CGFloat.leastNonzeroMagnitude
                } else {
                    return cardID.getCellHeight(viewModel.goodsModel?.spuInfo.spuType)
                }
            } else if cardID == .store && locationStatus == nil {
                // 门店
                return CGFloat.leastNonzeroMagnitude
            } else if cardID == .web {
                // web详情
                let cellHeight = self.webCell?.cellHeight ?? 0.0
                return cellHeight + SpacingMacro.spacing_s
            } else if cardID == .header, let model = sectionModel.info as? SIGoodsDetailHeaderModel {
                // 头部
                return SIGoodsDetailHeaderCell.cellHeight(model)
            } else if cardID == .info, let model = sectionModel.info as? SIGoodsDetailInfoModel {
                if model.skuInfo.count < 2 && model.pressInfo.name.isEmpty && model.authorList.count == 0 && model.giftProductInfo == nil {
                    return CGFloat.leastNonzeroMagnitude
                }
                return cardID.getCellHeight(nil)
            }
            return cardID.getCellHeight(nil)
        }
        return CGFloat.leastNonzeroMagnitude
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.contentOffset.y > headerHeight {
            customNav.change(1)
        } else {
            let alp = scrollView.contentOffset.y / headerHeight
            customNav.change(alp)
        }
        if viewModel.goodsModel != nil {
            goTopButton.isHidden = scrollView.contentOffset.y > 800.0 ? false : true
        } else {
            goTopButton.isHidden = true
        }
    }
}

// MARK: - 价格 领券等操作

extension SIGoodsDetailVC: SIGoodsDetailPriceCellDelegate {
    /// 点击券
    /// - Parameter model: 券
    func goToActivityDetails(_ model: SIGoodsDetailLableModel) {
        if model.type == .COUPON {
            if !model.receive {
                if !SiSYPHEAuth.isSignIn {
                    QLink.linkLogin(from: self)
                    return
                }
                viewModel.getCoupon(model)
            } else {
                routeToURL(SiSYPHEURLPathMap.routeGoodsPreferentialDetailo.rawValue, ["goodsActivityCode": model.code, "goodsActivityStatusType": model.type.rawValue])
            }
        } else if model.type == .CONDITION {
            routeToURL(SiSYPHEURLPathMap.routeGoodsPreferentialDetailo.rawValue, ["goodsActivityCode": model.code, "goodsActivityStatusType": model.type.rawValue])
        }
    }
}

// MARK: - Sku 作者 出版社

extension SIGoodsDetailVC: SIGoodsDetailSkuCellDelegate {
    /// 选择SKU
    /// - Parameter skuModel: 已选择的SKU
    func selectSku(_ skuModel: SIGoodsDetailSkuModel) {
//        if let selectMainSKuModel = currentSkuModel {
//            skuComponent?.selectedSku = selectMainSKuModel
//            skuComponent?.show(style: .select)
//        } else {
//            refreshOldGoodsDetailData(showWith: .select)
//        }
        showSkuSheet(.PRODUCT_DETAIL)
    }
    
    /// 跳转到作者详情
    /// - Parameter model: 作者
    func goToAuthor(_ model: [SIGoodsDetailAuthorModel]) {
        if model.count == 1 {
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": model.first?.code ?? ""])
        } else {
            var list = [Dictionary<String, String>]()
            model.forEach({
                list.append(["code": $0.code, "name": $0.name])
            })
            routeToURL(SiSYPHEURLPathMap.routeAuthorListSheet.rawValue, ["list": list])
        }
    }
    
    /// 跳转到出版社
    /// - Parameter model: 出版社
    func goToPressInfo(_ model: SIGoodsDetailPressModel) {
        routeToURL(SiSYPHEURLPathMap.routeV2PressInfo.rawValue, ["url": model.h5Url.removingPercentEncoding])
    }
    
    /// 跳转到赠品列表
    /// - Parameter model: 商品
    func goToGiftInfo(_ model: SIGoodsDetailInfoModel) {
        let view = SIGoodsDetailGiftBuyView()
        view.linkPage = .dailyTopic
        if let giftProductInfo = model.giftProductInfo {
            
            view.activityCode = giftProductInfo.activityCode
            view.amount = giftProductInfo.mainProductMinQuantity
            view.activityCategory = giftProductInfo.conditionActivityType
            view.productCode = viewModel.skuCode
            
            view.addGiftBlock = { [weak self] (params, type) in
                guard let self = self else { return }
                if !SiSYPHEAuth.isSignIn {
                    QLink.linkLogin(from: self)
                    return
                }
                if type == 0 {
                    /// 购物车没有该商品 需要加入购物车
                    guard let mainProductModel = self.viewModel.handleMainProductAndGift(model, params) else { return }
                    self.viewModel.addPrimaryGoodsToCart([mainProductModel]) { response in
                        
                    }
                } else {
                    
                    /// 购物车已经存在 调用换赠品逻辑
                    self.viewModel.changeGiftsCommand(params,
                                                      type: 1,
                                                      activityCode: giftProductInfo.activityCode,
                                                      giftMainSkuCode: self.viewModel.skuCode) { success in
                        //                            if success {
                        //    //                            self?.addeGiftsCartModel = params
                        //                            }
                    }
                }
            }
        }
        view.refreshData()
        view.show()
    }
}

// MARK: - 定位 导航等操作

extension SIGoodsDetailVC: SIGoodsDetailLocationCellDelegate {
    /// 导航
    func navigation() {
        if let storeInfo = viewModel.goodsNearStoreRelay.value.first {
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: storeInfo.conversionStoreModel())
        }
    }
    
    /// 重新定位
    func location() {
        self.locationManager.start()
    }
    
    /// 授权
    func authorize() {
        if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
            UIApplication.shared.open(url)
        }
    }
    
    /// 店内位置
    func storePosition() {
        self.jumpNearStore()
    }
    
    /// 更多门店
    func moreStores() {
        let actionView = SIGoodsDetailNearbyStoresView()
        actionView.spuType = viewModel.goodsModel?.spuInfo.spuType ?? 1
        actionView.spuCode = viewModel.goodsModel?.spuInfo.spuCode ?? ""
        actionView.infoModel = viewModel.goodsNearStoreRelay.value
        actionView.isHandleBar = false
        actionView.show()
    }
}

// MARK: - 广告

extension SIGoodsDetailVC: SIGoodsDetailBannerCellDelegate {
    /// 广告跳转
    func bannerJump(_ model: SIGoodsDetailBannerModel) {
        model.linkType.linkJump(
            name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType,
            pageName: "商品详情")
    }
}

// MARK: - 底部

extension SIGoodsDetailVC: SIGoodsDetailBottomToolViewDelegate {
    func jumpToShoppingCart() {
        /// 跳转购物车
        routeToURL(URLPathMap.routeOrderShoppingCart)
    }
    
    func jumpToCustomerService() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
        let model = LifeModel()
        model.appShowName = viewModel.goodsName
        model.appImgUrl = viewModel.appImageUrl
        model.authorDisplayText = viewModel.author
        let pressInfo: PressInfoModel = PressInfoModel()
        pressInfo.pressName = viewModel.press
        model.pressInfo = pressInfo
        model.salePrice = viewModel.salePrice
        model.spuCode = viewModel.goodsModel?.spuInfo.spuCode ?? ""
        model.spuType = viewModel.goodsModel?.spuInfo.spuType ?? 1
        model.minSalePrice = viewModel.minSalePrice
        model.maxSalePrice = viewModel.maxSalePrice
        SobotKit.openChat(from: self, sender: model)
    }
    
    func collectProducts() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        guard let goodsModel = viewModel.goodsModel else { return }
        if goodsModel.bottomInfo.collected {
            // 已收藏,调用取消收藏接口
            viewModel.fetchBookCancelCollect(viewModel.goodsModel?.spuInfo.spuCode)
        } else {
            viewModel.fetchBookCollect(viewModel.goodsModel?.spuInfo.spuCode)
        }
    }
    
    func buttonAction(buttonType: SIGoodsDetailActionType) {
        guard let goodsModel = viewModel.goodsModel else { return }
        switch buttonType {
        case .CART:
            // 加入购物车
            Tracker.track(properties: ["EventType": "Click", "Page": "商品详情页", "Component": "商品详情页_加入购物车", "SourcePage": sourcePage, "SourceComponent": sourceComponent, "EntityType": "商品SPU", "EntityName": viewModel.goodsName, "EntityCode": viewModel.spuCode])
//            if QLink.hasJumpLogin() {
//                if currentSkuModel == nil {
//                    refreshOldGoodsDetailData(showWith: .cart)
//                } else {
//                    skuComponent?.show(style: .cart)
//                }
//            }
            showSkuSheet(.CART)
            break
        case .SUBSCRIBE_PRESALE:
            if QLink.hasJumpLogin() {
                preSalasRmindAlert(preSalesID: viewModel.goodsModel?.bottomInfo.presaleInfo?.id ?? "", isRemind: false)
            }
        case .SUBSCRIBED_PRESALE:
            /// 预售未开始&用户已订阅预售
            if QLink.hasJumpLogin() {
                preSalasRmindAlert(preSalesID: viewModel.goodsModel?.bottomInfo.presaleInfo?.id ?? "", isRemind: true)
            }
        case .PRESALE_SOLD_OUT:
            break
        case .ARRIVAL_REMINDER:
            // 售罄 到货提醒
            if QLink.hasJumpLogin() {
                viewModel.fetchRemindToggle(spuCode: goodsModel.spuInfo.spuCode, skuCode: viewModel.skuCode)
                // 事件埋点 - 商品页提醒补货按钮点击
                Tracker.track(event: "GoodsPageReplenishButtonClick", properties: ["GoodsSpuCode": goodsModel.spuInfo.spuCode, "GoodsSpuName": viewModel.goodsName])
            }
        case .BUY_NOW,
                .BUY_PRESALE:
            // 立即购买
            Tracker.track(properties: ["EventType": "Click", "Page": "商品详情页", "Component": "商品详情页_立即购买", "SourcePage": sourcePage, "SourceComponent": sourceComponent, "EntityType": "商品SPU", "EntityName": viewModel.goodsName, "EntityCode": viewModel.spuCode])
//            if QLink.hasJumpLogin() {
//                if currentSkuModel == nil {
//                    refreshOldGoodsDetailData(showWith: .buy)
//                } else {
//                    skuComponent?.show(style: .buy)
//                }
//            }
            showSkuSheet(.BUY_NOW)
        case .BUY_NOT_SUPPORTED:
            break
        case .SECKILL_IN_PROGRESS:
            // 秒杀
            if let seckillInfo = goodsModel.bottomInfo.seckillInfo {
                seckillInfo.linkType.linkJump(name: "", skipValue: seckillInfo.skipValue, subSkipType: 0, pageName: "商品详情")
            }
        case .BUY_NOW_DISABLED:
            break
        case .CART_DISABLED:
            break
        }
    }
    
    private func preSalasRmindAlert(preSalesID: String, isRemind: Bool) {
        let message = !isRemind ? "预售开始时，通知我" : "取消后，将不接收预售开始提醒通知"
        let title = !isRemind ? "开售提醒" : "取消提醒"
        let alertController = CommonAlertView(title: title, message: message)
        let cancelAction = CommonAlertAction(title: "取消", type: .cancel, handler: nil)
        let confirmAction = CommonAlertAction(title: "确认") {
            self.viewModel.preSalesRemind(isRemind: isRemind, spuCode: self.spuCode) { [weak self] status in
                guard let self = self, let goodsModel = self.viewModel.goodsModel else { return }
                if let index = goodsModel.bottomInfo.buttonList.firstIndex(of: .SUBSCRIBE_PRESALE), status {
                    goodsModel.bottomInfo.buttonList[index] = .SUBSCRIBED_PRESALE
                }
                if let index = goodsModel.bottomInfo.buttonList.firstIndex(of: .SUBSCRIBED_PRESALE), !status {
                    goodsModel.bottomInfo.buttonList[index] = .SUBSCRIBE_PRESALE
                }
                self.bottomToolView.model = goodsModel.bottomInfo
            } preSalesEndBlock: { [weak self] status in
                guard let self = self else { return }
                if status {
                    /// 活动已结束
                    self.refresh()
                }
            }
        }
        alertController.actions = [cancelAction, confirmAction]
        alertController.show()
    }
}

// MARK: - SIGoodsDetailWebCellDelegate H5

extension SIGoodsDetailVC: SIGoodsDetailWebCellDelegate {
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeLoadingState state: SIWebviewToolEnum) {}
    
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeLoadingProgress progress: Double) {}
    
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeHeight height: CGFloat) {
        if goToTop {
            return
        }
        UIView.performWithoutAnimation {
            tableView.performBatchUpdates {}
        }
    }
}
