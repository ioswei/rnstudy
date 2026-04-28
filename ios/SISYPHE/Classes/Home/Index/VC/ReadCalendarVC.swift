//
//  ReadCalendarVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import UIKit
import Alamofire

import RxCocoa
import WebKit


let h5CalendarActionShare = "shareCalendar()"
let h5CalendarActionSelect = "wakeDatepicker()"
let h5CalendarActionShopDatepicker = "showDatepicker"
let h5CalendarActionjumpComments = "jumpComments"
let h5CalendarActionSendCalendarShareImage = "sendCalendarShareImage"
let h5CalendarActionToBookDetail = "toDetail"
let h5CalendarDisabledShare = "disabledShare"
let h5UploadCommentTotal = "commentTotal"
let h5BackToday = "backToday"

class ReadCalendarVC: SBaseViewController {

    let detailViewModel = LifeViewModel()
    var createTimeLong: Double?
    var webDidFinish: Bool = false
    var isLoadFailed: Bool = false {
        didSet {
            if isLoadFailed {
                self.titleLabel.textColor = .black
                self.backButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .black), for: .normal)
            } else {
                self.titleLabel.textColor = .white
                self.backButton.setImage(R.image.global_back(), for: .normal)
            }
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
    var commentTotal: Int? {
        didSet {
            if commentTotal != nil && oldValue != commentTotal {
                self.calendarWebView.evaluateJavaScript("\(h5UploadCommentTotal)(\(commentTotal!))", completionHandler: { (_, _) in

                })
            }
        }
    }

    lazy var arrowImageView = UIImageView().then {
        $0.image = R.image.lib_read_calendar_arrow_white()
        $0.isHidden = true
    }

    lazy var calendarButton = QButton().then {
        $0.isHidden = true
        $0.setImage(R.image.calendar_icon(), for: .normal)
        $0.setImage(R.image.calendar_icon()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
    }
    
    lazy var shareButton = QButton().then {
        $0.setImage(ImageFromViewManager.instance.shareWhite, for: .normal)
        $0.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
    }

    lazy var readCalendarImageView = UIImageView().then {
        $0.image = R.image.lib_read_calendar_bg()
    }

    lazy var titleLabel = UILabel().then {
        $0.text = "惜福阅历"
        $0.font = .xRegular(18)
        $0.textColor = .white
    }

    lazy var backButton = QButton().then {
        $0.setImage(R.image.global_back(), for: .normal)
        $0.addTarget(self, action: #selector(leftAction), for: .touchUpInside)
    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsxxfCalendarEventName.clickCalendarBack.rawValue)
        }
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.isHiddenCustomNavBarView = true
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.isLoadFailed {
            return .default
        }
        return .lightContent
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        if #available(iOS 10.0, *) {
            self.calendarWebView.si.removeAllScriptMessageHandlers()
        }
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        self.calendarWebView.si.addScriptMessageHandlers([h5CalendarActionShopDatepicker,
                                                          h5CalendarActionjumpComments,
                                                          h5CalendarActionSendCalendarShareImage,
                                                          h5CalendarActionToBookDetail,
                                                          h5CalendarDisabledShare,
                                                          h5BackToday], self)
    }

    // MARK: - private func
    func loadWebView() {
        var urlString = QWebUrl.sisypheCalendar

        if let createTimeLong = self.createTimeLong {
            urlString += "?calendarDate=\(createTimeLong)"
        }

        QLoadActivity.share.loading()
        self.calendarWebView.si.loadSisypheURLString(urlString: urlString)
    }
    // MARK: - lazy properties

    lazy var webContainerView = UIScrollView().then { (scrollView) in
        scrollView.addEmptyDataSet(scrollView)
        scrollView.addSubview(self.calendarWebView)
        self.calendarWebView.snp.makeConstraints { (maker) in
            maker.width.leading.trailing.bottom.equalToSuperview()
            maker.height.equalToSuperview().offset(-NavBarHeight)
            maker.top.equalToSuperview().offset(NavBarHeight)
        }
    }

    lazy var calendarWebView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.scrollView.showsVerticalScrollIndicator = false
        view.scrollView.showsHorizontalScrollIndicator = false
        view.navigationDelegate = self
        view.scrollView.isScrollEnabled = false
        view.backgroundColor = .clear
        view.isOpaque = false
        if #available(iOS 11.0, *) {
            view.scrollView.contentInsetAdjustmentBehavior = .never
        }
        let userContentController = WKUserContentController()
        let cookieSource = "document.cookie = 'Authorization=\(SiSYPHEAuth.token)'"
        let cookieScript = WKUserScript(source: cookieSource, injectionTime: .atDocumentStart, forMainFrameOnly: false)
        userContentController.addUserScript(cookieScript)
        let config =  WKWebViewConfiguration()
        view.configuration.userContentController = userContentController
        return view
    }()

//    lazy var configuration: WKWebViewConfiguration = {
//
//        /// 网页设置默认可以播放媒体音乐
//        config.allowsInlineMediaPlayback = true
//        config.allowsAirPlayForMediaPlayback = true
//        config.mediaTypesRequiringUserActionForPlayback = []
//        return config
//    }()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "阅历页"
        
        self.viewLayout()
        self.loadWebView()
        self.bind()
        self.shareButton.isEnabled = false
        self.calendarButton.isEnabled = false
        self.customTitle = "惜福阅历"

        //统计
        self.detailViewModel.uploadRate(refId: "", type: "4")
    }

    func bind() {
        self.shareButton.rx.tap
            .throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                Tracker.track(event: SysAnalyticsxxfCalendarEventName.clickCalendarShare.rawValue)
                self.calendarWebViewEvaluateJavaScript()
            }).disposed(by: self.rx.disposeBag)
        self.calendarButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(200), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                Tracker.track(event: SysAnalyticsxxfCalendarEventName.clickCalendarDate.rawValue)
                self.calendarWebView.evaluateJavaScript(h5CalendarActionSelect, completionHandler: { (_, _) in

                })
            }).disposed(by: self.rx.disposeBag)
    }

    func calendarWebViewEvaluateJavaScript() {
        self.calendarWebView.evaluateJavaScript(h5CalendarActionShare, completionHandler: { (_, _) in

        })
    }

    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.readCalendarImageView)
        self.view.addSubview(self.webContainerView)
        self.view.addSubview(self.backButton)
        self.view.addSubview(self.titleLabel)
        self.view.addSubview(self.shareButton)
        self.view.addSubview(self.calendarButton)
        self.view.addSubview(self.arrowImageView)

        self.webContainerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.readCalendarImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.titleLabel.snp.makeConstraints {
            $0.top.equalTo(QHeightStatus + 12)
            $0.centerX.equalToSuperview()
        }

        self.backButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
            maker.width.height.equalTo(20)
        }
        self.backButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 16, right: 16)


        self.shareButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
            maker.width.height.equalTo(24)
        }
        self.shareButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 5, right: 16)

        self.calendarButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(self.shareButton.snp.left).offset(-16)
            maker.width.height.top.equalTo(self.shareButton)
        }
        self.calendarButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 15, right: 5)

        self.arrowImageView.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(self.calendarWebView.snp.top)
            maker.centerX.equalTo(self.calendarButton.snp.centerX)
            maker.width.equalTo(11)
            maker.height.equalTo(6)
        }
        
        self.webContainerView.emptyTapBlock = { [weak self] () in
            self?.loadWebView()
        }
    }
    
    deinit {
        QKitHelper.removeWebView(self.calendarWebView)
    }
}

extension ReadCalendarVC: WKNavigationDelegate, WKScriptMessageHandler {

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        if NetwrokMonitor.shared.status.value == .notReachable {
            self.isLoadFailed = true
            self.webContainerView.backgroundColor = .xFAFAFA
            self.webContainerView.si.reloadDataWithStyle(.lost, nil)
//            self.webContainerView.emptyState = (.lost, { [weak self] () in
//                self?.loadWebView()
//            })
            webView.isHidden = true
        } else {
            webView.isHidden = false
            self.isLoadFailed = false
            self.calendarButton.isEnabled = true
            self.shareButton.isEnabled = true
            self.webContainerView.backgroundColor = .clear
            if self.webDidFinish == false {
                self.webDidFinish = true
            }
        }
        QLoadActivity.share.dismiss()
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        self.isLoadFailed = true
        self.webContainerView.backgroundColor = .xFAFAFA
        self.webContainerView.si.reloadDataWithStyle(.faild, nil)
//        self.webContainerView.emptyState = (.faild, { [weak self] () in
//            self?.loadWebView()
//        })
        webView.isHidden = true
        QLoadActivity.share.dismiss()
    }

    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        self.isLoadFailed = true
        self.webContainerView.backgroundColor = .xFAFAFA
        self.webContainerView.si.reloadDataWithStyle(.lost, nil)
//        self.webContainerView.emptyState = (.lost, { [weak self] () in
//            self?.loadWebView()
//        })
        webView.isHidden = true
        QLoadActivity.share.dismiss()
    }

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        switch message.name {
        case h5BackToday:
            Tracker.track(event: SysAnalyticsxxfCalendarEventName.clickCalendarToday.rawValue)

        case h5CalendarDisabledShare:
            if let disabledShare = message.body as? Int {
                self.shareButton.isEnabled = !(disabledShare == 1)
            } else {
                self.shareButton.isEnabled = true
            }

        case h5CalendarActionShopDatepicker:
            if let arrowShow = message.body as? Int {
                self.arrowImageView.isHidden = (arrowShow == 0)
            } else {
                self.arrowImageView.isHidden = true
            }

        case h5CalendarActionjumpComments:
            Tracker.track(event: SysAnalyticsxxfCalendarEventName.clickCalendarComment.rawValue)
            if let code = message.body as? Int {
                self.calendarWebViewEvaluateJavaScript()
                let commentListVC = CommentListVC()
                commentListVC.refTuple = (code.string, CommentRefType.calendar.rawValue)
                QLink.link(commentListVC)
            }

        case h5CalendarActionToBookDetail:
            let param =  (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let spuCode = (dict["spuCode"] as? String), let spuType = (dict["spuType"] as? Int) {
                
                let vcModel = GoodsLinkModel(spuType: spuType, spuCode: spuCode, sourcePage: "惜福阅历页")
                QLink.linkGoodsVC(from: vcModel)
                
            }
            //统计
            self.detailViewModel.uploadRate(refId: "", type: "6")

        case h5CalendarActionSendCalendarShareImage:
//            if let base64String = (message.body as? String)?.removingPercentEncoding, base64String.components(separatedBy: ",").count == 2 {
//                if let imageData = Data(base64Encoded: base64String.components(separatedBy: ",").last!),
//                   let image = UIImage(data: imageData) {
//                    let shareView = SingleCommentShareKit.init(frame: CGRect.zero, .calendary)
//                    shareView.shotImageView.image = image
//                    shareView.share(withShareType: .calendary)
//                    UIWindow.key?.addSubview(shareView)
//                    shareView.show()
//                }
//            }
            break

        default:
            break
        }
    }
}
