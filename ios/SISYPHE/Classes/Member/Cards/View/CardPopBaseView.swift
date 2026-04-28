//
//  CardPopBaseView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class CardPopBaseView: UIView {
    /// 移除完成回调
    var dismissCompeteBlock: Function?
    
    /// 当前是否展示
    var isCurrentShow = false

    var isbackDismiss = false
    
    var fromCurrentVC: UIViewController?
    
    var backViewHeight: CGFloat = 54 {
        didSet {
            self.backView.snp.remakeConstraints { make in
                make.height.equalTo(self.backViewHeight)
                make.leading.trailing.bottom.equalToSuperview()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func show() {
        isCurrentShow = true
        self.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        if let fromCurrentVC = fromCurrentVC {
            fromCurrentVC.view.addSubview(self)
        } else {
            self.si.getCurrentVC()?.view.addSubview(self)
        }
        
        self.layoutIfNeeded()
        self.backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        self.backgroundColor = .clear
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform.identity
            self.backgroundColor = .xBlack(0.4)
        })
    }
    
    @objc func dismiss() {
        isCurrentShow = false
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.backgroundColor = .clear
        }) { (_) in
            self.removeFromSuperview()
            self.dismissCompeteBlock?()
        }
    }
    
    @objc func gesDismiss() {
        if isbackDismiss {
            self.dismiss()
        }
    }
    
    func backClick() {
        
    }
    
    func viewLayout() {
        self.backgroundColor = .xBlack(0.4)
        self.addSubview(self.backView)
        self.backView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(54)
        }

        self.backView.addSubview(self.checkAllButton)
        self.checkAllButton.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.size.equalTo(CGSize(width: 60, height: 54))
        }

        self.backView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(25)
            maker.height.equalTo(22)
        }

        self.backView.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.titleLabel)
            maker.trailing.equalToSuperview().offset(-12)
            maker.width.height.equalTo(24)
        }
                              
        self.backView.addSubview(self.backButton)
        self.backButton.snp.makeConstraints { (maker) in
              maker.centerY.equalTo(self.titleLabel)
              maker.left.equalToSuperview().offset(12)
              maker.width.height.equalTo(24)
        }
        
        self.addGestureRecognizer(self.dismissGestureRecognizer)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.checkAllButton.si.imagePosition(at: .left, space: 12)
        self.backView.si.roundCorners([.topLeft, .topRight], radius: 12)
    }
    
    // MARK: - lazy properties
    
    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(gesDismiss))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()

    lazy var backView = UIView().then { (view) in
        view.backgroundColor = .white
    }

    lazy var closeButton = UIButton().then { (button) in
        button.setImage(UIImage.init(named: "card_pop_close"), for: .normal)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
        button.isHidden = true
    }
                              
    lazy var backButton = UIButton().then { (button) in
        button.setImage(UIImage.init(named: "card_back_arrow"), for: .normal)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.backClick()
        }).disposed(by: self.rx.disposeBag)
        button.isHidden = true
    }
    
    lazy var checkAllButton: UIButton = {
       let button = UIButton()
        button.isHidden = true
        button.setTitle(R.string.localizable.cartAllButtonTitle(), for: .normal)
        button.setTitle(R.string.localizable.cartAllButtonCancelTitle(), for: .selected)
        button.setTitleColor(.black, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setImage(R.image.ic_selected_n(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .highlighted)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.ic_selected_d(), for: .disabled)
        return button
    }()

    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .black
        label.text = "赠送亲情卡"
        label.font = .xRegular(16)
        label.textAlignment = .center
    }
}

extension CardPopBaseView: UIGestureRecognizerDelegate {

    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer == self.dismissGestureRecognizer {
            return gestureRecognizer.location(in: self.backView).y < 0
        }
        return true
    }
}
