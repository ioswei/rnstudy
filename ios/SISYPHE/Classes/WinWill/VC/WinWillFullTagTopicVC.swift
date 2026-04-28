//
//  WinWillFullTagTopicVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import UIKit


class WinWillFullTagTopicVC: SBaseViewController {
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "热门主题"
        self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
        self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.left.right.bottom.equalToSuperview()
        }
        self.collectionView.si.reloadDataWithStyle()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    lazy var flowLayout: VerticalLeftAlignmentFlowLayout = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: self.flowLayout)
        collectionView.backgroundColor = .white
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.contentInset = UIEdgeInsets.init(top: 24, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.register(cellWithClass: WinWillFullTagTopicCell.self)
        collectionView.si.collectionViewDefault()
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    let viewModel = WinWillHotTopicViewModel.instance
    var selectIndex: Int?
    var stationCode: String = ""
}

extension WinWillFullTagTopicVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.fullWinwillTagList.value.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: WinWillFullTagTopicCell.self, for: indexPath)
        let tagModel = self.viewModel.fullWinwillTagList.value[indexPath.row]
        cell.titleLabel.text = tagModel.tagName
        var isSelected = false
        if let index = self.selectIndex {
            isSelected = index == indexPath.item
        }
        cell.isSelected = isSelected
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        let tagModel = self.viewModel.fullWinwillTagList.value[indexPath.row]
        let nameWidth = tagModel.tagName.si.widthForComment(font: .xLight(14))
        return CGSize(width: nameWidth + 24, height: 32)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectIndex = indexPath.row
        let tagModel = self.viewModel.fullWinwillTagList.value[indexPath.row]
        let listVC = VirtualStoreGoodsCategoryListViewController()
        listVC.toolBarStyle = .concept
        listVC.stationCode = self.stationCode
        listVC.winWillTagModel = tagModel
        self.navigationController?.pushViewController(listVC)
    }
}
