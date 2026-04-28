//
//  ExclusiveTopView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class ExclusiveTopView: UIView {
    var selectCategoryBlock: ((ExclusiveCategoryModel) -> Void)?
    private var selectedIndex: Int = 0
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
    
    var categorys: [ExclusiveCategoryModel] = [ExclusiveCategoryModel]() {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout.init()
        layout.minimumLineSpacing = 12
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 6, left: 16, bottom: 12, right: 16)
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

extension ExclusiveTopView: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.categorys.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: WinWillNewBookSubjectTypeCell.self, for: indexPath)
        cell.toolBarStyle = .conventional
        cell.select = (self.selectedIndex == indexPath.item)
        cell.title = self.categorys[indexPath.item].desc
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        let title = self.categorys[indexPath.item].desc
        let width = title.si.widthForComment(font: UIFont.xRegular(14))
        return CGSize(width: max(52, width + 24), height: 32)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectedIndex = indexPath.row
        collectionView.reloadData()
        self.selectCategoryBlock?(self.categorys[indexPath.item])
    }
}


class ExclusiveScrollActionTopView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.layer.borderColor = UIColor(hex: 0xE2E1E1)!.cgColor
        self.layer.borderWidth = 0.69
        self.si.viewRadius(21)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.titleLable, self.iconView])
        self.titleLable.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview().offset(-8)
            maker.height.equalTo(10)
            maker.centerX.equalToSuperview()
        }
        self.iconView.snp.makeConstraints { make in
            make.bottom.equalTo(self.titleLable.snp.top).offset(-1)
            make.centerX.equalToSuperview()
        }
    }
    
    lazy var iconView: UIImageView = {
        let iconView = UIImageView()
        iconView.image = R.image.exclusive_top_icon()
        return iconView
    }()
    
    lazy var titleLable: UILabel = {
        let lable = UILabel()
        lable.text = "顶部"
        lable.font = .xRegular(10)
        lable.textColor = .x7A7A7A
        return lable
    }()
}

