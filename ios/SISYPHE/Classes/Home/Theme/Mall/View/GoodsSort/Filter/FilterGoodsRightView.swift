//
//  FilterGoodsRightView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class FilterGoodsRightView: UIView {
    let leftX: CGFloat = 71
    var selectAccomplishBlock: (([FilterGoodsModel], String, String) -> Void)?
    
    var lowPrice = ""
    var highPrice = ""
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.translatesAutoresizingMaskIntoConstraints = false
        self.viewLayout()
        self.bind()
        self.addGestureRecognizer(self.dismissGestureRecognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // 是否选择优惠
    var isSelDiscout = false
    // 是否选择新品
    var isNewGoods = false
    func viewLayout() {
        self.backgroundColor = .xBlack(0)
        
        self.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.width.equalTo(QWidthScreen-leftX)
            make.left.equalTo(QWidthScreen)
        }
        
        contentView.addSubview(collectionView)
        contentView.addSubview(resettingButton)
        contentView.addSubview(sureButton)
        
        collectionView.snp.makeConstraints { make in
            make.top.equalTo(contentView).offset(57)
            make.left.right.equalTo(contentView)
        }
        
        resettingButton.snp.makeConstraints { make in
            make.top.equalTo(collectionView.snp.bottom).offset(kMargin)
            make.height.equalTo(44)
            make.left.equalTo(contentView).offset(kMargin)
            make.top.equalTo(contentView.snp.bottom).offset(-46 - QHeightBottom)
        }
        
        sureButton.snp.makeConstraints { make in
            make.top.equalTo(resettingButton)
            make.left.equalTo(resettingButton.snp.right).offset(kMargin)
            make.right.equalTo(contentView).offset(-kMargin)
            make.height.equalTo(resettingButton)
            make.width.equalTo(resettingButton)
        }
    }
    
    private func bind() {
        self.viewModel.dataList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            if isSelDiscout {
                for item in self.viewModel.dataList.value {
                    if item.code == "ONSALE" {
                        item.isSelect = true
                        isSelDiscout = false
                        break
                    }
                }
            }
            
            if isNewGoods {
                for item in self.viewModel.dataList.value {
                    if item.code == "NEW_GOODS" {
                        item.isSelect = true
                        isNewGoods = false
                        break
                    }
                }
            }
            self.collectionView.reloadData()
        }).disposed(by: rx.disposeBag)
        self.viewModel.getGoodsFilterEnum()
    }
    
    @objc func dismiss() {
        self.selectAccomplishBlock?( self.viewModel.dataList.value.filter { $0.isSelect == true }, lowPrice , highPrice)
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.25, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0)
        }) { (_) in
            self.removeFromSuperview()
        }
        
        contentView.snp.updateConstraints { make in
            make.left.equalTo(QWidthScreen)
        }
        
        UIView.animate(withDuration: 0.25) {
            self.layoutSubviews()
        }
    }
    
    @objc func resettingAction(_ sender: UIButton) {
        self.endEditing(true)
        self.lowPrice = ""
        self.highPrice = ""
        let array:[FilterGoodsModel] = self.viewModel.dataList.value
        _ = array.map { $0.isSelect = false }
        self.collectionView.reloadData()
    }
    
    @objc func sureAction(_ sender: UIButton) {
        self.dismiss()
    }
    
    func show() {
        self.si.getCurrentVC()?.view.addSubview(self)
        self.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        self.layoutSubviews()
        UIView.animateKeyframes(withDuration: 0.25, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0.5)
        })
        
        contentView.snp.updateConstraints { make in
            make.left.equalTo(leftX)
        }
        
        UIView.animate(withDuration: 0.25) {
            self.layoutSubviews()
        }
    }

    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
    private lazy var contentView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FFFFFF")
    }
    
    private lazy var resettingButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.cornerRadius = 4
        button.layer.borderColor = UIColor(red: 0.02, green: 0.40, blue: 0.15, alpha: 1.00).cgColor
        button.setTitle("重置", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.layer.borderWidth = 1
        button.addTarget(self, action: #selector(resettingAction(_:)), for: .touchUpInside)
    }
    
    private lazy var sureButton = UIButton().then { button in
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.setTitle("确定", for: .normal)
        button.addTarget(self, action: #selector(sureAction(_:)), for: .touchUpInside)
    }
    
    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.sectionInset = UIEdgeInsets(top: 10, left: 16, bottom: 20, right: 16)
        layout.minimumInteritemSpacing = 8
        layout.minimumLineSpacing = 8
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = UIColor.adapterColor("#FFFFFF")
        collectionView.register(FilterGoodsRightSectionHeaderView.self, forSupplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withReuseIdentifier: "FilterGoodsRightSectionHeaderView")
        collectionView.register(cellWithClass: FilterGoodsRightPriceCell.self)
        collectionView.register(cellWithClass: FilterGoodsRightCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsVerticalScrollIndicator = false
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()
    
    private lazy var viewModel = FilterGoodsViewModel().then { model in
     
    }
    
}

extension FilterGoodsRightView: UIGestureRecognizerDelegate {

    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        return gestureRecognizer.location(in: self).x > 57 ? false : true
    }
    
}

extension FilterGoodsRightView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 2
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        }
        return self.viewModel.dataList.value.count
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let height: CGFloat = 28

        if indexPath.section == 0 {
            return CGSize(width: QWidthScreen - 32 - 57, height: height)
        }
        let itemTitle = self.viewModel.dataList.value[indexPath.row].label
        let width = NSString(string: itemTitle).boundingRect(with: CGSize(width: CGFloat.greatestFiniteMagnitude, height: 22),
                                                             options: [.usesFontLeading, .usesLineFragmentOrigin],
                                                             attributes: [.font: UIFont.xRegular(11)],
                                                             context: nil).width
        
        return CGSize(width: min(QWidthScreen - 32 - 57, max(32, width + 25 + 10)), height: height)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: 20)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: UICollectionView.elementKindSectionHeader, withReuseIdentifier: "FilterGoodsRightSectionHeaderView", for: indexPath) as! FilterGoodsRightSectionHeaderView
            header.hiddenOpenState(isHidden: true)
            header.titleContentLabel.text = indexPath.section == 0 ? "价格区间" : "筛选"
            return header
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: FilterGoodsRightPriceCell.self, for: indexPath)
            cell.editLowAccomplishBlock = { [weak self] (text) in
                self?.lowPrice = text as? String ?? ""
            }
            cell.editHighLowAccomplishBlock = { [weak self] (text) in
                self?.highPrice = text as? String ?? ""
            }
            cell.lowerTextField.text = self.lowPrice
            cell.highTextField.text = self.highPrice
            return cell
        }
        let cell = collectionView.dequeueReusableCell(withClass: FilterGoodsRightCell.self, for: indexPath)
        cell.titleContentLabel.text = self.viewModel.dataList.value[indexPath.row].label
        cell.updateState(isSelect: self.viewModel.dataList.value[indexPath.row].isSelect)
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == 1 {
            self.viewModel.dataList.value[indexPath.row].isSelect = !self.viewModel.dataList.value[indexPath.row].isSelect
            guard let cell = collectionView.cellForItem(at: indexPath) as? FilterGoodsRightCell else { return }
            cell.updateState(isSelect: self.viewModel.dataList.value[indexPath.row].isSelect)
        }
    }
    
}

