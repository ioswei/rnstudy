//
//  QModalView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import enum SiSYPHEBase.VerticalAlignment
import UIKit

/// 弹窗位置
enum QModalViewPage {
    case dailyTopic
    case normal
    case takeSweep
    case custom(_ viewController: UIViewController?)
    static func getModalViewPage(_ value: Int? = nil, _ viewController: UIViewController? = nil) ->QModalViewPage?{
        if let viewController = viewController {
            return .custom(viewController)
        }
        if let value = value {
            switch value {
            case 0:
                return .dailyTopic
            case 1:
                return .normal
            case 2:
                return .takeSweep
            default:
                return nil
            }
        }
        return nil
    }
}

class QModalView: UIView {
    /// 移除完成回调
    var dismissCompeteBlock: Function?
    
    var backViewHeight: CGFloat = 54 {
        didSet {
            backView.snp.remakeConstraints { make in
                make.height.equalTo(self.backViewHeight)
                make.leading.trailing.bottom.equalToSuperview()
            }
        }
    }
    
    var isClickBackDismiss = true {
        didSet {
            scrollView?.isScrollEnabled = isClickBackDismiss
        }
    }
    
    var linkPage: QModalViewPage = .normal
    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismissGesture))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
    private lazy var panGestureRecognizer: UIPanGestureRecognizer = {
        let gestureRecognize = UIPanGestureRecognizer(target: self, action: #selector(interactiveDismiss(_:)))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
    var scrollView: UIScrollView? {
        willSet {
            if let scrollView = scrollView {
                scrollView.panGestureRecognizer.removeTarget(self, action: #selector(scrollViewPanStateChanged(_:)))
                scrollView.removeObserver(self, forKeyPath: "contentOffset")
            }
        }
        didSet {
            if let scrollView = scrollView {
                scrollView.panGestureRecognizer.addTarget(self, action: #selector(scrollViewPanStateChanged(_:)))
                scrollView.addObserver(self, forKeyPath: "contentOffset", options: [.new], context: nil)
                if scrollView is UICollectionView {
                    // 如果内容不足以滚动，则允许 modal 本身响应 panGestureRecognizer UICollectionView内容不足时，不会有有弹性
                    if scrollView.contentSize.height <= scrollView.frame.height {
                        panGestureRecognizer.isEnabled = true
                    } else {
                        panGestureRecognizer.isEnabled = false
                    }
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        translatesAutoresizingMaskIntoConstraints = false
        viewLayout()
        rxActions()
        
        QNotification.addObserver(self, selector: #selector(dismiss), name: QNotificationKey.closePopView.name, object: nil)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func willMove(toSuperview newSuperview: UIView?) {
        super.willMove(toSuperview: newSuperview)
        if scrollView == nil {
            if let scrollView = backView.subviews.first(where: { $0.isKind(of: UIScrollView.self) }) as? UIScrollView {
                self.scrollView = scrollView
            }
        }
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?,
                               change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?)
    {
        guard let contentOffset = change?[.newKey] as? CGPoint,
              let scrollView = object as? UIScrollView else { return }
        let translate = contentOffset.y
        if translate < 0 {
            if scrollView.isTracking {
                backView.transform.ty -= translate
                scrollView.contentOffset.y = 0
            }
        } else if translate > 0 {
            if backView.transform.ty > 0 && scrollView.isTracking {
                let transform = backView.transform.ty - translate
                backView.transform.ty = max(0, transform)
                scrollView.contentOffset.y = 0
            }
        }
    }
    
    func rxActions() {
        addGestureRecognizer(dismissGestureRecognizer)
        addGestureRecognizer(panGestureRecognizer)
    }
    
    @objc func interactiveDismiss(_ gestureRecognizer: UIPanGestureRecognizer) {
        let translate = gestureRecognizer.translation(in: backView).y
        
        // 判断 scrollView 是否在顶部，或者内容不足以滚动
        let isAtTop = scrollView?.contentOffset.y ?? 0 <= 0
        let canScroll = (scrollView?.contentSize.height ?? 0) > (scrollView?.frame.height ?? 0)
        
        if canScroll && !isAtTop {
            return  // 让 scrollView 处理滚动，不触发关闭
        }
        
        switch gestureRecognizer.state {
        case .began, .changed:
            backView.transform.ty = max(0, translate)
        case .ended, .cancelled:
            let threshold = backView.height * 0.3
            if translate >= threshold {
                dismiss()
                gestureRecognizerDimiss()
            } else {
                UIView.animate(withDuration: 0.15) {
                    self.backView.transform = .identity
                }
            }
        default:
            break
        }
    }
    
    
    @objc func scrollViewPanStateChanged(_ gestureRecognizer: UIPanGestureRecognizer) {
        let state = gestureRecognizer.state
        switch state {
        case .ended, .cancelled, .failed:
            let transform = backView.transform.ty
            if transform > 0 {
                let threshold = backView.height * 0.3
                if transform >= threshold {
                    dismiss()
                    gestureRecognizerDimiss()
                } else {
                    UIView.animate(withDuration: 0.15) {
                        self.backView.transform = .identity
                    }
                    scrollView?.contentOffset.y = 0
                }
            }
        default:
            break
        }
    }
    
    /// 手势关闭---可重写该方法获取到手势关闭
    func gestureRecognizerDimiss() {}
    
    func show() {
        switch linkPage {
        case .dailyTopic:
            guard let currentVC = si.getCurrentVC() else { return }
            currentVC.view.addSubview(self)
        case .normal:
            guard let window = UIWindow.key else { return }
            window.addSubview(self)
        case .takeSweep:
            // 扫码
            TabBarViewController.instance.view.addSubview(self)
        case .custom(let viewController):
            if let viewController = viewController {
                viewController.view.addSubview(self)
            } else {
                guard let window = UIWindow.key else { return }
                window.addSubview(self)
            }
        }
        snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        layoutIfNeeded()
        backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        backgroundColor = .clear
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform.identity
            self.backgroundColor = .xBlack(0.4)
        })
    }
    
    @objc func dismissGesture() {
        if isClickBackDismiss {
            dismiss()
        }
        gestureRecognizerDimiss()
    }
    
    @objc func dismiss() {
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.backgroundColor = .clear
        }) { _ in
            self.removeFromSuperview()
            self.dismissCompeteBlock?()
        }
    }
    
    /// 带回调的移除方法
    /// - Parameter backBlock: 动画完成回调
    func dismissCompete(backBlock: (() -> Void)? = nil) {
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.backgroundColor = .clear
        }) { _ in
            backBlock?()
        }
    }
    
    func viewLayout() {
        backgroundColor = .xBlack(0.4)
        
        addSubview(backView)
        backView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(54)
        }
        
        backView.addSubview(checkAllButton)
        checkAllButton.snp.makeConstraints { maker in
            maker.top.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.size.equalTo(CGSize(width: 60, height: 54))
        }
        
        backView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(16)
            maker.height.equalTo(20)
        }
        
        backView.addSubview(lineView)
        lineView.snp.makeConstraints { maker in
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(18)
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(1)
        }
        
        backView.addSubview(closeButton)
        closeButton.snp.makeConstraints { maker in
            maker.centerY.equalTo(self.titleLabel)
            maker.trailing.equalToSuperview().offset(-16)
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        backView.si.roundCorners([.topLeft, .topRight], radius: 12)
        checkAllButton.si.imagePosition(at: .left, space: 12)
    }
    
    // MARK: - lazy properties
    
    lazy var backView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.ic_pop_close(), for: .normal)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.contentVerticalAlignment = .top
        button.contentHorizontalAlignment = .right
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.dismiss()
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
    
    lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(16)
        label.textAlignment = .center
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = .xBlack(0.08)
        view.clipsToBounds = true
        view.isHidden = true
    }
    
    deinit {
        if let scrollView = self.scrollView, scrollView.isScrollEnabled {
            scrollView.panGestureRecognizer.removeTarget(self, action: #selector(scrollViewPanStateChanged(_:)))
            scrollView.removeObserver(self, forKeyPath: "contentOffset")
        }
        QNotification.removeObserver(self, name: QNotificationKey.closePopView.name, object: nil)
    }
}

extension QModalView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer == dismissGestureRecognizer {
            return gestureRecognizer.location(in: backView).y < 0
        }
        if gestureRecognizer == panGestureRecognizer {
            if scrollView is UICollectionView {
                let isAtTop = scrollView?.contentOffset.y ?? 0 <= 0
                let canScroll = (scrollView?.contentSize.height ?? 0) > (scrollView?.frame.height ?? 0)
                
                return !canScroll || isAtTop  // 仅当 scrollView 不可滚动或已在顶部时允许拖拽关闭
            }
            return gestureRecognizer.location(in: backView).y > 0
        }
        return true
    }
}
