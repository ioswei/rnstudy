//
//  WinWillNewBookManagerVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class WinWillNewBookManagerVC: SBaseViewController {
    ///站点编码
    var stationCode: String?
    ///区位编号code ,
    var currentZoneDetail: String?
    var toolBarStyle: StoreToolBarStyle = .concept {
        didSet {
            if self.toolBarStyle == .concept {
                self.menuButton.setImage(R.image.icon_label_down()?.si.imageWithTintColor(color: .xD7A462), for: .normal)
                self.menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .xD7A462), for: .selected)
                self.menuButton.setTitleColor(.xD7A462, for: .normal)
            } else {
                self.menuButton.setImage(R.image.icon_label_down()?.si.imageWithTintColor(color: .x046626), for: .normal)
                self.menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .x046626), for: .selected)
                self.menuButton.setTitleColor(.x046626, for: .normal)
            }
        }
    }
    private let viewModel = StoreGoodsClassificationViewModel()
    private let childListVC = WinWillNewBookVC()
    private var categorys: [Category] = []
    private var selectedIndex: Int = 0 {
        didSet {
            if self.selectedIndex > 0 {
                let category = self.categorys[self.selectedIndex - 1]
                let clickParams = ["categoryCode": category.categoryCode, "index": self.selectedIndex ] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewbooks_tag.rawValue, properties: clickParams)
            } else {
                let clickParams = ["categoryCode": "全部", "index": self.selectedIndex ] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewbooks_tag.rawValue, properties: clickParams)
            }
        }
    }
    private var selectCategory: Category? {
        didSet {
            if self.selectCategory != oldValue {
                self.childListVC.frontCategoryCode = self.selectCategory?.categoryCode
                self.childListVC.refresh()
            }
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        self.viewLayout()
        self.bind()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.toolBarStyle == .concept {
            return .lightContent
        }
        return .default
    }
    
    func bind() {
        self.viewModel.goodsClassificationList.bind { [weak self] (list) in
            guard let self = self else { return }
            self.categorys = list
            self.collectionView.reloadData()
            self.updateFrame()
        }.disposed(by: rx.disposeBag)
        self.viewModel.fetchStoreGoodsClassificationList(fetchType: .area,
                                                         currentZoneDetail: self.currentZoneDetail,
                                                         stationCode: self.stationCode,
                                                         firstCategoryCode: nil)
    }
    
    func viewLayout() {
        self.customNavBarView.rightButtonHidden = true
        if self.toolBarStyle == .concept {
            self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
            self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        } else {
            self.customNavBarView.backgroundColor = UIColor.white.withAlphaComponent(0.9)
            self.customNavBarView.tintColor = .black
        }
        
        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(52)
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        
        self.view.addSubview(self.menuButton)
        self.menuButton.snp.makeConstraints { maker in
            maker.top.bottom.equalTo(self.collectionView)
            maker.trailing.equalToSuperview()
            maker.width.equalTo(75)
        }
        self.childListVC.toolBarStyle = self.toolBarStyle
        self.childListVC.stationCode = self.stationCode
        self.childListVC.currentZoneDetail = self.currentZoneDetail
        self.addChild(self.childListVC)
        self.view.addSubview(self.childListVC.view)
        self.childListVC.view.snp.makeConstraints { (maker) in
            maker.bottom.left.width.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
    
    func updateFrame() {
        self.menuButton.isHidden = (self.categorys.count <= 3)
        if self.categorys.count > 0 {
            self.childListVC.view.snp.remakeConstraints { (maker) in
                maker.top.equalTo(collectionView.snp.bottom)
                maker.left.width.bottom.equalToSuperview()
            }
        }
    }
    
    @objc func menuButtonAction() {
        let popUpView = WinWillNewBookCategoryPopupView()
        popUpView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        popUpView.toolBarStyle = self.toolBarStyle
        popUpView.selectedIndex = self.selectedIndex
        popUpView.list =  self.categorys
        popUpView.selectedSubject.subscribe(onNext: { [weak self](tag) in
            guard let self = self else { return }
            self.selectCategory = (tag > 0 ? self.categorys[tag - 1] : nil)
            self.selectedIndex = tag
            self.collectionView.reloadData()
            self.collectionView.safeScrollToItem(at: IndexPath.init(row: self.selectedIndex, section: 0), at: .centeredHorizontally, animated: false)
            
            
            
        }).disposed(by: popUpView.rx.disposeBag)
        popUpView.show()
    }
    
    // MARK: - UI
    lazy var menuButton: NoHighlightButton = {
        let menuButton = NoHighlightButton()
        menuButton.isHidden = true
        menuButton.addTarget(self, action: #selector(menuButtonAction), for: .touchUpInside)
        menuButton.setImage(R.image.icon_label_down()?.si.imageWithTintColor(color: .x046626), for: .normal)
        menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .x046626), for: .selected)
        menuButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .normal)
        menuButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .highlighted)
        menuButton.setTitle("展开", for: .normal)
        menuButton.setTitle("收起", for: .selected)
        menuButton.setTitleColor(.x046626, for: .normal)
        menuButton.titleLabel?.font = .xLight(12)
        menuButton.titleEdgeInsets = UIEdgeInsets(top: 0, left: -8, bottom: 0, right: 8)
        menuButton.imageEdgeInsets = UIEdgeInsets(top: 0, left: 32, bottom: 0, right: -32)
        return menuButton
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout.init()
        layout.minimumLineSpacing = 12
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 10, left: 16, bottom: 10, right: 70)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.isScrollEnabled = true
        collectionView.register(cellWithClass: WinWillNewBookSubjectTypeCell.self)
        return collectionView
    }()
}

extension WinWillNewBookManagerVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.categorys.count + 1
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: WinWillNewBookSubjectTypeCell.self, for: indexPath)
        cell.toolBarStyle = self.toolBarStyle
        cell.select = (self.selectedIndex == indexPath.row)
        if  indexPath.row > 0 {
            cell.title = self.categorys[indexPath.row - 1].categoryName
        } else {
            cell.title = "全部"
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.row > 0 {
            let title = self.categorys[indexPath.row - 1].categoryName
            let width = title.si.widthForComment(font: .xRegular(14))
            return CGSize(width: max(52, width + 24), height: 32)
        }
        return CGSize(width: 52, height: 32)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectedIndex = indexPath.row
        if indexPath.row > 0 {
            self.selectCategory = self.categorys[indexPath.row - 1]
        } else {
            self.selectCategory = nil
        }
        collectionView.reloadData()
    }
}

