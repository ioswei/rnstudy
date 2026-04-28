//
//  BooksPosterPopView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class BooksPosterPopView: UIView {
    
    var image:UIImage = UIImage() {
        didSet {
            self.imageView.image = image
            self.imageView.snp.remakeConstraints { make in
                make.left.top.bottom.right.equalTo(contentView)
                let width = QWidthScreen-48
                let height = image.size.height/CGFloat(image.size.width/(QWidthScreen-48))
                if height > QHeightScreen {
                    make.height.equalTo(QHeightScreen - 200)
                    make.width.equalTo(image.size.width/CGFloat(image.size.height/(QHeightScreen - 200)))
                } else {
                    make.width.equalTo(width)
                    make.height.equalTo(height)
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addGestureRecognizer(self.dismissGestureRecognizer)
        setUpUI()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func dismiss() {
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0)
            self.contentView.alpha = 0
        }) { (_) in
            self.removeFromSuperview()
        }
    }
    
    func show() {
        self.si.getCurrentVC()?.view.addSubview(self)
        self.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0.5)
            self.contentView.alpha = 1
        })
        
    }
    
    private func setUpUI() {
        self.backgroundColor = .xBlack(0)
        self.addSubview(contentView)
        self.addSubview(closeButton)
        
        self.contentView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(24)
            make.right.equalToSuperview().offset(-24)
        }
        
        self.closeButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.contentView.snp.bottom).offset(71)
            make.size.equalTo(CGSize(width: 40, height: 40))
        }
        
        contentView.addSubview(imageView)
        self.imageView.snp.makeConstraints { make in
            make.left.top.bottom.right.equalTo(contentView)
        }
    }
    
    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.alpha = 0
    }
    
    private lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.redemption_pop_close(), for: .normal)
        button.setImage(R.image.redemption_pop_close(), for: .selected)
        button.setImage(R.image.redemption_pop_close(), for: .highlighted)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var imageView = UIImageView().then { view in
    }
    
    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
}

extension BooksPosterPopView: UIGestureRecognizerDelegate {

    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.imageView.frame.contains(point)
    }
    
}
