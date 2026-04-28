//
//  OrderAfterBatchGoodsListVC.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QiPhoneX
import UIKit

class OrderAfterBatchGoodsListVC: SBaseViewController {
    var goodsList = [MyOrderGoodsModel]()
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.sectionInset = UIEdgeInsets(top: 16, left: 16, bottom: QiPhoneX ? 34 : 16, right: 16)
        layout.minimumLineSpacing = 16
        layout.itemSize = OrderAfterBatchGoodsListCell.cellSize
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: OrderAfterBatchGoodsListCell.self)
        return collectionView
    }()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }

    func viewLayout() {
        self.customTitle = "商品"
        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
    }
}

extension OrderAfterBatchGoodsListVC: UICollectionViewDataSource, UICollectionViewDelegate {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList.count
    }

    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: OrderAfterBatchGoodsListCell.self, for: indexPath)
        cell.config(model: self.goodsList[indexPath.item])
        return cell
    }

}

