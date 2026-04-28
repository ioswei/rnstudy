//
//  SIGoodsDetailWebCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import RxSwift
import SiSYPHEBase
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import UIKit
import WebKit

protocol SIGoodsDetailWebCellDelegate: BaseCellDelegate {
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeLoadingState state: SIWebviewToolEnum)
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeLoadingProgress progress: Double)
    func goodsDetailWebCell(_ cell: UITableViewCell, didChangeHeight height: CGFloat)
}

class SIGoodsDetailWebCell: SIGoodsDetailBaseCell {
    static let cellPlaceholderHeight: CGFloat = 299.0
    
    var cellHeight: CGFloat = SIGoodsDetailWebCell.cellPlaceholderHeight
    
    private var isHeigtBack = false
    
    private weak var webDelegate: SIGoodsDetailWebCellDelegate? {
        delegate as? SIGoodsDetailWebCellDelegate
    }
    
    private var url: String? {
        didSet {
            if oldValue == url {
                return
            }
            webVC.url = url?.removingPercentEncoding
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailWebModel {
                url = model.h5Url
            }
        }
    }
    
    private var webView: WKWebView {
        return webVC.toolsWebView
    }
    
    private var webVC = SIWebviewToolVC()
    
    // MARK: - sys func
    
    override func didMoveToSuperview() {
        super.didMoveToSuperview()
        if let superVC = viewContainingController() {
            superVC.addChild(webVC)
            containerView.addSubview(webVC.view)
            webVC.view.snp.makeConstraints { make in
                make.top.left.right.bottom.equalToSuperview()
            }
            webVC.view.addSubview(loadingPlaceholderView)
            loadingPlaceholderView.backgroundColor = .white
            loadingPlaceholderView.snp.makeConstraints { make in
                make.edges.equalToSuperview()
            }
            lottieView.animation = LottieAnimationView.getBaseLibLottieAnimation(imgNmae: "sif_loading_1")
            
            loadingPlaceholderView.addSubview(lottieView)
            lottieView.play()
            lottieView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalTo(loadingPlaceholderView.snp.top).offset(100)
                make.size.equalTo(CGSize(width: 46.fit, height: 28.fit))
            }
        }
    }
    
    // MARK: - viewLayout
    
    let loadingPlaceholderView = UIView()
    let lottieView = LottieAnimationView()
    
    var observable: NSKeyValueObservation?
    
    override func mounted() {
        webVC.addScriptMessages()
        webVC.delegate = self
        webVC.toolsWebView.scrollView.isScrollEnabled = false
        webVC.toolsWebView.scrollView.bounces = false
        webVC.toolsWebView.scrollView.addObserver(self, forKeyPath: "contentSize", options: .new, context: nil)
        
        /// 监听webview estimatedProgress
        observable = webView.observe(\.estimatedProgress, options: [.new], changeHandler: { [weak self] webView, _ in
            logger.debug("[SIGoodsDetailWebCell] webView.estimatedProgress: \(webView.estimatedProgress)")
            if webView.estimatedProgress >= 1.0 {
                self?.hidePlaceholder()
            }
            self?.webDelegate?.goodsDetailWebCell(self!, didChangeLoadingProgress: webView.estimatedProgress)
        })
    }
    
    override func viewLayout() {
        super.viewLayout()
        selectionStyle = .none
    }
    
    // MARK: - system KVO
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?,
                               change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?)
    {
        // 更具内容的高重置webView视图的高度
        if keyPath == "contentSize" {
            let height = webView.scrollView.contentSize.height
            if height == cellHeight || isHeigtBack || height == 0 || url?.count ?? 0 == 0 {
                return
            }
            cellHeight = height
            webDelegate?.goodsDetailWebCell(self, didChangeHeight: height)
            logger.debug("[SIGoodsDetailWebCell]@@height:\(height)      cellHei:\(self.cellHeight)")
        }
    }
    
    deinit {
        webView.scrollView.removeObserver(self, forKeyPath: "contentSize", context: nil)
    }
}

extension SIGoodsDetailWebCell: SIWebviewToolLoadDelegate {
    func webviewLoadedEnum(_ webenum: SIWebviewToolEnum) {
        switch webenum {
        case .start,
                .finsh,
                .fail,
                .failProvisional:
            break
        }
        webDelegate?.goodsDetailWebCell(self, didChangeLoadingState: webenum)
    }
    
    func webviewPageHeight(_ height: CGFloat) {
        if height == cellHeight {
            return
        }
        logger.debug("[SIGoodsDetailWebCell] webviewPageHeight: \(height)")
        self.cellHeight = height
        webDelegate?.goodsDetailWebCell(self, didChangeHeight: height)
        self.isHeigtBack = true
    }
    
    func hidePlaceholder() {
        logger.info("[SIGoodsDetailWebCell] hidePlaceholder")
        loadingPlaceholderView.removeFromSuperview()
    }
}
