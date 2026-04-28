//
//  SIWebviewToolVC.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 最新webview容器 - 使用JSBridge

import SiSJSBridge
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import WebKit

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer

enum SIWebviewToolEnum {
    case start
    case finsh
    case fail
    case failProvisional
}

protocol SIWebviewToolLoadDelegate: AnyObject {
    /// 网页加载状态
    /// - Parameter webenum: 状态枚举
    func webviewLoadedEnum(_ webenum: SIWebviewToolEnum)
    
    /// 网页高度 - H5传递过来
    /// - Parameter height: 高度
    func webviewPageHeight(_ height: CGFloat)
    
    /// 文章页 一键加购
    func webviewActionAllBuy()
    
    /// 滚动
    /// - Parameter scrollView: webView
    func webviewScrollViewDidScroll(_ scrollView: UIScrollView)
}

extension SIWebviewToolLoadDelegate {
    func webviewLoadedEnum(_ webenum: SIWebviewToolEnum) {}
    func webviewPageHeight(_ height: CGFloat) {}
    func webviewActionAllBuy() {}
    func webviewScrollViewDidScroll(_ scrollView: UIScrollView) {}
}

class SIWebviewToolVC: UIViewController, SiSJSBridgeWebViewControllerProtocol {
    let H5_Action_ImageClick = "bannerImagePreview" // swiftlint:disable:this identifier_name
    let H5_Action_ClickDetailsTab = "clickDetailsTab" // swiftlint:disable:this identifier_name
    let H5_Action_ClickBanner = "clickBanner" // swiftlint:disable:this identifier_name
    let H5_Action_ClickVideo = "videoDetail" // 视频跳转
    let actionAuthorDetailsClick = "authorDetails"
    
    // MARK: - - lazy
    
    public weak var delegate: SIWebviewToolLoadDelegate?
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = .init()
    
    lazy var sis_JSBridge: SiSJSBridge = .init(webViewController: self)
    
    var sis_webView: UIView {
        return toolsWebView
    }
    
    /// 网址
    var url: String? {
        didSet {
            if oldValue != url, url != nil {
                ShareTool.share.url = url ?? ""
                toolsWebView.si.loadSisypheURLString(urlString: url)
            }
        }
    }
    
    var urlWithParameters: (String, [String: Any?]?)? {
        didSet {
            if let urlWithParameters = urlWithParameters {
                /// 将字典转为 query 参数
                func dictionaryToQueryString(_ dictionary: [String: Any?]) -> String {
                    var queryItems: [URLQueryItem] = []
                    for (key, value) in dictionary {
                        if let encodedValue = "\(value ?? "")".addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) {
                            let queryItem = URLQueryItem(name: key, value: encodedValue)
                            queryItems.append(queryItem)
                        }
                    }
                    
                    var components = URLComponents()
                    components.queryItems = queryItems
                    
                    if let queryString = components.percentEncodedQuery {
                        return queryString
                    } else {
                        return ""
                    }
                }
                if let parameters = urlWithParameters.1 {
                    toolsWebView.si.loadSisypheURLString(urlString: "\(urlWithParameters.0)?\(dictionaryToQueryString(parameters))")
                } else {
                    toolsWebView.si.loadSisypheURLString(urlString: urlWithParameters.0)
                }
            }
        }
    }
    
    /// 当前页 - 当在文章详情/商详/书单页面时使用
    var originPage = ""
    
    /// 页面来源
    var pageFrom = ""
    
    /// 是否显示导航栏
    var showNavModel: SIJSBridgeShowNavModel = .init() {
        didSet {
            var top = 0.0
            switch showNavModel.topCase {
            case .top:
                top = 0.0
            case .status:
                top = QHeightStatus
            case .nav:
                top = NavBarHeight
            case .custom:
                top = showNavModel.value
            }
            customNavView.isHidden = !showNavModel.show
            customNavBarView.title = showNavModel.title
            if toolsWebView.superview == nil {
                return
            }
            toolsWebView.snp.remakeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalTo(top)
                if isBottomSafeAreaEnabled {
                    make.bottom.equalTo(view.safeAreaLayoutGuide.snp.bottom)
                } else {
                    make.bottom.equalToSuperview()
                }
            }
        }
    }
    
    var isBottomSafeAreaEnabled: Bool = false
    
    lazy var toolsWebView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.scrollView.showsVerticalScrollIndicator = false
        view.scrollView.showsHorizontalScrollIndicator = false
        view.navigationDelegate = self
        view.scrollView.contentInsetAdjustmentBehavior = .never
        return view
    }()
    
    lazy var customNavBarView: SINavigationBar = {
        let view = SINavigationBar()
        return view
    }()
    
    lazy var customNavView: UIView = {
        let view = UIView()
        view.isHidden = true
        return view
    }()
    
    /// 是否可以pop返回
    private var canPop: Bool = true
    
    // MARK: - init funcs
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        addScriptMessages()
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        sis_JSBridge.notify(withEvent: "viewDidAppear", parameters: nil)
    }
    
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        sis_JSBridge.notify(withEvent: "viewDidDisappear", parameters: nil)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        viewLayout()
        //        loadDemoPage()
        bind()
    }
    
    func viewLayout() {
        view.addSubview(toolsWebView)
        view.addSubview(customNavView)
        customNavView.addSubview(customNavBarView)
        customNavView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        customNavBarView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
            make.top.equalTo(QHeightStatus)
        }
        toolsWebView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            if isBottomSafeAreaEnabled {
                make.bottom.equalTo(view.safeAreaLayoutGuide.snp.bottom)
            } else {
                make.bottom.equalToSuperview()
            }
        }
    }
    
    /// 数据
    func bind() {}
    
    /// 加载测试html
    func loadDemoPage() {
        //        toolsWebView.si.loadSisypheURLString(urlString: "\(QHostConfig.webShareMainDomain)/app-debug/api-detail.html?name=navigateTo")
        toolsWebView.si.loadSisypheURLString(urlString: "http://172.16.8.6:8001/h5/article?articleId=SD202205200001")
    }
    
    /// 添加注入
    func addScriptMessages() {
        toolsWebView.si.removeAllScriptMessageHandlers()
        toolsWebView.si.addScriptMessageHandlers([H5_Action_ImageClick,
                                                  H5_Action_ClickDetailsTab,
                                                  H5_Action_ClickBanner,
                                                  h5ActionToBookDetail,
                                                  h5ActionAddCart,
                                                  h5ActionToastMessage,
                                                  h5ExplodeVideoPlay,
                                                  h5ExplodeVideoData,
                                                  h5ExplodeDetailsData,
                                                  H5_Action_ClickVideo,
                                                  actionAuthorDetailsClick,
                                                  h5ActionallBuy,
                                                  h5ActionSubjectType,
                                                  customJumpCommon], self)
    }
    
    // MARK: - (旧)跳转页面-移除当前
    
    @discardableResult
    /// (旧)跳转页面-移除当前
    /// - Parameter vc: 要跳转的VC
    /// - Returns: 跳转结果
    func pushNewController(_ vc: UIViewController) -> Bool {
        canPop = false
        if var viewControllers = navigationController?.viewControllers {
            viewControllers.removeLast()
            viewControllers.append(vc)
            navigationController?.setViewControllers(viewControllers, animated: true)
            return true
        }
        return false
    }
    
    // MARK: - super func
    
    override func leftAction() {
        if !canPop {
            canPop = true
            return
        }
        super.leftAction()
    }
    
    deinit {
        sis_JSBridge.clearWebViewControllerAndCancel()
        toolsWebView.si.removeAllScriptMessageHandlers()
        QKitHelper.removeWebView(toolsWebView)
    }
    
    private(set) var isRedirecting = false
}

// MARK: - WKNavigationDelegate, WKScriptMessageHandler

extension SIWebviewToolVC: WKNavigationDelegate, WKScriptMessageHandler {
    /// 开始加载
    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        delegate?.webviewLoadedEnum(.start)
    }
    
    /// 加载完成
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        sis_JSBridge.inject { success in
            DebugLogTool.sprint("[H5 Container]: inject jsbridge \(success ? "success" : "failed").")
        }
        delegate?.webviewLoadedEnum(.finsh)
        QLoadActivity.share.dismiss()
    }
    
    /// 加载失败 -
    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        if isRedirecting { return }
        delegate?.webviewLoadedEnum(.fail)
        QLoadActivity.share.dismiss()
    }
    
    /// 加载失败 -
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        delegate?.webviewLoadedEnum(.failProvisional)
        QLoadActivity.share.dismiss()
    }
    
    /// 决定允许或取消导航
    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        // 获取请求的 URL
        if let url = navigationAction.request.url {
            if sis_JSBridge.canHandle(url) {
                sis_JSBridge.handle(url)
                decisionHandler(.cancel)
                return
            }
            
            if url.absoluteString.contains("//itunes.apple.com") {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel)
                return
            }
            
            if !url.absoluteString.contains("http") {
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
                    isRedirecting = true
                    webView.load(newRequest)
                    decisionHandler(.cancel)
                    return
                }
            }
        }
        
        decisionHandler(.allow)
    }
    
    /// 交互事件
    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        let param = (message.body as? String) ?? ""
        let paramString = param.removingPercentEncoding
        switch message.name {
        case actionAuthorDetailsClick:
            guard let paramDict = paramString else { return }
            let authorDict = String.getDictionaryFromJSONString(jsonString: paramDict)
            guard let authorCode = authorDict["authorCode"] as? String else { return }
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": authorCode])
        case H5_Action_ClickDetailsTab:
            guard let type = paramString else { return }
            if type == "0" {
                Tracker.track(event: SysAnalyticsGoodsDetailEventName.clickBookDetailContentGoodsDetail.rawValue)
            } else {
                Tracker.track(event: SysAnalyticsGoodsDetailEventName.clickBookDetailContentGoodsContent.rawValue)
            }
        case H5_Action_ClickBanner:
            guard let urlString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: urlString)
            guard let bannerType = dict["bannerType"] as? Int else { return }
            guard let index = dict["index"] as? Int else { return }
            
            let clickParams = ["index": index, "bannerType": bannerType] as [String: Any]
            Tracker.track(event: SysAnalyticsGoodsDetailEventName.clickBookDetailBanner.rawValue, properties: clickParams)
        case H5_Action_ImageClick:
            guard let urlString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: urlString)
            
            guard let type = dict["type"] as? Int else { return }
            switch type {
            case 1:
                guard let mediaUrl = dict["url"] as? String else { return }
                let photoVC = PhotoBrowserController(index: 0, picURLs: [mediaUrl], type: .single)
                photoVC.modalPresentationStyle = .custom
                photoVC.transitioningDelegate = photoBrowserAnimator
                si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
                
            default:
                break
            }
        case H5_Action_ClickVideo:
            guard let urlString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: urlString)
            guard let videoId = dict["videoId"] as? String else { return }
            let videoDetailVC = VideoDetailVC()
            videoDetailVC.videoId = videoId
            QLink.link(videoDetailVC)
        case h5ActionToBookDetail:
            guard let jsonString = paramString else { return }
            if let model = JSONDeserializer<ArticleH5PushModel>.deserializeFrom(json: jsonString) {
                // >0 跳转文章, = 0 商品或文创
                if model.style == .none {
                    let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: originPage)
                    QLink.linkGoodsVC(from: vcModel)
                } else {
                    if model.status == .delete {
                        QToast(message: "此内容已被删除")
                    } else if model.status == .release {
                        let articleModel = model.articleListModel()
                        let articleVC = ArticleDetailVC()
                        articleVC.OriginPage_Pvar = originPage
                        articleVC.model = articleModel
                        QLink.link(articleVC)
                    } else {
                        QToast(message: "此内容已被作者撤回")
                    }
                }
            }
        case h5ActionAddCart:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            var tempSpuCode = ""
            var index = ""
            // 无销售属性
            if let spuCode = dict["spuCode"] as? String {
                //                if let currentVC = si.getCurrentVC() {
                //                    SKUComponent.show(from: currentVC, spuCode: spuCode, actionStyle: .cart, lifeModelLoaded: { _ in
                //                    })
                //                }
                SKUSheet.show(spuCode: spuCode,
                              usageChannel: .CART)
                tempSpuCode = spuCode
                index = dict["index"] as? String ?? ""
            } else {
                SIToast.makeToast("该商品不存在", .warning)
            }
            // 埋点
            if tempSpuCode.isEmpty == false {
                let clickParams = ["index": index, "spuCode": tempSpuCode] as [String: Any]
                Tracker.track(event: SysAnalyticsBookListDetailEventName.clickBookListDetailH5ListCart.rawValue, properties: clickParams)
            }
        case h5ActionToastMessage:
            guard let toastString = paramString else { return }
            SIToast.makeToast(toastString, .prompt)
        case h5ExplodeVideoPlay:
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let activityId = dict["activityId"] as? String,
               let type = dict["type"] as? Int,
               let videoCounter = dict["videoCounter"] as? Int,
               type == 2
            {
                let clickParams = ["activityId": activityId, "index": "\(videoCounter)"] as [String: Any]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_details_video.rawValue, properties: clickParams)
            }
            /// 文章
            if let articleId = dict["articleId"] as? String,
               let type = dict["type"] as? Int,
               let videoCounter = dict["videoCounter"] as? Int,
               type == 1
            {
                let clickParams = ["articleId": articleId, "index": "\(videoCounter)"] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfbook_listvideo.rawValue, properties: clickParams)
            }
        case h5ExplodeVideoData:
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let type = dict["type"] as? Int,
               let videoCounter = dict["videoCounter"] as? Int, type == 2
            {
                let clickParams = ["index": "\(videoCounter)"]
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_details_video.rawValue, properties: clickParams)
            }
        case h5ExplodeDetailsData:
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let type = dict["type"] as? Int, type == 2 {
                if let link = dict["link"] as? Int {
                    if link == 1 {
                        if let spuCode = dict["spuCode"] as? String {
                            let params = ["spuCode": spuCode]
                            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_details_goodslink.rawValue, properties: params)
                        } else if let articleId = dict["articleId"] as? String {
                            let params = ["articleId": articleId]
                            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_details_articlelink.rawValue, properties: params)
                        }
                    } else {
                        if let spuCode = dict["spuCode"] as? String {
                            let params = ["spuCode": spuCode]
                            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_details_goodscard.rawValue, properties: params)
                        } else if let articleId = dict["articleId"] as? String {
                            let params = ["articleId": articleId]
                            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_details_articlecard.rawValue, properties: params)
                        }
                    }
                }
            }
        case h5ActionallBuy:
            delegate?.webviewActionAllBuy()
        case h5ActionSubjectType: /// 文章列表
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            
            if let style = dict["style"] as? String, style == "book" || style == "column" {
                if let bookCategoryPath = dict["bookCategoryPath"] as? String {
                    routeToURL(SiSYPHEURLPathMap.routeReadBookSelectionList.rawValue, ["categoryPath": bookCategoryPath])
                }
            }
        case customJumpCommon:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            
            let skipName = dict["skipName"] as? String ?? ""
            let skipValue = dict["skipValue"] as? String ?? ""
            let subSkipValue = dict["subSkipValue"] as? String ?? ""
            let subSkipType = dict["subSkipType"] as? Int ?? 0
            let linkTypeString = dict["linkType"] as? String ?? ""
            let linkType = QNewLinkType(rawValue: linkTypeString) ?? .NONE
            linkType.linkJump(name: skipName, skipValue: skipValue, subSkipValue: subSkipValue, subSkipType: subSkipType, pageName: "文章详情")
        default:
            break
        }
    }
}

// MARK: - UIScrollViewDelegate

extension SIWebviewToolVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        delegate?.webviewScrollViewDidScroll(scrollView)
    }
}
