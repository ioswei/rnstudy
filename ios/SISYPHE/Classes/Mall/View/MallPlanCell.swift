//
//  MallPlanCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 热门策划
class MallPlanCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 20.0 + MallSectionTitleHeight + 10 + MallPlanItemCell.height
    }
    
    var selectedItemClosure: ((MallHotPlanModel) -> Void)?
    
    var modelArray = [MallHotPlanModel]() {
        didSet {
            if oldValue == modelArray {
                return
            }
            titleLabel.isHidden = modelArray.count == 0 ? true : false
            self.collectionView.reloadData()
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        self.clipsToBounds = true
        self.contentView.addSubviews([titleLabel, collectionView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(20)
            make.height.equalTo(MallSectionTitleHeight)
        }
        collectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(10)
            make.bottom.equalToSuperview()
            make.height.equalTo(MallPlanItemCell.height)
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "热门策划"
        return label
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = HomePageFlowLayout()
        layout.itemSize = MallPlanItemCell.cellSize
        layout.minimumLineSpacing = MallEdgeSpacing
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets(top: 0, left: MallEdgeSpacing, bottom: 0, right: MallEdgeSpacing)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: MallPlanItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.layer.masksToBounds = false
        return collectionView
    }()
}

extension MallPlanCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.modelArray.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallPlanItemCell.self, for: indexPath)
        cell.bgImageView.exp_loadImagePath(path: self.modelArray[indexPath.row].bannerUrl)
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectedItemClosure?(modelArray[indexPath.row])
    }
}

class MallPlanItemCell: UICollectionViewCell {
    static let width: CGFloat = QWidthScreen - 2 * MallEdgeSpacing - 12 - 71.fit
    static let height: CGFloat = MallPlanItemCell.width * (342.0 / 280.0)
    static let cellSize: CGSize = CGSize(width: MallPlanItemCell.width, height: MallPlanItemCell.height)
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var bgImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ShadowLayerType(radius: 4, shadowColor: .adapterColor("#DDDDDD", 0.5), offsetSize: CGSize(width: 0, height: 2), shadowRadius: 2, opacity: 1)
        imageView.coverImageView.contentMode = .scaleAspectFill
        imageView.coverImageView.image = nil
    }
}
