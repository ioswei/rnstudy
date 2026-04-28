//
//  RankListCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2023/1/29.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  商品详情 - 发现 - 榜单收录区域

import UIKit

class RankListCell: UITableViewCell {

    var dataSource = [ArticleListModel]()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
        
        contentView.addSubview(titleLabel)
        contentView.addSubview(collectionView)
        
        setUI()
    }
    
    func setUI() {
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(12)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.bottom.equalToSuperview().offset(-12)
            make.right.equalToSuperview()
        }
    }
    
    func configData(data: [ArticleListModel]) {
        dataSource = data
        collectionView.reloadData()
    }
    
    // MARK: - 控件
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.register(cellWithClass: RankListSubCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "榜单收录"
        label.font = .xMedium(16)
        label.textColor = .black
        return label
    }()
}

extension RankListCell: UICollectionViewDelegate, UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
//        return dataSource.count
        return 5
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: RankListSubCell.self, for: indexPath)
//        cell.configData(data: dataSource[indexPath.row])
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: 316, height: 92)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = dataSource[indexPath.row]
        // 榜单详情
//        let detailVC = ArticleDetailVC()
//        detailVC.articleId = model.articleId
//        QLink.link(detailVC)
    }
}
