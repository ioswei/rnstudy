//
//  PersonPageVideoCell.swift
//  SISYPHE
//
//  Created by Link on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import SiSYPHEBase
import UIKit

class PersonPageVideoCell: BaseCell {
    var clickMoreBookBlock: Function?
        
    override var model: Any? {
        didSet {
            if let articleListModels = model as? [ArticleListModel] {
                self.articleListModels = articleListModels
            }
        }
    }
    
    private var articleListModels: [ArticleListModel] = [ArticleListModel]() {
        didSet {
            if oldValue == articleListModels {
                return
            }else{
                self.collectionView.reloadData()
            }
        }
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.itemSize = CGSize(width: 178.fit, height: 100.fit+86)
        layout.minimumLineSpacing = 24
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: PersonVideoSubCell.self)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.bounces = true
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        layoutUI()
    }
    
    func layoutUI() {
        contentView.addSubviews([collectionView])
        
        collectionView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(0)
            make.left.right.equalToSuperview()
            make.height.equalTo(100.fit+86)
            make.bottom.equalToSuperview()
        }
    }
    
    @objc func clickMoreBook(){
        self.clickMoreBookBlock?()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
}

extension PersonPageVideoCell: UICollectionViewDataSource,UICollectionViewDelegate  {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return 6
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
//        let articleModel = self.articleListModels[indexPath.item]
        let cell = collectionView.dequeueReusableCell(withClass: PersonVideoSubCell.self, for: indexPath)
//        cell.model = articleModel
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        QLink.link(VideoDetailVC())
    }
}
