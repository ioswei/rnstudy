//
//  GoodsSpecialManagerVC.swift
//  SISYPHE
//
//  Created by Link on 2022/4/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa


class GoodsSpecialManagerVC: SBaseViewController {
    var type: GoodsSpecialType = .recommended
    
    var toolBarStyle: StoreToolBarStyle = .store
    private let viewModel = GoodsSpecialViewModel()
    private let childListVC = GoodsSpecialVC()
    private var categorys: [GoodsTitleCategroy] = []
    private var selectedIndex: Int = 0
    private var selectCategory: GoodsTitleCategroy? {
        didSet {
            if self.selectCategory != oldValue {
                self.childListVC.frontCategoryCode = self.selectCategory?.code
                self.childListVC.tagType = self.selectCategory?.tagType ?? .normal
                self.childListVC.refresh()
            }
        }
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            self.navigationController?.pushViewController(CartVC(), animated: true)
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.barRightStyle = .iconCart
        self.customTitle = self.type.displayText
        self.pageViewName = self.customTitle ?? "推荐好物"
        self.view.backgroundColor = .white
        self.viewLayout()
        self.bind()
    }

    func bind() {
        self.viewModel.goodsCategroys.bind { [weak self] (list) in
            guard let self = self else { return }
            self.categorys = list
            self.collectionView.reloadData()
            self.updateFrame()
        }.disposed(by: rx.disposeBag)
        self.viewModel.getGoodsCategroys(type: self.type)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
    }

    func viewLayout() {
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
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

        self.childListVC.type = type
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
        let popUpView = GoodsSepcialCategoryPopupView()
        popUpView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        popUpView.toolBarStyle = self.toolBarStyle
        popUpView.selectedIndex = self.selectedIndex
        popUpView.list = self.categorys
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

extension GoodsSpecialManagerVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.categorys.count + 1
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: WinWillNewBookSubjectTypeCell.self, for: indexPath)
        cell.toolBarStyle = self.toolBarStyle
        cell.select = (self.selectedIndex == indexPath.row)
        if  indexPath.row > 0 {
            cell.title = self.categorys[indexPath.row - 1].name
        } else {
            cell.title = "全部"
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.row > 0 {
            let title = self.categorys[indexPath.row - 1].name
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

