//
//  MallDiamondsCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEUIKit.FSPagerView
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class MallDiamondsCell: MallBaseCell {
    /// 获取cell高度
    /// - Parameter count: 显示数量
    /// - Returns: 高度
    class func getCellHeight(count: Int) -> CGFloat {
        let height = MallDiamondsCollectionCell.height
        if count == 0 {
            return CGFloat.leastNonzeroMagnitude
        } else if count < MallDiamondsCell.pagetSize {
            return height + 2
        } else {
            return height + 6 + 12 - 4
        }
    }
    
    /// 每一屏幕显示的数量
    fileprivate static let pagetSize = 5
    var selectItmeBlock: ((MallDiamond) -> Void)?
    
    private var sectionArray: [[MallDiamond]] = [[MallDiamond]]()
    
    var diamonds: [MallDiamond] = [MallDiamond]() {
        didSet {
            if oldValue == diamonds {
                return
            }
            self.sectionArray.removeAll()
            if diamonds.count > 0 {
                var count = 0
                var dataArray = [MallDiamond]()
                diamonds.forEach { model in
                    dataArray.append(model)
                    count = 1 + count
                    if dataArray.count == MallDiamondsCell.pagetSize || count == diamonds.count {
                        self.sectionArray.append(dataArray)
                        dataArray.removeAll()
                    }
                }
            }
            pageControl.numberOfPages = sectionArray.count
            pageControl.currentPage = 0
            if sectionArray.count <= 1 {
                pagerView.snp.remakeConstraints { make in
                    make.left.top.right.equalToSuperview()
                    make.bottom.equalTo(-2)
                    make.height.equalTo(MallDiamondsCollectionCell.height)
                }
                pageControl.snp.removeConstraints()
                pageControl.isHidden = true
            } else {
                pagerView.snp.remakeConstraints { make in
                    make.left.top.right.equalToSuperview()
                    make.height.equalTo(MallDiamondsCollectionCell.height)
                }
                pageControl.snp.remakeConstraints { make in
                    make.top.equalTo(pagerView.snp.bottom).offset(-4)
                    make.height.equalTo(6)
                    make.left.right.equalToSuperview()
                    make.bottom.equalTo(-12)
                }
                pageControl.isHidden = false
            }
            self.pagerView.reloadData()
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubviews([pagerView, pageControl])
        pagerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(MallDiamondsCollectionCell.height)
        }
        pageControl.snp.makeConstraints { make in
            make.top.equalTo(pagerView.snp.bottom).offset(-4)
            make.height.equalTo(6)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-12)
        }
    }
    
    // MARK: - lazy
    
    private lazy var pagerView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.scrollDirection = .horizontal
        pagerView.register(MallDiamondsCollectionCell.self, forCellWithReuseIdentifier: "MallDiamondsCollectionCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        return pagerView
    }()
    
    lazy var pageControl = FSPageControl().then { control in
        control.hidesForSinglePage = true
        control.contentHorizontalAlignment = .center
        control.currentPage = 0
        control.numberOfPages = 0
        control.itemSpacing = 8
        control.interitemSpacing = 6
        control.setFillColor(UIColor.adapterColor("#046626", 0.15), for: .normal)
        control.setFillColor(.x046626, for: .selected)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6, height: 6),
                                     cornerRadius: 3),
                        for: .normal)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6, height: 6),
                                     cornerRadius: 3),
                        for: .selected)
    }
}

extension MallDiamondsCell: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return sectionArray.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "MallDiamondsCollectionCell", at: index) as! MallDiamondsCollectionCell
        cell.diamonds = sectionArray[index]
        cell.selectItmeBlock = { [weak self] model in
            self?.selectItmeBlock?(model)
        }
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if pageControl.currentPage != pagerView.currentIndex {
            pageControl.currentPage = pagerView.currentIndex
        }
    }
}

class MallDiamondsCollectionCell: FSPagerViewCell {
    static let height: CGFloat = MallDiamondItemCell.cellSize.height + 32
    var selectItmeBlock: ((MallDiamond) -> Void)?
    
    var diamonds = [MallDiamond]() {
        didSet {
            collectionView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        contentView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.bottom.equalTo(-16)
            make.top.equalTo(16)
            make.left.right.equalToSuperview()
            make.height.equalTo(MallDiamondItemCell.cellSize.height)
        }
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.itemSize = MallDiamondItemCell.cellSize
        layout.sectionInset = UIEdgeInsets(top: 0, left: ceil(24.fit), bottom: 0, right: ceil(24.fit))
        layout.minimumLineSpacing = 36
        layout.minimumInteritemSpacing = 36
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = true
        collectionView.register(cellWithClass: MallDiamondItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        return collectionView
    }()
}

extension MallDiamondsCollectionCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return diamonds.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallDiamondItemCell.self, for: indexPath)
        let diamond = diamonds[indexPath.item]
        cell.icon.si.loadImagePath(path: diamond.imgUrl)
        cell.titleLabel.text = diamond.name
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectItmeBlock?(diamonds[indexPath.item])
    }
}

internal class MallDiamondItemCell: UICollectionViewCell {
    static let cellWidth: CGFloat = ceil((QWidthScreen - 2 * 24.fit - 4 * 36) / CGFloat(MallDiamondsCell.pagetSize))
    static let cellSize: CGSize = CGSize(width: MallDiamondItemCell.cellWidth, height: MallDiamondItemCell.cellWidth + ceil(6.fit) + ceil(14.fit))
    
    let icon = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.cornerRadius = 4.fit
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(13.fit)
        label.textColor = .black
        label.textAlignment = .center
        label.text = "今日荐书"
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubviews([icon, titleLabel])
        icon.snp.makeConstraints { make in
            make.height.equalTo(icon.snp.width)
            make.top.width.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.icon.snp.bottom).offset(ceil(6.fit))
            make.height.equalTo(ceil(14.fit))
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
