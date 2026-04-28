//
//  WinWillFeatureCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/8/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


class WinWillFeatureCell: UITableViewCell {
    
    private static let itemWidth = QWidthScreen * (300.0 / 375.0)
    static let itemHeight = itemWidth * (374.0 / 300.0)
    static let height: CGFloat = itemHeight + 90
    
    let titleView = WinWillDetailCellTitleView().then { view in
        let attributedText = NSAttributedString(string: "「特色专区」", attributes: [.kern: 5])
        view.titleLabel.attributedText = attributedText
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        layout.itemSize = CGSize(width: Self.itemWidth, height: Self.itemHeight)
        layout.minimumLineSpacing = 12
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: FeatureGroupCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    var saleList = [GoodsResultModel]()
    var singleList = [GoodsResultModel]()
    var recommendList = [GoodsResultModel]()
    
    private var group = [WinWillFeatureType: [GoodsResultModel]]()
    
    var itemSelectClosure: ((WinWillFeatureType, Int, Int) -> Void)?
    var groupSelectClosure: ((WinWillFeatureType, Int) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
        }
        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom).offset(20)
            maker.height.equalTo(Self.itemHeight)
        }
    }
    
    func reloadData() {
        self.group.removeAll()
        if !self.saleList.isEmpty {
            self.group.updateValue(self.saleList, forKey: .sale)
        }
        if !self.singleList.isEmpty {
            self.group.updateValue(self.singleList, forKey: .single)
        }
        if !self.recommendList.isEmpty {
            self.group.updateValue(self.recommendList, forKey: .recommend)
        }
        if self.group.isEmpty {
            self.titleView.isHidden = true
            self.collectionView.isHidden = true
        } else {
            self.titleView.isHidden = false
            self.collectionView.isHidden = false
            self.collectionView.reloadData()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func cellHeight(isEmpty: Bool) -> CGFloat {
        return isEmpty ? 0 : self.height
    }
    
}

extension WinWillFeatureCell: UICollectionViewDataSource, UICollectionViewDelegate {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.group.keys.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: FeatureGroupCell.self, for: indexPath)
        let type = self.group.keys.sorted(by: { return $0.order < $1.order })[indexPath.item]
        let goodsList = self.group[type] ?? [GoodsResultModel]()
        cell.titleLabel.text = type.description
        cell.goodsList = goodsList
        cell.itemSelectClosure = { [weak self] actionCell, row in
            guard let self = self,
                  let item = self.collectionView.indexPath(for: actionCell)?.item
            else { return }
            let actionType = self.group.keys.sorted(by: { return $0.order < $1.order })[item]
            self.itemSelectClosure?(actionType, row, indexPath.item)
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let type = self.group.keys.sorted(by: { return $0.order < $1.order })[indexPath.item]
        self.groupSelectClosure?(type, indexPath.item)
    }
}

internal class FeatureGroupCell: UICollectionViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold(20)
        label.textColor = UIColor(hex: 0x1E120A)
        label.text = "重点畅销"
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .clear
        tableView.clipsToBounds = false
        tableView.isScrollEnabled = false
        tableView.separatorStyle = .none
        tableView.rowHeight = (WinWillFeatureCell.itemHeight - 125) / 3
        tableView.contentInset = UIEdgeInsets(top: 11.5, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: FeatureItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var goodsList = [GoodsResultModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    var itemSelectClosure: ((FeatureGroupCell, Int) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        let background = UIImageView().setWinWillImage("winwill-feature-group")
        background.cornerRadius = 4
        background.isUserInteractionEnabled = true
        let innerBackground = UIImageView().setWinWillImage("winwill-feature-inner")
        innerBackground.cornerRadius = 4
        innerBackground.isUserInteractionEnabled = true
        background.addSubview(innerBackground)
        innerBackground.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalToSuperview().offset(48)
            maker.bottom.equalToSuperview().offset(-56)
        }
        self.contentView.addSubview(background)
        background.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        innerBackground.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(10)
        }
        
        let arrow = UIImageView()
        arrow.image = EFIconFontSisypheTool.imageArrowRight(color: UIColor(hex: 0x1E120A)!, size: 15)
        let moreLabel = UILabel()
        moreLabel.textColor = UIColor(hex: 0x1E120A)
        moreLabel.font = .xRegular(12)
        moreLabel.text = "查看更多"
        self.contentView.addSubviews([arrow, moreLabel])
        arrow.snp.makeConstraints { maker in
            maker.width.height.equalTo(15)
            maker.trailing.equalToSuperview().offset(-12)
            maker.bottom.equalToSuperview().offset(-28)
        }
        moreLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(arrow).offset(0.5)
            maker.right.equalTo(arrow.snp.left).offset(1)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension FeatureGroupCell: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.goodsList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: FeatureItemCell.self)
        let goods = self.goodsList[indexPath.row]
        cell.shadowImageView.exp_loadImagePath(path: goods.appImgUrl, placeholder: R.image.store_goods_pld(), true)
        cell.titleLabel.text = goods.appShowName
        cell.subtitleLabel.text = goods.authorDisplayText
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        self.itemSelectClosure?(self, indexPath.row)
    }
}

internal class FeatureItemCell: UITableViewCell {
    
    let shadowImageView = ImageShadowBaseView().then { view in
        view.style = ImageShadowBaseViewStyle.low.shadowLayerType
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 2
        label.text = "文字标题可以显示两排，若字数过多超过两排用…"
        label.setContentHuggingPriority(.defaultLow, for: .vertical)
    }
    
    let subtitleLabel = UILabel().then { label in
        label.font = .xRegular(13)
        label.textColor = UIColor(hex: 0x676767)
        label.text = "莎士比亚"
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.clipsToBounds = false
        self.selectionStyle = .none
        self.contentView.addSubview(self.shadowImageView)
        self.shadowImageView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(4.5)
            maker.bottom.equalToSuperview().offset(-4.5)
            maker.height.equalTo(self.shadowImageView.snp.width).multipliedBy(76.0 / 50.0)
        }
        let centerView = UIView()
        self.contentView.addSubview(centerView)
        centerView.snp.makeConstraints { maker in
            maker.left.equalTo(self.shadowImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(self.shadowImageView)
        }
        centerView.addSubviews([self.titleLabel, self.subtitleLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
        }
        self.subtitleLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(5)
            maker.bottom.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
