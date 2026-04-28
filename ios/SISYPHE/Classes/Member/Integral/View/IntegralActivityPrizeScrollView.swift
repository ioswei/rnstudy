//
//  IntegralActivityPrizeScrollView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QWidthScreen
import UIKit


class IntegralActivityPrizeScrollView: UIView {
    
    var defaultLayout = HorizontalLeftAlignmentLayout()
    
    var dataSource = [PrizeList]()
    // 6个cell的宽高
    private let singleW6 = (QWidthScreen - 87) / 3
    private let singleH6 = (QWidthScreen - 87) / 3 + 50
    
    // 6个以上cell的宽高
    private let singleW7 = (QWidthScreen - 68) / 3.3
    private let singleH7 = (QWidthScreen - 68) / 3.3 + 50
    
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
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            self.timer.add(to: .main, forMode: .common)
        }
    }
    
    func config(_ data: [PrizeList]) {
        self.dataSource = data

        if self.dataSource.count <= 6 {
            defaultLayout.scrollDirection = .vertical
            defaultLayout.minimumInteritemSpacing = 10 // 水平滚动时，代表纵向距离；垂直滚动时，代表水平距离
            defaultLayout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        } else {

            (self.dataSource[1],self.dataSource[2],self.dataSource[3],self.dataSource[4]) = (self.dataSource[3],self.dataSource[1],self.dataSource[4],self.dataSource[2])


            defaultLayout.scrollDirection = .horizontal
            defaultLayout.minimumLineSpacing = 0 // 水平滚动时，代表水平距离；垂直滚动时，代表纵向距离
            defaultLayout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
            
            marqueeView.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(12)
                make.top.bottom.equalToSuperview()
                make.right.equalToSuperview().offset(-1)
            }
        }
        
        marqueeView.reloadData()
    }
    
    lazy var marqueeView: MarqueeView = {
        let layout = HorizontalLeftAlignmentLayout()
        defaultLayout = layout
  
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: defaultLayout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: IntegralActivityPrizeDetailCell.self)
        
        let view = MarqueeView(frame: .zero, collectionView: collectionView, delegate: self)
        view.backgroundColor = .clear
        view.isScrollManual = true
        return view
    }()
    
    lazy var timer: CADisplayLink = {
        let displayLink = CADisplayLink(target: WeakTimerDelegate(target: self), selector: #selector(scrollToLeft))
        displayLink.preferredFramesPerSecond = 60
        return displayLink
    }()
    
    @objc func scrollToLeft() {
        if dataSource.count > 0 {
            marqueeView.horizontalScroll(0.3)
        }
    }
    
    deinit {
        timer.invalidate()
        DebugLogTool.sprint("销毁--scrollView")
    }
}

extension IntegralActivityPrizeScrollView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if dataSource.count > 6 {
            if dataSource.count % 2 == 0 {
                return dataSource.count + 2
            } else {
                return dataSource.count + 3
            }
        }
        return dataSource.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: IntegralActivityPrizeDetailCell.self, for: indexPath)
        if dataSource.count > 6 {
            if indexPath.item <= dataSource.count - 1 {
                cell.bgView.isHidden = false
                cell.nameLabel.isHidden = false
                cell.config(dataSource[indexPath.item])
            } else {
                cell.bgView.isHidden = true
                cell.nameLabel.isHidden = true
            }
        } else {
            cell.config(dataSource[indexPath.item])
        }
        
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if dataSource.count == 6 {
            return CGSize(width: singleW6, height: singleH6)
        } else {
            return CGSize(width: singleW7, height: singleH7)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if dataSource.count > 6 {
            if indexPath.item <= dataSource.count - 1 {
                showAlertView(item: indexPath.item)
            }
        } else {
            showAlertView(item: indexPath.item)
        }
    }
    
    private func showAlertView(item: Int) {
        let alertView = IntegralWebPopView()
        alertView.prizeModel = dataSource[item]
        alertView.isFromRule = false
        self.si.getCurrentVC()?.view.addSubview(alertView)
        alertView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        alertView.show()
    }
    
}

