//
//  StoreListVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import MapKit
import RxKeyboard
import Combine

class StoreListVC: SBaseViewController {

    lazy var fakeNavigationBar = UIView().then { (view) in
        view.backgroundColor = .clear
        let backButton = UIButton()
        backButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowLeft, 24), for: .normal)
        backButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.leftAction()
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(backButton)
        backButton.snp.makeConstraints { (maker) in
            maker.leading.bottom.equalToSuperview()
            maker.size.equalTo(CGSize(width: 56, height: 44))
        }
    }

    lazy var headerImageView = UIImageView(ossImageName: "store-search-background")

    lazy var backgroundImageView = UIImageView(image: R.image.storeBackgroundMap()).then { (imageView) in
        imageView.contentMode = .scaleAspectFill
    }

    lazy var searchView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.locationView)
        self.locationView.snp.makeConstraints { (maker) in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(94)
        }

        view.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.locationView.snp.right).offset(6)
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(32)
        }
    }

    lazy var locationView = UIView().then { (view) in
        let icon = UIImageView(image: R.image.storeIconLocation())
        view.addSubview(icon)
        icon.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.width.height.equalTo(16)
        }

        let disclosure = UIImageView(image: EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 16))
        view.addSubview(disclosure)
        disclosure.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(16)
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-4)
        }

        view.addSubview(self.cityLabel)
        self.cityLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(icon)
            maker.left.equalTo(icon.snp.right).offset(4)
            maker.right.equalTo(disclosure.snp.left).offset(-2)
        }

        let switchButton = UIButton()
        switchButton.backgroundColor = .clear
        view.addSubview(switchButton)
        switchButton.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        switchButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            let cityVC = SwitchCityVC()
            cityVC.citySelectClosure = { (model) in
                self?.cityLabel.text = model.cityAddressName
                self?.viewModel.currentCity = model.cityAddressName
                if let keywords = self?.searchField.text?.trimmed, !keywords.isEmpty {
                    self?.viewModel.searchStore(keywords, refresh: true)
                }
                self?.updateLocationView()
            }
            self?.navigationController?.pushViewController(cityVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var cityLabel = UILabel().then { (label) in
        label.font = .xMedium(16)
        label.textColor = .black
    }


    lazy var searchField = UITextField().then { (textField) in
        textField.backgroundColor = UIColor(hex: 0xEDEDED)
        textField.cornerRadius = 16
        textField.font = .xLight(14)
        textField.placeholder = "查询门店"
        textField.returnKeyType = .search
        let icon = UIImageView(image: R.image.storeIconSearch()?.si.imageWithTintColor(color: .adapterColor("#B3B3B3")))
        icon.contentMode = .scaleAspectFill
        icon.frame = CGRect(x: 12, y: 10, width: 16, height: 16)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        leftView.addSubview(icon)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing
        textField.delegate = self
        textField.addTarget(self, action: #selector(searchAction), for: .editingChanged)
    }

    lazy var storesCollectionView: UICollectionView = {
        let flowLayout = UICollectionViewFlowLayout()
        flowLayout.minimumLineSpacing = 12
        flowLayout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: QiPhoneX ? 34 : 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: flowLayout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .xFAFAFA
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: StoreListCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.accessibilityValue = kStoreListValue
//        collectionView.emptyMessage = "门店也许正在建设中，敬请期待"
        collectionView.empty_verticalOffset = -30
        return collectionView
    }()

    lazy var resultCollectionView: UICollectionView = {
        let flowLayout = UICollectionViewFlowLayout()
        flowLayout.minimumLineSpacing = 16
        flowLayout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: QiPhoneX ? 34 : 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: flowLayout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .xFAFAFA
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: StoreListCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isHidden = true
        collectionView.accessibilityValue = kStoreListValue
        collectionView.empty_verticalOffset = -16
        return collectionView
    }()

    let viewModel = StoreListViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        NotificationCenter.default.addObserver(self,
                                               selector: #selector(handleEnterForeground(_:)),
                                               name: UIApplication.willEnterForegroundNotification,
                                               object: nil)
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        self.searchView.si.roundCorners([.topLeft, .topRight], radius: 8)
    }

    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.backgroundColor = .white
        self.view.addSubview(self.backgroundImageView)
        self.view.addSubview(self.headerImageView)
        self.view.addSubview(self.fakeNavigationBar)

        self.fakeNavigationBar.snp.makeConstraints { (maker) in
            maker.leading.trailing.top.equalToSuperview()
            maker.height.equalTo(QHeightStatus + 44)
        }

        let imageHeight = QWidthScreen * (536.0 / 750.0)
        self.headerImageView.snp.makeConstraints { (maker) in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(imageHeight)
        }

        self.backgroundImageView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.headerImageView.snp.bottom).offset(-(imageHeight * (50.0 / 536.0)))
        }

        self.view.addSubview(self.searchView)
        self.searchView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
            maker.height.equalTo(64)
            maker.top.equalTo(self.headerImageView.snp.bottom).offset(-71 * (QWidthScreen / 375.0))
        }

        self.view.addSubview(self.storesCollectionView)
        self.storesCollectionView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.searchView)
            maker.top.equalTo(self.searchView.snp.bottom)
            maker.bottom.equalToSuperview()
        }

        self.view.addSubview(self.resultCollectionView)
        self.resultCollectionView.snp.makeConstraints { (maker) in
            maker.edges.equalTo(self.storesCollectionView)
        }
    }
    
    var locationSub: Cancellable?

    func bind() {
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .notDetermined, .locating:
                if self.viewModel.currentCity.count == 0 {
                    self.cityLabel.text = "定位中"
                } else {
                    self.cityLabel.text = self.viewModel.currentCity
                }
            case .located:
                if self.viewModel.currentCity.count == 0 &&
                    LocationManager.instance.currentCity.count > 0 {
                    // 仅在第一次定位成功时刷新当前城市
                    // 避免SwitchCityVC中重新定位导致当前选择城市被刷新
                    self.cityLabel.text = LocationManager.instance.currentCity
                    self.viewModel.currentCity = LocationManager.instance.currentCity
                } else {
                    if self.viewModel.currentCity == LocationManager.instance.currentCity {
                        self.viewModel.currentCity = LocationManager.instance.currentCity
                    }
                }
            default:
                if self.viewModel.currentCity.count == 0 {
                    self.cityLabel.text = "重庆市"
                    self.viewModel.currentCity = "重庆市"
                }
                break
            }
            self.updateLocationView()
            self.storesCollectionView.si.reloadDataWithStyle(.empty, "门店也许正在建设中，敬请期待")
        })

        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .next:
//                self.storesCollectionView.emptyDataSetView({ _ in })
//                self.storesCollectionView.reloadData()
                self.storesCollectionView.si.reloadDataWithStyle(.empty, "门店也许正在建设中，敬请期待")
            case .toast(let message):
                QToast(message: message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.refreshObject.subscribe(onNext: { [weak self] (refresh) in
            self?.resultCollectionView.si.reloadDataWithStyle()
            if let refresh = refresh as? Bool, refresh {
                self?.resultCollectionView.safeScrollToItem(at: IndexPath(item: 0, section: 0), at: .top, animated: false)
            }
            self?.resultCollectionView.isHidden = false
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            switch status {
            case .endFooterRefresh, .noMoreData:
                self?.resultCollectionView.si.closeLoading(status == .noMoreData, false)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.resultCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self, let keywords = self.searchField.text?.trimmed, !keywords.isEmpty else { return }
            self.viewModel.searchStore(keywords, refresh: false)
        }

        LocationManager.instance.start()
    }

    @objc private func handleEnterForeground(_ notification: Notification) {
        if LocationManager.instance.status == .notDetermined || LocationManager.instance.status == .located {
            LocationManager.instance.start()
        }
    }

    func updateLocationView() {
        var currentCity = self.viewModel.currentCity
        if currentCity.count > 4 {
            currentCity = "\(currentCity.prefix(4))..."
        }

        let cityWidth = currentCity.si.widthForComment(font: .xMedium(16))
        self.locationView.snp.updateConstraints { (maker) in
            maker.width.equalTo(cityWidth + 62)
        }
    }

    @objc func searchAction() {
        if self.searchField.markedTextRange != nil {
            return
        }
        if let keywords = self.searchField.text?.trimmed, !keywords.isEmpty {
            self.viewModel.searchStore(keywords, refresh: true)
        } else {
            self.resultCollectionView.isHidden = true
        }
    }

}

extension StoreListVC: UITextFieldDelegate {

    func textFieldShouldBeginEditing(_ textField: UITextField) -> Bool {
        let rootVC = VSHomeSearchRootVC()
        rootVC.source = .query
        let searchRootVC = rootVC.si.addNavigation()
        searchRootVC.modalPresentationStyle = .custom
        searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        searchRootVC.modalPresentationCapturesStatusBarAppearance = true
        self.present(searchRootVC, animated: true) {
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
        return false
    }
}

extension StoreListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return (collectionView == self.storesCollectionView ? self.viewModel.storeList : self.viewModel.resultList).count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreListCell.self, for: indexPath)
        let storeList = (collectionView == self.storesCollectionView ? self.viewModel.storeList : self.viewModel.resultList)
        let storeInfo = storeList[indexPath.item]
        cell.config(keywords: "", currentCity: self.viewModel.currentCity, model: storeInfo, indexPath: indexPath)
        return cell
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        let storeList = (collectionView == self.storesCollectionView ? self.viewModel.storeList : self.viewModel.resultList)
        let storeInfo = storeList[indexPath.item]
        return StoreListCell.cellSize(storeInfo)
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let storeList = (collectionView == self.storesCollectionView ? self.viewModel.storeList : self.viewModel.resultList)
        let storeInfo = storeList[indexPath.item]
        let navigationModalView = NavigationModalView()
        navigationModalView.show(with: storeInfo)
    }
}
