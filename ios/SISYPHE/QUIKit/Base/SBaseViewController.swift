//
//  SBaseViewController.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/6/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Alamofire
import class SiSYPHEBase.BaseCell
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseViewController
import let SiSYPHEBase.QNotification
import UIKit
import SiSYPHEBase

class SBaseViewController: BaseViewController {
    /// tableView的偏移量 首页偏移量
    var preOffsetY: CGFloat = 0

    // MARK: - properties

    /// 友盟埋点页面名称
    var indexDismissTime = Date().timeIntervalSince1970

//
//    // MARK: - override system
//    override var title: String? {
//        didSet{
//            customNavBarView.title = title
//        }
//    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.superBind()

        #if DEBUG
        NotificationCenter.default.addObserver(self, selector: #selector(hotReloadingUI), name: Notification.Name("INJECTION_BUNDLE_NOTIFICATION"), object: nil)
        #endif
    }

    #if DEBUG
    @objc public func hotReloadingUI() {
//        print("")
    }
    #endif
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.saveDismissTime()
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        self.isDidDisappear = true
    }

    // MARK: - custom func

    func superBind() {
        QNotification.addObserver(self, selector: #selector(saveDismissTime), name: UIApplication.willResignActiveNotification, object: nil)
        QNotification.addObserver(self, selector: #selector(checkDismissTime), name: UIApplication.didBecomeActiveNotification, object: nil)
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
    }

    /// 登录成功后刷新
    @objc public func baseLoginSucessDataRefresh() {
    }

    // MARK: - private method

    @objc public func saveDismissTime() {
        self.indexDismissTime = Date().timeIntervalSince1970
    }

    @objc public func checkDismissTime() {
        if self.isKind(of: SIHomeVC.self) {
            let now = Date().timeIntervalSince1970
            let nowDateStr = Date().si.stringIOS15_4(withFormat: "dd/MM/yyyy")
            let indexDissmissTimeDateStr = Date(timeIntervalSince1970: indexDismissTime).si.stringIOS15_4(withFormat: "dd/MM/yyyy")
            // 刷新机制改为了： //页面挂在后台超过5分钟,或者不是同一天(根据系统时间为维度判断)会触发刷新
            if now - 120 * 60 >= indexDismissTime || nowDateStr != indexDissmissTimeDateStr {
                if let childrenVCs = self.children.first?.children {
                    for children in childrenVCs {
                        if let recommendArticleVC = children as? SIHomeVC {
                            recommendArticleVC.homeRefresh()
                        } else {
                            /// 开始定位
                            LocationManager.instance.start()
                        }
                    }
                }
            }
        }
    }

    //MARK: - 给不能右滑返回的VC 添加一个手势移除 需重写的移除
    public func edgeGesturePressed() {
        
    }
    
    // MARK: - system

    deinit {
        LocationManager.instance.stop()
        QNotification.removeObserver(self)
    }
}

//MARK: - 给不能右滑返回的VC 添加一个手势移除
extension SBaseViewController {
    
    public func addPopEdgeGesture() {
        let screenEdgePanGestureRecognizer = UIScreenEdgePanGestureRecognizer(target: self, action: #selector(handleScreenEdgePanGesture(_:)))
        screenEdgePanGestureRecognizer.edges = .left
        view.addGestureRecognizer(screenEdgePanGestureRecognizer)
    }
    
    @objc private func handleScreenEdgePanGesture(_ gesture: UIScreenEdgePanGestureRecognizer) {
        if gesture.state == .recognized {
            edgeGesturePressed()
        }
    }
    
}
