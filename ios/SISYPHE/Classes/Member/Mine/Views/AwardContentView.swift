//
//  AwardContentView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit

class AwardContentView: UIView {

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    var refreshBlock: Function?

    func viewLayout() {


    }
    lazy var miniHeight:CGFloat = 476
    lazy var viewHeight:CGFloat = 476

    func layoutSubContent(model: AwardModel) {
    
        self.subviews.forEach ({
            if $0.isKind(of: AwardItemView.self) {
                $0.removeFromSuperview()
            }
        })

        let modelArray = model.data
        
        let originX: CGFloat = 16
        
        /// 标签起始Y坐标
        let originY: CGFloat = 16
        // (QWidthScreen - 32 * 2 - 88 * 3) / 2
        let marginX: CGFloat = (QWidthScreen - 328) / 2
        let marginY: CGFloat = 16
        
        var lastItem:AwardItemView = AwardItemView()
        
        for (index, item) in modelArray.enumerated() {
            
            let horizontal:Int = index % 3
            
            let vertical:Int = index / 3
            
            let itemViewX = originX + (AwardItemView.itemSize.width + marginX) * CGFloat(horizontal)
            let itemViewY = originY + (AwardItemView.itemSize.height + marginY) * CGFloat(vertical)
            
            let itemView = AwardItemView()
            itemView.tag = index
            itemView.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                if item.light {
                    AwardShareAlertView(type: .get, model: item).show() { [weak self] in //分享回调
                        self?.share(awardDetail: item, share: item.getShareModel())
                    }
                } else {
                    if !item.more {
                        AwardShareAlertView(type: .notGet, model: item).show() {  //分享回调
                            QNewLinkType.init(rawValue: item.linkType.rawValue)?.linkJump(name: "", skipValue: item.skipValue, subSkipValue: "", subSkipType: 0, pageName: "我的勋章")
                        }
                    }
                    
                }
            }).disposed(by: self.rx.disposeBag)
            self.addSubview(itemView)
            itemView.snp.remakeConstraints { make in
                make.left.equalTo(itemViewX)
                make.top.equalTo(itemViewY)
                make.size.equalTo(AwardItemView.itemSize)
            }
            itemView.model = item
            lastItem = itemView
        }
        
        self.layoutIfNeeded()
        
        let maxY = lastItem.frame.maxY + 16
        if maxY > miniHeight {
            viewHeight = maxY
        } else {
            viewHeight = miniHeight
        }
        
        self.refreshBlock?()

    }
    var shareViewKit: ImageViewShareKit?
    func share(awardDetail: AwardDetailModel, share: ShareModel) {
        let shareViewKit = ImageViewShareKit().then { kit in
                kit.shareViewStyle = .readActivityCardShareChannal
            }
        self.shareViewKit = shareViewKit
        self.shareViewKit?.shareModel = share
        self.shareViewKit?.showCardType(cardType: awardDetail.is30Year() ? .yearsAward : .award)
    }


}
