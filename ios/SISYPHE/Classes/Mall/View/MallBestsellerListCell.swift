//
//  MallBestsellerListCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import UIKit

/// 西西弗畅销榜
class MallBestsellerListCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 20.0 + MallSectionTitleHeight + 10.0 + MallListItemCell.fetchSize().height
    }
    
    var mallLists = [MallList]() {
        didSet {
            titleLabel.isHidden = mallLists.count > 0 ? false : true
            subTitleLabel.isHidden = mallLists.count > 0 ? false : true
            arrowImageView.isHidden = mallLists.count > 0 ? false : true
            collectionView.reloadData()
        }
    }
    
    var selectedItemClosure: ((Int) -> Void)?
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubviews([titleLabel, subTitleLabel, arrowImageView, collectionView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(20)
            make.height.equalTo(MallSectionTitleHeight)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalTo(-MallEdgeSpacing)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left).offset(-2)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        collectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(10)
            make.bottom.equalTo(0)
            make.height.equalTo(MallListItemCell.fetchSize().height)
        }
        layer.masksToBounds = false
        collectionView.layer.masksToBounds = false
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "西西弗畅销榜"
        return label
    }()
    
    lazy var subTitleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionSubTitleFont
        label.textColor = .x333333
        label.text = "全部"
        return label
    }()
    
    lazy var arrowImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = MallArrowImage?.si.imageWithTintColor(color: .x999999)
        return view
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = MallBestsellerListItemCell.fetchSize().width + MallEdgeSpacing
        layout.scrollDirection = .horizontal
        layout.itemSize = MallBestsellerListItemCell.fetchSize()
        layout.minimumInteritemSpacing = 8
        layout.minimumLineSpacing = 8
        layout.sectionInset = UIEdgeInsets(top: 0, left: MallEdgeSpacing, bottom: 0, right: MallEdgeSpacing)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: MallBestsellerListItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.layer.masksToBounds = false
        return collectionView
    }()
}

extension MallBestsellerListCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int)
    -> Int {
        return mallLists.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath)
    -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallBestsellerListItemCell.self, for: indexPath)
        cell.config(mallLists[indexPath.item])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectedItemClosure?(indexPath.item)
    }
}

internal class MallBestsellerListItemCell: UICollectionViewCell {
    let background = UIImageView().then { _ in
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16.fit)
        label.textColor = .white
        label.text = "畅销总榜"
    }
    
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .xE6E6E6
        label.text = "西西弗全品类销量Top100"
    }
    
    let disclosure = UIImageView(
        image: EFIconFontSisypheTool.imageArrowRight(
            color: .white, size: 14.fit
        )
    )
    
    private lazy var contentShadowView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFFFFF")
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#DDDDDD", 0.5), radius: 2, corner: 4, offset: CGSize(width: 0, height: 2), opacity: 1.0)
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .clear
        tableView.isScrollEnabled = false
        tableView.isUserInteractionEnabled = false
        tableView.separatorStyle = .none
        tableView.rowHeight = 51.fit + 8
        tableView.register(cellWithClass: MallBestsellerListItemBookCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var goodsList = [GoodsResultModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubviews([
            contentShadowView, background, titleLabel,
            descriptionLabel, disclosure, tableView])
        
        contentShadowView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        background.snp.makeConstraints { make in
            make.height.equalTo(66.fit)
            make.top.right.left.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(10)
            make.top.equalToSuperview().offset(15)
        }
        disclosure.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(3)
            make.centerY.equalTo(self.titleLabel)
            make.width.height.equalTo(14.fit)
        }
        descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.bottom.equalTo(self.background.snp.bottom).offset(-15)
            make.trailing.equalToSuperview().offset(-11)
        }
        
        tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(background.snp.bottom).offset(9)
        }
    }
    
    var cateList: MallList = MallList()
    
    func config(_ list: MallList) {
        cateList = list
        titleLabel.text = list.rankName
        descriptionLabel.text = list.rankDesc
        goodsList = list.goodsList
        var index = 0
        switch list.color {
        case "黑":
            index = 0
        case "红":
            index = 1
        case "黄":
            index = 3
        default:
            index = 2
        }
        colorStyle = index
    }
    
    var colorStyle = 2 {
        didSet {
            let image = UIImage(named: "new_mall-list-background-\(colorStyle)")
            background.image = image
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func fetchSize() -> CGSize {
        return CGSize(width: 258.fit, height: 59.fit * 3 + 8 + 9 + 66.fit)
    }
}

extension MallBestsellerListItemCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return goodsList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MallBestsellerListItemBookCell.self)
        cell.rankIcon.image = UIImage(named: "mall-rank-\(colorStyle)-\(indexPath.row)")
        let model = goodsList[indexPath.row]
        cell.imageShadowView.coverImageView.si.loadBookImagePath(path: model.appImgUrl)
        
        if cateList.isBr {
            cell.imageShadowView.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 51, height: 51).fit)
            }
        } else {
            cell.imageShadowView.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 34, height: 51).fit)
            }
        }
        
        cell.titleLabel.text = model.appShowName
        cell.authorLabel.text = model.authorDisplayText
        return cell
    }
}

internal class MallBestsellerListItemBookCell: UITableViewCell {
    lazy var imageShadowView = ImageShadowBaseView().then { view in
        view.style = ShadowLayerType(radius: 0, shadowColor: .adapterColor("#000000", 0.5), offsetSize: CGSize(width: 1, height: 1), shadowRadius: 2, opacity: 1)
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(13.fit)
        label.textColor = .black
        label.text = "知更鸟女孩：命运终章"
    }
    
    let authorLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .x999999
        label.text = "[日]东野圭吾"
    }
    
    let rankIcon = UIImageView(image: R.image.mallRank20())
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .clear
        contentView.addSubviews([imageShadowView, titleLabel, authorLabel, rankIcon])
        imageShadowView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 34, height: 51).fit)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.imageShadowView.snp.right).offset(8)
            make.top.equalTo(self.imageShadowView)
            make.right.equalTo(self.rankIcon.snp.left).offset(-6)
            make.height.equalTo(23.fit)
        }
        authorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(-1.5.fit)
            make.height.equalTo(20.fit)
        }
        rankIcon.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-15)
            make.top.equalTo(authorLabel.snp.top)
            make.size.equalTo(CGSize(width: 27, height: 12).fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

internal class MallListItemCell: UICollectionViewCell {
    let background = UIImageView().then { view in
        view.cornerRadius = 2.fit
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold(16)
        label.textColor = .white
        label.text = "畅销总榜"
    }
    
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xE6E6E6
        label.text = "西西弗全品类销量Top100"
    }
    
    let disclosure = UIImageView(
        image: EFIconFontSisypheTool.imageArrowRight(
            color: .white, size: 12
        )
    )
    
    private lazy var contentShadowView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFFFFF")
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#BABABA", 0.35), radius: 7.5.fit, corner: 2.fit, offset: CGSize(width: 0, height: 9.fit), opacity: 1.0)
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .clear
        tableView.isScrollEnabled = false
        tableView.isUserInteractionEnabled = false
        tableView.separatorStyle = .none
        tableView.rowHeight = 59.fit
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 8, right: 0).fit
        tableView.register(cellWithClass: MallListItemBookCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var goodsList = [GoodsResultModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubviews([
            contentShadowView, self.background, self.titleLabel,
            self.descriptionLabel, self.disclosure, self.tableView])
        self.contentShadowView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.top.equalToSuperview().offset(12.fit)
            make.height.equalTo(24.fit)
        }
        self.disclosure.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(7.fit)
            make.centerY.equalTo(self.titleLabel).offset(1.fit)
            make.width.height.equalTo(12.fit)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(2.fit)
            make.trailing.equalToSuperview().offset(-11.fit)
            make.height.equalTo(20.fit)
        }
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalToSuperview().offset(66.fit)
        }
    }
    
    var cateList: MallList = MallList()
    
    func config(_ list: MallList) {
        self.cateList = list
        self.titleLabel.text = list.rankName
        self.descriptionLabel.text = list.rankDesc
        self.goodsList = list.goodsList
        var index = 0
        switch list.color {
        case "黑":
            index = 0
        case "红":
            index = 1
        case "黄":
            index = 3
        default:
            index = 2
        }
        colorStyle = index
    }
    
    var colorStyle = 2 {
        didSet {
            let image = UIImage(named: "mall-list-background-\(colorStyle)")
            self.background.image = image
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func fetchSize() -> CGSize {
        return CGSize(width: 258, height: 260).fit
    }
}

extension MallListItemCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.goodsList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MallListItemBookCell.self)
        cell.rankIcon.image = UIImage(named: "mall-rank-\(colorStyle)-\(indexPath.row)")
        let model = self.goodsList[indexPath.row]
        cell.imageShadowView.coverImageView.si.loadBookImagePath(path: model.appImgUrl)
        
        if self.cateList.isBr {
            cell.imageShadowView.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 51, height: 51).fit)
            }
        } else {
            cell.imageShadowView.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 34, height: 51).fit)
            }
        }
        
        cell.titleLabel.text = model.appShowName
        cell.authorLabel.text = model.authorDisplayText
        return cell
    }
}

internal class MallListItemBookCell: UITableViewCell {
    lazy var imageShadowView = ImageShadowBaseView().then { view in
        view.style = ShadowLayerType(radius: 0, shadowColor: .adapterColor("#000000", 0.5), offsetSize: CGSize(width: 2.fit, height: 2.fit), shadowRadius: 1.5.fit, opacity: 1)
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "知更鸟女孩：命运终章"
    }
    
    let authorLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x999999
        label.text = "[日]东野圭吾"
    }
    
    let rankIcon = UIImageView(image: R.image.mallRank20())
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.imageShadowView, self.titleLabel, self.authorLabel, self.rankIcon])
        self.imageShadowView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 34, height: 51).fit)
        }
        self.rankIcon.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-15.fit)
            make.top.equalToSuperview().offset(20.fit)
            make.size.equalTo(CGSize(width: 27, height: 12).fit)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.imageShadowView.snp.right).offset(8.fit)
            make.top.equalTo(self.imageShadowView)
            make.right.equalTo(self.rankIcon.snp.left).offset(-6.fit)
            make.height.equalTo(23.fit)
        }
        self.authorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(-1.5.fit)
            make.height.equalTo(20.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
