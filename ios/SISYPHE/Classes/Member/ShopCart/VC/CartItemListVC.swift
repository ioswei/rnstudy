//
//  CartItemListVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/29.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen
import UIKit

enum ConfirmOrderItemSource {
    case normal
    case gift
}

class CartItemListVC: SBaseViewController {

    var source = ConfirmOrderItemSource.normal {
        didSet {
            self.customTitle = self.source == .normal ? "商品" : "赠品"
        }
    }

    var normalList = [ConfirmOrderGoodsModel]()
    var redeemList = [ConfirmOrderGoodsModel]()
    var giftList = [ConfirmOrderGoodsModel]()

    lazy var itemCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: QiPhoneX ? 34 : 16, right: 0)
        layout.minimumInteritemSpacing = 0
        layout.minimumLineSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: CartItemCell.self)
        collectionView.register(cellWithClass: CartItemGoupCell.self)
        return collectionView
    }()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }

    func viewLayout() {
        self.view.addSubview(self.itemCollectionView)
        self.itemCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
    }

}

extension CartItemListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.source == .normal ? (self.normalList + self.redeemList).count : self.giftList.count
    }

    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let goodsList = self.source == .normal ? (self.normalList + self.redeemList) : self.giftList
        let goods = goodsList[indexPath.row]
        if goods.isComboGoods {
            let cell = collectionView.dequeueReusableCell(withClass: CartItemGoupCell.self, for: indexPath)
            cell.groupGoods = goods
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: CartItemCell.self, for: indexPath)
            cell.isComboGoods = false
            var type = CartItemCell.ItemType.normal
            if self.source == .normal {
                type = indexPath.item < self.normalList.count ? .normal : .redeem
            } else {
                type = .gift
            }
            cell.config(type: type, model: goods)
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let goodsList = self.source == .normal ? (self.normalList + self.redeemList) : self.giftList
        let goods = goodsList[indexPath.item]
        if goods.isComboGoods {
            var height:CGFloat =  CartItemGoupTopViewCell.height + CartItemGoupBottomViewCell.height
            goods.comboDetail?.forEach({ model in
                if let lifeModel = model.lifeModel {
                    if lifeModel.spuType == 3 {
                        height = height + CartItemCell.culturalCellSize.height
                    } else {
                        height = height + CartItemCell.cellSize.height
                    }
                }

            })
//            let comboDetailCount = goods.comboDetail?.count ?? 1
//            let height =  32 + 136 * comboDetailCount + 36
            return CGSize(width: QWidthScreen, height: height)
        } else {
            guard let lifeModel = goods.lifeModel else { return CartItemCell.cellSize }
            if lifeModel.spuType == 3 {
                return CartItemCell.culturalCellSize
            }
            return CartItemCell.cellSize
        }
    }

}
