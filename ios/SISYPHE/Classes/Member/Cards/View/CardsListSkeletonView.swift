//
//  CardsListSkeletonView.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import SnapKit
import JXSegmentedView

class CardsListSkeletonView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.headerView,
                          self.cardTotalAmountCell,
                          self.cardListCell,
                          self.cardListCellTwo,
                          self.cardListCellThree])
        self.headerView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(273)
        }
        
        self.cardTotalAmountCell.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.headerView.snp.bottom)
            make.height.equalTo(12+42.fit)
        }
        
        self.cardListCell.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.cardTotalAmountCell.snp.bottom)
            make.height.equalTo(12+217.fit)
        }
        
        self.cardListCellTwo.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.cardListCell.snp.bottom)
            make.height.equalTo(12+217.fit)
        }
        
        self.cardListCellThree.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.cardListCellTwo.snp.bottom)
            make.height.equalTo(12+217.fit)
        }
        
    }
    
    lazy var headerView = CardListHeaderView().then { headerView in
        headerView.headerbackground.image = R.image.card_bottom_skeleton()
        if let imageView = headerView.viewWithTag(100) as? UIImageView {
            imageView.image = R.image.card_top_skeleton()
        }
        
        headerView.addSubview(self.segmentedView)
        self.segmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(42)
            make.bottom.equalToSuperview()
        }
        
        headerView.desLabel.isHidden = true
        let bottomView = UIView()
        bottomView.backgroundColor = UIColor(hex: 0xf2f2f2)
        headerView.addSubview(bottomView)
        bottomView.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(-101)
            make.centerX.equalToSuperview()
            make.width.equalTo(151)
            make.height.equalTo(12)
        }
        
        let middleView = UIView()
        middleView.backgroundColor = UIColor(hex: 0xf2f2f2)
        headerView.addSubview(middleView)
        middleView.snp.makeConstraints { make in
            make.bottom.equalTo(bottomView.snp.top).offset(-3)
            make.centerX.equalToSuperview()
            make.width.equalTo(213)
            make.height.equalTo(12)
        }
        
        let topView = UIView()
        topView.backgroundColor = UIColor(hex: 0xf2f2f2)
        topView.cornerRadius = 2
        headerView.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.bottom.equalTo(middleView.snp.top).offset(-9)
            make.centerX.equalToSuperview()
            make.width.equalTo(170)
            make.height.equalTo(24)
        }
    }
    
    lazy var segmentedView = UIView().then { segmentedView in
        let leftView = UIView()
        leftView.backgroundColor = UIColor(hex: 0xf2f2f2)
        segmentedView.addSubview(leftView)
        leftView.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(-9)
            make.left.equalTo(63.fit)
            make.width.equalTo(72)
            make.height.equalTo(24)
        }
        
        let rightView = UIView()
        rightView.backgroundColor = UIColor(hex: 0xf2f2f2)
        rightView.cornerRadius = 2
        segmentedView.addSubview(rightView)
        rightView.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(-9)
            make.right.equalTo(-63.fit)
            make.width.equalTo(72)
            make.height.equalTo(24)
        }
        
        let lineView = UIView()
        lineView.backgroundColor = UIColor(hex: 0xf2f2f2)
        lineView.cornerRadius = 1
        segmentedView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalTo(16)
            make.width.equalTo((QWidthScreen-32)/2.0)
            make.height.equalTo(2)
        }
    }
    
    lazy var cardTotalAmountCell = CardsNewListTotalAmountCell().then { cell in
        cell.totalAmountLabel.isHidden = true
        cell.familyCountIcon.isHidden = true
        cell.totalAmoutIcon.isHidden = true
        cell.containerView.backgroundColor = UIColor(hex: 0xf2f2f2)
        
        let leftView = UIView()
        leftView.backgroundColor = UIColor.white
        leftView.cornerRadius = 2
        cell.containerView.addSubview(leftView)
        leftView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(20)
            make.width.equalTo(72)
            make.height.equalTo(14)
        }
        
        let rightView = UIView()
        rightView.backgroundColor = UIColor.white
        rightView.cornerRadius = 2
        cell.containerView.addSubview(rightView)
        rightView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(leftView.snp.right).offset(7)
            make.width.equalTo(84)
            make.height.equalTo(18)
        }
        
    }
    
    lazy var cardListCell = CardsListCell().then { cell in
        cell.containerView.image = R.image.cards_list_preload()
        cell.totalAmountLabel.isHidden = true
        cell.lockedTitleLabel.isHidden = true
        cell.lockedImageView.isHidden = true
        cell.statementButton.isHidden = true
    }
    
    lazy var cardListCellTwo = CardsListCell().then { cell in
        cell.containerView.image = R.image.cards_list_preload()
        cell.totalAmountLabel.isHidden = true
        cell.lockedTitleLabel.isHidden = true
        cell.lockedImageView.isHidden = true
        cell.statementButton.isHidden = true
    }
    
    lazy var cardListCellThree = CardsListCell().then { cell in
        cell.containerView.image = R.image.cards_list_preload()
        cell.totalAmountLabel.isHidden = true
        cell.lockedTitleLabel.isHidden = true
        cell.lockedImageView.isHidden = true
        cell.statementButton.isHidden = true
    }
}
