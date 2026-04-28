//
//  OneLoginViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.feedBackAweak
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes
import UIKit

import Foundation
import OneLoginSDK
import RxCocoa
import SnapKit

class OneLoginViewModel: OLAuthViewModel {
    static let instance = OneLoginViewModel()

    lazy var otherView = SignInOtherView().then {
        $0.viewModel.isToastError = true
        $0.showsOneLogin = false
    }

    override init() {
        super.init()
        self.naviBgColor = .clear
        self.autolayoutBlock = { _,
            authContentView,
            _,
            authNavigationView,
            authNavigationContainerView,
            authBackButton,
            authNavigationTitleView,
            authLogoView,
            authPhoneView,
            authSwitchButton,
            authLoginButton,
            authSloganView,
            authAgreementView,
            authCheckbox,
            authProtocolView,
            _ in
            authContentView.snp.makeConstraints { maker in
                maker.edges.equalToSuperview()
            }

            authNavigationView.snp.makeConstraints { maker in
                maker.leading.trailing.equalToSuperview()
                maker.top.equalTo(QHeightStatus)
                maker.height.equalTo(QHeightNavigation)
            }

            authNavigationContainerView.snp.makeConstraints { maker in
                maker.edges.equalToSuperview()
            }

            authBackButton.snp.makeConstraints { maker in
                maker.size.equalTo(CGSize(width: 14, height: 14))
                maker.leading.equalToSuperview().offset(20)
                maker.centerY.equalToSuperview()
            }

            if let backButton = authBackButton as? UIButton {
                backButton.si.setEnlargeEdge(top: 6, bottom: 6, left: 16, right: 16)
            }

            authNavigationTitleView.isHidden = true

            /// 登录logo
            authLogoView.snp.makeConstraints { maker in
                maker.size.equalTo(CGSize(width: 327, height: 199))
                maker.centerX.equalToSuperview()
                maker.top.equalTo(NavBarHeight)
            }

            /// 显示手机号
            authPhoneView.snp.makeConstraints { maker in
                maker.centerX.equalToSuperview()
                maker.bottom.equalTo(authAgreementView.snp.top).offset(-8)
            }

            /// 协议
            authCheckbox.snp.makeConstraints { maker in
                maker.size.equalTo(CGSize(width: 16, height: 16))
                maker.leading.equalToSuperview()
                maker.top.equalTo(authProtocolView).offset(2)
            }

            authProtocolView.snp.makeConstraints { maker in
                maker.left.equalTo(authCheckbox.snp.right).offset(3)
                maker.trailing.equalToSuperview()
                maker.top.bottom.equalToSuperview()
            }

            authAgreementView.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(24)
                maker.trailing.equalToSuperview().offset(-24)
                maker.centerY.equalToSuperview().offset(-10)
            }

            /// 登录
            authLoginButton.snp.makeConstraints { maker in
                maker.top.equalTo(authAgreementView.snp.bottom).offset(32)
                maker.leading.equalToSuperview().offset(24)
                maker.trailing.equalToSuperview().offset(-24)
                maker.height.equalTo(48)
            }

            /// 切换登录
            authSwitchButton.snp.makeConstraints { maker in
                maker.centerX.equalTo(authPhoneView)
                maker.top.equalTo(authLoginButton.snp.bottom).offset(16)
            }

            /// 认证服务
            authSloganView.snp.makeConstraints { maker in
                maker.centerX.equalTo(authLoginButton)
                maker.height.equalTo(22)
                maker.bottom.equalToSuperview().offset(-QHeightBottom - 20)
            }

            authContentView.addSubview(self.otherView)
            self.otherView.isHidden = !SignInViewModel.thirdPartVisible
            self.otherView.snp.makeConstraints { maker in
                maker.leading.trailing.bottom.equalToSuperview()
                maker.height.equalTo(SignInOtherView.height)
            }
        }

//        self.backgroundImage = R.image.bgOneLogin()
        self.naviBackImage = R.image.sw_close()
        self.appLogo = R.image.iconOneLoginLogo()
        self.switchButtonText = R.string.localizable.signInButtonSwitch()
        self.switchButtonFont = .xRegular(14.fit)
        self.phoneNumColor = .black.withAlphaComponent(0.9)
        self.switchButtonColor = UIColor.black.withAlphaComponent(0.6)
        self.phoneNumFont = UIFont.xSemibold(30.fit)
        self.sloganTextColor = .clear
        self.sloganTextFont = .xLight(12.fit)
        self.authButtonCornerRadius = 4
        self.authButtonImages = [R.image.btnOneLoginLogin()!,
                                 UIImage(color: UIColor(hex: 0x046626)!, size: CGSize(width: 5, height: 5)),
                                 UIImage(color: UIColor(hex: 0x046626)!, size: CGSize(width: 5, height: 5))]
        self.authButtonTitle = NSAttributedString(string: R.string.localizable.signInButtonOneLoginTitle(),
                                                  attributes: [.foregroundColor: UIColor.white,
                                                               .font: UIFont.xMedium(16.fit)])
        self.checkedImage = R.image.check_cricle_filled()
        self.uncheckedImage = R.image.check_cricle_empty()
        let protocolItem = OLPrivacyTermItem(title: R.string.localizable.userRuleProtocol(), linkURL: URL(string: QWebUrl.userProtocol)!)
        protocolItem.block = { [weak self] _, _ in
            self?.showWebVC(title: R.string.localizable.userProtocolTitle(), urlString: QWebUrl.userProtocol)
        }
        let vipPrivacyItem = OLPrivacyTermItem(title: "《会员章程》", linkURL: URL(string: QWebUrl.vipPrivacy)!)
        vipPrivacyItem.block = { [weak self] _, _ in
            self?.showWebVC(title: "会员章程", urlString: QWebUrl.vipPrivacy)
        }
        let privacyItem = OLPrivacyTermItem(title: R.string.localizable.userRulePrivacy(), linkURL: URL(string: QWebUrl.userPrivacy)!)
        privacyItem.block = { [weak self] _, _ in
            self?.showWebVC(title: R.string.localizable.userPrivacyTitle(), urlString: QWebUrl.userPrivacy)
        }
        
       
        self.additionalPrivacyTerms = [protocolItem, vipPrivacyItem, privacyItem]
        self.termTextColor = UIColor.x999999
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 4
        self.privacyTermsAttributes = [.foregroundColor: UIColor.x046626,
                                       .font: UIFont.xRegular(12.fit),
                                       .paragraphStyle: paragraphStyle]
        self.auxiliaryPrivacyWords = ["我已阅读并同意", "，", "", "，以及", ""]
        self.defaultCheckBoxState = false
        self.disableAuthButtonWhenUnchecked = false
        self.shakeStyle = .horizontal
        self.hasQuotationMarkOnCarrierProtocol = true
        self.notCheckProtocolHint = ""
        self.hintBlock = {
            feedBackAweak()
        }
        self.loadingViewBlock = { _ in
            QLoadActivity.share.loading()
        }
        self.stopLoadingViewBlock = { _ in
            QLoadActivity.share.dismiss()
        }

        self.clickBackButtonBlock = {
            if SiSYPHEAuth.userCode.count == 0 {
                OneLoginPro.dismissAuthViewController(nil)
            } else {
                QLink.linkHome()
                SiSYPHEAuth.userCode = ""
            }
        }

        self.clickSwitchButtonBlock = {
            guard let currentController = OneLoginPro.currentAuthViewController(),
                  let viewControllers = currentController.navigationController?.viewControllers else { return }
            if viewControllers.contains(where: { $0.isKind(of: SignInBaseVC.self) }) {
                currentController.navigationController?.popViewController(animated: true)
            } else {
                currentController.navigationController?.pushViewController(SignInMobileVC(), animated: true)
            }
        }

        self.bindThirdPartViewModel()
    }

    func bindThirdPartViewModel() {
        /// 生命周期 - 清空当前记录协议选择状态
        self.viewLifeCycleBlock = { [weak self] viewLifeCycle, _ in
            if viewLifeCycle == "viewDidLoad" {
                self?.otherView.viewModel.agreement.accept(false)
            }
        }

        self.clickCheckboxBlock = { [weak self] isChecked in
            guard let self = self else { return }
            self.otherView.viewModel.agreement.accept(isChecked)
        }

        self.otherView.viewModel.bindMobile.subscribe(onNext: { thirdParty, relCode in
            /// 绑定手机号
            routeToURL(URLPathMap.routeBindMobileVC, ["relCode": relCode, "thirdParty": thirdParty])
        }).disposed(by: self.rx.disposeBag)

        self.otherView.viewModel.resultObject.subscribe(onNext: { action in
            switch action {
            case let .next(result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case let .userInfo(result, firstTime, message):
                    if result {
                        self.handleSignInResult(firstTime: firstTime)
                    } else {
                        QToast(message: message)
                    }
                default:
                    break
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }

    func handleSDKResult(_ result: [AnyHashable: Any]?) {
        if let authCode = result?["authcode"] as? String,
           let processID = result?["processID"] as? String,
           let token = result?["token"] as? String {
            SiSYPHEAuth.signIn(authCode: authCode, proccessId: processID, oneLoginToken: token, completion: { result, message in
                if result {
                    self.loadUserInfo()
                } else {
                    QLoadActivity.share.dismiss()
                    QToast(message: message)
                }
            })
        } else {
            QLoadActivity.share.dismiss()
            if let errorCode = result?["errorCode"] as? String {
                if errorCode == OLErrorCode_20303 || errorCode == OLErrorCode_20302 ||
                    errorCode == OLErrorCode_20404 || errorCode == OLErrorCode_20405 {
                    return
                }
            }
            let message = (result?["msg"] as? String) ?? "授权失败"
            QToast(message: message)
        }
    }

    func loadUserInfo() {
        QLoadActivity.share.loading()
        var userInfoFetched = false
        var firstTime = false
        let group = DispatchGroup()
        group.enter()
        SiSYPHEAuth.loadUserInfo(completion: { result, message in
            if !result {
                QToast(message: message)
            } else {
                userInfoFetched = true
            }
            group.leave()
        })
        group.enter()
        SiSYPHEAuth.fetchSignInInfo { result in
            firstTime = result
            group.leave()
        }
        group.notify(queue: .main) {
            QLoadActivity.share.dismiss()
            if userInfoFetched {
                self.handleSignInResult(firstTime: firstTime)
            } else {
                SiSYPHEAuth.clear()
            }
        }
    }

    func showWebVC(title: String, urlString: String) {
        let webVC = QWebVC()
        webVC.naviTitle = title
        webVC.urlString = urlString
        QLink.link(webVC)
    }

    func handleSignInResult(firstTime: Bool) {
        QLoadUserConfiguration.loadConfiguration()
//        QViewModel().fetchClientId()
//        QNotification.post(name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil)
        QLink.loginSucceeded(firstTime)
//        if firstTime {
//            let infoVC = RegistrationInfoVC()
//            let navigationController = OneLoginPro.currentAuthViewController()?.navigationController
//            navigationController?.setViewControllers([infoVC], animated: true)
//        } else {
//            if SiSYPHEAuth.userCode.count == 0 || SiSYPHEAuth.userCode == SiSYPHEAuth.userModel?.userCode {
//                OneLoginPro.dismissAuthViewController(true, completion: nil)
//            } else {
//                QLink.linkHome()
//            }
//            SiSYPHEAuth.userCode = SiSYPHEAuth.userModel?.userCode ?? ""
//            ShareData.instance.afterLoginHandly()
//        }
    }
}
