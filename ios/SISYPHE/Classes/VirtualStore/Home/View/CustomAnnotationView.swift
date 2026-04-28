//
//  CustomAnnotationView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import typealias SiSYPHEBase.Function
import Foundation
import MAMapKit


class CustomAnnotationView: MAAnnotationView {
    
    lazy var station = CustomStationView.init(frame: CGRect(x: 0, y: 0, width: 170, height: kNomalHeight))
    lazy var clickBtn = UIButton()
    
    var annotationBlock: Function?
    
    /// 当前门店的活动
    var shopActitive: StoreActivityInfo? {
        didSet {
            shopActitiveIcon = shopActitive?.mapIconUrl
        }
    }
    
    /// 当前门店的活动 - icon
    var shopActitiveIcon: String? {
        didSet {
            if !(shopActitiveIcon?.isEmpty ?? true) {
                station.setupActitive()
                station.actitiveIcon.si.sLoadImageUrlString(path: shopActitiveIcon, placeholder: R.image.store_travel_share_logo())
            }
        }
    }
    
    var polymerizationCount: Int = 1 {
        didSet {
            if polymerizationCount > 1 {
                self.station.icon.image = polyImg
                station.countLabel.isHidden = false
                station.countLabel.text = "\(polymerizationCount)"
                station.countLabel.adjustsFontSizeToFitWidth = true
            } else {
                self.station.icon.image = normalImg
                station.countLabel.isHidden = true
            }
        }
    }
    
    lazy var normalImg = R.image.mirror_locationPoint()
    lazy var largeImg = R.image.mirror_locationPoint_big()
    lazy var polyImg = R.image.mirror_locationPoint_poly()
    let kNomalHeight: CGFloat = 65
    let kBigHeight: CGFloat = 85
    override init!(annotation: MAAnnotation!, reuseIdentifier: String!) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        self.frame = CGRect(x: 0, y: 0, width: 170, height: kNomalHeight)
        station.label.text = annotation.title
        self.addSubview(station)
        self.addSubview(clickBtn)
        clickBtn.snp.remakeConstraints { make in
            make.width.equalTo(80)
            make.height.equalTo(40)
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        
        self.clickBtn.addTarget(self, action: #selector(tapClick), for: .touchUpInside)
        
    }
    
    var tapSelected = false
    @objc func tapClick() { 
        self.annotationBlock?()
    }
    
    func handlyStyle(isLarge: Bool = false) {
        if isLarge {
            UIView.animate(withDuration: 0.75) {
                self.station.icon.image = self.largeImg
                self.station.frame = CGRect(x: 0, y: 0, width: 170, height: self.kBigHeight)
                
            }
            if shopActitive != nil {
                self.station.updateActitive(big: true)
            }
        } else {
            UIView.animate(withDuration: 0.75) {
                self.station.icon.image = self.normalImg
                self.station.frame = CGRect(x: 0, y: 0, width: 170, height: self.kNomalHeight)
            }
            if shopActitive != nil {
                self.station.updateActitive(big: false)
            }
        }
    }
    
    func handlyNomalStyle() {
        self.station.icon.image = self.normalImg
        self.station.frame = CGRect(x: 0, y: 0, width: 170, height: self.kNomalHeight)
    }
    
    /// 根据缩放等级显示 隐藏门店名称等信息
    public func toggleNormalInfoAlpha(hidden: Bool) {
        station.label.isHidden = hidden
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
