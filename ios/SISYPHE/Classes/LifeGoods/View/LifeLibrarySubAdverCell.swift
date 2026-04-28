//
//  LifeLibrarySubAdverCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import UIKit
import class SiSYPHEUIKit.FSPagerView
import let SiSYPHEBase.kMargin

class LifeLibrarySubAdverCell: UICollectionViewCell {
    
    static let height:CGFloat = (211.0/168.0)*LifeLibrarySubCell.cellWidth
    
    var selectBanerItmeBlock:((LifeLibraryAdverModel) -> Void)?

    var bannerModel:[LifeLibraryAdverModel] = [LifeLibraryAdverModel](){
        didSet {
            self.advertView.automaticSlidingInterval = bannerModel.count == 0 ? 0.0 : 5.0
            self.pagerControl.isHidden = bannerModel.count > 1 ? false : true
            //优化滑动不流畅问题
            if self.queue.operationCount >= 1 {
                self.queue.cancelAllOperations()
            }
            let operation = BlockOperation {[weak self] in
                guard let self = self else { return }
                self.loadData()
            }
            self.queue.addOperation(operation)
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

    private func loadData() {
        DispatchQueue.main.async {[weak self] in
            guard let self = self else { return }
            if self.bannerModel.count > 1 {
                self.pagerControl.numberOfPages = self.bannerModel.count
            }
            self.advertView.reloadData()
        }
    }
    
    private func layoutUI() {
        self.si.addShadowRoundCorner(ofColor: .adapterColor("#000000", 0.2), radius: 8, corner: 8, offset: CGSize(width: 0, height: 4), opacity: 1.0)

        self.contentView.addSubview(self.advertView)
        self.contentView.addSubview(self.pagerControl)
        
        self.advertView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        self.pagerControl.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.bottom.equalTo(-kMargin)
        }
    }
    
    // MARK: - Lazy

    private var queue = OperationQueue().then { queue in
        //设置最大并行操作为1
        queue.maxConcurrentOperationCount = 1
    }
    
    private lazy var advertView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.si.viewRadius(6)
        pagerView.automaticSlidingInterval = 5
        pagerView.scrollDirection = .horizontal
        pagerView.register(FSPagerViewCell.self, forCellWithReuseIdentifier: "FSPagerViewCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        return pagerView
    }()
    
    private lazy var pagerControl: FSPageControl = {
        let pageControl = FSPageControl(frame: .zero)
        // 设置下标的个数
        // 设置下标位置
        pageControl.contentHorizontalAlignment = .center
        // 设置下标指示器边框颜色（选中状态和普通状态）
        pageControl.setStrokeColor( UIColor.white, for: .selected)
        pageControl.setStrokeColor( UIColor.white.withAlphaComponent(0.5), for: .normal)
        // 设置下标指示器颜色（选中状态和普通状态）
        pageControl.setFillColor( UIColor.white, for: .selected)
        pageControl.setFillColor( UIColor.white.withAlphaComponent(0.5), for: .normal)
        // 设置下标指示器图片（选中状态和普通状态）
        // pageControl.setImage(UIImage.init(named: "1"), for: .normal)
        // pageControl.setImage(UIImage.init(named: "2"), for: .selected)
        // 绘制下标指示器的形状 (roundedRect绘制绘制圆角或者圆形)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 8, height: 1), cornerRadius: 4.0), for: .normal)
        pageControl.setPath(UIBezierPath(ovalIn: CGRect(x: 0, y: 0, width: 8, height: 1)), for: .selected)
        return pageControl

    }()
    
}

extension LifeLibrarySubAdverCell: FSPagerViewDelegate, FSPagerViewDataSource {
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return bannerModel.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "FSPagerViewCell", at: index)
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        cell.isSelected = false
        cell.imageView?.contentMode = .scaleAspectFill
        cell.imageView?.si.loadImagePath(path: self.bannerModel[index].imgUrl, true)
        return cell
    }

    func pagerView(_ pagerView: FSPagerView, willDisplay cell: FSPagerViewCell, forItemAt index: Int) {
        if bannerModel.count > 1 {
            self.pagerControl.currentPage = index
        }
    }
    
    func pagerView(_ pagerView: FSPagerView, didHighlightItemAt index: Int) {
        if let cell = pagerView.cellForItem(at: index) {
            cell.isSelected = false
        }
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        pagerView.deselectItem(at: index, animated: false)
        self.selectBanerItmeBlock?(self.bannerModel[index])
        if let cell = pagerView.cellForItem(at: index) {
            cell.isSelected = false
        }
    }
}
