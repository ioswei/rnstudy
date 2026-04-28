//
//  RankFollowListCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class RankFollowListCell: UICollectionViewCell {
    let background = UIImageView()
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16.fit)
        label.textColor = .white
        label.text = "畅销总榜"
    }
    let disclosure = UIImageView(
        image: EFIconFontSisypheTool.imageArrowRight(
            color: .white, size: 12.fit
        )
    )
    
    private lazy var contentShadowView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFFFFF")
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#BABABA",0.35), radius: 7.5.fit, corner: 2.fit, offset: CGSize(width: 0, height: 9.fit), opacity: 1.0)
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .clear
        tableView.isScrollEnabled = false
        tableView.isUserInteractionEnabled = false
        tableView.separatorStyle = .none
        tableView.rowHeight = 59.fit
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 8, right: 0).fit
        tableView.register(cellWithClass: RankFollowSubCell.self)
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
            contentShadowView,self.background, self.titleLabel, self.disclosure, self.tableView])
        self.contentShadowView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.background.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(56.fit)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.top.equalToSuperview().offset(17.fit)
            make.height.equalTo(24.fit)
        }
        self.disclosure.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(7.fit)
            make.centerY.equalTo(self.titleLabel).offset(1.fit)
            make.width.height.equalTo(12.fit)
        }

        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalToSuperview().offset(56.fit)
        }
    }
    
    func config(_ list: MallList) {
        self.titleLabel.text = list.rankName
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
            let image = UIImage(named: "rank-list-background-\(colorStyle)")
            self.background.image = image
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func fetchSize() -> CGSize {
        return CGSize(width: 258, height: 250).fit
    }
}

extension RankFollowListCell: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.goodsList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: RankFollowSubCell.self)
        cell.rankIcon.image = UIImage(named: "mall-rank-\(colorStyle)-\(indexPath.row)")
        let model = self.goodsList[indexPath.row]
        cell.coverImageView.si.loadBookImagePath(path: model.appImgUrl)
        cell.titleLabel.text = model.appShowName
        cell.authorLabel.text = model.authorDisplayText
        return cell
    }
}


internal class RankFollowSubCell: UITableViewCell {
    
    let coverImageView = ImageCommodityView().then { imageView in
        imageView.cornerRadius = 1.fit
    }
    
    private lazy var imageShadowView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFFFFF")
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#000000",0.5), radius: 1.5.fit, corner: 1.fit, offset: CGSize(width: 2.fit, height: 2.fit), opacity: 1.0)
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
        label.text = "知更鸟女孩：命运终章"
    }
    let authorLabel = UILabel().then { label in
        label.font = .xRegular(10.fit)
        label.textColor = .x999999
        label.text = "[日]东野圭吾"
    }
    let rankIcon = UIImageView(image: R.image.mallRank20())
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([imageShadowView,self.coverImageView, self.titleLabel, self.authorLabel, self.rankIcon])
        self.imageShadowView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12.fit)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 34, height: 51).fit)
        }
        self.coverImageView.snp.makeConstraints { make in
            make.edges.equalTo(imageShadowView)
        }
        self.rankIcon.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-15.fit)
            make.top.equalToSuperview().offset(20.fit)
            make.size.equalTo(CGSize(width: 27, height: 12).fit)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.coverImageView.snp.right).offset(8.fit)
            make.top.equalTo(self.coverImageView)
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
