//
//  TravelCustomCaseExploreCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import UIKit


class TravelCustomCaseExploreCell: BaseCell {
    
    override func mounted() {
        self.backgroundColor = .white
        self.clipsToBounds = true
    }
    
    override var model: Any? {
        didSet {
            if let itemModels = model as? [StoreInfoLayoutItemModel] {
                self.models = itemModels
            }
        }
    }
    
    var models: [StoreInfoLayoutItemModel]? {
        didSet {
            self.leftGoodsAreaView.isHidden = true
            self.rightGoodsAreaView.isHidden = true
            if let itemModels = self.models {
                if itemModels.count >= 2 {
                    self.leftGoodsAreaView.isHidden = false
                    self.rightGoodsAreaView.isHidden = false
                    
                    self.leftGoodsAreaView.model = itemModels[0]
                    self.rightGoodsAreaView.model = itemModels[1]
                } else {
                    self.leftGoodsAreaView.isHidden = false
                    self.leftGoodsAreaView.model = itemModels.first
                }
            }
        }
    }
    
    override func bind() {
        self.leftGoodsAreaView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] (_) in
            if let itemModels = self?.models, itemModels.count >= 1 {
                self?.delegate?.action?(model: itemModels[0])
            }
        }).disposed(by: self.rx.disposeBag)
        self.rightGoodsAreaView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] (_) in
            if let itemModels = self?.models, itemModels.count >= 2 {
                self?.delegate?.action?(model: itemModels[1])
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.leftGoodsAreaView)
        self.leftGoodsAreaView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview()
            maker.bottom.equalTo(-16)
            maker.left.equalTo(16)
            maker.right.equalTo(self.snp.centerX).offset(-9)
        }
        
        self.contentView.addSubview(self.rightGoodsAreaView)
        self.rightGoodsAreaView.snp.makeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.left.equalTo(self.snp.centerX).offset(9)
            maker.width.top.bottom.height.equalTo(leftGoodsAreaView)
        }
    }
    lazy var leftGoodsAreaView = TravelCustomSubCaseExploreView()
    lazy var rightGoodsAreaView = TravelCustomSubCaseExploreView()
    
}
