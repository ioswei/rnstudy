//
//  FloatingDebugButton.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/7/3.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG

import FLEX
import PulseUI
import SwiftUI
import UIKit

class FloatingWindow: UIWindow {
    
    // 目标：确保只有按钮的点击生效，其他区域的点击被穿透
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        // 1. 检查是否有可以响应的 view
        let hitView = super.hitTest(point, with: event)
        
        // 2. 如果点击的 view 是 self（意味着点击在空白处），则不拦截
        if hitView == self {
            return nil // 允许点击事件传递到下层
        }
        
        // 3. 如果点击的是按钮 (或其子视图)，则响应事件
        return hitView
    }
}

class FloatingDebugButton: UIView {
    static let shared = FloatingDebugButton()
    
    var hostWindow: FloatingWindow?
    
    let rootViewContainer = UIViewController()
    
    func show() {
        if window == nil {
            let window = FloatingWindow(frame: UIScreen.main.bounds)
            window.addSubview(self)
            snp.makeConstraints { make in
                make.edges.equalToSuperview()
            }
            hostWindow = window
            hostWindow?.windowScene = UIWindow.key?.windowScene
            hostWindow?.windowLevel = .alert
            hostWindow?.isHidden = false
        }
        isHidden = false
    }
    
    func bringToFront() {
        window?.bringSubviewToFront(self)
    }
    
    var isShowing = true {
        didSet {
            if isShowing {
                isHidden = false
            } else {
                isHidden = true
            }
        }
    }
    
    private let effectView = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialDark))
    
    lazy var button: UIButton = {
        let button = UIButton(type: .custom)
        button.backgroundColor = .clear
        let largeConfig = UIImage.SymbolConfiguration(pointSize: 30, weight: .regular, scale: .unspecified)
        button.tintColor = .white
        button.setImage(UIImage(systemName: "gear", withConfiguration: largeConfig), for: .normal)
        button.setImage(UIImage(systemName: "gear", withConfiguration: largeConfig), for: .selected)
        button.addTarget(self, action: #selector(buttonDidClick(_:)), for: .touchUpInside)
        button.addGestureRecognizer(UILongPressGestureRecognizer(target: self, action: #selector(handleLongPress(_:))))
        return button
    }()
    
    lazy var pulseButton: UIVisualEffectView = {
        let button = UIButton(type: .custom)
        button.backgroundColor = .clear
        let largeConfig = UIImage.SymbolConfiguration(pointSize: 30, weight: .regular, scale: .unspecified)
        button.tintColor = .white
        button.setImage(UIImage(systemName: "network", withConfiguration: largeConfig), for: .normal)
        button.setImage(UIImage(systemName: "network", withConfiguration: largeConfig), for: .selected)
        button.addTarget(self, action: #selector(pulseButtonDidClick(_:)), for: .touchUpInside)
        
        let effectView = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialDark))
        effectView.layer.cornerRadius = 28
        effectView.clipsToBounds = true
        effectView.contentView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        effectView.alpha = 0
        effectView.transform = .init(translationX: 0, y: 56 + 12)

        return effectView
    }()
    
    @objc
    private func pulseButtonDidClick(_ sender: UIButton) {
        impactor.impactOccurred()
        let hostViewController = UIHostingController(rootView: ConsoleView())
        QLink.getCurrentVC()?.present(UINavigationController(rootViewController: hostViewController), animated: true)
    }
    
    lazy var hideAllButton: UIVisualEffectView = {
        let button = UIButton(type: .custom)
        button.backgroundColor = .clear
        let largeConfig = UIImage.SymbolConfiguration(pointSize: 30, weight: .regular, scale: .unspecified)
        button.tintColor = .white
        button.setImage(UIImage(systemName: "eye.slash", withConfiguration: largeConfig), for: .normal)
        button.setImage(UIImage(systemName: "eye.slash", withConfiguration: largeConfig), for: .selected)
        button.addTarget(self, action: #selector(hideButtonDidClick(_:)), for: .touchUpInside)
        
        let effectView = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialDark))
        effectView.layer.cornerRadius = 28
        effectView.clipsToBounds = true
        effectView.contentView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        effectView.alpha = 0
        effectView.transform = .init(translationX: 0, y: -56 - 12)
        
        return effectView
    }()
    
    @objc
    private func hideButtonDidClick(_ sender: UIButton) {
        impactor.impactOccurred()
        hideButton()
    }
    
    lazy var flexButton: UIVisualEffectView = {
        let button = UIButton(type: .custom)
        button.backgroundColor = .clear
        let largeConfig = UIImage.SymbolConfiguration(pointSize: 30, weight: .regular, scale: .unspecified)
        button.tintColor = .white
        button.setImage(UIImage(systemName: "f.square", withConfiguration: largeConfig), for: .normal)
        button.setImage(UIImage(systemName: "f.square", withConfiguration: largeConfig), for: .selected)
        button.addTarget(self, action: #selector(flexButtonDidClick(_:)), for: .touchUpInside)
        
        let effectView = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialDark))
        effectView.layer.cornerRadius = 28
        effectView.clipsToBounds = true
        effectView.contentView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        effectView.alpha = 0
        effectView.transform = .init(translationX: -56 - 12, y: 0)
        
        return effectView
    }()
    
    @objc
    private func flexButtonDidClick(_ sender: UIButton) {
        impactor.impactOccurred()
        FLEXManager.shared.toggleExplorer()
    }
    
    private let productImageView = UIImageView()
    
    private let impactor = UIImpactFeedbackGenerator(style: .medium)
    @objc
    private func buttonDidClick(_ sender: UIButton) {
        impactor.impactOccurred()
        DebugSettingsView.show()
    }
    
    fileprivate var isShowAlert = false
    
    var showAllButton: Bool = false {
        didSet {
            if showAllButton {
                UIView.animate(withDuration: 0.3) {
                    self.pulseButton.alpha = 1
                    self.pulseButton.transform = .identity
                    self.hideAllButton.alpha = 1
                    self.hideAllButton.transform = .identity
                    self.flexButton.alpha = 1
                    self.flexButton.transform = .identity
                }
            } else {
                UIView.animate(withDuration: 0.3) {
                    self.pulseButton.alpha = 0
                    self.pulseButton.transform = .init(translationX: 0, y: 56 + 12)
                    self.hideAllButton.alpha = 0
                    self.hideAllButton.transform = .init(translationX: 0, y: -56 - 12)
                    self.flexButton.alpha = 0
                    if self.effectView.frame.origin.x < UIScreen.main.bounds.width * 0.5 {
                        self.flexButton.transform = .init(translationX: -56 - 12, y: 0)
                    } else {
                        self.flexButton.transform = .init(translationX: 56 + 12, y: 0)
                    }
                }
            }
        }
    }
    
    @objc
    private func handleLongPress(_ gesture: UILongPressGestureRecognizer) {
        if gesture.state == .recognized {
            impactor.impactOccurred()
            showAllButton.toggle()
        }
    }
    
    func hideButton() {
        let alert = UIAlertController(title: "提示", message: "是否隐藏悬浮按钮?", preferredStyle: .alert)
        alert.addAction(title: "取消",
                        style: .default,
                        isEnabled: true)
        { _ in
            self.isShowAlert = false
        }
        alert.addAction(title: "确定",
                        style: .destructive,
                        isEnabled: true)
        { _ in
            self.isShowAlert = false
            self.removeFromSuperview()
        }

        QLink.getCurrentVC()?.present(alert, animated: true) {
            self.isShowAlert = true
        }
    }
    
    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError()
    }
    
    @objc var flexManager = FLEXManager.shared
    
    private init() {
        super.init(frame: .zero)
        setup()
        
        addObserver(self, forKeyPath: "flexManager.explorerWindow.hidden", options: .new, context: nil)
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        if keyPath == "flexManager.explorerWindow.hidden" {
            if let hidden = change?[.newKey] as? Bool {
                isHidden = !hidden
            }
        }
    }
    
    private var isFirstLoad = true

    func setup() {
        addSubview(pulseButton)
        pulseButton.frame = .init(x: 4, y: UIScreen.main.bounds.height - 4 - 56 - 12, width: 56, height: 56)
        addSubview(hideAllButton)
        hideAllButton.frame = .init(x: 4, y: UIScreen.main.bounds.height - 4 + 56 + 12, width: 56, height: 56)
        addSubview(flexButton)
        flexButton.frame = .init(x: 4 + 12 + 56, y: UIScreen.main.bounds.height - 4, width: 56, height: 56)
        
        addSubview(effectView)
        effectView.frame = .init(x: 4, y: UIScreen.main.bounds.height - 4, width: 56, height: 56)
        effectView.layer.cornerRadius = 10
        effectView.clipsToBounds = true
        effectView.contentView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        button.addSubview(productImageView)
        productImageView.contentMode = .scaleAspectFill
        productImageView.snp.makeConstraints { maker in
            maker.right.bottom.equalToSuperview().offset(-4)
            maker.width.height.equalTo(12)
        }
        let panner = UIPanGestureRecognizer(target: self, action: #selector(panDidFire(_:)))
        button.addGestureRecognizer(panner)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        if isFirstLoad {
            isFirstLoad = false
            effectView.center = sockets[socketIndex]
        } else {
            snapButtonToSocket()
        }
    }

    @objc func panDidFire(_ gesture: UIPanGestureRecognizer) {
        let offset = gesture.translation(in: self)
        gesture.setTranslation(.zero, in: self)
        var center = effectView.center
        center.x += offset.x
        center.y += offset.y
        effectView.center = center
        pulseButton.center = .init(x: center.x, y: center.y - 56 - 12)
        hideAllButton.center = .init(x: center.x, y: center.y + 56 + 12)
        if effectView.frame.origin.x < UIScreen.main.bounds.width * 0.5 {
            flexButton.center = .init(x: center.x + 56 + 12, y: center.y)
        } else {
            flexButton.center = .init(x: center.x - 56 - 12, y: center.y)
        }

        if gesture.state == .began {
        } else if gesture.state == .ended || gesture.state == .cancelled {
            UIView.animate(withDuration: 0.3, delay: 0.0, options: .curveEaseInOut) {
                self.snapButtonToSocket()
            } completion: { _ in
            }
        }
    }

    private func snapButtonToSocket() {
        var bestSocket = CGPoint.zero
        var distanceToBestSocket = CGFloat.infinity
        let center = effectView.center
        var minIndex = 0
        for index in sockets.indices {
            let socket = sockets[index]
            let distance = hypot(center.x - socket.x, center.y - socket.y)
            if distance < distanceToBestSocket {
                distanceToBestSocket = distance
                bestSocket = socket
                minIndex = index
            }
        }
        effectView.center = bestSocket
        pulseButton.center = .init(x: bestSocket.x, y: bestSocket.y - 56 - 12)
        hideAllButton.center = .init(x: bestSocket.x, y: bestSocket.y + 56 + 12)
        if effectView.frame.origin.x < UIScreen.main.bounds.width * 0.5 {
            flexButton.center = .init(x: bestSocket.x + 56 + 12, y: bestSocket.y)
        } else {
            flexButton.center = .init(x: bestSocket.x - 56 - 12, y: bestSocket.y)
        }
        socketIndex = minIndex
    }
    
    @AppStorage("FloatingDebugButton.socketIndex")
    private var socketIndex: Int = 1

    private var sockets: [CGPoint] {
        let buttonSize = button.bounds.size
        let rect = bounds.insetBy(dx: 4 + buttonSize.width / 2, dy: 44 + buttonSize.height / 2)
        let sockets: [CGPoint] = [
            CGPoint(x: rect.minX, y: rect.minY),
            CGPoint(x: rect.minX, y: rect.maxY),
            CGPoint(x: rect.maxX, y: rect.minY),
            CGPoint(x: rect.maxX, y: rect.maxY),
            CGPoint(x: rect.midX, y: rect.maxY),
            CGPoint(x: rect.midX, y: rect.minY),
            CGPoint(x: rect.minX, y: rect.midY),
            CGPoint(x: rect.maxX, y: rect.midY),
            CGPoint(x: rect.minX, y: rect.midY * 0.5),
            CGPoint(x: rect.maxX, y: rect.midY * 0.5),
            CGPoint(x: rect.minX, y: rect.midY * 1.5),
            CGPoint(x: rect.maxX, y: rect.midY * 1.5)
        ]
        return sockets
    }
    
    override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        if showAllButton {
            return effectView.frame.contains(point) ||
                pulseButton.frame.contains(point) ||
                flexButton.frame.contains(point) ||
                hideAllButton.frame.contains(point)
        } else {
            return effectView.frame.insetBy(dx: -10, dy: -10).contains(point)
        }
    }
    
    @objc
    func lookin_shouldCaptureImage() -> Bool {
        return false
    }
}

#endif
