//
//  FindBookViewController.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen

import UIKit
import SnapKit
import Combine
// 扫一扫返回弹窗
let KFindBookViewTakeSweepHaveShowKey = "KFindBookViewTakeSweepHaveShowKey"

/// 店内找书
class FindBookViewController: SBaseViewController {
    // MARK: - 类方法：跳转到店内找书界面，并且展示书籍信息
    /// 跳转到店内找书界面，并且展示书籍信息
    /// - Parameters:
    ///   - stationCode: 店的stationCode 必传
    ///   - spuCode: 书籍的spuCode 必传
    ///   - propCode: 书籍的道具Code 非必传
    ///   - frontCategoryCode: 书籍的前台类目Code 非必传
    ///   - isTakeSweep: 是否从扫一扫过来的。
    static func gotoFindBookViewControllerWithBookInfo(posionModel: MapPositionDTO,
                                                       isTakeSweep: Bool = false,
                                                       hideBookDetailBtn: Bool = false,
                                                       online: Bool = true) {
        // 请求站点信息
        QNetworking.request(VirtualStoreApi.storeInfo(params: ["stationCode": posionModel.stationCode]).mapi) {
            response in
            if response.code == .success {
                if let info = response.transform(type: StoreInfoModel.self) {
                    
                    ShareData.instance.toolBarStyle = info.mirrorType == .winWill ? .concept : .conventional
                    ShareData.instance.stationCode = info.stationCode
                    ShareData.instance.stationName = info.showName
                    
                    let findVC = FindBookViewController()
                    findVC.online = online
                    findVC.useExchange = false
                    findVC.contentManageView.showType = .bookInfoType
                    findVC.shopModel = info
                    findVC.inputSpuCode = posionModel.spuCode
                    findVC.posionModel = posionModel
                    findVC.isTakeSweep = isTakeSweep
                    findVC.onlyShowBookInfoView = true
                    findVC.hideBookDetailBtn = hideBookDetailBtn
                    QLink.link(findVC)
                } else {
                    QToast(message: "书店信息解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取书店信息失败")
            }
        }
    }
    
    // MARK: - 类方法：跳转到店内找书界面，并且展示搜索界面
    /// 跳转到店内找书界面，并且展示搜索界面
    /// - Parameters:
    ///   - stationCode: 店的stationCode 必传
    static func gotoFindBookViewControllerWithSearchView(stationCode: String) {
        // 请求站点信息
        QNetworking.request(VirtualStoreApi.storeInfo(params: ["stationCode": stationCode]).mapi) {
            response in
            if response.code == .success {
                if let info = response.transform(type: StoreInfoModel.self) {
                    let findVC = FindBookViewController()
                    findVC.useExchange = false
                    findVC.firstShowSearchView = true
                    findVC.shopModel = info
                    findVC.contentManageView.showType = .searchType
                    QLink.link(findVC)
                } else {
                    QToast(message: "书店信息解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取书店信息失败")
            }
        }
    }
    
    /// 是否跳转到线上的商品详情
    var online: Bool = true
    
    /// 是否首页第一次进入
    var isFirst: Bool = false
    
    /// 是否显示切换门店按钮
    var useExchange: Bool = true {
        didSet{
            contentManageView.useExchange = useExchange
        }
    }
    /// 首先显示搜索View
    var firstShowSearchView = false
    
    /// 只展示图书详情View
    var onlyShowBookInfoView = false
    /// 是否隐藏图书详情的详情按钮
    var hideBookDetailBtn = false
    
    /// 如果传入了spuCode，直接展示书籍信息
    var inputSpuCode: String?
    
    var posionModel = MapPositionDTO()
    
    /// 如果来自扫一扫, 返回的时候需要弹提示框
    var isTakeSweep: Bool = false
    
    /// 当前门店信息
    var shopModel: StoreInfoModel? {
        didSet{
            contentManageView.mainView.shopNameLbl.text = shopModel?.showName
            contentManageView.searchView.shopNameLbl.text = shopModel?.showName
            
            contentManageView.stationCode = shopModel?.stationCode
            
            if useExchange {
                ShareData.instance.toolBarStyle = shopModel?.mirrorType == .winWill ? .concept : .conventional
                ShareData.instance.stationCode = shopModel?.stationCode ?? ""
                ShareData.instance.stationName = shopModel?.showName ?? ""
            }
            contentManageView.mainView.configShopType(isWinWill: shopModel?.mirrorType ?? .none == .winWill)
            
            if contentManageView.showType != .mainType {
                contentManageView.searchView.searchAction()
                contentManageView.searchView.searchResultView.updateKeywords(keywords: contentManageView.searchView.searchResultView.viewModel.keyword ?? "")
            }
            
            contentManageView.mainView.showSpreadOutAnimation()
            
        }
    }
    
    /// 返回按钮
    lazy var closeBt = NoHighlightButton().then { sender in
        sender.setImage(R.image.fb_icon_back(), for: .normal)
        sender.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            // 如果来自扫一扫, 返回的时候需要弹提示框
            if self.isTakeSweep {
                let haveShow =  UserDefaults.standard.bool(forKey: KFindBookViewTakeSweepHaveShowKey)
                if !haveShow {
                    UserDefaults.standard.set(true, forKey: KFindBookViewTakeSweepHaveShowKey)
                    let tipView = SSQRBookMapTipSheetView()
                    tipView.show()
                    tipView.dismissBlock = {
                        QLink.dismiss()
                    }
                } else {
                    // 返回上页
                    QLink.dismiss()
                }
            } else {
                if !self.onlyShowBookInfoView && self.contentManageView.showType == .bookInfoType {
                    // 返回搜索结果View
                    self.contentManageView.bookInfoToSearchView()
                } else {
                    // 返回上页
                    self.clearShareDataStationCode()
                    QLink.dismiss()
                }
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 背景蒙版
    lazy var coverBackgroundView = UIView().then { view in
        view.alpha = 0
        view.backgroundColor = .xBlack(0.6)
        view.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            
            if self.contentManageView.showType == .bookInfoType {
                self.contentManageView.displayMidSize()
            } else {
                self.contentManageView.showMainView()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 内容
    lazy var contentManageView = FindBookContentManageView()
    /// 地图
    lazy var mapController = VSMapCommonVC()
    
    /// model
    let viewModel = StoreListViewModel()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
      
        customNavBarView.isHidden = true
        intiViews()
        bind()
        
    }
    
    func intiViews() {
        self.addChild(mapController)
        
        // 书籍界面时，回到默认高度
        mapController.recoveryBlcok = { [weak self] in
            guard let self = self else { return }
            self.contentManageView.displayMidSize()
        }
        
        mapController.disMinBlcok = { [weak self] in
            guard let self = self else { return }
            if self.contentManageView.showType == .bookInfoType {
                self.contentManageView.displayMinSize()
            }
        }
        posionModel.stationCode = shopModel?.stationCode ?? ""
        mapController.findBookType = contentManageView.showType
        mapController.posionModel = posionModel
        if shopModel?.mirrorType == .winWill {
            mapController.toolBarStyle = .concept
        } else {
            mapController.toolBarStyle = .conventional
        }
        view.backgroundColor = mapController.view.backgroundColor
        
        view.addSubviews([mapController.view, closeBt, coverBackgroundView, contentManageView.mainView, contentManageView])
        
        mapController.view.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.bottom.equalTo(-FindBookContentManageView.kMapHomeBottom)
        }
        
        closeBt.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(QHeightStatus+4)
            make.size.equalTo(CGSize(width: 36, height: 36))
        }
        
        coverBackgroundView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        // 内容的初始化高度，用最大的高度
        let contentTop = QHeightScreen - contentManageView.maxHeight
        let contentHeight = contentManageView.maxHeight
        contentManageView.snp.makeConstraints { make in
            make.left.width.equalToSuperview()
            make.top.equalToSuperview().offset(contentTop)
            make.height.equalTo(contentHeight)
        }
        
        // 主View，和当前contentView同级。把mainView放在contentView里只是方便管理
        contentManageView.mainView.snp.makeConstraints { make in
            make.left.width.equalToSuperview()
            make.top.equalToSuperview().offset(QHeightScreen - contentManageView.midHeight)
            make.height.equalTo(contentManageView.midHeight)
        }
        
        /// 只展示书籍详情
        if let inputSpuCode = inputSpuCode {
            self.contentManageView.onlyShowBookInfoView = self.onlyShowBookInfoView
            self.contentManageView.isTakeSweep = self.isTakeSweep
            self.contentManageView.pushBookInfoView(spuCode: inputSpuCode, showAnimation: false)
            
            self.contentManageView.mainView.isHidden = true
            self.contentManageView.isHidden = false
            self.contentManageView.bookInfoView.isHidden = false
            self.contentManageView.transform = CGAffineTransform(translationX: 0, y: self.contentManageView.maxHeight-self.contentManageView.midHeight)
            self.contentManageView.bookInfoView.transform = .identity
        } else {
            self.contentManageView.mainView.requestHostWord()
            self.contentManageView.searchView.requestSearch()
        }
        
        // 首先显示搜索View
        if self.firstShowSearchView {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.4) {
                self.contentManageView.showSearchView()
            }
        }
        
        contentManageView.online = online
        self.view.clipsToBounds = true
    }
    /// 是否需要重置Map的Bottom约束
    private var needResetMapBottom = false
    /// 绑定事件
    func bind() {
        self.contentManageView.bookInfoView.detailBtn.isHidden = self.hideBookDetailBtn
        /// 隐藏图书详情界面里的详情按钮
        if !self.hideBookDetailBtn {
            self.contentManageView.configBookInfoDetailAction()
        }
        /// 只有图书详情的时候，去掉X按钮
        if self.onlyShowBookInfoView {
            self.contentManageView.bookInfoView.closeView.isHidden = true
            self.contentManageView.bookInfoView.topTitleLabel.snp.remakeConstraints { make in
                make.left.equalTo(16)
                make.top.equalTo(12)
                make.height.equalTo(28)
                make.right.equalTo(-16)
            }
        }
        
        /// 更新背景蒙版
        contentManageView.updateCoverBackgroudViewBlock = { [weak self] type in
            guard let self = self else { return }
            var needHidden = true
            if self.contentManageView.showType == .searchType {
                needHidden = false
            }
            
            if self.contentManageView.showType == .bookInfoType && type == .popMax {
                needHidden = false
            }
            
            UIView.animate(withDuration: 0.25, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
                self.coverBackgroundView.alpha = needHidden ? 0 : 1
            }) { (finished) in
                self.coverBackgroundView.isUserInteractionEnabled = !needHidden
            }
        }
        
        contentManageView.rx.observeWeakly(CGAffineTransform.self, "transform").subscribe(onNext: { [weak self] transform in
            guard let self = self else { return }
            
            if let transform = transform {
                let height = CGFloat(self.contentManageView.maxHeight - transform.ty)
                self.mapController.adaptRecoveryBtnUI(height: height)
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        
        /// 更新面板显示大小
        contentManageView.updateDisplaySizeBlock = { [weak self] type in
            guard let self = self else { return }
            
            if self.contentManageView.showType == .bookInfoType {
                
                
                self.needResetMapBottom = true
            } else if self.contentManageView.showType == .mainType && self.needResetMapBottom {
                self.needResetMapBottom = false
            }
            
            if self.inputSpuCode != nil {
                /// 进入VC是图书详情模式
                if self.contentManageView.showType == .bookInfoType {
                    self.mapController.adaptUIType(type: type, contentType: self.contentManageView.showType)
                }
            } else {
                self.mapController.adaptUIType(type: type, contentType: self.contentManageView.showType)
            }
            
            
        }
        
        //选择门店
        contentManageView.selectShopBlock = { [weak self] model in
            guard let self = self else { return }
            self.shopModel = model
            
            if model.mirrorType == .winWill {
                self.mapController.toolBarStyle = .concept
            } else {
                self.mapController.toolBarStyle = .conventional
            }
            self.mapController.switchMap(stationCode: model.stationCode)
            self.view.backgroundColor = self.mapController.view.backgroundColor
        }
        
        // 展示书籍信息
        contentManageView.showBookInfoBlock = { [weak self] model in
            guard let self = self else { return }
            
            if self.contentManageView.showType == .bookInfoType && (!self.posionModel.propCode.isEmpty || !self.posionModel.frontCategoryCode.isEmpty) {
                // 初始化VC的时候是书籍类型，并且有传落位信息，则不需要在进行落位动画了
                return
            }
            
            VSMapViewModel.getMapPointNet(spuCode: model.spuCode, stationCode: model.stationsDTO?.stationCode ?? ShareData.instance.stationCode) { model in
                // 跳转到店内找书界面，并且展示书籍信息
                self.mapController.locationMap(model: model)
            }
        }
        
        
        ///获取最近门店
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .next:
                //获取成功
                QData.cache.set(string: self.viewModel.neayByStore.toJSONString() ?? "", forKey: QKeys.storeFindValue.rawValue)
            case .toast(_):
                //获取失败，展示本地缓存的 上次记录
                break
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        //开启定位
        LocationManager.instance.start()
        locationSub = LocationManager.instance.$status.sink(receiveValue: {  [weak self] (status) in
            guard let self = self else { return }
            if self.contentManageView.shopView != nil { return }
            switch status {
            case .notDetermined, .locating:
                //定位中
                break
            case .located:
                if self.useExchange && self.viewModel.neayByStore.stationCode.isEmpty {
                    //获取最近门店(首页进入)
                    self.viewModel.getNearByStore()
                }
                
            default:
                break
            }
        })
    }
    
    var locationSub: Cancellable?
    
    deinit {
        self.clearShareDataStationCode()
    }
    
    func clearShareDataStationCode() {
        if useExchange {
            //释放时清空单例数据
            ShareData.instance.toolBarStyle = .conventional
            ShareData.instance.stationCode = ""
            ShareData.instance.stationName = ""
        }
    }
    
}

