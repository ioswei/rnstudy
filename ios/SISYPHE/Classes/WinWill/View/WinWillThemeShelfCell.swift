//
//  WinWillThemeShelfCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


class WinWillThemeShelfCell: UITableViewCell {
    
    static let height: CGFloat = 355.fit
    
    private var dataSource = [Int]()
    private let cycleCount = 20
    
    lazy var titleView = UIView().then { view in
        view.addSubview(self.roundCorner)
        self.roundCorner.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(20.fit)
        }
        view.addSubviews([self.titleLabel, self.moreButton])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16.fit)
            make.centerY.equalToSuperview()
        }
        self.moreButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16.fit)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 45, height: 20).fit)
        }
    }
    lazy var roundCorner = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0x050B1B)
        view.clipsToBounds = true
        let cover = UIView()
        cover.backgroundColor = .xF5F5F5
        cover.cornerRadius = 20.fit
        view.addSubview(cover)
        cover.snp.makeConstraints { make in
            make.leading.trailing.top.equalToSuperview()
            make.height.equalTo(40.fit)
        }
    }
    let titleLabel = UILabel().then { label in
        label.font = .xSemibold(16.fit)
        label.textColor = .black
        label.text = "主题名称"
    }
    lazy var moreButton = UIButton().then { button in
        button.cornerRadius = 10.fit
        button.borderWidth = 0.5
        button.borderColor = .xC8C8C8
        button.titleLabel?.font = .xRegular(12.fit)
        button.setTitleColor(.x333333, for: .normal)
        button.setTitle("更多", for: .normal)
        button.addTarget(self, action: #selector(moreButtonClicked), for: .touchUpInside)
    }
    
    lazy var bookCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.itemSize = CGSize(width: QWidthScreen - 32.fit, height: 170.fit)
        layout.minimumLineSpacing = 32.fit
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16.fit, bottom: 0, right: 16.fit)
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.clipsToBounds = false
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.bounces = false
        collectionView.isPagingEnabled = true
        collectionView.register(cellWithClass: ShelfBookInfoCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    lazy var coverView = WinWillThemeShelfCover().then { view in
        view.scrollClosure = { [weak self] contentOffset in
            let offsetX = contentOffset.x * (QWidthScreen / 85.fit)
            self?.bookCollectionView.contentOffset = CGPoint(x: offsetX, y: 0)
        }
        view.displayClousre = { [weak self] item in
            guard let self = self else { return }
            self.currentItem = item
            self.scrollClosure?(self, item)
            self.restoreToCenter()
        }
        view.selectionClosure = { [weak self] item in
            guard let self = self else { return }
            self.goodsClosure?(self, item)
        }
    }
    
    var goodsList = [GoodsResultModel]()
    
    var category: Category? {
        didSet {
            self.titleLabel.text = self.category?.categoryName ?? ""
        }
    }
    
    var currentItem = 0
    
    var moreClosure: ((WinWillThemeShelfCell) -> Void)?
    var goodsClosure: ((WinWillThemeShelfCell, Int) -> Void)?
    var scrollClosure: ((WinWillThemeShelfCell, Int) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleView, self.bookCollectionView, self.coverView])
        self.titleView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(54.fit)
        }
        self.bookCollectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(-8.fit)
            make.height.equalTo(170.fit)
        }
        self.coverView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleView.snp.bottom)
            make.height.equalTo(145.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func moreButtonClicked() {
        self.moreClosure?(self)
    }
    
    func restoreToCenter() {
        if self.goodsList.count < 4 {
            return
        }
        let cycleStartIndex = self.cycleCount / 2 * self.goodsList.count + self.currentItem
        self.bookCollectionView.scrollToItem(
            at: IndexPath(item: cycleStartIndex, section: 0),
            at: .centeredHorizontally, animated: false
        )
    }
    
    func reloadData() {
        self.coverView.goodsList = self.goodsList
        self.coverView.currentItem = self.currentItem
        self.coverView.reloadData()
        DispatchQueue.global(qos: .userInteractive).async {
            self.dataSource.removeAll()
            if self.goodsList.count < 4 {
                self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
            } else {
                for _ in 0 ..< self.cycleCount {
                    self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
                }
            }
            DispatchQueue.main.async {
                self.bookCollectionView.reloadData()
                self.restoreToCenter()
            }
        }
    }
}

extension WinWillThemeShelfCell: UICollectionViewDataSource, UICollectionViewDelegate {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.dataSource.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ShelfBookInfoCell.self, for: indexPath)
        let model = self.goodsList[indexPath.item % self.goodsList.count]
        cell.config(model)
        cell.locationClosure = { [weak self] actionCell in
            guard let self = self,
                  let index = self.bookCollectionView.indexPath(for: actionCell)?.item
            else { return }
            let goods = self.goodsList[index % self.goodsList.count]
            
            VSMapViewModel.getMapPointNet(spuCode: goods.spuCode, stationCode: goods.stationsDTO?.stationCode ?? ShareData.instance.stationCode) { model in
                // 跳转到店内找书界面，并且展示书籍信息
                FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model)
            }
            
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = indexPath.item % self.goodsList.count
        self.goodsClosure?(self, item)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.isDragging || scrollView.isTracking || scrollView.isDecelerating {
            var contentOffset = scrollView.contentOffset
            contentOffset.x = contentOffset.x * (85.fit / QWidthScreen)
            self.coverView.setContentOffset(contentOffset)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        if let indexPath = self.bookCollectionView.indexPathsForVisibleItems.first {
            let item = indexPath.item % self.goodsList.count
            self.currentItem = item
            self.coverView.currentItem = item
            self.coverView.restoreToCenter()
            self.restoreToCenter()
            self.scrollClosure?(self, item)
        }
    }
}

internal class ShelfBookInfoCell: UICollectionViewCell {
    
    static let height: CGFloat = 170.fit
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold(14.fit)
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 2
        label.lineBreakMode = .byCharWrapping
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        label.text = "现实主义者现实主义者现实主义者现实主义者"
    }
    let priceLabel = UILabel().then { label in
        label.font = .sBold(14.fit)
        label.textColor = .xC50000
        label.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        let attributedPrice = NSMutableAttributedString(string: "¥ 23.00")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12.fit), range: NSRange(location: 0, length: 2))
        label.attributedText = attributedPrice
    }
    let authorLabel = UILabel().then { label in
        label.font = .sRegular(12.fit)
        label.textColor = .xBlack(0.7)
        label.text = "[英]柯律格，[中]柯律格克"
    }
    let pressLabel = UILabel().then { label in
        label.font = .sRegular(12.fit)
        label.textColor = .xBlack(0.7)
        label.text = "中国出版社"
    }
    private lazy var locationView = UIView().then { view in
        view.cornerRadius = 4.fit
        view.backgroundColor = .xF5F5F5
        let label = UILabel()
        label.font = .xSemibold(12.fit)
        label.textColor = .black
        label.text = "店内位置："
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        view.addSubviews([label, self.locationButton, self.locationLabel])
        label.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
        }
        self.locationButton.snp.makeConstraints { make in
            make.top.trailing.bottom.equalToSuperview()
            make.width.equalTo(72.fit)
        }
        self.locationLabel.snp.makeConstraints { make in
            make.left.equalTo(label.snp.right)
            make.right.equalTo(self.locationButton.snp.left)
            make.centerY.equalTo(label)
        }
        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(locationButtonClicked))
        view.addGestureRecognizer(tapGestureRecognizer)
    }
    private lazy var locationButton = UIButton().then { button in
        button.titleLabel?.font = .xSemibold(12.fit)
        button.setTitleColor(.xD7A462, for: .normal)
        button.setTitle("查看位置", for: .normal)
        button.isUserInteractionEnabled = false
    }
    let locationLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .x999999
        label.text = "民主自由.C.150"
    }
    
    var locationClosure: ((ShelfBookInfoCell) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.si.add(
            cornerRadius: 4.fit, shadowColor: .xBlack(0.1),
            shadowOffset: CGSize(width: 0, height: 2), shadowRadius: 6.fit
        )
        self.contentView.addSubviews([self.titleLabel, self.priceLabel, self.locationView,
                                      self.authorLabel, self.pressLabel])
        self.priceLabel.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-12.fit)
            make.top.equalToSuperview().offset(30.fit)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.top.equalTo(self.priceLabel)
            make.right.equalTo(self.priceLabel.snp.left).offset(-20.fit)
        }
        self.locationView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.trailing.equalToSuperview().offset(-12.fit)
            make.bottom.equalToSuperview().offset(-12.fit)
            make.height.equalTo(36.fit)
        }
        self.authorLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(3.fit)
            make.trailing.equalToSuperview().offset(-12.fit)
        }
        self.pressLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.authorLabel)
            make.top.equalTo(self.authorLabel.snp.bottom).offset(3.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ model: GoodsResultModel) {
        self.titleLabel.text = model.appShowName
        let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12.fit), range: NSRange(location: 0, length: 2))
        self.priceLabel.attributedText = attributedPrice
        self.authorLabel.text = model.authorDisplayText
        self.pressLabel.text = model.pressDisplayText
        if let station = model.stationsDTO {
            if !station.displayProps.isEmpty && !station.zoneName.hasPrefix("暂无") {
                let propertyText = station.displayProps.joined(separator: ",")
                let displayText = "\(station.zoneName.isEmpty ? "" : "\(station.zoneName).")\(propertyText)"
                self.locationLabel.text = displayText
            } else {
                if station.zoneName.isEmpty {
                    self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
                    self.locationButton.isHidden = true
                } else {
                    self.locationLabel.text = station.zoneName
                }
            }
        } else {
            self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
        }
    }
    
    @objc func locationButtonClicked() {
        self.locationClosure?(self)
    }
}
