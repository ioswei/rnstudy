//
//  ChildrenFullCategoryVC.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class ChildrenFullCategoryVC: SBaseViewController {
    private let viewModel = ChildrenViewModel()
    private let childListVC = ChildrenFullCategoryChildVC()
    private var categorys: [ChildrenAgeCategroyModel] = [ChildrenAgeCategroyModel]()
    private var selectedIndex: Int = 0 {
        didSet {
            if selectedIndex != oldValue {
                if  self.selectedIndex > 0 {
                    self.childListVC.ageTagCode = self.categorys[self.selectedIndex - 1].ageTagCode
                } else {
                    self.childListVC.ageTagCode = ""
                }
            }
        }
    }
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        self.viewLayout()
        self.bind()
    }
    
    func bind() {
        self.viewModel.queryAgeTagList { [weak self] (list) in
            self?.categorys = list
            self?.menuButton.isHidden = list.count == 0
            self?.collectionView.reloadData()
        }
    }
    
    func viewLayout() {
        self.customTitle = "全部分类"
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
        self.addChild(self.childListVC)
        self.view.addSubview(self.childListVC.view)
        self.childListVC.view.snp.makeConstraints { (maker) in
            maker.bottom.left.width.equalToSuperview()
            maker.top.equalTo(collectionView.snp.bottom)
        }
    }
    
    @objc func menuButtonAction() {
        let popUpView = ChildrenAgeCategroyPopView()
        popUpView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        popUpView.selectedIndex = self.selectedIndex
        popUpView.list =  self.categorys
        popUpView.selectedSubject.subscribe(onNext: { [weak self](tag) in
            guard let self = self else { return }
            self.selectedIndex = tag
            self.collectionView.reloadData()
            self.collectionView.safeScrollToItem(at: IndexPath.init(row: self.selectedIndex, section: 0), at: .centeredHorizontally, animated: false)
        }).disposed(by: popUpView.rx.disposeBag)
        popUpView.show()
    }
    
    // MARK: - UI
    lazy var menuButton: NoHighlightButton = {
        let menuButton = NoHighlightButton()
        menuButton.addTarget(self, action: #selector(menuButtonAction), for: .touchUpInside)
        menuButton.setImage(R.image.icon_label_down()?.si.imageWithTintColor(color: UIColor(hex: 0x9A5913)!), for: .normal)
        menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: UIColor(hex: 0x9A5913)!), for: .selected)
        menuButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .normal)
        menuButton.setBackgroundImage(R.image.label_up_mask()?.si.imageWithTintColor(color: .white), for: .highlighted)
        menuButton.setTitle("展开", for: .normal)
        menuButton.setTitle("收起", for: .selected)
        menuButton.setTitleColor(UIColor(hex: 0x9A5913), for: .normal)
        menuButton.titleLabel?.font = .xRegular(12)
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
        collectionView.register(cellWithClass: ChildrenAgeCategoryCell.self)
        return collectionView
    }()
}

extension ChildrenFullCategoryVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.categorys.count + 1
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ChildrenAgeCategoryCell.self, for: indexPath)
        cell.select = (self.selectedIndex == indexPath.row)
        if  indexPath.row > 0 {
            cell.title = self.categorys[indexPath.row - 1].ageTagName
        } else {
            cell.title = "全部"
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.row > 0 {
            let title = self.categorys[indexPath.row - 1].ageTagName
            let width = title.si.widthForComment(font: .xRegular(14))
            return CGSize(width: max(52, width + 24), height: 32)
        }
        return CGSize(width: 52, height: 32)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectedIndex = indexPath.row
        collectionView.reloadData()
    }
}


