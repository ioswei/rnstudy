//
//  ThemeDetailWebCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/29.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import SiSYPHEBase
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import class SiSYPHEBase.Bundle
import UIKit
import WebKit

class ArticleDetailWebCell: BaseCell {
    // 是否 已经埋点过
    var isBuried = false
    
    var cellCanScroll: Bool = false {
        didSet {
            if !cellCanScroll {
                self.webView.scrollView.contentOffset = CGPoint.zero
            }
        }
    }
    
    var pageUrl: String = "" {
        didSet {
            webVC.url = pageUrl
        }
    }
    
    var webView: WKWebView {
        return webVC.toolsWebView
    }
    
    var webVC = SIWebviewToolVC()
    
    lazy var coverView = UIScrollView().then { scrollView in
        scrollView.backgroundColor = .white
        scrollView.addEmptyDataSet(scrollView)
    }
    
    var viewModel = ArticleViewModel()
    var lifeModel = LifeViewModel()
    
    var didFinishLoadWeb: Function?
    var refreshBlock: Function?
    var h5BuyBlock: Function?
    var leveTopActionBlock: Function?
    
    // MARK: - sys func
    
    override func didMoveToSuperview() {
        super.didMoveToSuperview()
        if let superVC = self.viewContainingController() {
            superVC.addChild(webVC)
            contentView.addSubview(webVC.view)
            webVC.view.snp.makeConstraints { make in
                make.edges.equalToSuperview()
            }
        }
    }
    
    // MARK: - func
    
    override func mounted() {
        webVC.originPage = "文章页"
        webVC.addScriptMessages()
        webVC.delegate = self
        webVC.toolsWebView.scrollView.delegate = self
        webVC.toolsWebView.isOpaque = false
        webVC.toolsWebView.scrollView.bounces = false
    }
    
    override func viewLayout() {
        contentView.addSubview(coverView)
        
        // 网络出错默认
        coverView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        self.coverView.emptyTapBlock = { [weak self] () in
            guard let self = self else { return }
            self.refreshBlock?()
        }
    }
}

extension ArticleDetailWebCell: SIWebviewToolLoadDelegate {
    func webviewLoadedEnum(_ webenum: SIWebviewToolEnum) {
        switch webenum {
        case .start:
            break
        case .finsh:
            webviewFinish()
        case .fail:
            webviewLoadFail()
        case .failProvisional:
            webviewLoadFailProvisional()
        }
    }
    
    /// 加载完成
    func webviewFinish() {
        if NetwrokMonitor.shared.status.value == .notReachable {
            webView.isHidden = true
            coverView.isHidden = false
            coverView.si.reloadDataWithStyle(.lost, nil)
            // self.coverView.emptyState = .lost
        } else {
            let regularFamily = "Noto Serif SC Regular"
            let boldFamily = "Noto Serif SC Bold"
            if let bundle = Bundle.getBaseLib("SiSYPHEBase", "SiSYPHEBaseFont"), let regularUrl = bundle.url(forResource: "NotoSerifSC-Regular", withExtension: "otf"),
               let boldUrl = bundle.url(forResource: "NotoSerifSC-Bold", withExtension: "otf") {
                do {
                    let regularData = try Data(contentsOf: regularUrl, options: .mappedIfSafe)
                    let boldData = try Data(contentsOf: boldUrl, options: .mappedIfSafe)
                    let regularEncoding = regularData.base64EncodedString()
                    let boldEncoding = boldData.base64EncodedString()
                    let fontFormat = """
                    var regularCss = '@font-face { font-family: \"%@\"; src: url(data:font/ttf;base64,%@) format(\"truetype\");} .font-sisyphe{font-family: \"%@\";}';
                    var boldCss = '@font-face { font-family: \"%@\"; src: url(data:font/ttf;base64,%@) format(\"truetype\");} .font-sisyphe-bold{font-family: \"%@\";}';
                    var head = document.getElementsByTagName('head')[0],
                    regularStyle = document.createElement('style');
                    boldStyle = document.createElement('style');
                    regularStyle.innerHTML = regularCss;
                    boldStyle.innerHTML = boldCss;
                    head.appendChild(regularStyle);
                    head.appendChild(boldStyle);
                    """
                    let fontScript = String(format: fontFormat, regularFamily, regularEncoding, regularFamily, boldFamily, boldEncoding, boldFamily)
                    webView.evaluateJavaScript(fontScript, completionHandler: nil)
                } catch {
                    DebugLogTool.sprint("\(debugDescription) ===> 获取字体文件出错")
                }
            } else {
                DebugLogTool.sprint("\(debugDescription) ===> 字体文件不存在")
            }
            webView.isHidden = false
            coverView.isHidden = true
            webView.scrollView.subviews.forEach { subview in
                subview.gestureRecognizers?.forEach({ gestureRecognizer in
                    if let tapGestureRecognizer = gestureRecognizer as? UITapGestureRecognizer,
                       tapGestureRecognizer.numberOfTapsRequired == 2 &&
                        tapGestureRecognizer.numberOfTouchesRequired == 1 {
                        subview.removeGestureRecognizer(tapGestureRecognizer)
                    }
                })
            }
            viewModel.webViewLoaded = true
        }
        if didFinishLoadWeb != nil {
            didFinishLoadWeb!()
        }
    }
    
    /// 加载失败
    func webviewLoadFail() {
        webView.isHidden = true
        coverView.isHidden = false
        coverView.si.reloadDataWithStyle(.faild, nil)
        // self.coverView.emptyState = .faild
        if didFinishLoadWeb != nil {
            didFinishLoadWeb!()
        }
    }
    
    /// 加载失败
    func webviewLoadFailProvisional() {
        webView.isHidden = true
        coverView.isHidden = false
        coverView.si.reloadDataWithStyle(.lost, nil)
        //        self.coverView.emptyState = (.lost, { [weak self] () in
        //            guard let self = self else { return }
        //            self.refreshBlock?()
        //        })
        if didFinishLoadWeb != nil {
            didFinishLoadWeb!()
        }
    }
    
    /// 一键加购
    func webviewActionAllBuy() {
        let productCount = viewModel.bookList.value.count
        guard productCount > 0 else {
            return
        }
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        
        h5BuyBlock?()
    }
}

extension ArticleDetailWebCell: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let point = scrollView.contentOffset
        webView.scrollView.contentOffset = CGPoint(x: 0, y: point.y)
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            if scrollView.contentSize.height - scrollView.contentOffset.y == scrollView.frame.size.height {
                if !self.isBuried {
                    self.isBuried = true
                }
            }
        }
        
        if !cellCanScroll {
            webView.scrollView.contentOffset = CGPoint.zero
        }
        if scrollView.contentOffset.y <= 0 {
            cellCanScroll = false
            leveTopActionBlock?()
        }
    }
}
