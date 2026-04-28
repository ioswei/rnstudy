//
//  CardDetailSkeletonView.swift
//  SISYPHE
//
//  Created by awl on 2022/5/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import Then
import SnapKit

class CardDetailSkeletonView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = true
        self.addlayer()
        self.addSubviews([backImageView, sectionView])
        backImageView.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(217.fit)
        }
        sectionView.snp.makeConstraints { make in
            make.top.equalTo(backImageView.snp.bottom).offset(28.fit)
            make.size.equalTo(CGSize(width: 63, height: 18).fit)
            make.left.equalTo(backImageView)
        }
        
        let contentView = UIView()
        contentView.clipsToBounds = true
        self.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(sectionView.snp.bottom).offset(17.fit)
            make.bottom.equalToSuperview()
        }
        
        var tempView = UIView()
        for index in 0..<6 {
            let commentView = self.cellView()
            contentView.addSubview(commentView)
            commentView.snp.makeConstraints { make in
                if index == 0 {
                    make.top.equalToSuperview()
                } else {
                    make.top.equalTo(tempView.snp.bottom).offset(12.fit)
                }
                make.left.right.equalTo(backImageView)
                make.height.equalTo(64.fit)
            }
            tempView = commentView
        }
        

        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var backImageView = UIImageView(image: R.image.card_detail_header_background()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.layer.cornerRadius = 8.0.fit
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var sectionView = self.generateCommentView()

    func cellView() -> UIView {
        let view = UIView()
        view.backgroundColor = UIColor.white
        view.cornerRadius = 2.0.fit
        let leftTitleBlock = self.generateCommentView()
        let leftSubtitleBlock = self.generateCommentView()
        
        let rightTitleBlock = self.generateCommentView()
        let rightSubtitleBlock = self.generateCommentView()
        
        view.addSubviews([leftTitleBlock, leftSubtitleBlock, rightTitleBlock, rightSubtitleBlock])
        leftTitleBlock.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12.fit)
            make.top.equalToSuperview().offset(13.fit)
            make.size.equalTo(CGSize(width: 142, height: 17).fit)
        }
        leftSubtitleBlock.snp.makeConstraints { make in
            make.left.equalTo(leftTitleBlock)
            make.bottom.equalTo(-10)
            make.size.equalTo(CGSize(width: 127, height: 17).fit)
        }
        rightTitleBlock.snp.makeConstraints { make in
            make.right.equalTo(-13.fit)
            make.top.equalTo(leftTitleBlock)
            make.size.equalTo(CGSize(width: 30, height: 17).fit)
        }
        rightSubtitleBlock.snp.makeConstraints { make in
            make.right.equalTo(rightTitleBlock)
            make.bottom.equalTo(leftSubtitleBlock)
            make.size.equalTo(CGSize(width: 105, height: 17).fit)
        }
        return view
    }
    
    func generateCommentView() -> UIView {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xF2F2F2)
        view.cornerRadius = 2.fit
        return view
    }
    
    func addlayer() {
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 1, green: 1, blue: 1, alpha: 1.00).cgColor, UIColor(red: 0.95, green: 0.95, blue: 0.95, alpha: 1.00).cgColor]
        bglayer1.locations = [0, 1]
        bglayer1.frame = CGRect(x: 0, y: -NavBarHeight - 50, width: QWidthScreen, height: QHeightScreen + 50)
        self.layer.addSublayer(bglayer1)
        bglayer1.startPoint = CGPoint(x: 0.50, y: 0.45)
        bglayer1.endPoint = CGPoint(x: 0.50, y: 0.50)
    }

}
