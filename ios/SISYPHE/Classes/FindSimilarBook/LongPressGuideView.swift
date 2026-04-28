//
//  LongPressGuideView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import SiSYPHEBase
import SwiftUI
import UIKit

final class LongPressGuideView: UIView {
    var longPressHandler: (() -> Void)?
    
    var title = "长按试试" {
        didSet {
            titleLabel.text = title
        }
    }
    
    @AppStorage("LongPressGuideView.shouldShow") static var shouldShow = true
    
    static var shoudShowThisLaunch: Bool = true
    
    @AppStorage("LongPressGuideView.lastShowTime") static var lastShowTime: TimeInterval = 0
    
    @AppStorage("LongPressGuideView.showCount") static var showCount: Int = 0
    
    static func reset() {
        showCount = 0
        lastShowTime = 0
        shouldShow = true
        shoudShowThisLaunch = true
    }
    
    static var hasShownToday: Bool {
        Date(timeIntervalSince1970: lastShowTime).isInToday
    }
    
    var hint = "图书封面长按可快速查看相似图书！" {
        didSet {
            hintLabel.text = hint
        }
    }
    
    lazy var lottieView: LottieAnimationView = {
        let view = LottieAnimationView()
        view.contentMode = .scaleAspectFit
        view.loopMode = .loop
        view.animation = LottieAnimation.named("longpress_guide_gesture")
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_01_500()
        return label
    }()
    
    lazy var hintLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_black_3
        label.font = .font_body_03_400()
        return label
    }()
    
    lazy var materialBgView: UIVisualEffectView = {
        let view = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialLight))
        view.cornerRadius = 4
        view.alpha = 0
        view.transform = .init(translationX: 0, y: 30)
        return view
    }()
    
    let bookMaskView = UIView()
    
    init(title: String = "长按试试", hint: String = "图书封面长按可快速查看相似图书！") {
        super.init(frame: .init(x: 0, y: 0, width: 216.sfit, height: 196.sfit))
        self.title = title
        self.hint = hint
        titleLabel.text = title
        hintLabel.text = hint
        
        self.backgroundColor = .clear
        
        bookMaskView.alpha = 0
        bookMaskView.backgroundColor = .black.withAlphaComponent(0.2)
        addSubview(bookMaskView)
        bookMaskView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.width.equalTo(100.sfit + 1)
            make.height.equalTo(150.sfit)
        }
        
        addSubview(lottieView)
        lottieView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(32.sfit)
            make.left.equalToSuperview().offset(16.sfit)
            make.width.equalTo(120.sfit)
            make.height.equalTo(128)
        }
        
        let materialContainerView = UIView()
        addSubview(materialContainerView)
        materialContainerView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(58)
        }
        materialContainerView.shadowRadius = 6
        materialContainerView.shadowColor = .black.withAlphaComponent(0.15)
        materialContainerView.shadowOffset = .init(width: 2, height: 2)
        materialContainerView.shadowOpacity = 1.0
        
        materialContainerView.addSubview(materialBgView)
        materialBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        materialBgView.contentView.addSubview(hintLabel)
        materialBgView.contentView.addSubview(titleLabel)
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(8)
            make.left.equalToSuperview().offset(12)
            make.height.equalTo(22)
        }
        
        hintLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
            make.bottom.equalToSuperview().offset(-8)
            make.left.equalToSuperview().offset(12)
            make.height.equalTo(18)
        }
        
        addGestureRecognizer(UILongPressGestureRecognizer(target: self, action: #selector(longpress(_:))))
        isHidden = true
    }
    
    private static var isShowing = false
    
    @discardableResult
    func showIfNeeded() -> Bool {
        if LongPressGuideView.isShowing {
//            print("[Find Similar] LongPressGuideView isShowing")
            return false
        }
        
        guard LongPressGuideView.shouldShow else {
//            print("[Find Similar] LongPressGuideView.shouldShow is false")
            return false
        }
        
        guard LongPressGuideView.shoudShowThisLaunch else {
//            print("[Find Similar] LongPressGuideView.shoudShowThisLaunch is false")
            return false
        }
        
        LongPressGuideView.shoudShowThisLaunch = false
        LongPressGuideView.showCount += 1
        LongPressGuideView.lastShowTime = Date().timeIntervalSince1970
//        print("[Find Similar] LongPressGuideView.showCount = \(LongPressGuideView.showCount)")
        
        isHidden = false
        superview?.layer.zPosition = 10
        lottieView.play()
        /// 计算提示是否会超出屏幕
        if isRightEdgeCliped {
            materialBgOffsetX = 100.sfit - frame.width
        } else {
            materialBgOffsetX = 0
        }
        
        LongPressGuideView.isShowing = true
        UIView.animate(withDuration: 0.3) {
            self.bookMaskView.alpha = 1.0
            self.materialBgView.alpha = 1.0
            self.materialBgView.transform = .init(translationX: self.materialBgOffsetX, y: 0)
        }
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 5) { [weak self] in
            self?.hide()
            LongPressGuideView.isShowing = false
        }
        
//        print("[Find Similar] LongPressGuideView.showIfNeeded")
        return true
    }
    
    var isRightEdgeCliped: Bool {
        guard let window = UIWindow.key, let superview = superview else {
            return false
        }
        
        let rect = superview.convert(frame, to: window)
        return rect.maxX > window.size.width
    }
    
    var materialBgOffsetX = 0.0
    
    func hide() {
        UIView.animate(withDuration: 0.3) {
            self.bookMaskView.alpha = 0
            self.materialBgView.alpha = 0
            self.materialBgView.transform = .init(translationX: self.materialBgOffsetX, y: 30)
        } completion: { _ in
            self.isHidden = true
            self.superview?.layer.zPosition = 0
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc
    private func longpress(_ gesture: UILongPressGestureRecognizer) {
        switch gesture.state {
        case .possible:
            break
        case .began:
            print("long press guide view")
            longPressHandler?()
            hide()
        case .changed:
            break
        case .ended:
            break
        case .cancelled:
            break
        case .failed:
            break
        case .recognized:
            break
        @unknown default:
            break
        }
    }
    
    override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        bookMaskView.frame.contains(point) || materialBgView.frame.contains(point)
    }
}
