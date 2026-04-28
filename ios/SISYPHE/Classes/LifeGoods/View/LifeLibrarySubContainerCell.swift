//
//  LifeLibrarySubContainerCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit
import JXSegmentedView

class LifeLibrarySubContainerCell: UITableViewCell {
    
    var mianScrollCanScrollBlock:((Bool) -> Void)?
    var currentControllerBlock:((LifeLibrarySubVC) -> Void)?
    var currentIndexBlock:((Int) -> Void)?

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
        self.contentView.addSubview(self.listContainerView)
        self.contentView.addSubview(self.topView)

        self.topView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview()
            make.height.equalTo(LifeLibraryVC.segmentedHeight)
        }
        
        self.listContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.topView.snp.bottom)
            make.height.equalTo(LifeLibrarySubVC.contentHieght)
        }
    }
    
    func showData(data: [LifeLibraryMoreRecommendTabModel], currentController: LifeLibrarySubVC?, currentIndex: Int) {
        if self.currentController == currentController {
            return
        }
        self.data = data
        self.detailVCArray.removeAll()
        self.currentController = currentController
        if let currentController = currentController {
            self.detailVCArray.append(currentController)
        }
        self.topTitles.titles = data.map({ $0.tabName })
        if self.topView.selectedIndex != currentIndex {
            self.topView.defaultSelectedIndex = currentIndex
        }
        self.topView.reloadData()
        self.listContainerView.reloadData()
    }
    
    fileprivate func getVC(index: Int) -> LifeLibrarySubVC? {
        let array = self.detailVCArray.filter({
            ($0.tabValue == self.data[index].tabValue && $0.tabType == self.data[index].tabType)
        })
        if array.count > 0 {
            return array[0]
        }
        return nil
    }
    
    fileprivate func addVC(index: Int) -> LifeLibrarySubVC {
        let vc = LifeLibrarySubVC()
        vc.tabType = self.data[index].tabType
        vc.tabValue = self.data[index].tabValue
        self.detailVCArray.append(vc)
        return vc
    }
    
    private lazy var topView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kMargin
        view.contentEdgeInsetRight = kMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = UIColor.x046626
        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        view.listContainer = self.listContainerView
        
        return view
    }()
    
    private lazy var listContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self, type: .collectionView)
        return view
    }()
    
    private lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        // 顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = UIColor.x7A7A7A
        title.titleSelectedColor = UIColor.x046626
        title.titleNormalFont = .xRegular(14)
        title.titleSelectedFont = .xMedium(14)
        title.itemWidthIncrement = 0
        title.itemSpacing = 24
        return title
    }()
    
    var detailVCArray:[LifeLibrarySubVC] = [LifeLibrarySubVC]()
    
    private var _currentController: LifeLibrarySubVC?
    var currentController: LifeLibrarySubVC? {
        get {
            return _currentController
        }
        set {
            if newValue != _currentController {
                _currentController = newValue
                if let vc = newValue {
                    self.detailVCArray.append(vc)
                }
                return
            }
        }
    }
    
    private var data:[LifeLibraryMoreRecommendTabModel] = [LifeLibraryMoreRecommendTabModel]()
    
}

extension LifeLibrarySubContainerCell: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        guard let currentController = self.currentController else { return }
        let oldCurrentController = currentController
        if let vc = self.getVC(index: index) {//segmente滑动时，如果说切换到一半，也会调用此方法，未了避免滑动到一半时，但是又没有达到滑动条件，导致置顶
            if vc == self.currentController {
                return
            }
            self.currentController = vc
        } else {
            self.currentController = self.addVC(index: index)
        }
        self.mianScrollCanScrollBlock?(true)
        oldCurrentController.collectionView.contentOffset = CGPoint.zero
        oldCurrentController.collectionCanScroll = false
        self.currentControllerBlock?(self.currentController ?? LifeLibrarySubVC())
        self.currentIndexBlock?(index)        
    }
}

extension LifeLibrarySubContainerCell: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.data.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
    -> JXSegmentedListContainerViewListDelegate
    {
        if let vc = self.getVC(index: index) {
            return vc
        }
        
        return self.addVC(index: index)
    }

}
