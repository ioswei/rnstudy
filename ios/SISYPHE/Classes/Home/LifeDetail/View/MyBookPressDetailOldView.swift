//
//  MyBookPressDetailView.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUrlRoutes
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.kMargin
import UIKit
import WebKit


class MyBookPressDetailOldView: QModalView {
    let actionAuthorDetailsClick = "authorDetails"
    let actionPressDetailsClick = "pressGoodsList"
    var model: LifeModel?
    var url: String? {
        didSet {
            if oldValue != url, url != nil {
                self.webView.si.loadSisypheURLString(urlString: url)
            }
        }
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = 406.fit
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.font = .xRegular(16)
        self.titleLabel.textColor = .black
        self.titleLabel.text = "出版信息"
        self.closeButton.isHidden = true

        backView.addSubview(webView)
        webView.snp.makeConstraints { (make) in
            make.top.equalTo(lineView.snp.bottom).offset(4)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalToSuperview()
        }

        self.scrollView = self.webView.scrollView
    }

    // MARK: - - lazy
    lazy var webView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.scrollView.showsVerticalScrollIndicator = false
        view.scrollView.showsHorizontalScrollIndicator = false
        let bottom: CGFloat
        if QiPhoneX {
            bottom = 32
        } else {
            bottom = 20
        }
        view.scrollView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: bottom, right: 0)
        view.scrollView.contentInsetAdjustmentBehavior = .never
        view.si.addScriptMessageHandlers([actionAuthorDetailsClick, actionPressDetailsClick], self)
        view.navigationDelegate = self
        return view
    }()

    deinit {
        webView.si.removeAllScriptMessageHandlers()
        QKitHelper.removeWebView(webView)
    }
    
    var isRedirecting = false
}

extension MyBookPressDetailOldView: WKNavigationDelegate, WKScriptMessageHandler {

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        switch message.name {
        case actionAuthorDetailsClick:
            self.dismiss()

            let param =  (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let paramDict = paramString else { return }
            let authorDict = String.getDictionaryFromJSONString(jsonString: paramDict)
            guard let authorCode = authorDict["authorCode"] as? String else { return }
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": authorCode])
            if let authorModel = self.model?.showAuthor.first(where: {$0.authorCode == authorCode}),
                let spuCode = self.model?.spuCode {
                let params = ["authorCode": authorModel.authorCode, "authorName": authorModel.authorName, "spuCode": spuCode]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfgoods_book_Pub_information_writer.rawValue, properties: params)
            }
        case actionPressDetailsClick:
            self.dismiss()
            
            if let pressName =  self.model?.pressInfo?.pressName {
                routeToURL(SiSYPHEURLPathMap.routeSearchPressProduct.rawValue, ["searchPressSearchName":pressName, "searchPressSearchType": "出版社"])
            }
        default:
            break
        }
    }
    
    
    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {

                
        if let url = navigationAction.request.url, url.absoluteString.contains("/h5/404.html") {
            var components = URLComponents(url: url, resolvingAgainstBaseURL: false)
            
            let queryItems = components?.queryItems ?? []
            if !queryItems.contains(where: { $0.name == "hidden404Header" }) {

                var newQueryItems = queryItems
                newQueryItems.append(URLQueryItem(name: "hidden404Header", value: "1"))
                components?.queryItems = newQueryItems
                
                if let newURL = components?.url {
                    let newRequest = URLRequest(url: newURL)
                    isRedirecting = true
                    webView.load(newRequest)
                    decisionHandler(.cancel)
                    return
                }
            }
        }
                
        decisionHandler(.allow)
    }
    
    
}
