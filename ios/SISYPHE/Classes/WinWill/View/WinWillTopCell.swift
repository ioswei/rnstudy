//
//  WinWillTopCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class WinWillTopCell: UITableViewCell {
    
    static let height: CGFloat = StoreItemCell.cellSize.height + StoreSubItemCell.cellSize.height + 14
    
    var jumpClosure: ((WinWillLayoutItemModel) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        
        self.contentView.addSubviews([topCollectionView, bottomCollectionView])
        topCollectionView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(StoreItemCell.cellSize.height)
        }
        
        bottomCollectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(StoreSubItemCell.cellSize.height)
            make.top.equalTo(topCollectionView.snp.bottom).offset(0)
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsWenWen = [WinWillLayoutItemModel]()
    
    var model = WinWillLayoutModel() {
        didSet {
            self.kingKongItemsV2 = model.kingKongItemsV2
            self.kingKongItemsWenWen = model.kingKongItemsWenWen
            self.topCollectionView.reloadData()
            self.bottomCollectionView.reloadData()
        }
    }
    
    lazy var topCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: 42, bottom: 0, right: 42)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = false
        collectionView.register(cellWithClass: StoreItemCell.self)
        collectionView.register(cellWithClass: StoreSubItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.tag = 0
        return collectionView
    }()
    
    lazy var bottomCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: 22, bottom: 0, right: 22)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = false
        collectionView.register(cellWithClass: StoreItemCell.self)
        collectionView.register(cellWithClass: StoreSubItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.tag = 1
        return collectionView
    }()
    
}



extension WinWillTopCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView.tag == 0 {
            
            return kingKongItemsV2.count
        } else {
            return kingKongItemsWenWen.count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        if collectionView.tag == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: StoreItemCell.self, for: indexPath)
            cell.toolBarStyle = .concept
            
            let model = self.kingKongItemsV2[indexPath.item]
            let name = model.imageName + "_winwill"
            cell.icon.setWinWillImage(name)
            cell.titleLabel.text = model.title
            cell.subTitleLabel.text = model.subTitle
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: StoreSubItemCell.self, for: indexPath)
            cell.toolBarStyle = .concept
            
            let model = self.kingKongItemsWenWen[indexPath.item]
            let name = model.imageName + "_winwill"
            cell.icon.setWinWillImage(name)
            cell.titleLabel.text = model.title
            return cell
        }
        
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        
        if collectionView.tag == 0 {
            return StoreItemCell.cellSize
        } else {
            return StoreSubItemCell.cellSize
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        
        if collectionView.tag == 0 {
            return (QWidthScreen - 84 - StoreItemCell.cellSize.width * 3) / 2
        } else {
            return (QWidthScreen - 44 - StoreSubItemCell.cellSize.width * 5) / 4
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        if collectionView.tag == 0 {
            let model = self.kingKongItemsV2[indexPath.item]
            self.jumpClosure?(model)
        } else {
            let model = self.kingKongItemsWenWen[indexPath.item]
            self.jumpClosure?(model)
        }
        
    }
}


class StoreItemCell: UICollectionViewCell {
    
    static let cellSize: CGSize = CGSize(width: 82, height: 120)
    
    var toolBarStyle: StoreToolBarStyle = .conventional {
        didSet {
            if toolBarStyle != .concept {
                titleLabel.textColor = .black
                subTitleLabel.textColor = .x999999
            }
        }
    }
    
    let icon = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    let titleLabel = UILabel().then { label in
        label.textAlignment = .center
        label.font = .xSemibold(15)
        label.textColor = UIColor.adapterColor("#DBE6FF")
    }
    
    let subTitleLabel = UILabel().then { label in
        label.textAlignment = .center
        label.font = .xRegular(10)
        label.textColor = UIColor.adapterColor("#969AA9")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubviews([self.icon, self.titleLabel, self.subTitleLabel])
        self.icon.snp.makeConstraints { make in
            make.width.height.equalTo(57)
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.icon.snp.bottom).offset(4)
        }
        self.subTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}


class StoreSubItemCell: UICollectionViewCell {
    
    static let cellSize: CGSize = CGSize(width: 58, height: 44 + 8 + 14)
    
    var toolBarStyle: StoreToolBarStyle = .conventional {
        didSet {
            if toolBarStyle != .concept {
                titleLabel.textColor = .black
            }
        }
    }
    
    let icon = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
    }
    
    let titleLabel = UILabel().then { label in
        label.textAlignment = .center
        label.font = .xRegular(12)
        label.textColor = UIColor.adapterColor("#DBE6FF")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubviews([self.icon, self.titleLabel])
        self.icon.snp.makeConstraints { make in
            make.width.height.equalTo(44)
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.icon.snp.bottom).offset(4)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
