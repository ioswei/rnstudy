//
//  SSTSweepGoodsListView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class SSTSweepGoodsListView: UIView {

    var closeBlock: Function?
    
    /// 逛店所需站点信息
    public var stationCode: String?
    
    var goodsList: [GoodsResultModel]? {
        didSet{
            self.goodsCollectionView.si.reloadDataWithStyle()
        }
    }
    
    /// more footer
    lazy var footerView = SSTSListFooterView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 60))
    
    /// 返回
    lazy var backButton = NoHighlightButton().then { button in
        button.setImage(UIImage(named: "button-account-back"), for: .normal)
        button.setTitle("为你找到", for:.normal)
        button.titleLabel?.font = .xMedium(16.fit)
        button.setTitleColor(.black, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///返回扫码
            self?.closeClick()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 书本列表
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.itemSize = SSTSGoodsReultCollectionViewCell.cellSize()
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: QHeightBottom, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.empty_verticalOffset = -40
        collectionView.register(cellWithClass: SSTSGoodsReultCollectionViewCell.self)
        collectionView.accessibilityValue = kContentListValue
        collectionView.register(SSTSListFooterView.self, forSupplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withReuseIdentifier: "SSTSListFooterView")
        return collectionView
    }()
    
    //MARK: - funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        initViews()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        
        addSubviews([backButton,goodsCollectionView])
        
        backButton.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
        }
        
        goodsCollectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(54)
            make.bottom.equalToSuperview().inset(QHeightBottom)
        }
        
    }

    func closeClick() {
        self.closeBlock?()
    }
    
}

//MARK: - 代理
extension SSTSweepGoodsListView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForFooterInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: 56)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionFooter {
            let footer = collectionView.dequeueReusableSupplementaryView(ofKind: UICollectionView.elementKindSectionFooter, withReuseIdentifier: "SSTSListFooterView", for: indexPath)
            return footer
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SSTSGoodsReultCollectionViewCell.self, for: indexPath)
        cell.isOperatorAdvertise = true
        cell.config(model: self.goodsList![indexPath.row])
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let goodsModel = self.goodsList?[indexPath.row] else { return }
        if let stationCode = stationCode {
            let vc = SIWSStronglyGoodsInfoVC()
            vc.stationCode = stationCode
            vc.spuCode = goodsModel.spuCode
            vc.sourcePage = "扫码解书"
            QLink.link(vc)
        } else {
            let model = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "ISBN条码查书")
            QLink.linkGoodsVC(from: model, true)
        }
    }
    
}


class SSTSListFooterView: UICollectionReusableView {
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "已显示全部结果"
        label.textColor = .x999999
        label.font = .sRegular(12)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(titleLbl)
        titleLbl.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    
}
