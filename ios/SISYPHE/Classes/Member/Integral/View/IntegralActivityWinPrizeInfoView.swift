//
//  IntegralActivityWinPrizeInfoView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖奖池 - 中奖信息纵向轮播view


import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QWidthScreen
import UIKit

class IntegralActivityWinPrizeInfoView: UIView {
        
    // 数据源
    var dataArr = [WinListModel]()
    
    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .clear
        addSubview(marqueeView)
        marqueeView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(17)
            make.top.bottom.equalToSuperview()
        }
        
        // 上下加2个蒙层
        addGradientView(bounds: CGRect(x: 0, y: 0, width: QWidthScreen - 52, height: 12), color1: .adapterColor("#EFF9EA", 1.0), color2: .adapterColor("#EDF8EA", 0))
        addGradientView(bounds: CGRect(x: 0, y: 43, width: QWidthScreen - 52, height: 12), color1: .adapterColor("#EDF8EA", 0), color2: .adapterColor("#EFF9EA", 1.0))
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            self.timer.add(to: .main, forMode: .common)
        }
    }
    
    // 蒙层
    private func addGradientView(bounds: CGRect, color1: UIColor, color2: UIColor) {
        let gradientLayer = CAGradientLayer()
        gradientLayer.frame = bounds
        gradientLayer.colors = [color1.cgColor, color2.cgColor]
        marqueeView.layer.addSublayer(gradientLayer)
    }
    
    lazy var marqueeView: MarqueeView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.minimumLineSpacing = 0 // 纵
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
  
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: IntegralActivityWinPrizeInfoCell.self)
        
        let view = MarqueeView(frame: .zero, collectionView: collectionView, delegate: self)
        view.backgroundColor = .clear
        view.isScrollManual = false
        return view
    }()
    
    lazy var timer: CADisplayLink = {
        let displayLink = CADisplayLink(target: WeakTimerDelegate(target: self), selector: #selector(scrollToTop))
        displayLink.preferredFramesPerSecond = 60
        return displayLink
    }()
    
    @objc func scrollToTop() {
        if dataArr.count > 0 {
            marqueeView.verticalScroll(0.3)
        }
    }
    
    deinit {
        timer.invalidate()
        DebugLogTool.sprint("销毁--IntegralActivityWinInfoView")
    }
}

extension IntegralActivityWinPrizeInfoView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataArr.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: IntegralActivityWinPrizeInfoCell.self, for: indexPath)
        cell.config(dataArr[indexPath.item])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout,
        sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: QWidthScreen - 34, height: 37)
    }
}
