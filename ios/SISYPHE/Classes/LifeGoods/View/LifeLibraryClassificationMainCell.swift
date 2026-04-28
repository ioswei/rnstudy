//
//  LifeLibraryClassificationMainCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEUIKit.FSPagerView
import UIKit

/// 分类
class LifeLibraryClassificationMainCell: UITableViewCell {

    private var pageCount: Int = 0

    fileprivate static let pagetSize = 10

    private var sectionArray:[[LifeLibraryClassificationModel]] = [[LifeLibraryClassificationModel]]()

    var selectItmeBlock:((LifeLibraryClassificationModel) -> Void)?
    
    var array:[LifeLibraryClassificationModel] = [LifeLibraryClassificationModel]() {
        didSet {
            if oldValue == array {
                return
            }
            self.pageCount =  array.count % LifeLibraryClassificationMainCell.pagetSize == 0 ? Int(array.count/LifeLibraryClassificationMainCell.pagetSize) : Int(array.count/LifeLibraryClassificationMainCell.pagetSize) + 1
            if array.count == 0 {
                self.sectionArray.removeAll()
            } else {
                var count = 0
                var dataArray = [LifeLibraryClassificationModel]()
                array.forEach { model in
                    dataArray.append(model)
                    count = 1 + count
                    if dataArray.count == LifeLibraryClassificationMainCell.pagetSize || count == array.count {
                        self.sectionArray.append(dataArray)
                        dataArray.removeAll()
                    }
                }
            }
            self.pagerControl.numberOfPages = self.pageCount
            self.pagerView.reloadData()
            self.pagerControl.isHidden = self.pageCount > 1 ? false : true
            self.pagerControl.snp.updateConstraints { make in
                make.left.right.equalToSuperview()
                if self.pageCount > 1 {
                    make.top.equalTo(pagerView.snp.bottom).offset(10)
                    make.bottom.equalToSuperview().offset(-10)
                } else {
                    make.top.equalTo(pagerView.snp.bottom).offset(0)
                    make.bottom.equalToSuperview().offset(-14)
                }
            }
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
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        clipsToBounds = true
        self.backgroundColor = .white
        self.contentView.addSubview(pagerView)
        self.contentView.addSubview(pagerControl)

        pagerView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(LifeLibraryClassificationCell.cellSize.height)
        }

        pagerControl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(pagerView.snp.bottom).offset(10)
            make.bottom.equalToSuperview().offset(-10)
        }
    }
    
    // MARK: - lazy

    private lazy var pagerView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.scrollDirection = .horizontal
        pagerView.register(LifeLibraryClassificationCell.self, forCellWithReuseIdentifier: "LifeLibraryClassificationCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        return pagerView
    }()


    private lazy var pagerControl: FSPageControl = {
        let pageControl = FSPageControl(frame: .zero)
        // 设置下标的个数
        pageControl.numberOfPages = self.pageCount
        // 设置下标位置
        pageControl.contentHorizontalAlignment = .center
        // 设置下标指示器边框颜色（选中状态和普通状态）
        pageControl.setStrokeColor(.adapterColor("#046626"), for: .selected)
        pageControl.setStrokeColor( UIColor.x7A7A7A.withAlphaComponent(0.15), for: .normal)
        // 设置下标指示器颜色（选中状态和普通状态）
        pageControl.setFillColor(.adapterColor("#046626"), for: .selected)
        pageControl.setFillColor(.x7A7A7A.withAlphaComponent(0.15), for: .normal)
        // 设置下标指示器图片（选中状态和普通状态）
        // pageControl.setImage(UIImage.init(named: "1"), for: .normal)
        // pageControl.setImage(UIImage.init(named: "2"), for: .selected)
        // 绘制下标指示器的形状 (roundedRect绘制绘制圆角或者圆形)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6, height: 6), cornerRadius: 4.0), for: .normal)
        pageControl.setPath(UIBezierPath(ovalIn: CGRect(x: 0, y: 0, width: 8, height: 8)), for: .selected)
        return pageControl

    }()
}

extension LifeLibraryClassificationMainCell: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.sectionArray.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "LifeLibraryClassificationCell", at: index) as! LifeLibraryClassificationCell
        cell.array = self.sectionArray[index]
        cell.currentPage = index
        cell.selectItmeBlock = {[weak self] (model) in
            self?.selectItmeBlock?(model)
        }
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        return cell
    }

    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        let currentIndex = pagerView.currentIndex
        if self.pagerControl.currentPage != currentIndex {
            self.pagerControl.currentPage = currentIndex
        }
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
    }
}

class LifeLibraryClassificationCell: FSPagerViewCell {
    
    var selectItmeBlock:((LifeLibraryClassificationModel) -> Void)?

    var currentPage: Int = 0

    var array:[LifeLibraryClassificationModel] = [LifeLibraryClassificationModel]() {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    static let cellSize: CGSize = CGSize(width: QWidthScreen, height: LifeLibraryClassificationSubCell.cellSize.height*2)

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
            make.left.right.top.equalToSuperview()
            make.height.equalTo(LifeLibraryClassificationSubCell.cellSize.height * 2)
        }
    }

    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.sectionInset = UIEdgeInsets(top: 0, left: kMargin, bottom: 0, right: kMargin)
        layout.minimumInteritemSpacing = 15
        layout.minimumLineSpacing = 0
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.register(cellWithClass: LifeLibraryClassificationSubCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
//        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        collectionView.isScrollEnabled = false
        return collectionView
    }()
}

extension LifeLibraryClassificationCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return array.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: LifeLibraryClassificationSubCell.self, for: indexPath)
        cell.data = array [indexPath.row]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return LifeLibraryClassificationSubCell.cellSize
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectItmeBlock?(self.array[indexPath.row])
    }
}
