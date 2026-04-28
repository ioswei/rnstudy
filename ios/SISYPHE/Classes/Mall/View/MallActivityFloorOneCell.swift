//
//  MallActivityFloorOneCell.swift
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

/// 活动楼层模版一
class MallActivityFloorOneCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 15 + ceil(16.fit) + MallActivityFloorOneItmeCell.cellSize.height + 15 + 10
    }

    fileprivate static let pagetSize = 3
    var selectItmeBlock: ((StyleListModel) -> Void)?

    private var sectionArray: [[StyleListModel]] = [[StyleListModel]]()
    var dataModel: MallActivityFloorModel = MallActivityFloorModel() {
        didSet {
            // 楼层背景样式(1-背景图、2-自定义色值)
            if dataModel.templateOneStyleExt.floorBackgroundStyle == 1 {
                self.bgImageView.si.loadImagePath(path: dataModel.templateOneStyleExt.floorBackgroundUrl)
                self.bgImageView.backgroundColor = .clear
            } else {
                self.bgImageView.image = nil
                self.bgImageView.backgroundColor = .adapterColor(dataModel.templateOneStyleExt.floorBackgroundColor)
            }
            self.titleLabel.text = dataModel.templateOneStyleExt.floorTitle
            self.titleLabel.textColor = .adapterColor(dataModel.templateOneStyleExt.floorTitleFrontColor)

            self.sectionArray.removeAll()
            if dataModel.styleList.count > 0 {
                var count = 0
                var dataArray = [StyleListModel]()
                dataModel.styleList.forEach { model in
                    dataArray.append(model)
                    count = 1 + count
                    if dataArray.count == MallActivityFloorOneCell.pagetSize || count == dataModel.styleList.count {
                        self.sectionArray.append(dataArray)
                        dataArray.removeAll()
                    }
                }
            }
            self.pagerControl.isHidden = self.sectionArray.count > 1 ? false : true
            self.pagerControl.numberOfPages = self.sectionArray.count
            self.pagerView.reloadData()
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(bgImageView)

        contentView.addSubview(titleLabel)
        contentView.addSubview(pagerControl)
        contentView.addSubview(pagerView)

        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(bgImageView.snp.left).offset(12)
            make.top.equalTo(15)
            make.height.equalTo(ceil(16.fit))
            make.right.equalTo(bgImageView.snp.right).offset(-12)
        }

        pagerView.snp.makeConstraints { make in
            make.left.equalTo(MallEdgeSpacing)
            make.right.equalTo(-MallEdgeSpacing)
            make.top.equalTo(titleLabel.snp.bottom).offset(15)
            make.bottom.equalTo(-10)
            make.height.equalTo(MallActivityFloorOneItmeCell.cellSize.height)
        }

        pagerControl.snp.makeConstraints { make in
            make.left.equalTo(MallEdgeSpacing + 16)
            make.right.equalTo(-MallEdgeSpacing - 16)
            make.bottom.equalTo(pagerView.snp.top).offset(-6)
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        bgImageView.frame = CGRect(x: MallEdgeSpacing, y: 0, width: QWidthScreen - MallEdgeSpacing * 2, height: contentView.height - 5)
    }

    lazy var bgImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.si.viewRadius(4)
        return view
    }()

    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(16.fit)
        label.textColor = .white
        label.text = "双十一大促·海量商品尽享优惠10"
        return label
    }()

    private lazy var pagerView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.scrollDirection = .horizontal
        pagerView.register(MallActivityFloorOneGoodsCell.self, forCellWithReuseIdentifier: "MallActivityFloorOneGoodsCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.backgroundColor = .clear
        pagerView.itemSize = CGSize(width: QWidthScreen - 2 * MallEdgeSpacing, height: MallActivityFloorOneItmeCell.cellSize.height)
        return pagerView
    }()

    private lazy var pagerControl: FSPageControl = {
        let pageControl = FSPageControl(frame: .zero)
        // 设置下标位置
        pageControl.contentHorizontalAlignment = .right
        // 设置下标指示器颜色（选中状态和普通状态）
        pageControl.setFillColor(UIColor.white, for: .selected)
        pageControl.setFillColor(UIColor.adapterColor("#D1D1D1", 0.6), for: .normal)
        // 绘制下标指示器的形状 (roundedRect绘制绘制圆角或者圆形)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 13, height: 2), cornerRadius: 1.0), for: .normal)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 13, height: 2), cornerRadius: 1.0), for: .selected)
        pageControl.interitemSpacing = 13.0 / 2.0
        return pageControl
    }()
}

extension MallActivityFloorOneCell: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return sectionArray.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "MallActivityFloorOneGoodsCell", at: index) as! MallActivityFloorOneGoodsCell
        cell.banners = sectionArray[index]
        cell.selectItmeBlock = { [weak self] model in
            self?.selectItmeBlock?(model)
        }
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        return cell
    }

    func pagerView(_ pagerView: FSPagerView, willDisplay cell: FSPagerViewCell, forItemAt index: Int) {
        if sectionArray.count > 1 {
            pagerControl.currentPage = index
        }
    }

    func pagerView(_ pagerView: FSPagerView, didHighlightItemAt index: Int) {
    }

    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
    }

    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if pagerControl.currentPage != pagerView.currentIndex {
            pagerControl.currentPage = pagerView.currentIndex
        }
    }
}

// MARK: - 组

class MallActivityFloorOneGoodsCell: FSPagerViewCell {
    var selectItmeBlock: ((StyleListModel) -> Void)?

    var banners = [StyleListModel]() {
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
        contentView.backgroundColor = .clear
        backgroundColor = .clear
        contentView.layer.shadowColor = UIColor.clear.cgColor
        contentView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.top.bottom.equalTo(0)
            make.left.equalTo(0)
            make.right.equalTo(0)
            make.height.equalTo(MallActivityFloorOneItmeCell.cellSize.height)
        }
    }

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.itemSize = MallActivityFloorOneItmeCell.cellSize
        layout.minimumLineSpacing = 5
        layout.minimumInteritemSpacing = 5
        layout.sectionInset = UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 5)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = true
        collectionView.register(cellWithClass: MallActivityFloorOneItmeCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        collectionView.backgroundColor = .clear
        return collectionView
    }()
}

extension MallActivityFloorOneGoodsCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return banners.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallActivityFloorOneItmeCell.self, for: indexPath)
        DispatchQueue.main.async { [weak self] in
            guard let self = self else { return }
            cell.bgImageView.si.loadImagePath(path: self.banners[indexPath.row].bannerUrl)
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectItmeBlock?(banners[indexPath.row])
    }
}

// MARK: - 单个商品图

class MallActivityFloorOneItmeCell: UICollectionViewCell {
    static let cellSize: CGSize = CGSize(width: (QWidthScreen - 2 * MallEdgeSpacing - 4 * 5) / 3.0, height: (QWidthScreen - 2 * MallEdgeSpacing - 4 * 5) / 3.0)

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var bgImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.cornerRadius = 4
    }
}
