//
//  QWebVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/5.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import UIKit
import WebKit
import SiSYPHEUIKit

let H5_Action_toLink = "toLink"
let H5_Action_toDetail = "toDetail"
let H5_Action_getH5Uuid = "getH5Uuid()"

class QWebVC: SBaseViewController, WKScriptMessageHandler {
    var urlString: String?
    var naviTitle: String?
    /// 是否是榜单入口
    var isSelectList: Bool = false

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.navigationController?.setNavigationBarHidden(true, animated: false)
        if self.isSelectList == true {
            SILuanchGetConfiguration.instance.activityRank = true
        }
    }

    override func rightAction() {
        // js注入uuid
        if self.isSelectList == true {
            self.webView.evaluateJavaScript(H5_Action_getH5Uuid, completionHandler: { [weak self] params, _ in
                guard let self = self else { return }
                guard let dict = params as? NSDictionary else { return }
                if let h5uuid = dict["uuid"] as? String,
                   let shareUrl = dict["shareUrl"] as? String,
                   let title = dict["title"] as? String,
                   let desc = dict["desc"] as? String
                {
                    let requestParams = ["userUuid": h5uuid]
                    QNetworking.request(ChoicenessAPI.shareIdCiphertext(requestParams).mapi) { model in
                        if model.code == .success,
                           let shareId = model.data as? String
                        {
                            SILuanchGetConfiguration.instance.activityShareId = h5uuid
                            DispatchQueue.main.async {
                                let shareModel = ShareModel()
                                shareModel.shareUrl = "\(shareUrl)?shareId=\(shareId)"
                                shareModel.desc = desc
                                shareModel.title = title
                                shareModel.thumbImage = R.image.activityListicon()
                                _ = ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal, show: true, actionEventBlock: nil, shareModel: shareModel, shareSuccessBlock: { [weak self] _, _, flag in
                                    if flag {
                                        SIToast.makeToast("分享成功")
                                    }
                                })
                            }
                        } else {
                            SIToast.makeToast("分享不可用", .failure)
                        }
                    }
                } else {
                    SIToast.makeToast("分享不可用", .failure)
                }
            })
        }
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.webView.si.removeAllScriptMessageHandlers()
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        self.webView.si.addScriptMessageHandlers([H5_Action_toLink, H5_Action_toDetail], self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.loadWebView()
        if self.urlString == QWebUrl.autonymAgree {
            self.pageViewName = "实名须知页"
        } else if self.urlString == QWebUrl.integralRule {
            self.pageViewName = "积分规则页"
        }
    }

    // MARK: - private func

    func loadWebView() {
        QLoadActivity.share.loading()
        self.webView.si.loadSisypheURLString(urlString: self.urlString)
    }

    // MARK: - viewLayout

    func viewLayout() {
        self.view.backgroundColor = .white
        self.customTitle = self.naviTitle
        self.customNavBarView.barRightStyle = .iconShare

        self.view.addSubview(self.webContainerView)
        self.webContainerView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.customNavBarView.rightButtonHidden = !(self.isSelectList == true)
        self.webContainerView.emptyTapBlock = { [weak self] () in
            self?.loadWebView()
        }
    }

    // MARK: - lazy properties

    lazy var webContainerView = UIScrollView().then { scrollView in
        scrollView.isScrollEnabled = false
        scrollView.contentInsetAdjustmentBehavior = .never
        scrollView.addEmptyDataSet(scrollView)
        scrollView.addSubview(self.webView)
        self.webView.snp.makeConstraints { maker in
            maker.size.equalToSuperview()
            maker.edges.equalToSuperview()
        }
    }

    lazy var webView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.scrollView.showsHorizontalScrollIndicator = false
        view.scrollView.showsVerticalScrollIndicator = false
        view.scrollView.contentInsetAdjustmentBehavior = .never
        view.navigationDelegate = self
        return view
    }()

    // MARK: - deinit

    deinit {
        QNotification.removeObserver(self)
        QKitHelper.removeWebView(self.webView)
    }

    private(set) var isRedirecting = false
}

extension QWebVC: WKNavigationDelegate {
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        if NetwrokMonitor.shared.status.value == .notReachable {
            webView.isHidden = true
            self.customNavBarView.rightButton.isEnabled = false
            self.webContainerView.si.reloadDataWithStyle(.lost, nil)
        } else {
            webView.isHidden = false
            self.customNavBarView.rightButton.isEnabled = true
        }
        QLoadActivity.share.dismiss()
        self.isRedirecting = false
    }

    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        // 获取请求的 URL
        if let url = navigationAction.request.url {
            if !url.absoluteString.contains("http") {
                decisionHandler(.cancel)
                return
            }
            if url.absoluteString.contains("//itunes.apple.com") {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel)
                return
            }
        }

        if let url = navigationAction.request.url, url.absoluteString.contains("/h5/404.html") {
            var components = URLComponents(url: url, resolvingAgainstBaseURL: false)

            let queryItems = components?.queryItems ?? []
            if !queryItems.contains(where: { $0.name == "hidden404Header" }) {
                var newQueryItems = queryItems
                newQueryItems.append(URLQueryItem(name: "hidden404Header", value: "1"))
                components?.queryItems = newQueryItems

                if let newURL = components?.url {
                    let newRequest = URLRequest(url: newURL)
                    self.isRedirecting = true
                    webView.load(newRequest)
                    decisionHandler(.cancel)
                    return
                }
            }
        }

        decisionHandler(.allow)
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        webView.isHidden = true
        self.customNavBarView.rightButton.isEnabled = false
        self.webContainerView.si.reloadDataWithStyle(.faild, nil)
        QLoadActivity.share.dismiss()
    }

    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        if self.isRedirecting { return }
        webView.isHidden = true
        self.customNavBarView.rightButton.isEnabled = false
        self.webContainerView.si.reloadDataWithStyle(.lost, nil)
        QLoadActivity.share.dismiss()
    }

    func userContentController(
        _ userContentController: WKUserContentController,
        didReceive message: WKScriptMessage
    ) {
        self.webView.showHyperlinks(message: message)
    }
}

extension WKWebView {
    func showHyperlinks(message: WKScriptMessage) {
        guard let parametersString = message.body as? String,
              let jsonString = parametersString.removingPercentEncoding,
              let dictionary = jsonString.si.jsonObject()
        else { return }
        switch message.name {
        case H5_Action_toLink:
            guard let type = dictionary["type"] as? String else { return }
            var title = ""
            var urlString = ""
            switch type {
            case "1":
                title = R.string.localizable.userProtocolTitle()
                urlString = QWebUrl.userProtocol
            case "2":
                title = R.string.localizable.userPrivacyTitle()
                urlString = QWebUrl.userPrivacy
            case "3":
                title = R.string.localizable.userCancelAcountTitle()
                urlString = QWebUrl.logoutAgreement
            case "5":
                title = R.string.localizable.settingQATitle()
                urlString = QWebUrl.askQuestion
            case "6":
                title = R.string.localizable.userIntegralServiceTitle()
                urlString = QWebUrl.integralServicesAgreement
            case "7":
                title = R.string.localizable.userIntegralRuleTitle()
                urlString = QWebUrl.integralRule
            case "8":
                title = R.string.localizable.userCulturalUserTitle()
                urlString = QWebUrl.culturalActivitiesAgreement
            case "9":
                title = R.string.localizable.userCulturalRealTitle()
                urlString = QWebUrl.autonymAgree
            case "11":
                title = R.string.localizable.userCollectionInfoTitle()
                urlString = QWebUrl.collectionInfo
            case "12":
                title = R.string.localizable.userRuleThirdPartTitle()
                urlString = QWebUrl.thirdPart
            case "13":
                title = R.string.localizable.userRuleCommunityTitle()
                urlString = QWebUrl.communityConvention
            case "14":
                title = R.string.localizable.userRuleCardsTitle()
                urlString = QWebUrl.cardsAlertAgreement
            case "15":
                title = R.string.localizable.userRuleCardAuthorizationTitle()
                urlString = QWebUrl.cardsAuthorizationAgreement
            case "16":
                title = R.string.localizable.userRuleCardsUseIntroduceTitle()
                urlString = QWebUrl.cardsUseIntroduce
            case "17":
                title = R.string.localizable.userRuleCardAssociationTitle()
                urlString = QWebUrl.cardAssociation
            case "18":
                title = R.string.localizable.userRuleChildProtectionPolicyTitle()
                urlString = QWebUrl.childProtectionPolicy
            case "19":
                title = R.string.localizable.userRuleRealnameAgreementTitle()
                urlString = QWebUrl.realnameAgreement
            case "21":
                title = R.string.localizable.userCouponsRuleTitle()
                urlString = QWebUrl.couponRuleAgreement
            case "22":
                title = R.string.localizable.userRuleFamilyCardsAgreementTitle()
                urlString = QWebUrl.familyCardAgreement
            case "23":
                title = R.string.localizable.userRuleFamilyCardsUseIntroduceTitle()
                urlString = QWebUrl.familyCardUsagePage
            default: /// 兼容新增的协议
                title = "   "
                urlString = "\(QHostConfig.webMainDomain)agreement.html?type=\(type)"
            }
            if title.isEmpty || urlString.isEmpty {
                return
            }
            let webVC = QWebVC()
            webVC.naviTitle = title
            webVC.urlString = urlString
            if let navigationController = self.parentViewController?.navigationController {
                navigationController.pushViewController(webVC, animated: true)
            } else {
                let navigationController = webVC.si.addNavigation()
                navigationController.modalPresentationStyle = .overFullScreen
                navigationController.modalPresentationCapturesStatusBarAppearance = true
                self.si.getCurrentVC()?.present(navigationController, animated: true)
            }

        case H5_Action_toDetail:
            guard let spuType = dictionary["spuType"] as? Int,
                  let spuCode = dictionary["spuCode"] as? String
            else { return }
            /// 是否是活动榜单入口进入
            SILuanchGetConfiguration.instance.activityRank = true

            let model = GoodsLinkModel(spuType: spuType, spuCode: spuCode)
            QLink.linkGoodsVC(from: model)

        default:
            break
        }
    }
}

extension String {
    func addQueryItem(name: String, value: String) -> String {
        if self.contains("?") {
            return "\(self)&\(name)=\(value)"
        } else {
            return "\(self)?\(name)=\(value)"
        }
    }
}
