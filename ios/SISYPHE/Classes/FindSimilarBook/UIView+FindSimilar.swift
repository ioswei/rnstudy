//
//  File.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/7.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import RxGesture
import class SiSYPHEBase.SZHNavigationVC
import SwiftUI
import UIKit

protocol FindSimilarBooksProvider: AnyObject {
    var coverURL: URL? { get }
    var name: String { get }
    var spuCode: String { get }
    var spuType: Int { get }
    
    var isValid: Bool { get }
    
    var bookView: UIView? { get }
    var bookViews: [UIView] { get }
}

extension FindSimilarBooksProvider {
    var isValid: Bool { true }
    var bookView: UIView? { nil }
    var bookViews: [UIView] { [] }
}

extension UIView {
    static let impactor = UIImpactFeedbackGenerator(style: .heavy)
    
    func enableFindSimilarBooksGesture(_ provider: FindSimilarBooksProvider) {
        rx.longPressGesture()
            .when(.began)
            .subscribe(onNext: { _ in
                self.findSimilarBooks(provider)
            })
            .disposed(by: rx.disposeBag)
    }
    
    func findSimilarBooks(_ provider: FindSimilarBooksProvider) {
        let sourceView = provider.bookView ?? self
        guard let window = UIWindow.key,
              let superview = sourceView.superview,
              provider.isValid, provider.spuType != 3
        else {
            return
        }
        UIView.impactor.impactOccurred()
        let sourceRect = superview.convert(sourceView.frame, to: window)
        let findView = FindSimilarBooksView(
            name: provider.name,
            spuCode: provider.spuCode,
            coverURL: provider.coverURL,
            sourceRect: sourceRect,
            sourceView: sourceView,
            sourceViews: provider.bookViews
        )
        let vc = UIHostingController(
            rootView: findView
        )
        vc.rootView.dismissHandler = { [weak vc] in
            vc?.dismiss(animated: false)
        }
        let presenter = viewContainingController()
        let nav = SZHNavigationVC(rootViewController: vc)
        nav.modalPresentationStyle = .overCurrentContext
        nav.modalTransitionStyle = .crossDissolve
        vc.view.backgroundColor = .clear
        presenter?.present(nav, animated: false)
        /// 用户触发成功一次后，设置不显示
        LongPressGuideView.shouldShow = false
    }
}
