//
//  QLink.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SZHNavigationVC
import UIKit
import OneLoginSDK
import SiSYPHEUrlRoutes
import URLNavigator


class QLink: NSObject {
    
    /// 扫一扫
    class func linkTakeSweepVC(_ stationCode: String? = nil) {
        guard let currentController = QLink.getCurrentVC() else { return }
        if currentController is SSTakeSweepViewController { return }
        let takeVC = SSTakeSweepViewController()
        takeVC.stationCode = stationCode
        let takeNV = UINavigationController(rootViewController: takeVC)
        takeNV.isNavigationBarHidden = true
        takeNV.modalPresentationStyle = .overCurrentContext
        currentController.view.endEditing(true)
        currentController.present(takeNV, animated: false) {
            takeVC.showTakeSweep()
        }
    }
    
    class func hasJumpLogin() -> Bool {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return false
        }
        return true
    }
    ///跳转
    class func link(_ viewController: UIViewController?, _ isPush: Bool = true, _ overrideModalPresentationStyle: Bool = true) {
        guard let currentController = QLink.getCurrentVC(), let target = viewController else { return }
        currentController.view.endEditing(true)
        if isPush {
            target.hidesBottomBarWhenPushed = true
            if let navigationController = currentController.navigationController {
                navigationController.pushViewController(target, animated: true)
            } else if let navigationController = currentController.presentingViewController as? UINavigationController {
                navigationController.pushViewController(target, animated: true)
            } else if let navigationController = currentController.presentingViewController?.navigationController {
                navigationController.pushViewController(target, animated: true)
            } else if let navigationController = UIWindow.key?.rootViewController?.navigationController {
                navigationController.pushViewController(target, animated: true)
            }
        } else {
            if overrideModalPresentationStyle {
                target.modalPresentationStyle = .fullScreen
                target.modalPresentationCapturesStatusBarAppearance = true
            }
            currentController.present(target, animated: true)
        }
    }

    /// 跳转登录页
    /// - Parameters:
    ///   - delay: 延迟执行
    ///   - viewController: 当前控制器
    class func linkLogin(_ delay: Double = 0, from viewController: UIViewController? = nil) {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + delay) {
            guard let currentVC = viewController ?? QLink.getCurrentVC() else { return }
            //如果当前最上层为 登录，则不再弹出
            if NSStringFromClass(type(of: currentVC)) == "OLAuthViewController" { return }
            if SignInViewModel.thirdPartVisible &&
                SiSYPHEAuth.oneLoginEnable {
//                OneLoginViewModel.instance.otherView.viewModel = ThirdPartSignInViewModel()
                OneLoginViewModel.instance.pullAuthVCStyle = .modal
                QLoadActivity.share.loading()
                OneLoginPro.requestToken(with: currentVC, viewModel: OneLoginViewModel.instance, completion: { result in
                    QLoadActivity.share.dismiss()
                    if let errorCode = result?["errorCode"] as? String {
                        if errorCode.hasPrefix("-202") || errorCode.hasPrefix("-40") || errorCode.hasPrefix("-201") {
                            self.linkNativeLogin(from: nil)
                            return
                        }
                    }
                    if OneLoginPro.currentAuthViewController() != nil {
                        OneLoginViewModel.instance.handleSDKResult(result)
                    }
                })
            } else {
                self.linkNativeLogin(from: currentVC)
            }
        }
    }
    
    /// 判断是否在登录时 弹出用户协议
    /// - Parameter delay: 延迟时间
    class func linkUserProtocalAlert(_ delay: Double = 0) {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + delay) {
            UserProtocolAlertView.display()
        }
    }
    
    
    class func loginSucceeded(_ firstTime :Bool) {
        if firstTime {
            let infoVC = RegistrationInfoVC()
            QLink.getCurrentVC()?.navigationController?.setViewControllers([infoVC], animated: true)
            TabBarViewController.instance.popGuidePage()
        } else {
            if SiSYPHEAuth.userCode.count == 0 || SiSYPHEAuth.userCode == SiSYPHEAuth.userModel?.userCode {
                if OneLoginPro.currentAuthViewController() != nil {
                    OneLoginPro.dismissAuthViewController(true, completion: nil)
                } else {
                    QLink.getCurrentVC()?.navigationController?.dismiss(animated: true)
                }
            } else {
                QLink.linkHome()
            }
            SiSYPHEAuth.userCode = SiSYPHEAuth.userModel?.userCode ?? ""
            ShareData.instance.afterLoginHandly()
        }
    }
    
    class func linkGoodsVC(from model: GoodsLinkModel = GoodsLinkModel(), _ isTakeSweep: Bool = false) {
        routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue, model.toJSON())
    }
    
    class func linkStoreKingKong(from model: KingKongLinkModel) {
        
        let item = model.itemModel
        let jumpType = item.jumpType
        
        
        if jumpType == StoreKingKongType.findBook {
            
            //跳转门店找书
            let findVC = FindBookViewController()
            findVC.useExchange = false
            findVC.shopModel = model.shopModel
            QLink.link(findVC)
            
        } else if jumpType == StoreKingKongType.checkBook {
            QLink.getCurrentVC()?.view.endEditing(true)
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        } else if jumpType == StoreKingKongType.dynamic {
            
            if model.storeStyle == .concept {
                let child = WinWillNewsListVC()
                child.customTitle = item.title
                child.stationCode = item.stationCode
                QLink.link(child)
            } else {
                let child = VirtualStoreNewsListVC()
                child.customTitle = item.title
                child.stationCode = item.stationCode
                child.toolBarStyle = model.storeStyle
                QLink.link(child)
            }
            
           
        } else if jumpType == StoreKingKongType.new || jumpType == StoreKingKongType.good {

            let newBookManagerVC = WinWillNewBookManagerVC()
            newBookManagerVC.stationCode = item.stationCode
            newBookManagerVC.currentZoneDetail = item.refCode
            newBookManagerVC.customTitle = item.title
            newBookManagerVC.toolBarStyle = model.storeStyle
            QLink.link(newBookManagerVC)

        } else if jumpType == StoreKingKongType.childRead || jumpType == StoreKingKongType.life {
            
            let goodsListVC = VirtualStoreGoodsCategoryListViewController()
            goodsListVC.toolBarStyle = model.storeStyle
            goodsListVC.layoutItemModel = model.itemModel.getlayoutItemModel()
            QLink.link(goodsListVC)

            
        } else if jumpType == StoreKingKongType.all {
            let child = VirtualStoreFullClassificationVC()
            child.customTitle = item.title
            child.stationCode = item.stationCode
            child.toolBarStyle = model.storeStyle
            QLink.link(child)
            
        } else if jumpType == StoreKingKongType.hot {
            let topicVC = WinWillHotTopicVC()
            topicVC.stationCode = item.stationCode
            QLink.link(topicVC)
        }
    }

    class func linkNativeLogin(from controller: UIViewController? = nil) {
        DispatchQueue.main.async {
            guard let currentVC = controller ?? QLink.getCurrentVC(),
                  !currentVC.isKind(of: SignInMobileVC.self) &&
                    !currentVC.isKind(of: SignInCodeVC.self) else { return }
            let navigationController = SZHNavigationVC(rootViewController: SignInMobileVC())
            navigationController.modalPresentationStyle = .fullScreen
            currentVC.present(navigationController, animated: true, completion: nil)
        }
    }

    ///跳转根视图
    class func linkHome(index: Int = 0, _ delay: Double = 0) {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + delay) {
            guard var currentVC = QLink.getCurrentVC() else { return }
            if let modalView = QMainWindow?.subviews.first(where: { $0.isKind(of: QModalView.self) }) as? QModalView {
                modalView.dismiss()
            }

            while currentVC.presentingViewController != nil {
                let presentingVC = currentVC.presentingViewController!
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    currentVC.dismiss(animated: false)
                }
                currentVC = presentingVC
            }
            currentVC.dismiss(animated: false)
            TabBarViewController.instance.navigationController?.popToRootViewController(animated: false)
            TabBarViewController.instance.navigationController?.view.isHidden = false
            TabBarViewController.instance.selectedIndex = index
        }
    }

    ///关闭 页面 delay 延时执行
    class func dismiss(_ delay: Double = 0, _ popClose: Bool = false, animated: Bool = true) {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + delay) {
            guard let currentVC = QLink.getCurrentVC() else { return }
            if let navigationController = currentVC.navigationController {
                if navigationController.viewControllers.count > 1 && !popClose {
                    navigationController.popViewController(animated: animated)
                } else {
                    navigationController.dismiss(animated: animated)
                }
            } else {
                if currentVC.presentingViewController != nil {
                    currentVC.dismiss(animated: animated)
                }
            }
        }
    }

    /// 跳转概念店页面
    /// - Parameters:
    ///   - viewController: 当前控制器
    ///   - stationCode: 店铺编码
    class func linkWinWill(from viewController: UIViewController? = nil, stationCode: String, isOpenLocate: Bool? = false, questionCode: String? = nil) {
        guard let currentController = viewController ?? QLink.getCurrentVC(),
              let navigationController = currentController.navigationController else { return }
        var viewControllers = navigationController.viewControllers
        if let existIndex = viewControllers.firstIndex(where: { $0.isKind(of: VSStoreVC.self) }),
           let existVC = viewControllers[existIndex] as? VSStoreVC, existVC.stationCode == stationCode {
            viewControllers.remove(at: existIndex)
            navigationController.setViewControllers(viewControllers, animated: false)
            navigationController.pushViewController(existVC, animated: true)
            return
        }

        let storeVC = VSStoreVC()
        storeVC.stationType = .custom
        storeVC.toolBarStyle = .concept
        storeVC.stationCode = stationCode
        storeVC.isOpenLocate = isOpenLocate ?? false
        navigationController.pushViewController(storeVC, animated: true)
    }
}
