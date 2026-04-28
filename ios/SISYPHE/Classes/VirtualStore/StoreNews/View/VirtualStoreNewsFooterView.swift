//
//  VirtualStoreNewsFooterView.swift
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


class VirtualStoreNewsFooterView: UICollectionReusableView {
    
    static let size = CGSize(width: QWidthScreen - 32, height: 63 + 14)
    
    var actionBlock: Function?
    
    var disposeBag = DisposeBag()
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        let ovalViewHeight = backgroundOvalView.height
        let ovalViewWidth = backgroundOvalView.width
        let shadowSize: CGFloat = 4
        let contactRect = CGRect(
            x: -shadowSize, y: ovalViewHeight - (shadowSize * 0.2), width: ovalViewWidth + shadowSize * 2,
            height: shadowSize)
        backgroundOvalView.layer.shadowPath = UIBezierPath(rect: contactRect).cgPath
        self.backgroundOvalView.si.roundCorners([.bottomLeft, .bottomRight], radius: 8.0, fillColor: UIColor.white)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        self.addSubviews([backgroundOvalView, moreView])
        
        backgroundOvalView.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalToSuperview()
            maker.height.equalTo(63)
        }
        
        self.moreView.snp.makeConstraints { maker in
            maker.top.equalTo(kMargin)
            maker.centerX.equalToSuperview()
            maker.height.equalTo(24)
            maker.width.equalTo(100)
        }
        
        self.backgroundOvalView.addShadow(
            ofColor: UIColor.adapterColor("6C778D", 0.24),
            radius: 8,
            offset: CGSize.init(width: 0, height: 3),
            opacity: 1)
        self.rxAction()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.rxAction()
    }
    
    func rxAction() {
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.actionBlock?()
        }).disposed(by: self.disposeBag)
    }
    
    lazy var moreView = UIView().then { view in
        view.addSubviews([self.moreLabel, self.moreIMGView])
        self.moreLabel.snp.makeConstraints { maker in
            maker.centerX.centerY.equalToSuperview()
        }
        
        self.moreIMGView.snp.makeConstraints { maker in
            maker.width.height.equalTo(13)
            maker.centerY.equalTo(moreLabel)
            maker.left.equalTo(moreLabel.snp.right).offset(4)
        }
    }
    
    lazy var moreLabel = UILabel().then { label in
        label.font = .xRegular(12)
        if ShareData.instance.toolBarStyle == .travelCustom {
            label.textColor = UIColor.black
        } else {
            label.textColor = .x7A7A7A
        }
        label.text = "查看更多"
    }
    
    private let moreIMGView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        if ShareData.instance.toolBarStyle == .travelCustom {
            imageView.image = EFIconFontSisypheTool.imageArrowRight(color: UIColor.black, size: 14)
        } else {
            imageView.image = EFIconFontSisypheTool.imageArrowRight(color: .x7A7A7A, size: 14)
        }
    }
    
    lazy var backgroundOvalView = UIView()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
