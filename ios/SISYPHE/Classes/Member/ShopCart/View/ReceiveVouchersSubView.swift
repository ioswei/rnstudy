//
//  ReceiveVouchersSubView.swift
//  SISYPHE
//
//  Created by awl on 2022/9/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit
import SnapKit


class ReceiveVouchersSubView: UIView {
    
    var expandBlock: Function?
    var goBlock: Function?
    var checkBlock: FunctionParam?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.cornerRadius = 4
        self.backgroundColor = UIColor.white
        self.addSubview(self.titleLable)
        self.titleLable.snp.makeConstraints { make in
            make.left.equalTo(10)
            make.top.equalToSuperview()
            make.height.equalTo(33)
            make.bottom.equalToSuperview()
        }
        
        self.addSubview(self.expandButton)
        self.expandButton.snp.makeConstraints { make in
            make.left.equalTo(self.titleLable.snp.right).offset(2)
            make.centerY.equalTo(self.titleLable.snp.centerY).offset(2)
            make.width.height.equalTo(11)
        }
        self.expandButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 190, right: 40)
        
        self.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.titleLable.snp.bottom)
            make.height.equalTo(ReceiveVouchersBookCell.cellSize.height)
        }
        
        self.addSubview(detailButton)
        detailButton.snp.makeConstraints { make in
            make.centerY.equalTo(self.expandButton)
            make.height.equalTo(titleLable)
            make.right.equalTo(-8)
            make.width.equalTo(50)
        }
    }
    
    
    var isExpand: Bool = false {
        didSet {
            self.expandButton.isSelected = self.isExpand
            self.collectionView.isHidden = !self.isExpand
            if isExpand {
                
                self.collectionView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.top.equalTo(self.titleLable.snp.bottom)
                    make.height.equalTo(ReceiveVouchersBookCell.cellSize.height)
                    make.bottom.equalToSuperview()
                }
                self.titleLable.snp.remakeConstraints { make in
                    make.left.equalTo(10)
                    make.top.equalToSuperview()
                    make.height.equalTo(33)
                }
                
            } else {
                
                self.titleLable.snp.remakeConstraints { make in
                    make.left.equalTo(10)
                    make.top.equalToSuperview()
                    make.height.equalTo(33)
                    make.bottom.equalToSuperview()
                }
                self.collectionView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.top.equalTo(self.titleLable.snp.bottom)
                    make.height.equalTo(ReceiveVouchersBookCell.cellSize.height)
                }
            }

        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.detailButton.si.imagePosition(at: .right, space: 0)
    }
    
    lazy var titleLable = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.text = "已选3件 小计200元"
        label.numberOfLines = 1
    }
    
    private lazy var detailButton = UIButton().then { (button) in
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .xDFA450), for: .normal)
        button.addTarget(self, action: #selector(detailClick), for: .touchUpInside)
        button.backgroundColor = UIColor.clear
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.xDFA450, for: .normal)
        button.setTitle("再逛逛", for: .normal)
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = 12
        layout.itemSize = ReceiveVouchersBookCell.cellSize
        layout.sectionInset = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 12)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: ReceiveVouchersBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    var model = MostDiscuontCouponModel() {
        didSet {
            
            
            self.goodsList = model.goodsAdaptations
            
            let number: Int = model.checkGoodsAdaptationCount
            let totalPrice: String = model.checkGoodsAdaptationPrice.priceString
            let lastPrice: String = model.checkGoodsAdaptationDiscount.priceString
            
            var attributedTotalText: NSMutableAttributedString = NSMutableAttributedString(string: "")
            if model.activityDiscountType == .lackMoney  { // 1-缺少金额 2-缺少数量 NULL-不缺
                attributedTotalText = NSMutableAttributedString(string: "已选\(number)件 小计\(totalPrice)元 还差¥\(lastPrice)元可用")
            } else if model.activityDiscountType == .lackAmount {
                attributedTotalText = NSMutableAttributedString(string: "已选\(number)件 小计\(totalPrice)元 还差\(lastPrice.double()?.int ?? 0)件可用")
            } else {
                attributedTotalText = NSMutableAttributedString(string: "已选\(number)件 小计\(totalPrice)元 已满足用券条件")
            }
            
            let frontAttributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.black]
            let numberAttributes: [NSAttributedString.Key: Any] = [.font: UIFont.xMedium(10)]
            let priceAttributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.xC50000, .font: UIFont.sBold12]

            attributedTotalText.addAttributes(frontAttributes, range: NSRange(location: 0, length: String(number).count + String(totalPrice).count + 7))
            attributedTotalText.addAttributes(numberAttributes, range: NSRange(location: 2, length: String(number).count))
            attributedTotalText.addAttributes(priceAttributes, range: NSRange(location: String(number).count + 6 , length: String(totalPrice).count))
            
            self.titleLable.attributedText = attributedTotalText
            
            if model.activityDiscountType == .lackMoney || model.activityDiscountType == .lackAmount {
                self.detailButton.setTitle("去凑单", for: .normal)
            } else {
                self.detailButton.setTitle("再逛逛", for: .normal)
            }
            
        }
    }
    
    var goodsList = [MostDiscountGoodsModel]() {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    private lazy var expandButton = NoHighlightButton().then { (button) in
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(click), for: .touchUpInside)
        button.setImage(R.image.icon_coupon_down(), for: .normal)
        button.setImage(R.image.icon_coupon_up(), for: .selected)
    }
    
    @objc func click() {
        self.expandBlock?()
    }
    
    @objc func detailClick() {
        self.goBlock?()
    }

}

extension ReceiveVouchersSubView: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ReceiveVouchersBookCell.self, for: indexPath)
        let goods = self.goodsList[indexPath.item]
        cell.config(model: goods)
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.checkBlock?(indexPath.row)
    }
}
