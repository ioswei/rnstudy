//
//  IndexHomeFirstGuideView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/4/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import RxSwift
import UIKit
import SiSYPHEBase

class IndexHomeFirstGuideView: UIView {

    lazy var centerImgView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.image = R.image.draw_home_first()
    }
    
    lazy var tipLbl = UILabel().then {
        $0.text = "点击壁纸看更多"
        $0.textColor = .white
        $0.font = .xRegular(14)
        $0.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .xBlack(0.2)
        
        rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            //跳转阅历
//            self?.pushYueli()
            QData.cache.set(string: "first", forKey: QKeys.versionUpdateHomeTips.rawValue)
            self?.removeFromSuperview()
        }).disposed(by: self.rx.disposeBag)
        
        initViews()
        setupAnimation()
    }
    
    func pushYueli() {
        let currentModel = FocusViewModel.shared.focusConfigModelVariable.value
        if currentModel.showDate.isEmpty { return }
        let childVC = CherishDrawTopicPreviewVC().si.addNavigation()
        childVC.modalPresentationStyle = .custom
        childVC.transitioningDelegate = SearchTransitionAnimator.instance
        childVC.modalPresentationCapturesStatusBarAppearance = true
        self.si.getCurrentVC()?.present(childVC, animated: true) {
            childVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([centerImgView,tipLbl])
        centerImgView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(245)
            make.centerX.equalToSuperview().offset(-6)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(326)
        }
        
    }
    
    func setupAnimation() {
        DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
            UIView.animate(withDuration: 0.6,
                           delay: 0.0,
                           options: [.autoreverse, .repeat],
                           animations: { () -> Void in
                self.centerImgView.y = 235
                self.centerImgView.transform = CGAffineTransform(scaleX: 0.8, y: 0.8);
            }, completion: nil)
        }
    }
    
}
