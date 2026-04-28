//
//  ExclusiveSkeletonView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit

class ExclusiveSkeletonView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = .xFAFAFA
        self.addSubviews([self.topView, self.bannerViewTop, self.bannerViewBottom,
                          self.goodsViewLeftTop, goodsViewRightTop, goodsViewLeftBottom, goodsViewRightBottom])
        let lagreSize = CGSize(width: QWidthScreen-16, height: (QWidthScreen - 16) * (240 / 360))
        let smallWidth = (QWidthScreen-16-8)/2.0
        let smallSize = CGSize(width: smallWidth, height: smallWidth + 52.0)
        self.topView.backgroundColor = .white
        self.topView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(50)
        }
        self.bannerViewTop.snp.makeConstraints { (make) in
            make.top.equalTo(topView.snp.bottom).offset(8)
            make.left.equalTo(8)
            make.right.equalTo(-8)
            make.height.equalTo(lagreSize.height)
        }
        self.goodsViewLeftTop.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.size.equalTo(smallSize)
            make.top.equalTo(self.bannerViewTop.snp.bottom).offset(8)
        }
        self.goodsViewRightTop.snp.makeConstraints { make in
            make.right.equalTo(-8)
            make.size.equalTo(smallSize)
            make.top.equalTo(self.bannerViewTop.snp.bottom).offset(8)
        }
        
        self.goodsViewLeftBottom.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.size.equalTo(smallSize)
            make.top.equalTo(self.goodsViewLeftTop.snp.bottom).offset(8)
        }
        
        self.goodsViewRightBottom.snp.makeConstraints { make in
            make.right.equalTo(-8)
            make.size.equalTo(smallSize)
            make.top.equalTo(self.goodsViewLeftTop.snp.bottom).offset(8)
        }
        
        self.bannerViewBottom.snp.makeConstraints { (make) in
            make.top.equalTo(self.goodsViewRightBottom.snp.bottom).offset(8)
            make.left.equalTo(8)
            make.right.equalTo(-8)
            make.height.equalTo(lagreSize.height)
        }
    }
    lazy var topView = ExclusiveSkeletonTopView()
    lazy var goodsViewLeftTop: ExclusiveSkeletonItemView = ExclusiveSkeletonItemView()
    lazy var goodsViewRightTop: ExclusiveSkeletonItemView = ExclusiveSkeletonItemView()
    lazy var goodsViewLeftBottom: ExclusiveSkeletonItemView = ExclusiveSkeletonItemView()
    lazy var goodsViewRightBottom: ExclusiveSkeletonItemView = ExclusiveSkeletonItemView()
    lazy var bannerViewTop: UIView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        view.si.viewRadius(4)
    }
    lazy var bannerViewBottom: UIView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        view.si.viewRadius(4)
    }
}


class ExclusiveSkeletonItemView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.backgroundView])
        self.backgroundView.addSubviews([self.topView, self.titleView,
                                         self.lableLeftView, self.lableRightView])
        
        self.backgroundView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        self.topView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(-52)
        }
        
        self.titleView.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.top.equalTo(self.topView.snp.bottom).offset(6)
            make.height.equalTo(16)
            make.width.equalTo(87.fit)
        }
        
        self.lableLeftView.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.top.equalTo(self.titleView.snp.bottom).offset(5)
            make.height.equalTo(15)
            make.width.equalTo(62.fit)
        }
        
        self.lableRightView.snp.makeConstraints { make in
            make.left.equalTo(self.lableLeftView.snp.right).offset(4)
            make.top.equalTo(self.titleView.snp.bottom).offset(5)
            make.height.equalTo(15)
            make.width.equalTo(32.fit)
        }
    }
    
    lazy var backgroundView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.si.viewRadius(4)
        return view
    }()
    
    lazy var topView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        return view
    }()
    
    lazy var titleView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        return view
    }()
    
    
    lazy var lableLeftView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        return view
    }()
    
    lazy var lableRightView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf2f2f2)
        return view
    }()
}


class ExclusiveSkeletonTopView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.item1View, self.item2View, self.item3View, self.item4View])
        self.item1View.snp.makeConstraints { make in
            make.height.equalTo(36)
            make.left.equalTo(16)
            make.width.equalTo(52)
            make.bottom.equalTo(-12)
        }
        
        self.item2View.snp.makeConstraints { make in
            make.height.equalTo(36)
            make.left.equalTo(item1View.snp.right).offset(12)
            make.width.equalTo(94)
            make.bottom.equalTo(-12)
        }
        
        self.item3View.snp.makeConstraints { make in
            make.height.equalTo(36)
            make.left.equalTo(item2View.snp.right).offset(12)
            make.width.equalTo(80)
            make.bottom.equalTo(-12)
        }
        
        self.item4View.snp.makeConstraints { make in
            make.height.equalTo(36)
            make.left.equalTo(item3View.snp.right).offset(12)
            make.width.equalTo(80)
            make.bottom.equalTo(-12)
        }
    }
    
    lazy var item1View: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf0f0f0)
        view.si.viewRadius(16)
        return view
    }()
    
    lazy var item2View: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf0f0f0)
        view.si.viewRadius(16)
        return view
    }()
    
    
    lazy var item3View: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf0f0f0)
        view.si.viewRadius(16)
        return view
    }()
    
    lazy var item4View: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0xf0f0f0)
        view.si.viewRadius(16)
        return view
    }()
}
