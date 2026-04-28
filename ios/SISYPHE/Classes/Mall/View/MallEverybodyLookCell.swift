//
//  MallEverybodyLookCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 大家都在看
class MallEverybodyLookCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 20.0 + MallSectionTitleHeight + 10 + ceil(40.fit) + MallEverybodyContainerView.height + 5
    }
    
    var containersView: [MallEverybodyContainerView] = [MallEverybodyContainerView]()
    var titlesArray: [String] = [String]()
    var selectedItemClosure: ((HotSearchWordsListModel, String, Int) -> Void)?
    var selectTitle: String?
    var dataArray: [MallHotSearchModel] = [MallHotSearchModel]() {
        didSet {
            if oldValue == dataArray {
                return
            }
            titleLabel.isHidden = dataArray.count == 0 ? true : false
            containersView.removeAll()
            titlesArray.removeAll()
            dataArray.forEach { model in
                let containerView = MallEverybodyContainerView()
                containerView.dataArray = model.hotSearchWordsList
                containersView.append(containerView)
                titlesArray.append(model.hotSearchWordsCategoryName)
            }
            self.dataSource.titles = titlesArray
            selectTitle = titlesArray.first
            self.segmentedView.reloadData()
            self.listContainerView.reloadData()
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
        contentView.addSubviews([titleLabel, bgView])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(20)
            make.height.equalTo(MallSectionTitleHeight)
        }
        
        bgView.snp.makeConstraints { make in
            make.left.equalTo(MallEdgeSpacing)
            make.right.equalTo(-MallEdgeSpacing)
            make.top.equalTo(titleLabel.snp.bottom).offset(10)
            make.bottom.equalTo(0)
        }
        
        bgView.addSubviews([segmentedView, listContainerView])
        
        segmentedView.snp.makeConstraints { maker in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(ceil(40.fit))
        }
        
        listContainerView.snp.makeConstraints { maker in
            maker.leading.equalTo(5)
            maker.right.equalTo(-5)
            maker.bottom.equalTo(-5)
            maker.top.equalTo(self.segmentedView.snp.bottom)
            maker.height.equalTo(MallEverybodyContainerView.height)
        }
        listContainerView.backgroundColor = .white
        listContainerView.layer.shadowRadius = 4
        listContainerView.layer.shadowOffset = CGSize(width: 0, height: 2)
        listContainerView.layer.shadowColor = UIColor(red: 0.87, green: 0.87, blue: 0.87, alpha: 0.50).cgColor
        listContainerView.si.viewRadius(4)
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "大家都在看"
        return label
    }()
    
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#0A9239")
        view.si.viewRadius(4)
        let bglayer = CAGradientLayer()
        bglayer.frame = CGRect(x: 0, y: 0, width: MallEverybodyContainerView.width, height: MallEverybodyContainerView.height + 40.fit)
        bglayer.colors = [UIColor(red: 0.04, green: 0.57, blue: 0.22, alpha: 1.00).cgColor, UIColor(red: 0.04, green: 0.47, blue: 0.18, alpha: 1.00).cgColor]
        bglayer.locations = [0, 1]
        bglayer.startPoint = CGPoint(x: 0.50, y: -0.05)
        bglayer.endPoint = CGPoint(x: 0.50, y: 0.77)
        view.layer.addSublayer(bglayer)
        return view
    }()
    
    lazy var segmentedView = JXSegmentedView().then { view in
        view.backgroundColor = .clear
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 8
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = .clear
        view.contentEdgeInsetLeft = 17
        view.contentEdgeInsetRight = 17
        view.indicators = [indicator]
        view.dataSource = self.dataSource
        view.delegate = self
        view.listContainer = self.listContainerView
    }
    
    lazy var dataSource: MallEverybodyLookTitleDataSource = {
        let dataSource = MallEverybodyLookTitleDataSource()
        dataSource.titleNormalFont = .xRegular(13.fit)
        dataSource.titleSelectedFont = .xMedium(13.fit)
        dataSource.titleNormalColor = .white.withAlphaComponent(0.85)
        dataSource.titleSelectedColor = .white
        dataSource.itemWidthIncrement = 0
        dataSource.itemSpacing = 24
        dataSource.isItemSpacingAverageEnabled = false
        return dataSource
    }()
    
    private lazy var topLineView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
    
    lazy var listContainerView = JXSegmentedListContainerView(dataSource: self)
}

extension MallEverybodyLookCell: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        selectTitle = titlesArray[index]
    }
}

extension MallEverybodyLookCell: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return containersView.count
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
    -> JXSegmentedListContainerViewListDelegate {
        let view = containersView[index]
        view.selectedItemClosure = { [weak self] model, index in
            self?.selectedItemClosure?(model, self?.selectTitle ?? "", index)
        }
        return view
    }
}

class MallEverybodyContainerView: UIView {
    static let width: CGFloat = QWidthScreen - 2 * MallEdgeSpacing - 10
    static let height: CGFloat = MallEverybodyLookItmeCell.cellSize.height * 4.0 + 9
    var selectedItemClosure: ((HotSearchWordsListModel, Int) -> Void)?
    
    var dataArray: [HotSearchWordsListModel] = [HotSearchWordsListModel]() {
        didSet {
            if oldValue == dataArray {
                return
            }
            self.collectionView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        backgroundColor = .clear
        addSubviews([collectionView, leftLineView, rightLineView])
        collectionView.snp.updateConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 5))
        }
        
        leftLineView.snp.updateConstraints { maker in
            maker.left.equalTo(MallEverybodyContainerView.width / 3)
            maker.width.equalTo(0.5)
            maker.top.equalTo(8)
            maker.bottom.equalTo(-8)
        }
        
        rightLineView.snp.updateConstraints { maker in
            maker.right.equalTo(-MallEverybodyContainerView.width / 3)
            maker.width.equalTo(0.5)
            maker.top.equalTo(8)
            maker.bottom.equalTo(-8)
        }
    }
    
    lazy var leftLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D0DED5")
        return view
    }()
    
    lazy var rightLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D0DED5")
        return view
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .vertical
        layout.itemSize = MallEverybodyLookItmeCell.cellSize
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets(top: 7, left: 0, bottom: 7, right: 0)
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.alwaysBounceHorizontal = true
        collectionView.isScrollEnabled = false
        collectionView.register(cellWithClass: MallEverybodyLookItmeCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.backgroundColor = .clear
        return collectionView
    }()
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension MallEverybodyContainerView: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataArray.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallEverybodyLookItmeCell.self, for: indexPath)
        cell.titleLabel.text = dataArray[indexPath.row].hotSearchWordsName
        cell.hotImageView.isHidden = !dataArray[indexPath.row].hasRed
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectedItemClosure?(dataArray[indexPath.row], indexPath.row)
    }
}

class MallEverybodyLookItmeCell: UICollectionViewCell {
    static let cellSize: CGSize = CGSize(width: (MallEverybodyContainerView.width - 10) / 3, height: 16.fit + 18)
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.backgroundColor = .clear
        backgroundColor = .clear
        contentView.addSubviews([titleLabel, hotImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.lessThanOrEqualToSuperview().offset(-24.fit - 4)
        }
        
        hotImageView.snp.makeConstraints { make in
            make.bottom.equalTo(titleLabel.snp.top).offset(3)
            make.left.equalTo(titleLabel.snp.right).offset(-24.fit / 2)
            make.size.equalTo(CGSize(width: 24.fit, height: 13.fit))
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(13.fit)
        label.textColor = .x333333
        label.textAlignment = .center
        label.text = "茅盾文学奖"
    }
    
    lazy var hotImageView = UIImageView().then { view in
        view.image = UIImage(named: "mall_hot")
    }
}
