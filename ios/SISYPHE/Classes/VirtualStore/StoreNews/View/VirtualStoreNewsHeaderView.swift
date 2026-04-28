//
//  VirtualStoreNewsHeaderView.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin

import UIKit
import SnapKit


class VirtualStoreNewsHeaderView: UICollectionReusableView {
    
    static let size = CGSize(width: QWidthScreen, height: 42 + 14)
    
    var actionClosure: Function?
    var disposeBag = DisposeBag()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([backgroundOvalView, imageView, tagImageView])
        imageView.addSubviews([monthLabel, dayLabel])
        
        backgroundOvalView.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(22)
            maker.bottom.equalToSuperview()
        }
        
        imageView.snp.makeConstraints { maker in
            maker.left.equalTo(29)
            maker.width.equalTo(71)
            maker.height.equalTo(42)
            maker.top.equalToSuperview()
        }
        
        tagImageView.snp.makeConstraints { make in
            make.left.equalTo(imageView.snp.right).offset(-13)
            make.top.bottom.equalTo(imageView)
            make.width.equalTo(55)
        }
        
        monthLabel.snp.makeConstraints { maker in
            maker.centerX.equalTo(15)
            maker.centerY.equalToSuperview().offset(-1)
            maker.width.equalTo(10)
        }
        
        dayLabel.snp.makeConstraints { maker in
            maker.centerX.equalTo(36 + 9)
            maker.centerY.equalToSuperview()
        }
        
        self.rxAction()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.rxAction()
    }
    
    func rxAction() {
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.actionClosure?()
        }).disposed(by: self.disposeBag)
    }
    
    var timeTuple: (monthStr: String, dayStr: String, section: Int) = ("", "", 0) {
        didSet {
            dayLabel.text = timeTuple.dayStr
            
            if ShareData.instance.toolBarStyle == .travelCustom {
                if timeTuple.section == 0 {
                    imageView.image = R.image.store_travel_news_time_new()
                } else {
                    imageView.image = R.image.store_travel_news_time_list()
                }
            } else {
                if timeTuple.section == 0 {
                    imageView.image = R.image.store_news_time_new()
                } else {
                    imageView.image = R.image.store_news_time_list()
                }
            }
            
            
            if timeTuple.monthStr.count >= 3 {
                monthLabel.font = .xMedium(8)
                monthLabel.text = timeTuple.monthStr
                monthLabel.si.setActualLineHeight(lineHeight: 2.5, textAlignment: .center)
                monthLabel.snp.updateConstraints { maker in
                    maker.centerY.equalToSuperview().offset(-1)
                }
            } else {
                monthLabel.font = .xMedium(10)
                monthLabel.text = timeTuple.monthStr
                monthLabel.si.setActualLineHeight(lineHeight: 6.5, textAlignment: .center)
                monthLabel.snp.updateConstraints { maker in
                    maker.centerY.equalToSuperview()
                }
            }
            
        }
    }
    
    lazy var backgroundOvalView = UIView()
    
    lazy var imageView = UIImageView(image: R.image.store_news_time_new())
    
    lazy var tagImageView = UIImageView(image: R.image.store_news_time_tag())
    
    lazy var monthLabel = UILabel().then { label in
        label.font = .xMedium(10)
        label.textColor = .white
        label.text = ""
        label.numberOfLines = 0
    }
    
    lazy var dayLabel = UILabel().then { label in
        label.font = .xMedium(18)
        label.textColor = .x333333
        label.text = "18"
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        backgroundOvalView.si.roundCorners([.topLeft, .topRight], radius: 8.0, fillColor: UIColor.white)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
