//
//  QLoadActivity.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/14.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import enum SiSYPHEBase.QLoadingType
import UIKit

class QLoadActivity: UIView {
    static let share = QLoadActivity()
    
    /// 全局价值loading的位置
    var showView: UIView?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(backView)
        backView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 90.fit, height: 80.fit))
        }
        backView.addSubview(animationView)
        animationView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 46.fit, height: 28.fit))
        }
        
        animationView.loopMode = .loop
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func loading(_ target: UIView? = nil, _ type: QLoadingType = .white) {
        dismiss()
        if type == .white {
            backView.backgroundColor = UIColor(white: 0, alpha: 0.75)
            animationView.animation = whiteAnmation
        } else {
            backView.backgroundColor = .clear
            animationView.animation = greenAnmation
        }
        
        DispatchQueue.main.async {
            self.animationView.play()
            if let tview = self.showView {
                tview.addSubview(self)
                self.snp.makeConstraints { maker in
                    maker.edges.equalToSuperview()
                }
            } else {
                if let targetView = target ?? self.si.getCurrentVC()?.view {
                    targetView.addSubview(self)
                    self.snp.makeConstraints { maker in
                        maker.edges.equalToSuperview()
                    }
                }
            }
        }
    }
    
    func dismiss() {
        DispatchQueue.main.async {
            self.removeFromSuperview()
        }
    }
    
    var animationView = LottieAnimationView()
    var whiteAnmation = LottieAnimationView.getBaseLibLottieAnimation(imgNmae: "sif_loading_2")
    var greenAnmation = LottieAnimationView.getBaseLibLottieAnimation(imgNmae: "sif_loading_1")
    var backView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(white: 0, alpha: 0.75)
        view.layer.cornerRadius = 14.fit
        view.layer.masksToBounds = true
        return view
    }()
}

// OCR 专用
class QOCRLoadActivity: UIView {
    static let share = QOCRLoadActivity()
    
    var backView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(white: 0, alpha: 0.7)
        view.layer.cornerRadius = 8.fit
        view.layer.masksToBounds = true
        return view
    }()
    
    lazy var descLbl: UILabel = {
        let label = UILabel()
        label.text = "请稍后，正在识别"
        label.textColor = .white
        label.textAlignment = .center
        label.font = .xRegular(12.fit)
        return label
    }()
    
    lazy var active: UIActivityIndicatorView = {
        let acti = UIActivityIndicatorView(style: .medium)
        return acti
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(backView)
        backView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 132.fit, height: 88.fit))
        }
        
        backView.addSubviews([active, descLbl])
        active.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24.fit, height: 24.fit))
            make.top.equalToSuperview().offset(16.fit)
            make.centerX.equalToSuperview()
        }
        
        descLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
            make.bottom.equalToSuperview().inset(16.fit)
            make.height.equalTo(20.fit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func loading(_ target: UIView? = nil) {
        dismiss()
        
        DispatchQueue.main.async {
            if let targetView = target ?? self.si.getCurrentVC()?.view {
                self.active.startAnimating()
                targetView.addSubview(self)
                self.snp.makeConstraints { maker in
                    maker.edges.equalToSuperview()
                }
            }
        }
    }
    
    func dismiss() {
        DispatchQueue.main.async {
            self.removeFromSuperview()
        }
    }
}
