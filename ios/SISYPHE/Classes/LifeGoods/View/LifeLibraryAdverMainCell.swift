//
//  LifeLibraryAdverMainCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import class SiSYPHEUIKit.FSPagerView


/// 广告
class LifeLibraryAdverMainCell: UITableViewCell {
    
    static let leftWidth:CGFloat = (QWidthScreen - 2*kMargin - 4.5)/2
    static let leftHeight:CGFloat = LifeLibraryAdverMainCell.leftWidth * (220/170)
    static let bottomHieght:CGFloat = 108.fit
        
    var selectBanerItmeBlock:((LifeLibraryAdverModel) -> Void)?

    var selectGoodsBlock:((GoodsResultModel) -> Void)?

    var rankBlock:(() -> Void)?

    var bannerAModel:[LifeLibraryAdverModel] = [LifeLibraryAdverModel](){
        didSet {
            if oldValue != bannerAModel {
                self.pagerControl.numberOfPages = bannerAModel.count
                self.leftView.reloadData()
            }
        }
    }
    
    var bannerBModel:[LifeLibraryAdverModel] = [LifeLibraryAdverModel](){
        didSet {
            if oldValue != bannerBModel {
                self.rightTopView.isInfinite = bannerBModel.count > 1 ? true : false
                self.rightTopView.reloadData()
            }
        }
    }
    
    var adverModel:[LifeLibraryAdverModel] = [LifeLibraryAdverModel](){
        didSet {
            if oldValue != adverModel {
                if adverModel.count > 0 {
                    self.bottomView.snp.updateConstraints { make in
                        make.top.equalTo(leftView.snp.bottom).offset(4)
                        make.height.equalTo(LifeLibraryAdverMainCell.bottomHieght)
                    }
                    self.contentView.layoutSubviews()
                    UIView.performWithoutAnimation {
                        if let tableView = self.si.getTableView() {
                            tableView.performBatchUpdates {
                            }
                        }
                    }
                } else {
                    self.bottomView.snp.updateConstraints { make in
                        make.top.equalTo(leftView.snp.bottom)
                        make.height.equalTo(0)
                    }
                    self.contentView.layoutSubviews()
                    UIView.performWithoutAnimation {
                        if let tableView = self.si.getTableView() {
                            tableView.performBatchUpdates {
                            }
                        }
                    }
                }
                setUpBottomView()
            }
        }
    }
    
    var rankGoodsModel:[GoodsResultModel] = [GoodsResultModel](){
        didSet {
            if oldValue != rankGoodsModel {
                if rankGoodsModel.count == 0 {
                    self.rightBottomView.bottomView.removeSubviews()
                    return
                }
                self.rightBottomView.setUpBottomView(columns: rankGoodsModel.count)
                for (index, imageView) in self.rightBottomView.topRightBottomImageViewArray.enumerated(){
                    imageView.si.loadImagePath(path: rankGoodsModel[index].appImgUrl)
//                    imageView.rx.tap().subscribe(onNext: {[weak self] in
//                        guard let self = self else { return }
//                        //商品
//                        self.selectGoodsBlock?(self.rankGoodsModel[index])
//                    }).disposed(by: self.rx.disposeBag)
                }
            }
        }
    }
    
    var rankImageModel:String = "" {
        didSet {
            if oldValue != rankImageModel {
                self.rightBottomView.bgImageView.si.loadImagePath(path: rankImageModel)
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
        self.contentView.addSubview(leftView)
        self.contentView.addSubview(pagerControl)
        self.contentView.addSubview(rightTopView)
        self.contentView.addSubview(rightBottomView)
        self.contentView.addSubview(bottomView)

        leftView.snp.makeConstraints { make in
            make.width.equalTo(LifeLibraryAdverMainCell.leftWidth)
            make.height.equalTo(LifeLibraryAdverMainCell.leftHeight)
            make.top.equalToSuperview().offset(9)
            make.left.equalTo(kMargin)
        }
        
        pagerControl.snp.makeConstraints { make in
            make.left.right.equalTo(leftView)
            make.bottom.equalTo(leftView.snp.bottom).offset(-16)
        }
        
        rightTopView.snp.makeConstraints { make in
            make.top.equalTo(leftView)
            make.left.equalTo(leftView.snp.right).offset(4.5)
            make.right.equalTo(-kMargin)
        }
        
        rightBottomView.snp.makeConstraints { make in
            make.top.equalTo(rightTopView.snp.bottom).offset(4)
            make.left.right.equalTo(rightTopView)
            make.height.equalTo(rightTopView.snp.height)
            make.bottom.equalTo(leftView.snp.bottom)
        }
        
        bottomView.snp.makeConstraints { make in
            make.top.equalTo(leftView.snp.bottom)
            make.height.equalTo(0)
            make.left.equalTo(leftView.snp.left)
            make.right.equalTo(rightTopView.snp.right)
            make.bottom.equalToSuperview()
        }
    }
    
    private func setUpBottomView(){
        
        self.bottomView.removeSubviews()
        
        imageViewArray.removeAll()
        let bgView = self.bottomView
        bgView.backgroundColor = .white
        
        if adverModel.count == 0 {
            return
        }
        
        var lastView:UIView?
        let columns = adverModel.count
        for index in 0 ..< columns {
            let view = UIImageView(frame: .zero)
            view.contentMode = .scaleAspectFill
            view.si.viewRadius(6)
            view.backgroundColor = .white
            bgView.addSubview(view)
            view.snp.makeConstraints { make in
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right).offset(4)
                    make.width.equalTo(lastView.snp.width)
                } else {
                    make.left.equalTo(0)
                }
                if index == columns - 1 {
                    make.right.equalToSuperview()
                }
                make.top.bottom.equalToSuperview()
                make.height.equalTo(LifeLibraryAdverMainCell.bottomHieght)
            }
            view.si.loadImagePath(path: adverModel[index].imageUrl)
            view.rx.tap().subscribe(onNext: {[weak self] in
                guard let self = self else { return }
                self.selectBanerItmeBlock?(self.adverModel[index])
            }).disposed(by: self.rx.disposeBag)
            lastView = view
            imageViewArray.append(view)
        }
    }
    
    // MARK: - lazy

    private lazy var imageViewArray:[UIImageView] = {
        return [UIImageView]()
    }()
    
    private lazy var leftView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.isInfinite = !pagerView.isInfinite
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
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 5, height: 5), cornerRadius: 2.5), for: .normal)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 5, height: 5), cornerRadius: 2.5), for: .selected)
        return pageControl

    }()
    
    private lazy var rightTopView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.si.viewRadius(6)
        pagerView.automaticSlidingInterval = 5
        pagerView.scrollDirection = .horizontal
        pagerView.register(FSPagerViewCell.self, forCellWithReuseIdentifier: "FSPagerViewCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.transformer = CustomTransFormer(type: .cubic)
        let transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
        pagerView.itemSize = pagerView.frame.size.applying(transform)
        pagerView.decelerationDistance = 1
        return pagerView
    }()
    
    private lazy var rightBottomView = LifeLibraryAdverRightView().then { view in
        view.si.viewRadius(6)
        view.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            //榜单
            self.rankBlock?()
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var bottomView = UIView().then { view in
        view.si.viewRadius(6)
    }
}

extension LifeLibraryAdverMainCell: FSPagerViewDelegate, FSPagerViewDataSource {
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        if pagerView == self.leftView {
            return self.bannerAModel.count
        }
        return self.bannerBModel.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "FSPagerViewCell", at: index)
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        cell.imageView?.contentMode = .scaleAspectFill
        cell.isSelected = false
        if pagerView == self.leftView {
            cell.imageView?.si.loadImagePath(path: self.bannerAModel[index].imgUrl)
        } else {
            cell.imageView?.si.loadImagePath(path: self.bannerBModel[index].imgUrl)
        }
        return cell
    }

    func pagerView(_ pagerView: FSPagerView, willDisplay cell: FSPagerViewCell, forItemAt index: Int) {
        if pagerView == self.leftView {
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
        if pagerView == self.leftView {
            self.selectBanerItmeBlock?(self.bannerAModel[index])
        } else {
            self.selectBanerItmeBlock?(self.bannerBModel[index])
        }
        if let cell = pagerView.cellForItem(at: index) {
            cell.isSelected = false
        }
    }
}

class LifeLibraryAdverRightView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.addSubview(bgImageView)
        self.addSubview(bottomView)
        
        bgImageView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(32)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setUpBottomView(columns:Int){
        topRightBottomImageViewArray.removeAll()
        self.bottomView.removeSubviews()
        
        let bgView = self.bottomView
        
        if columns == 0 {
            return
        }
        
        let count = min(columns, 3)
        
        for _ in 0 ..< count {
            let view = UIImageView(frame: .zero)
            view.clipsToBounds = true
            view.contentMode = .scaleAspectFill
            view.backgroundColor = .white
            bgView.addSubview(view)
            topRightBottomImageViewArray.append(view)
        }
        
        if count == 1 {
            self.topRightBottomImageViewArray[0].snp.makeConstraints { make in
                make.center.equalToSuperview()
                make.width.height.equalTo(bgView.snp.height).offset(-kMargin*2)
            }
        } else if count == 2 {
            self.topRightBottomImageViewArray[1].snp.makeConstraints { make in
                make.centerY.equalToSuperview()
                make.right.equalToSuperview().offset(-kMargin)
                make.height.equalTo(topRightBottomImageViewArray[1].snp.width)
            }
            self.topRightBottomImageViewArray[0].snp.makeConstraints { make in
                make.left.equalTo(kMargin)
                make.right.equalTo(self.topRightBottomImageViewArray[1].snp.left).offset(-23)
                make.height.centerY.equalTo(self.topRightBottomImageViewArray[1])
                make.width.equalTo(topRightBottomImageViewArray[1].snp.width)
            }
        } else {
            self.topRightBottomImageViewArray[1].snp.makeConstraints { make in
                make.center.equalToSuperview()
                make.height.equalTo(topRightBottomImageViewArray[1].snp.width)
            }
            self.topRightBottomImageViewArray[0].snp.makeConstraints { make in
                make.left.equalTo(kMargin)
                make.right.equalTo(self.topRightBottomImageViewArray[1].snp.left).offset(-10)
                make.height.centerY.equalTo(self.topRightBottomImageViewArray[1])
                make.width.equalTo(topRightBottomImageViewArray[1].snp.width)
            }
            self.topRightBottomImageViewArray[2].snp.makeConstraints { make in
                make.right.equalTo(-kMargin)
                make.left.equalTo(self.topRightBottomImageViewArray[1].snp.right).offset(10)
                make.height.centerY.equalTo(self.topRightBottomImageViewArray[1])
                make.width.equalTo(topRightBottomImageViewArray[1].snp.width)
            }
        }
        
    }
    
    // MARK: - lazy

    lazy var topRightBottomImageViewArray:[UIImageView] = {
        return [UIImageView]()
    }()
    
    lazy var bgImageView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = false
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
}
    
