//
//  VirtualActitveBottomContentView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 初音未来 逛店底部 提示


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit


class VirtualActitveBottomContentView: UIView {
    
    var model: ChuYinShopActitiveModel? {
        didSet{
            contentImgView.si.sLoadImageUrlString(path: model?.operationPositionPatternUrl)
        }
    }
    
    //内容
    lazy var contentImgView = UIImageView(image: R.image.cy_tab_tip()).then { imgView in
        imgView.contentMode = .scaleAspectFit
    }
    
    lazy var closeButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setImage(R.image.cy_tab_close(), for: .normal)
        return button
    }()
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    private func viewLayout() {
        addSubviews([contentImgView,closeButton])
        contentImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        bringSubviewToFront(closeButton)
        closeButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16.fit, height: 16.fit))
            make.top.equalToSuperview().offset(8)
            make.right.equalToSuperview().inset(8)
        }
    }
    
    func bind() {
        closeButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.removeSelf()
        }).disposed(by: self.rx.disposeBag)
        
        contentImgView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            if let info = self.model, !info.linkType.isEmpty  {
                QNewLinkType.init(rawValue: info.linkType)?.linkJump(name: info.skipName, skipValue: info.skipValue, subSkipValue:  info.subSkipValue, subSkipType: info.subSkipType, pageName: "逛店广告")
                self.removeSelf()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    func removeSelf() {
        self.removeFromSuperview()
        TabBarViewController.instance.animationTabBar.updateRedPoint(2, true)
        QData.cache.set(string: "\(self.model?.id ?? "")", forKey: QKeys.shopNextActitiveId.rawValue)
    }
    
}
