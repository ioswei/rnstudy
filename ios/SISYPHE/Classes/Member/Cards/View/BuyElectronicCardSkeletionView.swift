//
//  BuyElectronicCardSkeletionView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/6/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit

import RxCocoa
import SnapKit
import JXSegmentedView

class BuyElectronicCardSkeletionView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xFAFAFA
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.bottom.equalToSuperview()
        }
        
        self.contentView.addSubviews([self.cardListCell,
                          self.cardListCellTwo,
                          self.cardListCellThree])

        self.cardListCell.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(16)
            make.height.equalTo(30+217.fit)
        }
        
        self.cardListCellTwo.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.cardListCell.snp.bottom).offset(16)
            make.height.equalTo(30+36+217.fit)
        }
        
        self.cardListCellThree.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.cardListCellTwo.snp.bottom).offset(16)
            make.height.equalTo(30+217.fit)
        }
    }
    lazy var contentView = UIView()
    lazy var cardListCell = UIView().then { cell in
        cell.backgroundColor = .white
        cell.cornerRadius = 8
        for index in 0 ..< 3 {
            let imageView = UIImageView()
            cell.addSubview(imageView)
            if index == 2 {
                imageView.image =  R.image.cards_list_preload()
                imageView.cornerRadius = 8
                imageView.snp.makeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(217.fit)
                    make.top.equalTo(30)
                }
            } else {
                imageView.backgroundColor = UIColor(hex: 0xf2f2f2)
                switch index {
                case 0:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.left.equalTo(12)
                        make.width.equalTo(140)
                    }
                case 1:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.equalTo(12)
                        make.right.equalTo(-12)
                        make.width.equalTo(74)
                    }
                default:
                    break
                }
            }
        }
    }
    
    lazy var cardListCellTwo = UIView().then { cell in
        cell.backgroundColor = .white
        cell.cornerRadius = 8
        for index in 0 ..< 5 {
            let imageView = UIImageView()
            cell.addSubview(imageView)
            
            if index == 2 {
                imageView.image =  R.image.cards_list_preload()
                imageView.cornerRadius = 8
                imageView.snp.makeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(217.fit)
                    make.top.equalTo(30)
                }
            } else {
                imageView.backgroundColor = UIColor(hex: 0xf2f2f2)
                switch index {
                case 0:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.left.equalTo(12)
                        make.width.equalTo(140)
                    }
                case 1:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.equalTo(12)
                        make.right.equalTo(-12)
                        make.width.equalTo(74)
                    }
                case 3:
                    imageView.cornerRadius = 13
                    imageView.snp.makeConstraints { make in
                        make.left.equalTo(23)
                        make.height.width.equalTo(26)
                        make.bottom.equalTo(-5)
                    }
                case 4:
                    imageView.snp.makeConstraints { make in
                        make.width.equalTo(203)
                        make.height.equalTo(18)
                        make.left.equalTo(63)
                        make.bottom.equalTo(-9)
                    }
                default:
                    break
                }
            }
        }
    }
    
    lazy var cardListCellThree = UIView().then { cell in
        cell.backgroundColor = .white
        cell.cornerRadius = 8
        for index in 0 ..< 3 {
            let imageView = UIImageView()
            cell.addSubview(imageView)
            if index == 2 {
                imageView.image =  R.image.cards_list_preload()
                imageView.cornerRadius = 8
                imageView.snp.makeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(217.fit)
                    make.top.equalTo(30)
                }
            } else {
                imageView.backgroundColor = UIColor(hex: 0xf2f2f2)
                switch index {
                case 0:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.left.equalTo(12)
                        make.width.equalTo(140)
                    }
                case 1:
                    imageView.snp.makeConstraints { make in
                        make.top.equalTo(9)
                        make.height.equalTo(12)
                        make.right.equalTo(-12)
                        make.width.equalTo(74)
                    }
                default:
                    break
                }
            }
        }
    }
}
