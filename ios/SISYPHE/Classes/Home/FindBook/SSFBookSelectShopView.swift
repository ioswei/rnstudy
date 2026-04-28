//
//  SSFBookSelectShopView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import Combine
import UIKit


/// 弹出位置
enum ModalViewType {
    case findBook
    /// 门店自提 仅选择城市
    case pickedUpOnlySelectCity
    /// 门店自提 选择门店
    case pickedUpSelectStore
    case other
    /// ⚠️注意：从选择门店进入选择城市，对于选择城市的类型来说，都应该是findbook指定的移除添加方式
    var selectCityHeaderType: HeaderType {
        switch self {
        case .findBook:
            return HeaderType.findBook
        case .pickedUpOnlySelectCity:
            return HeaderType.pickedUpOnlySelectCity
        case .pickedUpSelectStore:
            return HeaderType.pickedUpSelectStore
        case .other:
            return HeaderType.findBook
        }
    }
}

class SSFBookSelectShopView: QModalView {
    
    /// 当前搜索的keyword
    var currentKeyword: String = ""
    
    /// 选择门店回调
    var selectShopBlock: ((StoreInfoModel) -> Void)?
    
    /// 选择城市回调
    var selectCityBlock: ((StoreCityModel) -> Void)?
    
    /// 弹出类型
    var modalType: ModalViewType = .other
    
    /// 总内容高度
    private static let kViewHeight = QHeightScreen - 90.0
    private var switchCityVC: SwitchCityVC?
    /// 初试列表
    var isStoreList: Bool = true
    
    /// model
    let viewModel = StoreListViewModel()
    
    /// 定位失败的弹窗
    lazy var locationErrorView = SSFBLocationErrorView().then { view in
        view.frame = CGRect(x: 0, y: 140, width: QWidthScreen, height: SSFBookSelectShopView.kViewHeight - 140)
        view.backgroundColor = .white
    }
    
    /// 定位图标
    lazy var markLocaImageView = UIImageView().then { view in
        view.image = R.image.fb_choose_icon_location()
        view.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            //选择城市
            self?.showSelectCity()
        }).disposed(by: rx.disposeBag)
    }
    
    /// 当前选择城市
    lazy var cityLbl = UILabel().then { label in
        label.text = "选择城市"
        label.textColor = .black
        label.font = .xRegular(14)
        label.numberOfLines = 0
        label.preferredMaxLayoutWidth = 98.fit
        label.setContentHuggingPriority(.required, for: .horizontal)
        label.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            //选择城市
            self?.showSelectCity()
        }).disposed(by: rx.disposeBag)
    }
    
    lazy var cityImageView = UIImageView().then { view in
        view.image = R.image.fb_alert_close()
        view.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            //选择城市
            self?.showSelectCity()
        }).disposed(by: rx.disposeBag)
    }
    
    /// 搜索框
    lazy var searchField = UITextField().then { text in
        text.placeholder = "搜索西西弗门店"
        text.font = .xRegular(14)
        text.delegate = self
        text.returnKeyType = .search
        text.clearButtonMode = .whileEditing
        text.addTarget(self, action: #selector(searchFieldChange), for: .editingChanged)
    }
    
    /// 搜索view
    lazy var searchBackView = UIView().then { view in
        view.si.viewRadius(18)
        view.backgroundColor = .xF0F0F0
    }
    
    /// 搜索框左侧图片
    lazy var inputLeftView = UIImageView().then { view in
        view.image = R.image.fb_location_search()?.scaled(toWidth: 20)
    }
    
    /// 列表上的标题
    lazy var markTitle = UILabel().then { label in
        label.text = "附近门店"
        label.textColor = .x999999
        label.backgroundColor = .xF7F7F7
        label.font = .xRegular(14)
    }
    
    /// 列表上的标题背景
    lazy var markBgView = UIView().then { view in
        view.backgroundColor = .xF7F7F7
    }
    
    //列表
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { [weak self] table in
//        table.si.tableViewDefault()
        table.addEmptyDataSet(table)
        table.contentInsetAdjustmentBehavior = .never
        table.delegate = self
        table.dataSource = self
        table.tableFooterView = self?.footerView
        table.backgroundColor = .white
        table.separatorColor = .xEDEDED
        table.accessibilityValue = KStoreFindBookValue
        table.separatorStyle = .singleLine
        table.showsVerticalScrollIndicator = false
        table.separatorInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
        table.register(cellWithClass: SSFBTextTableViewCell.self)
      
    }
    
    /// more footer
    lazy var footerView = SSFBFooterView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 60))
    
    //MARK: - funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
        bind()
    }

    init(pageType: ModalViewType, preSaleId: String, preSaleSkuCode: String, located: Bool) {
        super.init(frame: .zero)
        self.modalType = pageType
        setUpUI()
        if self.modalType == ModalViewType.pickedUpSelectStore {
            self.viewModel.pageType = PageType.pickedUp
            self.closeButton.isHidden = true
        } else {
            self.viewModel.pageType = PageType.findBook
        }
        self.viewModel.preSaleId = preSaleId
        self.viewModel.preSaleSkuCode = preSaleSkuCode
        self.viewModel.located = located
        bind()
    }

    private func setUpUI() {
        titleLabel.text = "选择门店"
        backViewHeight = Self.kViewHeight
        closeButton.setImage(R.image.fb_alert_close(), for: .normal)
        closeButton.isHidden = false
        closeButton.setTitleColor(.black, for: .normal)
        closeButton.titleLabel?.font = .xMedium(16)
        closeButton.si.imagePosition(at: .left, space: 8)

        backView.backgroundColor = .white

        initViews()
    }
    
    override func dismiss() {
        super.dismiss()
        self.switchCityVC?.view.removeFromSuperview()
        self.switchCityVC?.removeFromParent()
    }
    
    /// 弹出
    /// - Parameter type: 方式
    func showType(type: ModalViewType, preSaleId: String = "", preSaleSkuCode: String = "") {
        modalType = type
        if modalType == .pickedUpOnlySelectCity {
            self.showSelectCity(preSaleId: preSaleId, preSaleSkuCode: preSaleSkuCode)
        }
        show()
    }
    
    private func initViews() {
        
        closeButton.snp.remakeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.right.equalTo(-16)
            make.height.equalTo(20)
        }
        
        backView.addSubviews([markLocaImageView, cityLbl, cityImageView, searchBackView, searchBackView, markBgView, markTitle, tableView])
        markLocaImageView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(18)
            make.size.equalTo(CGSize(width: 16, height: 16))
        }
        
        cityLbl.snp.makeConstraints { make in
            make.left.equalTo(markLocaImageView.snp.right).offset(4)
            make.height.equalTo(36)
            make.top.equalTo(8)
        }
        cityImageView.snp.makeConstraints { make in
            make.height.width.equalTo(12)
            make.left.equalTo(cityLbl.snp.right).offset(4)
            make.top.equalTo(20)
        }
        
        searchBackView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(36)
            make.top.equalToSuperview().offset(54)
        }
        
        markBgView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(searchBackView.snp.bottom).offset(13)
            make.height.equalTo(36)
        }
        
        markTitle.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.centerY.equalTo(markBgView.snp.centerY)
        }
        
        tableView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(markBgView.snp.bottom)
        }
        
        searchBackView.addSubviews([inputLeftView,searchField])
        inputLeftView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(14)
            make.size.equalTo(CGSize(width: 16, height: 16))
        }
        
        searchField.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(34)
            make.height.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(4)
        }
        
    }
    
    var locationSub: Cancellable?

    /// 绑定事件
    func bind() {
        
        // 刷新
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let `self` = self else { return }
            if self.currentKeyword.count > 0 {
                self.viewModel.searchStore(self.currentKeyword, refresh: false, true)
            }
        }
        
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] (status) in
            guard let self = self else { return }
            var emptyMessage: String?
            switch status {
            case .notDetermined, .locating:
                if self.viewModel.currentCity.count == 0 {
                    self.cityLbl.text = "定位中"
                    self.locationErrorView.diss()
                } else {
                    self.cityLbl.text = self.viewModel.currentCity
                }
                self.locationErrorView.diss()
            case .located:
                if self.viewModel.currentCity.count == 0 &&
                    LocationManager.instance.currentCity.count > 0 {
                    // 仅在第一次定位成功时刷新当前城市
                    // 避免SwitchCityVC中重新定位导致当前选择城市被刷新
                    self.cityLbl.text = LocationManager.instance.currentCity
                    self.viewModel.currentProvince = LocationManager.instance.currentProvince
                    self.viewModel.currentCity = LocationManager.instance.currentCity
                    self.markTitle.isHidden  = false
                    QLoadActivity.share.loading(self.backView)
                }
            case .unauthorized: //用户取消授权
                if !ShareData.instance.hasCloseLocateView {//打开open setting 定位
                    //展示定位错误弹窗
                    if self.isStoreList {
                        //当前非搜索
                        self.tableView.si.closeLoading(true, false)
                    }
                    self.cityLbl.text = "定位失败"
                    self.backView.addSubview(self.locationErrorView)
                    self.backView.insertSubview(self.locationErrorView, aboveSubview: self.tableView)
                    self.locationErrorView.show()
                    self.footerView.titleLbl.isHidden = true
                    
                    let items = !self.isStoreList ? self.viewModel.resultList : self.viewModel.storeList
                    self.markTitle.isHidden = items.count > 0 ? false : true
                    self.tableView.accessibilityValue = KStoreFindBookValue
                } else {
                    self.locationErrorView.diss()
                    self.markTitle.isHidden = false
                }
               
                return
            default:
                //用户有授权,但定位失败
                self.cityLbl.text = "定位失败"
                self.tableView.accessibilityValue = KStoreFindBookValue
                emptyMessage = "请开启定位再试"
                self.footerView.titleLbl.isHidden = true
                break
            }
            
            self.tableView.si.reloadDataWithStyle(.empty, emptyMessage)
        })
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            QLoadActivity.share.dismiss()
            switch action {
            case .next:
                self.tableView.accessibilityValue = KStoreFindBookNoBookValue
                self.tableView.emptyDataSetView { view in
                    view.isHidden = false
                }
                self.tableView.si.reloadDataWithStyle(.empty, "门店正在建设中，敬请期待")
            case .toast(let message):
                QToast(message: message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] (refresh) in
            self?.tableView.accessibilityValue = KStoreFindBookNoBookValue
            self?.tableView.emptyDataSetView { view in
                view.isHidden = false
            }
            self?.isStoreList = false
            self?.tableView.si.reloadDataWithStyle(.empty, "门店正在建设中，敬请期待")
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            QLoadActivity.share.dismiss()
            switch status {
            case .endFooterRefresh:
                self?.footerView.titleLbl.isHidden = true
                self?.tableView.si.closeLoading()
            case .noMoreData:
                let items = !(self?.isStoreList ?? true) ? self?.viewModel.resultList : self?.viewModel.storeList
                self?.footerView.titleLbl.isHidden = items?.count ?? 0 > 0 ? false : true
                self?.tableView.si.closeLoading(true, false)
            default:
                break
            }
            self?.tableView.si.reloadDataWithStyle()
        }).disposed(by: self.rx.disposeBag)
        
        LocationManager.instance.start()
    }
    
    //MARK: - 显示选择城市列表
    func showSelectCity(preSaleId: String = "", preSaleSkuCode: String = "") {
        let cityVC = SwitchCityVC()
        if modalType == .pickedUpOnlySelectCity {
            cityVC.viewModel.preSaleId = preSaleId
            cityVC.viewModel.preSaleSkuCode = preSaleSkuCode
        } else if modalType == .pickedUpSelectStore {
            cityVC.viewModel.preSaleId = self.viewModel.preSaleId
            cityVC.viewModel.preSaleSkuCode = self.viewModel.preSaleSkuCode
        }
        cityVC.headerType = modalType.selectCityHeaderType
        cityVC.citySelectClosure = { [weak self] (model) in
            self?.cityLbl.text = model.cityAddressName
            if self?.modalType == .pickedUpOnlySelectCity {
                self?.selectCityBlock?(model)
                self?.dismiss()
            } else {
                self?.searchField.text = ""
                self?.isStoreList = true
                self?.markTitle.isHidden  = false
                self?.markTitle.text = model.cityAddressName == LocationManager.instance.currentCity ? "附近门店" : "推荐门店"
            }
            if self?.viewModel.currentCity != model.cityAddressName {
                QLoadActivity.share.loading(self?.backView)
            } else {
                self?.viewModel.refreshStatus.accept(.noMoreData)
                self?.tableView.si.reloadDataWithStyle()
            }
            self?.viewModel.currentProvince = model.provinceAddressName
            self?.viewModel.currentCity = model.cityAddressName
            self?.locationErrorView.diss()
        }
        self.switchCityVC = cityVC
        //TODO: 调整添加代码
        if let rootVC = AppDelegate.instance.window?.rootViewController {
            rootVC.addChild(cityVC)
            backView.addSubview(cityVC.view)
            cityVC.view.snp.makeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
            }
        }
        
    }
    
    @objc func searchAction() {
        if self.searchField.markedTextRange != nil {
            return
        }
        if let keywords = self.searchField.text?.trimmed, !keywords.isEmpty {
            currentKeyword = keywords
            isStoreList = false
            viewModel.searchStore(keywords, refresh: true, true)
            //自提门店搜索是本地筛选数据
            if self.modalType != .pickedUpSelectStore {
                QLoadActivity.share.loading(backView)
            }
            markTitle.text = "门店结果"
            markTitle.isHidden = false
        }
    }
    
    //输入框文字变化
    @objc func searchFieldChange() {
        if searchField.text?.count ?? 0 < 1 {
            //当前输入清空 返回推荐/附近门店
            if !isStoreList {
                isStoreList = true
                markTitle.isHidden  = false
                markTitle.text = viewModel.currentCity == LocationManager.instance.currentCity ? "附近门店" : "推荐门店"
                footerView.titleLbl.isHidden = viewModel.storeList.count > 0 ? false : true
                viewModel.refreshStatus.accept(.noMoreData)
                tableView.si.reloadDataWithStyle()
            }
        }
    }
    
}

extension SSFBookSelectShopView: UITableViewDelegate,UITableViewDataSource,UITextFieldDelegate {
 
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        //点击 键盘搜索
        endEditing(true)
        searchAction()
        return true
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let items = !isStoreList ? viewModel.resultList : viewModel.storeList
        return items.count
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 46.fit
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SSFBTextTableViewCell.self)
        let storeInfo = !isStoreList ? viewModel.resultList[indexPath.row] : viewModel.storeList[indexPath.row]
        cell.config(keywords: "", currentCity: viewModel.currentCity, model: storeInfo, indexPath: indexPath)
        let items = !isStoreList ? viewModel.resultList : viewModel.storeList
        if indexPath.row == items.count - 1 {
            cell.separatorInset = UIEdgeInsets(top: 0, left: QWidthScreen, bottom: 0, right: 0)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let storeInfo = !isStoreList ? viewModel.resultList[indexPath.row] : viewModel.storeList[indexPath.row]
        if modalType == .findBook || modalType == .pickedUpSelectStore {
            selectShopBlock?(storeInfo)
        } else {
            let findVC = FindBookViewController()
            //暂时没有除首页外第一次点击 外的从选择门店进入门店找书，即从该入口跳转必定是第一次进入门店找书
            findVC.isFirst = true
            findVC.shopModel = storeInfo
            QLink.link(findVC)
        }
        QNotification.post(name: QNotificationKey.userChooseStore.name, object: nil)
        dismiss()
    }
    
}

//MARK: - 全部显示的footer
class SSFBFooterView: UIView {
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "已显示全部门店"
        label.textColor = .xB2B2B2
        label.textAlignment = .center
        label.font = .xRegular(12)
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        addSubview(titleLbl)
        titleLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(30)
        }
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
