//
//  VirtualStoreMapVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  新的镜像店首页

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import SiSYPHEUIKit

import AMapFoundationKit
import AMapLocationKit
import AMapSearchKit
import Kingfisher
import MAMapKit
import class SiSYPHEOCLegacy.ClusterAnnotation
import class SiSYPHEOCLegacy.CoordinateQuadTree
import UIKit

class VirtualStoreMapVC: UIViewController {
    let coverViewH = QWidthScreen * 130 / 375
    let viewModel = VirtualStoreMapViewModel()

    /// 四叉树
    lazy var coordinateQuadTree = CoordinateQuadTree()
    /// 选中数据
    var selectedPoiArray = [AMapPOI]()
    /// 区域改变是否刷新
    var shouldRegionChangeReCalculate: Bool = false
    /// map现在操作的数据,备份请求回来的数据
    var mapStoreList: MapStoreList = .init()
    /// 四叉树计算后当前可显示的聚合数据
    var changePoints = [StoreInfoModel]()

    // 全国所有门店
    var allStoreData = [MapStoreModel]()
    // 当前城市所有门店
    var currentCityStoreData = [StoreInfoModel]() {
        didSet {
            recentStoreData.removeAll()
            listCurrentStoreData.removeAll()
            if isChangeCity || viewModel.getStoreListRelay.value.list.count == 0 || !isOpenLocate { // 附近无门店,隐藏最近
                listCurrentStoreData = currentCityStoreData
            } else {
                for (index, model) in currentCityStoreData.enumerated() {
                    if index == 0 {
                        recentStoreData.append(model)
                    } else {
                        listCurrentStoreData.append(model)
                    }
                }
            }
        }
    }

    // 列标显示的城市所有门店
    var listCurrentStoreData = [StoreInfoModel]()
    /// 列表使用
    // 常逛门店的门店
    var visitStoreData = [StoreInfoModel]()
    // 距离最近门店
    var recentStoreData = [StoreInfoModel]()

    // collectionView当前滑到的index
    var selectedIndex = 0
    // 当前定位城市坐标
    var currentCoordinate: CLLocationCoordinate2D?
    // 当前定位城市名称
    var currentLocateCityName = ""
    // 用户定位城市名称
    var userLocateCityName = "" {
        didSet {
            ShareData.instance.selectCityName = userLocateCityName
        }
    }

    // 头像view
    var circleView: RadialCircleAnnotationView?
    // 当前页码
    var currentPage = 1
    // 是否切换了城市 - 切换城市后不显示"距离最近"标签
    var isChangeCity = false
    // 是否开启了定位
    var isOpenLocate = false
    //============================================================
    // 移动中的城市
    var movingCityName = ""

    // 移动时的门店信息，只在点击移动时的大头针显示使用
    var movingCityStoreData = [StoreInfoModel]()
    //============================================================
    // 首都的坐标
    var capitalCoordinate = CLLocationCoordinate2D()

    // 持久化(临时变量不可以)
    private lazy var locationManager: AMapLocationManager = {
        let manager = AMapLocationManager()
        manager.desiredAccuracy = kCLLocationAccuracyHundredMeters
        manager.locationTimeout = 2
        manager.reGeocodeTimeout = 2
        return manager
    }()

    private lazy var searchApi: AMapSearchAPI = {
        let search = AMapSearchAPI()
        search?.delegate = self
        return search!
    }()

    /// 是否展开显示全部活动
    var isShowAllLocal: Bool = false

    var showLocal: Bool = false
    let handlyMapPointSerialQue = DispatchQueue(label: "handlyMapPointSerialQue", qos: .default, attributes: DispatchQueue.Attributes.concurrent)

    // self.bottomSheet.middleDisplayHeight / 2 + 50
    let kMapCoordOffSetY: CGFloat = 150

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        // 设置头像 - 登录态转换时用到 - 在通知里获取不到，所以放在这里
        circleView?.userImgView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: R.image.pld_avatar_male())

        /// 页面曝光
        let locationManager = LocationManager.instance
        if locationManager.status == .located {
            Tracker.track(event: QBuryPoint.OfflineStorePageView, properties: ["Latitude": locationManager.latitude, "Longitude": locationManager.longitude])
        } else {
            Tracker.track(event: QBuryPoint.OfflineStorePageView, properties: ["Latitude": "", "Longitude": ""])
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white

        // 隐私合规设置
        MAMapView.updatePrivacyShow(AMapPrivacyShowStatus.didShow, privacyInfo: AMapPrivacyInfoStatus.didContain)
        MAMapView.updatePrivacyAgree(AMapPrivacyAgreeStatus.didAgree)
        AMapSearchAPI.updatePrivacyShow(AMapPrivacyShowStatus.didShow, privacyInfo: AMapPrivacyInfoStatus.didContain)
        AMapSearchAPI.updatePrivacyAgree(AMapPrivacyAgreeStatus.didAgree)
        AMapLocationManager.updatePrivacyShow(AMapPrivacyShowStatus.didShow, privacyInfo: AMapPrivacyInfoStatus.didContain)
        AMapLocationManager.updatePrivacyAgree(AMapPrivacyAgreeStatus.didAgree)
        // 定位权限判断
        let status = CLLocationManager.authorizationStatus()
        if status == .authorizedAlways || status == .authorizedWhenInUse {
            unLocationView.isHidden = true
            isOpenLocate = true
        } else if status == .denied {
            unLocationView.isHidden = false
            isOpenLocate = false
        }

        setUI()
        let jsonString = QData.cache.string(forKey: QKeys.storeList.rawValue)
        if !jsonString.isEmpty {
            if let mapStoreListModel = MapStoreList.deserialize(from: jsonString), mapStoreListModel.list.count > 0 {
                self.skeletonView.isHidden = true
                self.viewModel.getStoreListRelay.accept(mapStoreListModel)
                recentStoreData.removeAll()
                listCurrentStoreData.removeAll()
                for (index, model) in mapStoreListModel.list.enumerated() {
                    if index == 0 {
                        recentStoreData.append(model)
                    } else {
                        listCurrentStoreData.append(model)
                    }
                }
                self.tableView.si.reloadDataWithStyle()
            }
        }
        bind()

        // 通知
        QNotification.addObserver(self, selector: #selector(refreshLocate), name: QNotificationKey.refreshMapLocation.name, object: nil)
        QNotification.addObserver(self, selector: #selector(refreshRecentBrowseRecord), name: QNotificationKey.refreshRecentBrowseRecord.name, object: nil)
        QNotification.addObserver(self, selector: #selector(loginRefresh), name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil)
        QNotification.addObserver(self, selector: #selector(logoutRefresh), name: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name, object: nil)

        mapView.setZoomLevel(13.5, animated: false)
        // 定位
        getLocate(isRelocate: false)

        /// 初音未来  底部提示展示
        let chuId = QData.cache.string(forKey: QKeys.shopNextActitiveId.rawValue)
        let cacheId = SILuanchGetConfiguration.instance.chuYinInfo.value.id
        if chuId != cacheId && !cacheId.isEmpty {
            setupBottomActitveView()
        }

        KingfisherManager.shared.prefetchWinWillImages()
    }

    // MARK: - setUI

    private func setUI() {
        // 布局
        view.addSubview(mapView)
        view.addSubview(coverView)
        view.addSubview(searchBtn)
        view.addSubview(cityBtn)
        view.addSubview(bottomSheet)
        view.addSubview(backBtn)
        view.addSubview(locateBtn)
        // 2个提示view
        view.addSubview(unLocationView)
        view.addSubview(noStoreView)
        // 横滑view
        view.addSubview(bottomScrollView)
        bottomScrollView.addSubview(collectionView)
        // 骨架屏
        view.addSubview(skeletonView)

        mapView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        searchBtn.snp.makeConstraints { make in
            make.width.height.equalTo(36)
            make.centerY.equalTo(cityBtn)
            make.right.equalTo(-16)
        }

        cityBtn.si.imagePosition(at: .right, space: 3)

        if navigationController?.viewControllers.count ?? 0 > 1 {
            backBtn.isHidden = false
            bottomSheet.snp.makeConstraints { make in
                make.left.right.top.equalToSuperview()
                make.bottom.equalToSuperview()
            }
            backBtn.snp.makeConstraints { make in
                make.top.equalTo(QHeightStatus + (44 - 36) / 2)
                make.left.equalTo(16)
                make.width.height.equalTo(36)
            }
            cityBtn.snp.makeConstraints { make in
                make.top.equalTo(backBtn)
                make.left.equalTo(backBtn.snp.right).offset(SpacingMacro.spacing_m)
                make.width.equalTo(82)
                make.height.equalTo(36)
            }
            skeletonView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                make.bottom.equalToSuperview()
                make.height.equalTo(QHeightScreen * 0.3)
            }
            bottomSheet.defaultMaximumDisplayHeight = QHeightScreen * 0.75
        } else {
            backBtn.isHidden = true
            bottomSheet.snp.makeConstraints { make in
                make.left.right.top.equalToSuperview()
                make.bottom.equalToSuperview().offset(QHeightBottom > 0 ? -80 : -56)
            }
            cityBtn.snp.makeConstraints { make in
                make.top.equalTo(QHeightStatus + (44 - 36) / 2)
                make.left.equalTo(16)
                make.width.equalTo(82)
                make.height.equalTo(36)
            }
            skeletonView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                make.bottom.equalToSuperview().offset(QHeightBottom > 0 ? -80 : -56)
                make.height.equalTo(QHeightScreen * 0.3)
            }
        }
       
        locateBtn.snp.makeConstraints { make in
            make.width.height.equalTo(36)
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalTo(tableView.snp.top).offset(-12)
        }

        unLocationView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(44)
            make.bottom.equalTo(tableView.snp.top).offset(-12)
        }

        noStoreView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(44)
            make.bottom.equalTo(tableView.snp.top).offset(-12)
        }

        bottomScrollView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(QWidthScreen * 155 / 375)
            if navigationController?.viewControllers.count ?? 0 > 1 {
                make.bottom.equalToSuperview().offset(0)
            } else {
                make.bottom.equalToSuperview().offset(QHeightBottom > 0 ? -80 : -QHeightTabbar)
            }
        }

        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(42)
            make.height.equalTo(HorizontalScrollStoreCell.cellSize.height)
        }

      
        view.layoutIfNeeded()
    }

    // MARK: - bind

    private func bind() {
        // 拉取问闻列表 延迟访问
        DispatchQueue.main.asyncAfter(deadline: .now() + 10) {
            WinWillQuestionViewModel.instance.fetchQuestionList()
        }

        locateBtn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.locateEvents()
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .failed:
                self.skeletonView.isHidden = true
                self.bottomSheet.displayMax()

            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        // 获取当前城市数据
        viewModel.getStoreListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.setCurrentCityMapUI()

                if self.viewModel.getStoreListRelay.value.list.count > 0 {
                    self.noStoreView.isHidden = true
                    // 用户必须已登录且开启了定位，才获取
                    if SiSYPHEAuth.isSignIn, self.isOpenLocate {
                        // 获取常逛门店列表
                        self.viewModel.queryRecentBrowseList(glatitude: self.currentCoordinate?.latitude ?? 0.0, glongitude: self.currentCoordinate?.longitude ?? 0.0)
                    } else {
                        if self.visitStoreData.count > 0 {
                            self.visitStoreData.removeAll()
                        }
                        self.currentCityStoreData = self.viewModel.getStoreListRelay.value.list
                        self.tableView.si.reloadDataWithStyle()
                    }
                } else { // 如果当前城市没有门店,请求另一个接口
                    let show = UserDefaults.standard.bool(forKey: MapNoStoreTipsView.UserDefaultsKey)
                    if show {
                        self.noStoreView.isHidden = true
                    } else {
                        self.noStoreView.isHidden = false
                    }
                    self.viewModel.noStoreThenRecommendOtherStoreList(page: self.currentPage, glatitude: self.currentCoordinate?.latitude ?? 0.0, glongitude: self.currentCoordinate?.longitude ?? 0.0)
                }

                if !(self.viewModel.getStoreListRelay.value.list.count > 0 && SiSYPHEAuth.isSignIn && self.isOpenLocate) {
                    // 获取本地活动列表-如果调用该位置 将会取消 当前城市数据中的 本地活动请求
                    self.viewModel.findStoreActivityList(cityAddressName: self.viewModel.sotoreCity.value, provinceAddressName: self.viewModel.sotoreProvince.value)
                }
            }
        }).disposed(by: rx.disposeBag)

        // 获取首页地图门店数量信息 - 全国所有门店
        viewModel.getMapStoreCountRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.setAllCountryMapUI()
            }
        }).disposed(by: rx.disposeBag)

        // 获取常逛门店列表
        viewModel.getRecentBrowseRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.visitStoreData = self.viewModel.getRecentBrowseRelay.value
                self.tableView.si.reloadDataWithStyle()
            }
            // 获取本地活动列表-如果调用该位置 将会取消 当前城市数据中的 本地活动请求
            self.viewModel.findStoreActivityList(cityAddressName: self.viewModel.sotoreCity.value, provinceAddressName: self.viewModel.sotoreProvince.value)

        }).disposed(by: rx.disposeBag)

        // 附近无门店时，“换一换”显示其他门店
        viewModel.noStoreThenRecommendOtherStoreRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                // 当翻到最后一页时，重置页码
                if self.viewModel.noStoreThenRecommendOtherStoreRelay.value.hasNextPage == false {
                    self.currentPage = 1
                } else {
                    self.currentPage = self.currentPage + 1
                }
                // 数据源替换
                self.currentCityStoreData = self.viewModel.noStoreThenRecommendOtherStoreRelay.value.records
                // 用户必须已登录且开启了定位，才获取
                if SiSYPHEAuth.isSignIn, self.isOpenLocate {
                    // 获取常逛门店列表
                    self.viewModel.queryRecentBrowseList(glatitude: self.currentCoordinate?.latitude ?? 0.0, glongitude: self.currentCoordinate?.longitude ?? 0.0)
                } else {
                    if self.visitStoreData.count > 0 {
                        self.visitStoreData.removeAll()
                    }
                    self.tableView.si.reloadDataWithStyle()
                }
            }
        }).disposed(by: rx.disposeBag)

        // 获取地图移动时的店铺信息
        viewModel.getMovingMapStoreListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                self.handlyMapPoint(storeList: self.viewModel.mapStoreList)
            }
        }).disposed(by: rx.disposeBag)

        // 获取本地活动列表
        viewModel.storeActivityInfoList.skip(1).subscribe(onNext: { [weak self] models in
            guard let `self` = self else { return }
            //            self.tableView.reloadData()
            self.reloadPolymerizationAnnotation()
            //            self.isShowAllLocal = false
            if let activeCell = self.tableView.cellForRow(at: IndexPath(row: 0, section: 0)) as? VirtualActiveListCell {
                if models.isEmpty {
                    // 空数据
                    activeCell.mainView.alpha = 0
                    activeCell.mainView.subviews.forEach { $0.removeFromSuperview() }
                    self.showLocal = false
                } else {
                    // 如果是当前定位城市 记录活动列表
                    let newTipShow = !self.viewModel.cacheLocalStoreActivityList(currentCity: self.userLocateCityName)
                    self.activeContentTitleView.delayHiddenTitleDesc(newTipShow, false)

                    if activeCell.mainView.alpha == 1 {
                        /// 当前已经显示本地活动
                        self.tableView.si.reloadDataWithStyle()
                        self.actitveTipDescAnimation(newTipShow: newTipShow)
                    } else {
                        DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                            self.tableView.reloadSections([0], animationStyle: .bottom)
                            if let activeCell = self.tableView.cellForRow(at: IndexPath(row: 0, section: 0)) as? VirtualActiveListCell {
                                activeCell.updateAlphaShow()
                            }
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                                UIView.animate(withDuration: 0.4) {
                                    self.activeContentTitleView.titleLabel.alpha = 1
                                    self.actitveTipDescAnimation(newTipShow: newTipShow)
                                } completion: { _ in
                                    self.showLocal = true
                                }
                            }
                        }
                    }
                }
            } else {
                self.showLocal = true
                self.tableView.si.reloadDataWithStyle()
            }
        }).disposed(by: self.rx.disposeBag)
    }

    // MARK: - system

    deinit {
        coordinateQuadTree.clean()
        QNotification.removeObserver(self)
    }

    // MARK: - 通知

    @objc func refreshRecentBrowseRecord() {
        // 重新获取常逛门店列表
        viewModel.queryRecentBrowseList(glatitude: currentCoordinate?.latitude ?? 0.0, glongitude: currentCoordinate?.longitude ?? 0.0)
    }

    @objc func refreshLocate() {
        let status = CLLocationManager.authorizationStatus()
        if status == .authorizedAlways || status == .authorizedWhenInUse { // 无定位->有定位
            unLocationView.isHidden = true
            isOpenLocate = true
            if isChangeCity == true { return }
            // 地图设置
            mapView.removeAnnotations(mapView.annotations)
            mapView.showsUserLocation = true
            // 重新定位
            getLocate(isRelocate: false)

        } else if status == .denied { // 有定位->无定位
            unLocationView.isHidden = false
            isOpenLocate = false
            // 地图设置 - 根据城市名，获取经纬度
            cityBtn.setTitle("北京市", for: .normal)
            let request = AMapGeocodeSearchRequest()
            request.address = "北京市"
            searchApi.aMapGeocodeSearch(request)
        }
    }

    @objc func loginRefresh() {
        // 获取常逛门店列表<登录+已定位 才可获取>
        if isOpenLocate {
            viewModel.queryRecentBrowseList(glatitude: currentCoordinate?.latitude ?? 0.0, glongitude: currentCoordinate?.longitude ?? 0.0)
        }
    }

    @objc func logoutRefresh() {
        if visitStoreData.count > 0 {
            visitStoreData.removeAll()
            tableView.si.reloadDataWithStyle()
        }
    }

    // MARK: - 获取定位

    func getLocate(isRelocate: Bool) {
        locationManager.requestLocation(withReGeocode: true, completionBlock: { [weak self] (location: CLLocation?, reGeocode: AMapLocationReGeocode?, error: Error?) in
            if let error = error {
                let error = error as NSError

                if error.code == AMapLocationErrorCode.locateFailed.rawValue {
                    // 定位错误：此时location和regeocode没有返回值，不进行annotation的添加
                    debugPrint("定位错误:{\(error.code) - \(error.localizedDescription)};")
                    // 无定位，默认选择北京
                    self?.viewModel.queryStoreList(cityAddressName: "北京市", provinceAddressName: "北京市", isCurrentCity: false)
                    return
                } else if error.code == AMapLocationErrorCode.reGeocodeFailed.rawValue
                    || error.code == AMapLocationErrorCode.timeOut.rawValue
                    || error.code == AMapLocationErrorCode.cannotFindHost.rawValue
                    || error.code == AMapLocationErrorCode.badURL.rawValue
                    || error.code == AMapLocationErrorCode.notConnectedToInternet.rawValue
                    || error.code == AMapLocationErrorCode.cannotConnectToHost.rawValue
                {
                    // 逆地理错误：在带逆地理的单次定位中，逆地理过程可能发生错误，此时location有返回值，regeocode无返回值，进行annotation的添加
                    debugPrint("逆地理错误:{\(error.code) - \(error.localizedDescription)};")
                } else {
                    // 没有错误：location有返回值，regeocode是否有返回值取决于是否进行逆地理操作，进行annotation的添加
                }
            }

            guard let self = self else { return }

            if isRelocate { // 重新定位到地图中心
                if let location = location {
                    self.mapView.removeAnnotations(self.mapView.annotations)
                    self.currentCoordinate = location.coordinate
                    LocationManager.instance.latitude = location.coordinate.latitude
                    LocationManager.instance.longitude = location.coordinate.longitude
                    if let reGeocode = reGeocode, !reGeocode.city.isNilOrEmpty {
                        self.resetCityBtn(cityName: reGeocode.city)
                        // 请求接口
                        self.viewModel.queryStoreList(cityAddressName: reGeocode.city, provinceAddressName: reGeocode.province, isCurrentCity: true, glatitude: location.coordinate.latitude, glongitude: location.coordinate.longitude)
                    }
                    self.mapView.setZoomLevel(13.5, animated: false)
                    self.setLocationCenter(coordinate: location.coordinate)
                    self.setupNowLocationCoor(coor: location.coordinate)
                }
            } else {
                if let location = location, let reGeocode = reGeocode, !reGeocode.city.isNilOrEmpty { // !reGeocode.city.isNilOrEmpty加这个，不然模拟器报错
                    debugPrint("定位--- location=\(location) ---- reGeocode=\(reGeocode)")

                    self.resetCityBtn(cityName: reGeocode.city)

                    self.currentCoordinate = location.coordinate
                    LocationManager.instance.latitude = location.coordinate.latitude
                    LocationManager.instance.longitude = location.coordinate.longitude
                    self.currentLocateCityName = reGeocode.city

                    self.userLocateCityName = reGeocode.city
                    self.viewModel.queryStoreList(cityAddressName: reGeocode.city, provinceAddressName: reGeocode.province, isCurrentCity: true, glatitude: location.coordinate.latitude, glongitude: location.coordinate.longitude)
                    self.mapView.setZoomLevel(13.5, animated: false)
                    self.setLocationCenter(coordinate: location.coordinate)
                    self.setupNowLocationCoor(coor: location.coordinate)
                } else {
                    self.viewModel.queryStoreList(cityAddressName: "北京市", provinceAddressName: "北京市", isCurrentCity: false)
                }
            }
        })
    }

    // 设置当前定位位置 经纬度
    func setupNowLocationCoor(coor: CLLocationCoordinate2D) {
        LocationManager.instance.latitude = coor.latitude
        LocationManager.instance.longitude = coor.longitude
    }

    func setLocationCenter(coordinate: CLLocationCoordinate2D) {
        var changeCoorD = coordinate
        var changePoint = self.mapView.convert(changeCoorD, toPointTo: self.mapView)
        changePoint.y += self.kMapCoordOffSetY

        changeCoorD = self.mapView.convert(changePoint, toCoordinateFrom: self.view)
        self.mapView.setCenter(changeCoorD, animated: false)
    }

    // 重新设置城市按钮的名称和宽度
    private func resetCityBtn(cityName: String) {
        isShowAllLocal = false
        var btnWidth = 0
        if cityName.count > 10 {
            btnWidth = 11 * 14 + 40
            let name = String(cityName.prefix(10)) + "..."
            cityBtn.setTitle(name, for: .normal)
        } else {
            btnWidth = cityName.count * 14 + 40
            cityBtn.setTitle(cityName, for: .normal)
        }
        cityBtn.snp.updateConstraints { make in
            make.width.equalTo(btnWidth)
        }
        cityBtn.si.imagePosition(at: .right, space: 3)
    }

    /// 底部固定 初音未来活动 弹出view
    private func setupBottomActitveView() {
        view.addSubview(bottomActitveView)
        view.bringSubviewToFront(bottomActitveView)
        bottomActitveView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().inset(QHeightTabbar + QHeightBottom + 4)
            make.size.equalTo(CGSize(width: 319.fit, height: 90.fit))
        }
        bottomActitveView.model = SILuanchGetConfiguration.instance.chuYinInfo.value
    }

    func actitveTipDescAnimation(newTipShow: Bool) {
        if !newTipShow {
            self.activeContentTitleView.titleDescLabel.alpha = 1
        }
        self.activeContentTitleView.delayHiddenTitleDesc()
    }

    // MARK: - 控件

    private lazy var mapView: MAMapView = {
        let mapView = MAMapView()
        mapView.delegate = self
        mapView.showsUserLocation = true
        mapView.userTrackingMode = .follow
        mapView.showsCompass = false
        mapView.mapType = .standard
        mapView.isRotateEnabled = false
        mapView.isRotateCameraEnabled = false
        // 自定义地图。
        
        RemoteResourcesManager.shared.download(url: URL(string: "https://fts.sisyphe.cn/resources/amap/ios_style.data")!) { result in
            switch result {
            case .success(let url):
                if let data = try? Data(contentsOf: url) {
                    logger.debug("地图样式加载成功")
                    let options = MAMapCustomStyleOptions()
                    options.styleData = data
                    mapView.setCustomMapStyleOptions(options)
                    mapView.customMapStyleEnabled = true
                }
            case .failure(let error):
                logger.error("地图样式加载失败: \(error)")
            }
        }

        // 隐藏蓝色精度圈
        let r = MAUserLocationRepresentation()
        r.showsAccuracyRing = false
        mapView.update(r)

        return mapView
    }()

    private lazy var coverView = UIView().then { view in
        view.alpha = 0.7
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: coverViewH)
        view.si.addGradientColor(colors: [UIColor.adapterColor("#FFFFFF", 1.0).cgColor, UIColor.adapterColor("#FFFFFF", 0.0).cgColor], locations: [0, 1], start: CGPoint(x: 0.5, y: 0.0), end: CGPoint(x: 0.5, y: 1.13))
    }

    private lazy var cityBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .white
        btn.layer.cornerRadius = 18
        btn.setTitle("北京市", for: .normal)
        btn.setImage(R.image.mirror_downArrow(), for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.setTitleColor(.black, for: .normal)
        btn.addTarget(self, action: #selector(changeCityEvents), for: .touchUpInside)
        btn.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.1).cgColor
        btn.layer.shadowOpacity = 1
        btn.layer.shadowRadius = 8
        btn.layer.shadowOffset = CGSize(width: 2, height: 2)
        return btn
    }()

    private lazy var backBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .white
        btn.setImage(SIKitIcon(.chevron_left).withTintColor(.color_text_icon_black_1), for: .normal)
        btn.layer.cornerRadius = 18
        btn.rx.tap.subscribe { [weak self](btn) in
            guard let self = self else { return }
            self.leftAction()
        }.disposed(by: self.rx.disposeBag)
        btn.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.1).cgColor
        btn.layer.shadowOpacity = 1
        btn.layer.shadowRadius = 8
        btn.layer.shadowOffset = CGSize(width: 2, height: 2)
        return btn
    }()
    
    private lazy var locateBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .white
        btn.layer.cornerRadius = 4
        btn.setImage(R.image.map_locate(), for: .normal)
        btn.layer.masksToBounds = true
        //        btn.addTarget(self, action: #selector(locateEvents), for: .touchUpInside)
        return btn
    }()

    private lazy var searchBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .white
        btn.setImage(SIKitIcon(.search).withTintColor(.color_text_icon_black_1), for: .normal)
        btn.layer.cornerRadius = 18
        btn.addTarget(self, action: #selector(searchEvents), for: .touchUpInside)
        btn.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.1).cgColor
        btn.layer.shadowOpacity = 1
        btn.layer.shadowRadius = 8
        btn.layer.shadowOffset = CGSize(width: 2, height: 2)
        return btn
    }()

    // 未开启定位-提示view
    private lazy var unLocationView: MapUnLocationTipsView = {
        let view = MapUnLocationTipsView()
        return view
    }()

    // 附近无门店-提示view
    private lazy var noStoreView: MapNoStoreTipsView = {
        let view = MapNoStoreTipsView()
        view.isHidden = true
        return view
    }()

    private lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault(true)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.separatorStyle = .none
        tableView.accessibilityValue = kFocusContentListValue
        tableView.backgroundColor = .white
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 10.fit, right: 0)
        tableView.register(cellWithClass: VStoreHomeCell.self)
        tableView.register(cellWithClass: VirtualActiveListCell.self)
        tableView.si.registerHeaderFooterClass(MapSectionHeaderView.self)
        tableView.layer.cornerRadius = 12
        tableView.layer.masksToBounds = true
        tableView.tableFooterView = self.tableViewFooterView
    }

    private lazy var bottomSheet: BottomSheetView = {
        let bottomSheet = BottomSheetView(contentView: tableView)
        bottomSheet.defaultMininumDisplayHeight = 75
        bottomSheet.defaultMiddleDisplayHeight = QHeightScreen * 0.3
        bottomSheet.defaultMaximumDisplayHeight = QHeightScreen * 0.72
        bottomSheet.displayState = .midDisplay
        return bottomSheet
    }()

    private lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: 50))
        view.backgroundColor = .clear
        let lable = UILabel().then { lable in
            lable.text = "- 已显示全部门店 -"
            lable.textColor = UIColor.adapterColor("#B2B2B2")
            lable.font = .xRegular(12)
            lable.textAlignment = .center
            view.addSubview(lable)
            lable.snp.makeConstraints { make in
                make.top.equalTo(15)
                make.width.equalTo(123)
                make.height.equalTo(20)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()

    private lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 0
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.isPagingEnabled = true
        collectionView.register(cellWithClass: HorizontalScrollStoreCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        return collectionView
    }()

    private lazy var bottomScrollView: BottomScrollView = {
        let view = BottomScrollView()
        view.backBtn.addAction(1) { [weak self] _ in
            guard let self = self else { return }
            self.bottomSheet.isHidden = false
            self.bottomScrollView.isHidden = true
            self.locateBtn.isHidden = false

            if self.unLocationView.isHidden == false {
                self.unLocationView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(44)
                    make.bottom.equalTo(self.tableView.snp.top).offset(-12)
                }
            }
            if self.noStoreView.isHidden == false {
                self.noStoreView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(44)
                    make.bottom.equalTo(self.tableView.snp.top).offset(-12)
                }
            }
        }
        view.layer.cornerRadius = 12
        view.layer.masksToBounds = true
        view.isHidden = true
        return view
    }()

    /// 初音未来 底部弹出
    lazy var bottomActitveView: VirtualActitveBottomContentView = {
        let view = VirtualActitveBottomContentView()
        return view
    }()

    lazy var activeContentView = UIView()

    lazy var activeContentTitleView = {
        let view = MapHeaderView()
        view.changeBtn.isHidden = true
        view.backgroundColor = .white
        view.titleLabel.alpha = 0
        return view
    }()

    private let skeletonView = VSMapSkeletonView()
    var selectedAnnotationView: CustomAnnotationView?
}

// MARK: - AMapSearchDelegate

extension VirtualStoreMapVC: AMapSearchDelegate {
    // 地理编码 - 地址转坐标
    func onGeocodeSearchDone(_ request: AMapGeocodeSearchRequest!, response: AMapGeocodeSearchResponse!) {
        if response.geocodes == nil {
            return
        }

        if let latitude = response.geocodes.first?.location.latitude, let longitude = response.geocodes.first?.location.longitude,
           let city = response.geocodes.first?.city, let province = response.geocodes.first?.province
        {
            // 删除地图上旧的门店
            mapView.removeAnnotations(mapView.annotations)
            // 更换地图坐标中心点位置 到 选择的城市
            mapView.setZoomLevel(13.5, animated: false)
            setLocationCenter(coordinate: CLLocationCoordinate2D(latitude: latitude,
                                                                 longitude: longitude))

            if let cur = currentCoordinate {
                if userLocateCityName == city {
                    isChangeCity = false
                    viewModel.queryStoreList(cityAddressName: city, provinceAddressName: province, isCurrentCity: true, glatitude: cur.latitude, glongitude: cur.longitude)
                } else {
                    isChangeCity = true
                    viewModel.queryStoreList(cityAddressName: city, provinceAddressName: province, isCurrentCity: false, glatitude: cur.latitude, glongitude: cur.longitude)
                }
            } else {
                isChangeCity = true
                viewModel.queryStoreList(cityAddressName: city, provinceAddressName: province, isCurrentCity: false, glatitude: latitude, glongitude: longitude)
            }
        }
    }

    // 逆地理编码 - 坐标转地址
    func onReGeocodeSearchDone(_ request: AMapReGeocodeSearchRequest!, response: AMapReGeocodeSearchResponse!) {
        if response.regeocode == nil {
            return
        }

        // 解析response获取地址描述，具体解析见 Demo
        if let province = response.regeocode.addressComponent.province, let city = response.regeocode.addressComponent.city {
            if currentLocateCityName != city {
                if movingCityName != city {
                    movingCityName = city
                    currentLocateCityName = city

                    mapView.removeAnnotations(mapView.annotations)

                    viewModel.queryMovingMapStoreList(cityAddressName: city, provinceAddressName: province, isCurrentCity: false, glatitude: currentCoordinate?.latitude ?? 0.0, glongitude: currentCoordinate?.longitude ?? 0.0)
                }
            } else {
                reloadPolymerizationAnnotation()
            }
        }
    }

    func aMapSearchRequest(_ request: Any!, didFailWithError error: Error!) {
        debugPrint("Error:\(error.debugDescription)")
    }
}

extension VirtualStoreMapVC: MAMapViewDelegate {
    func mapView(_ mapView: MAMapView!, didSingleTappedAt coordinate: CLLocationCoordinate2D) {
        // 如果列表此时不是最小状态，则单击收起门店列表
        if bottomSheet.contentView.frame != bottomSheet.minFrame {
            bottomSheet.displayMin()
        } else {
            bottomSheet.displayMid()
        }
    }

    // 缩放代理
    func mapView(_ mapView: MAMapView!, mapDidZoomByUser wasUserAction: Bool) {
        debugPrint("mapView.zoomLevel -------- \(mapView.zoomLevel)")

        if allStoreData.count == 0 { // 第一次通过setZoomLevel = 13.5进来
            viewModel.queryMapStoreCount()
        }

        if mapView.zoomLevel > 4 && mapView.zoomLevel <= 10 {
            self.mapView.removeAnnotations(self.mapView.annotations)
            if allStoreData.count > 0 {
                var allCountryAnnotationArr = [MAPointAnnotation]()
                for item in allStoreData {
                    if item.storeCount > 0 { // 没有门店则不显示
                        let pointAnnotation = MAPointAnnotation()
                        pointAnnotation.coordinate = CLLocationCoordinate2D(latitude: item.basePoint[0], longitude: item.basePoint[1])
                        if item.provinceName == "北京市" {
                            capitalCoordinate.latitude = item.basePoint[0]
                            capitalCoordinate.longitude = item.basePoint[1]
                        }
                        pointAnnotation.subtitle = item.provinceName
                        allCountryAnnotationArr.append(pointAnnotation)
                    }
                }
                self.mapView.addAnnotations(allCountryAnnotationArr)
            }
        }

        if mapView.zoomLevel > 10 {
            reloadPolymerizationAnnotation()
        }

        if mapView.zoomLevel <= 4 {
            self.mapView.removeAnnotations(self.mapView.annotations)
            let pointAnnotation = MAPointAnnotation()
            pointAnnotation.coordinate = CLLocationCoordinate2D(latitude: capitalCoordinate.latitude, longitude: capitalCoordinate.longitude)
            mapView.addAnnotation(pointAnnotation)
        }
    }

    // 大头针代理
    func mapView(_ mapView: MAMapView!, viewFor annotation: MAAnnotation!) -> MAAnnotationView! {
        if annotation.isKind(of: MAUserLocation.self) {
            let pointReuseIndetifier = "userLocation"
            var annotationView = mapView.dequeueReusableAnnotationView(withIdentifier: pointReuseIndetifier) as? RadialCircleAnnotationView
            if annotationView == nil {
                annotationView = RadialCircleAnnotationView(annotation: annotation, reuseIdentifier: pointReuseIndetifier)

                if let annotation = annotation as? MAUserLocation {
                    print("\(annotation.location.coordinate)---------")
                    setLocationCenter(coordinate: annotation.location.coordinate)
                }
            }
            circleView = annotationView
            annotationView?.canShowCallout = false
            annotationView?.zIndex = 1000
            // 脉冲圈个数
            annotationView?.pulseCount = 2
            // 单个脉冲圈动画时长
            annotationView?.animationDuration = 4
            // 单个脉冲圈起始直径
            annotationView?.baseDiameter = 8.0
            // 单个脉冲圈缩放比例
            annotationView?.scale = 15.0
            // 单个脉冲圈fillColor
            annotationView?.fillColor = .adapterColor("#046635", 0.15)
            // 单个脉冲圈strokeColor
            annotationView?.strokeColor = .clear
            // 更改设置后重新开始动画
            annotationView?.startPulseAnimation()
            return annotationView
        } else if annotation.isKind(of: MAPointAnnotation.self) {
            let pointReuseIndetifier = "current"
            var annotationView = mapView.dequeueReusableAnnotationView(withIdentifier: pointReuseIndetifier) as? CustomAnnotationView
            if annotationView == nil {
                annotationView = CustomAnnotationView(annotation: annotation, reuseIdentifier: pointReuseIndetifier)
            }

            let info = changePoints.first(where: { $0.showName == annotation.title })
            let count = info?.polymerizationCount ?? 1
            if mapView.zoomLevel > 4 && mapView.zoomLevel <= 10 {
                // 省市
                let info = allStoreData.first(where: { $0.provinceName == annotation.subtitle })
                annotationView?.shopActitiveIcon = info?.mapIconUrl
            } else {
                // 城市
                annotationView?.shopActitive = info?.shopActitive
                annotationView?.polymerizationCount = count
                /// 1.16.1 缩放一定程度隐藏名称及数量信息
                annotationView?.toggleNormalInfoAlpha(hidden: mapView.zoomLevel <= 12.5)
            }
            annotationView?.annotationBlock = { [weak self] in
                guard let self = self else { return }

                guard let annotationView = annotationView else { return }
                // 市级别<有标题>才有点击放大效果
                let title = annotationView.station.label.text ?? ""
                if title.count > 0 && count == 1 {
                    if let selectedAnnotationView = self.selectedAnnotationView, selectedAnnotationView != annotationView {
                        selectedAnnotationView.handlyStyle(isLarge: false)
                    }
                    annotationView.handlyStyle(isLarge: true)
                    self.selectedAnnotationView = annotationView

                    self.checkBottomCollectionView(title: title)

                } else {
                    if self.mapView.zoomLevel < 4 {
                        self.mapView.setZoomLevel(5.5, animated: false)
                    } else if self.mapView.zoomLevel >= 4 && self.mapView.zoomLevel <= 10 {
                        self.mapView.setZoomLevel(12.5, animated: false)
                    } else {
                        self.mapView.setZoomLevel(15, animated: false)
                    }

                    if let coordinate = annotationView.annotation?.coordinate {
                        self.setLocationCenter(coordinate: coordinate)
                        //                        self.mapView.setCenter(coordinate, animated: true)
                    }
                }
            }

            if count > 1 {
                let str = (annotation.title ?? "") + "\n+ 还有\(count - 1)家"
                let lastCount = "\(count)".count + 5
                let annotaAttribute = NSMutableAttributedString(string: str)
                annotaAttribute.addAttribute(.font, value: UIFont.xSemibold(10), range: NSRange(location: str.count - lastCount, length: lastCount))

                annotationView?.station.label.attributedText = annotaAttribute

            } else {
                annotationView?.station.label.text = annotation.title
            }

            annotationView?.canShowCallout = false
            // 设置中心点偏移，使得标注底部中间点成为经纬度对应点
            annotationView?.centerOffset = CGPoint(x: 0, y: -18)
            return annotationView
        } else {
            return nil
        }
    }

    // 大头针选择代理
    func mapView(_ mapView: MAMapView!, didSelect view: MAAnnotationView!) {}

    func mapView(_ mapView: MAMapView!, didDeselect view: MAAnnotationView!) {
        debugPrint("地图selected后自动deselected")
    }

    // 地图加载完成
    func mapViewDidFinishLoadingMap(_ mapView: MAMapView!) {
        skeletonView.isHidden = true
    }

    // 地图移动
    func mapView(_ mapView: MAMapView!, regionDidChangeAnimated animated: Bool, wasUserAction: Bool) {
        debugPrint("移动结束----====\(mapView.region.center)")
        if mapView.zoomLevel >= 10 {
            // 根据经纬度，获取城市名
            let request = AMapReGeocodeSearchRequest()
            request.location = AMapGeoPoint.location(withLatitude: CGFloat(mapView.region.center.latitude), longitude: CGFloat(mapView.region.center.longitude))
            request.requireExtension = true
            searchApi.aMapReGoecodeSearch(request)
        }
    }

    func checkBottomCollectionView(title: String) {
        if bottomSheet.isHidden == false {
            bottomSheet.isHidden = true
            bottomScrollView.isHidden = false
            locateBtn.isHidden = true
            if unLocationView.isHidden == false {
                unLocationView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(44)
                    make.bottom.equalTo(bottomScrollView.snp.top).offset(-12)
                }
            }
            if noStoreView.isHidden == false {
                if !view.subviews.contains(noStoreView) {
                    view.addSubview(noStoreView)
                }
                noStoreView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(44)
                    make.bottom.equalTo(bottomScrollView.snp.top).offset(-12)
                }
            }
        }
        // 显示
        if movingCityStoreData.count > 0 {
            if let index = movingCityStoreData.firstIndex(where: { $0.showName == title }) {
                let indexPath = IndexPath(row: index, section: 0)
                selectedIndex = index
                collectionView.scrollToItem(at: indexPath, at: .right, animated: false)
                collectionView.reloadData()
                return
            }
        } else {
            if let index = currentCityStoreData.firstIndex(where: { $0.showName == title }) {
                let indexPath = IndexPath(row: index, section: 0)
                selectedIndex = index
                collectionView.scrollToItem(at: indexPath, at: .right, animated: false)
                collectionView.reloadData()
                return
            }
        }
    }
}

/// Action
extension VirtualStoreMapVC {
    // MARK: - 设置大头针

    func setCurrentCityMapUI() {
        debugPrint("----- 当前城市 ----")
        currentCityStoreData = viewModel.getStoreListRelay.value.list
    }

    func setAllCountryMapUI() {
        debugPrint("----- 全国城市 ----")
        allStoreData = viewModel.getMapStoreCountRelay.value
    }

    /// 聚合创建后更新大头针
    func reloadPolymerizationAnnotation(_ isDefault: Bool = true) {
        synchronized(lock: self) { [weak self] in
            guard (self?.coordinateQuadTree.root != nil) || self?.shouldRegionChangeReCalculate != false else {
                return
            }
            guard let aMapView = self?.mapView, let quadTree = self?.coordinateQuadTree else {
                return
            }

            DispatchQueue.main.async { [weak self] in
                guard let `self` = self else { return }
                let visibleRect = aMapView.visibleMapRect
                let zoomScale = Double(aMapView.bounds.size.width) / visibleRect.size.width
                let zoomLevel = Double(aMapView.zoomLevel)
                if isDefault {
                    DispatchQueue.global(qos: .default).async { [weak self] in
                        guard let `self` = self else { return }
                        self.clusteredAninotations(quadTree: quadTree, visibleRect: visibleRect, zoomScale: zoomScale, zoomLevel: zoomLevel)
                    }
                } else {
                    self.handlyMapPointSerialQue.async { [weak self] in
                        guard let `self` = self else { return }
                        self.clusteredAninotations(quadTree: quadTree, visibleRect: visibleRect, zoomScale: zoomScale, zoomLevel: zoomLevel)
                    }
                }
            }
        }
    }

    /// 计算4叉树
    func clusteredAninotations(quadTree: CoordinateQuadTree, visibleRect: MAMapRect, zoomScale: Double, zoomLevel: Double) {
        let annotations = quadTree.clusteredAnnotations(within: visibleRect, withZoomScale: zoomScale, andZoomLevel: zoomLevel)
        /// 处理计算后的数据
        if let annotations = annotations as? [ClusterAnnotation] {
            let mapList = mapStoreList.list
            DispatchQueue.main.async { [weak self] () in
                self?.changePoints.removeAll()
                for annotation in annotations {
                    let pois = annotation.pois
                    let poi = pois?.firstObject as? AMapPOI
                    debugPrint("#########pois:%zd", annotation.pois.count)
                    if let poi = poi {
                        for storeInfo in mapList {
                            if poi.name == storeInfo.showName {
                                storeInfo.polymerizationCount = pois?.count ?? 1
                                // 初音 获取当前门店活动
                                storeInfo.shopActitive = self?.getCurrentShopActitive(shopName: poi.name)
                                self?.changePoints.append(storeInfo)
                            }
                        }
                    }
                }
                self?.reloadAnnotations(data: self?.changePoints ?? [StoreInfoModel]())
            }
        }
    }

    func reloadAnnotations(data: [StoreInfoModel]) {
        mapView.removeAnnotations(mapView.annotations)
        var currentCityAnnotationArr = [MAPointAnnotation]()
        if data.count > 0 {
            movingCityStoreData = data
            for item in data {
                let pointAnnotation = MAPointAnnotation()
                pointAnnotation.coordinate = CLLocationCoordinate2D(latitude: item.glatitude, longitude: item.glongitude)
                pointAnnotation.title = item.showName
                currentCityAnnotationArr.append(pointAnnotation)
            }
            mapView.addAnnotations(currentCityAnnotationArr)
            collectionView.reloadData()
        }
    }

    /// 获取当前门店时候有活动
    func getCurrentShopActitive(shopName: String) -> StoreActivityInfo? {
        let acts = viewModel.storeActivityInfoList.value
        return acts.first(where: { $0.stationInfos.contains(where: { $0.showName == shopName }) })
    }

    /// 获取到地图上的门店数据做处理
    func handlyMapPoint(storeList: MapStoreList) {
        mapStoreList = storeList

        guard storeList.list.count > 0 else {
            return
        }

        synchronized(lock: self) { [weak self] in
            guard let `self` = self else { return }
            self.selectedPoiArray.removeAll()
            var pois = [AMapPOI]()
            for item in storeList.list {
                let poi = AMapPOI()
                poi.location = AMapGeoPoint.location(withLatitude: item.glatitude, longitude: item.glongitude)
                poi.name = item.showName
                pois.append(poi)
            }
            self.selectedPoiArray.append(contentsOf: pois)
            self.shouldRegionChangeReCalculate = false
            DispatchQueue.global(qos: .default).async { [weak self] in
                self?.handlyMapPointSerialQue.async { [weak self] in
                    self?.coordinateQuadTree.build(withPOIs: pois)
                }
                self?.handlyMapPointSerialQue.async(flags: .barrier) {
                    sleep(1)
                    debugPrint("1栅栏任务结束---------")
                }
                self?.shouldRegionChangeReCalculate = true
                self?.handlyMapPointSerialQue.async { [weak self] in
                    self?.reloadPolymerizationAnnotation()
                }
                self?.handlyMapPointSerialQue.async(flags: .barrier) {
                    debugPrint("2栅栏任务结束---------")
                    sleep(1)
                }
            }
        }
    }

    /// 线程锁
    func synchronized(lock: AnyObject, closure: () -> Void) {
        objc_sync_enter(lock)
        closure()
        objc_sync_exit(lock)
    }

    // MARK: - 点击事件

    // 更换城市
    @objc func changeCityEvents() {
        let cityVC = SwitchCityVC()
        cityVC.citySelectClosure = { [weak self] model in
            guard let self = self else { return }

            /// 清除当前显示本地活动
            self.viewModel.storeActivityInfoList.accept([StoreActivityInfo]())
            self.tableView.si.reloadDataWithStyle()

            self.resetCityBtn(cityName: model.cityAddressName)
            ShareData.instance.selectCityName = model.cityAddressName
            // 根据城市名，获取经纬度
            let request = AMapGeocodeSearchRequest()
            request.address = model.cityAddressName
            self.searchApi.aMapGeocodeSearch(request)

            // 如果下面是横滑模式，切换回普通模式
            if self.bottomScrollView.isHidden == false {
                self.bottomScrollView.isHidden = true
                self.bottomSheet.isHidden = false
                self.locateBtn.isHidden = false

                if self.unLocationView.isHidden == false {
                    self.unLocationView.snp.remakeConstraints { make in
                        make.left.right.equalToSuperview()
                        make.height.equalTo(44)
                        make.bottom.equalTo(self.tableView.snp.top).offset(-12)
                    }
                }
                if self.noStoreView.isHidden == false {
                    self.noStoreView.snp.remakeConstraints { make in
                        make.left.right.equalToSuperview()
                        make.height.equalTo(44)
                        make.bottom.equalTo(self.tableView.snp.top).offset(-12)
                    }
                }
            }

            self.mapView.setZoomLevel(13.5, animated: false)
        }
        navigationController?.pushViewController(cityVC)
    }

    @objc func locateEvents() {
        // 定位权限判断
        let status = CLLocationManager.authorizationStatus()
        if status == .denied {
            unLocationView.isHidden = false
        } else {
            isChangeCity = false
            // 地图重新定位到当前正中心
            getLocate(isRelocate: true)
        }
    }

    @objc func searchEvents() {
        if let currentVC = si.getCurrentVC() {
            let searchRootVC = VSHomeSearchRootVC().si.addNavigation()
            searchRootVC.modalPresentationStyle = .custom
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
            searchRootVC.modalPresentationCapturesStatusBarAppearance = true
            currentVC.present(searchRootVC, animated: true) {
                searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
            }
        }
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension VirtualStoreMapVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 4
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if recentStoreData.count == 0 && visitStoreData.count == 0 && listCurrentStoreData.count == 0 && viewModel.storeActivityInfoList.value.count == 0 {
            tableViewFooterView.isHidden = true
        } else {
            tableViewFooterView.isHidden = false
        }

        if section == 0 {
            // 活动
            return 1
        } else if section == 1 {
            return recentStoreData.count
        } else if section == 2 {
            return visitStoreData.count
        } else {
            return listCurrentStoreData.count
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            // 活动
            let cell = tableView.dequeueReusableCell(withClass: VirtualActiveListCell.self)
            if showLocal && cell.mainView.alpha == 0 {
                // 防止 显示动画时 cell未创建
                cell.mainView.alpha = 1
            }
            cell.bottomMoreBt.isSelected = isShowAllLocal
            cell.storeActivityInfoList = viewModel.storeActivityInfoList.value
            cell.showMoreBlock = { [weak self] show in
                guard let `self` = self else { return }
                self.isShowAllLocal = show
                self.tableView.si.reloadDataWithStyle()
            }
            return cell
        }

        let cell = tableView.dequeueReusableCell(withClass: VStoreHomeCell.self)
        cell.isOpenLocate = isOpenLocate
        if indexPath.section == 1 {
            guard recentStoreData.count > indexPath.row else { return cell }
            if let model = recentStoreData[safe: indexPath.row] {
                cell.userLocateCityName = userLocateCityName
                cell.modelTuple = (model, .nearest, indexPath.row)
            }
            return cell
        } else if indexPath.section == 2 {
            guard visitStoreData.count > indexPath.row else { return cell }
            if let model = visitStoreData[safe: indexPath.row] {
                cell.userLocateCityName = userLocateCityName
                cell.modelTuple = (model, .recommend, indexPath.row)
            }
            return cell
        } else {
            guard listCurrentStoreData.count > indexPath.row else { return cell }
            if let model = listCurrentStoreData[safe: indexPath.row] {
                cell.modelTuple = (model, .recommend, indexPath.row)
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            let allCount = viewModel.storeActivityInfoList.value.count
            if allCount > 3 {
                let totalH = ((46 * allCount) + 42 + 12).cgFloat
                let partH = ((46.0 * 3) + 42 + 12).cgFloat
                return isShowAllLocal ? totalH : partH
            } else {
                return allCount > 0 ? ((46 * allCount) + 12).cgFloat : 0.0
            }
        }
        return 107
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        // TODO: - 需要增加活动列表判断
        if recentStoreData.count == 0 && visitStoreData.count == 0 && listCurrentStoreData.count == 0 {
            return getNillView()
        }
        if section == 0 {
            // 本地活动
            activeContentTitleView.titleLabel.text = "本地活动"
            activeContentView.backgroundColor = UIColor.clear
            activeContentView.addSubview(activeContentTitleView)
            activeContentTitleView.snp.makeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.height.equalTo(MapHeaderView.height)
            }

            if viewModel.storeActivityInfoList.value.count > 0 {
                if showLocal && activeContentTitleView.titleLabel.alpha == 0 {
                    // 防止 显示动画时 cell未创建
                    activeContentTitleView.titleLabel.alpha = 1
                }
                return activeContentView
            } else {
                activeContentTitleView.titleLabel.alpha = 0
                activeContentTitleView.titleDescLabel.alpha = 0
                return getNillView()
            }
        }

        let view = MapHeaderView()
        view.changeBtn.isHidden = true
        view.backgroundColor = .white
        if section == 1 {
            view.titleLabel.text = "距离最近"
            if recentStoreData.count == 0 {
                return getNillView()
            }
        } else if section == 2 {
            view.titleLabel.text = "常逛门店"
            if visitStoreData.count == 0 {
                return getNillView()
            }
        } else {
            if viewModel.getStoreListRelay.value.list.count == 0 {
                view.titleLabel.text = "附近暂无门店，你可以逛逛"
                view.changeBtn.isHidden = false
                view.changeBlock = { [weak self] in
                    guard let self = self else { return }
                    self.viewModel.noStoreThenRecommendOtherStoreList(page: self.currentPage, glatitude: self.currentCoordinate?.latitude ?? 0.0, glongitude: self.currentCoordinate?.longitude ?? 0.0)
                }
            } else {
                if listCurrentStoreData.count == 0 {
                    return getNillView()
                }

                let type = viewModel.getStoreListRelay.value.stationInfoType
                if type == .MATCHING {
                    view.titleLabel.text = "附近全部门店"
                } else {
                    view.titleLabel.text = "推荐门店"
                }
            }
        }

        let contentView = UIView()
        contentView.backgroundColor = UIColor.clear
        contentView.addSubview(view)
        view.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(MapHeaderView.height)
        }

        return contentView
    }

    func getNillView() -> UIView {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        // TODO: - 需要增加活动列表判断
        if recentStoreData.count == 0 && visitStoreData.count == 0 && listCurrentStoreData.count == 0 && viewModel.storeActivityInfoList.value.count == 0 {
            return 0.01
        }

        let height = MapHeaderView.height + MapHeaderView.bottomMargin

        if section == 0 {
            // 活动
            return viewModel.storeActivityInfoList.value.count > 0 ? height : 0.01
        } else if section == 1 {
            return recentStoreData.count == 0 ? 0.01 : height
        } else if section == 2 {
            return visitStoreData.count == 0 ? 0.01 : height
        } else {
            if viewModel.getStoreListRelay.value.list.count > 0 && listCurrentStoreData.count == 0 {
                return 0.01
            }
        }
        return height
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            // 活动

            return
        }
        var storeModel = StoreInfoModel()
        if indexPath.section == 1 {
            storeModel = recentStoreData[safe: indexPath.row] ?? StoreInfoModel()
        } else if indexPath.section == 2 {
            storeModel = visitStoreData[safe: indexPath.row] ?? StoreInfoModel()
        } else {
            storeModel = listCurrentStoreData[safe: indexPath.row] ?? StoreInfoModel()
        }
        // 跳转
        if storeModel.errStation {
            let noOpenStoreVC = VirtualStoreNoOpenViewController()
            navigationController?.pushViewController(noOpenStoreVC)
        } else {
            if storeModel.mirrorType == .winWill {
                QLink.linkWinWill(from: self, stationCode: storeModel.stationCode, isOpenLocate: isOpenLocate)
            } else {
                let storeDetailVC = VSStoreVC()
                storeDetailVC.isOpenLocate = isOpenLocate
                storeDetailVC.stationType = storeModel.stationType
                storeDetailVC.toolBarStyle = storeModel.mirrorType == .travelCustom ? .travelCustom : .conventional
                storeDetailVC.stationCode = storeModel.stationCode
                navigationController?.pushViewController(storeDetailVC)
            }
        }
    }
}

// MARK: - UICollectionViewDelegate, UICollectionViewDelegateFlowLayout, UICollectionViewDataSource

extension VirtualStoreMapVC: UICollectionViewDelegate, UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if movingCityStoreData.count > 0 {
            return movingCityStoreData.count /* > 20 ? 20 : movingCityStoreData.count */
        }
        // 横滑列表最多展示20个
        return currentCityStoreData.count /* > 20 ? 20 : currentCityStoreData.count */
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: HorizontalScrollStoreCell.self, for: indexPath)
        cell.isOpenLocate = isOpenLocate
        var model = StoreInfoModel()
        if movingCityStoreData.count > 0 {
            model = movingCityStoreData[indexPath.item]
            cell.modelTuple = (model, indexPath.item)
        } else if currentCityStoreData.count > 0 {
            model = currentCityStoreData[indexPath.item]
            cell.modelTuple = (model, indexPath.item)
        }

        return cell
    }

    func collectionView(_ collectionView: UICollectionView, willDisplay cell: UICollectionViewCell, forItemAt indexPath: IndexPath) {
        guard let cell = cell as? HorizontalScrollStoreCell else { return }

        if selectedIndex == indexPath.item {
            cell.containerView.layer.borderColor = UIColor.adapterColor("#046626").cgColor
            cell.containerView.layer.borderWidth = 1
            cell.containerView.layer.masksToBounds = true
        } else {
            cell.containerView.layer.borderWidth = 0
            cell.containerView.layer.masksToBounds = false
            cell.containerView.layer.borderColor = UIColor.clear.cgColor
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return HorizontalScrollStoreCell.cellSize
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        var storeModel = StoreInfoModel()
        if movingCityStoreData.count > 0 {
            storeModel = movingCityStoreData[indexPath.item]
        } else {
            storeModel = currentCityStoreData[indexPath.item]
        }

        if storeModel.errStation {
            let noOpenStoreVC = VirtualStoreNoOpenViewController()
            navigationController?.pushViewController(noOpenStoreVC)
        } else {
            if storeModel.mirrorType == .winWill {
                QLink.linkWinWill(from: self, stationCode: storeModel.stationCode, isOpenLocate: isOpenLocate)
            } else {
                let storeDetailVC = VSStoreVC()
                storeDetailVC.isOpenLocate = isOpenLocate
                storeDetailVC.stationType = storeModel.stationType
                storeDetailVC.toolBarStyle = storeModel.mirrorType == .travelCustom ? .travelCustom : .conventional
                storeDetailVC.stationCode = storeModel.stationCode
                navigationController?.pushViewController(storeDetailVC)
            }
        }
    }
}
