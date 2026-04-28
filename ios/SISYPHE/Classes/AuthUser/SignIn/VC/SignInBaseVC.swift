//
//  SignInBaseVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.feedBackAweak
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import SiSYPHEUrlRoutes
import let SiSYPHEBase.kMargin
import OneLoginSDK
import RxKeyboard
import UIKit

/// 样式 登录/输入密码
enum SignBaseEnum {
    case loginPhone, loginCode
}

class SignInBaseVC: SBaseViewController {
    let viewModel = SignInViewModel()

    /// 样式类型
    lazy var styleEnum: SignBaseEnum = .loginPhone {
        didSet {
            // 登录//验证码类似
            descLabel.isHidden = styleEnum == .loginPhone
            phoneLabel.isHidden = styleEnum == .loginPhone
            otherView.isHidden = styleEnum != .loginPhone
        }
    }

    /// 返回按钮
    lazy var backButton = QButton().then { button in
        button.setImage(R.image.buttonAccountBack(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self,
                  let viewControllers = navigationController?.viewControllers else { return }
            if viewControllers.count == 1 {
                if SiSYPHEAuth.userCode.count == 0 {
                    self.leftAction()
                } else {
                    QLink.linkHome()
                    SiSYPHEAuth.userCode = ""
                }
            } else {
                self.leftAction()
            }
        }).disposed(by: rx.disposeBag)
    }

    /// 右侧按钮
    lazy var rightButton = QButton().then { button in
        button.setTitle("忘记密码", for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.black, for: .normal)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.alpha = 0
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.rightNavButtonPressed()
        }).disposed(by: rx.disposeBag)
    }

    /// 左上角背景图
    lazy var bgImgView = UIImageView(image: R.image.icon_base_lgbg()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }

    /// 标题
    lazy var titleLabel = UILabel().then { label in
        label.text = "您好，\n欢迎来到西西弗"
        label.font = .sBold24
        label.textColor = .black
        label.numberOfLines = 0
    }

    /// 标题-底部描述
    lazy var descLabel = UILabel().then { label in
        label.font = .xRegular(14.fit)
        label.textColor = .x999999
        label.numberOfLines = 0
    }

    /// 手机号码
    lazy var phoneLabel = UILabel().then { label in
        label.font = .xRegular(14.fit)
        label.textColor = .black
    }

    /// 其它登录方式
    lazy var otherView = SignInOtherView().then { view in
        view.oneLoginButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self, let viewControllers = navigationController?.viewControllers else { return }
            if let oneLoginVC = OneLoginPro.currentAuthViewController() {
                self.navigationController?.popToViewController(oneLoginVC, animated: true)
            } else {
                OneLoginPro.dismissAuthViewController(false)
                OneLoginViewModel.instance.pullAuthVCStyle = .push
                OneLoginPro.requestToken(with: self, viewModel: OneLoginViewModel.instance, completion: { result in
                    OneLoginViewModel.instance.handleSDKResult(result)
                })
            }
        }).disposed(by: rx.disposeBag)
        viewModel.agreement.bind(to: view.viewModel.agreement).disposed(by: rx.disposeBag)
        viewModel.passwordAgreement.bind(to: view.viewModel.passwordAgreement).disposed(by: rx.disposeBag)
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        customNavBarView.leftButton.isHidden = true
        customNavBarView.backgroundColor = .clear
        viewLayout()
        bindViewModel()
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
            self.initializeConstant()
        }
    }

    func viewLayout() {
        view.backgroundColor = .white
        view.insertSubview(bgImgView, at: 0)
        view.addSubview(otherView)

        bgImgView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
            make.size.equalTo(CGSize(width: 118.fit, height: 258.fit))
        }

        customNavBarView.addSubview(backButton)
        backButton.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(QHeightStatus + (44 - 20) / 2)
            make.width.height.equalTo(20)
        }

        customNavBarView.addSubview(rightButton)
        rightButton.snp.makeConstraints { make in
            make.centerY.equalTo(backButton)
            make.right.equalToSuperview().offset(-16)
        }

        otherView.showsOneLogin = OneLoginPro.isPreGetTokenResultValidate()
        otherView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(SignInOtherView.height)
        }

        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(40)
            maker.top.equalTo(customNavBarView.snp.bottom).offset(8)
        }

        view.addSubviews([descLabel, phoneLabel])
        descLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.equalTo(-40)
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
        }

        phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(descLabel.snp.right).offset(4)
            make.centerY.equalTo(descLabel)
        }
    }

    func bindViewModel() {
        otherView.viewModel.bindMobile.subscribe(onNext: { thirdParty, relCode in
            /// 绑定手机号
            routeToURL(URLPathMap.routeBindMobileVC, ["relCode": relCode, "thirdParty": thirdParty])
        }).disposed(by: rx.disposeBag)

        otherView.viewModel.resultObject.subscribe(onNext: { action in
            switch action {
            case let .next(result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case let .userInfo(result, firstTime, message):
                    if result {
                        QLink.loginSucceeded(firstTime)
                    } else {
                        QToast(message: message)
                    }
                default:
                    break
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
    }

    func initializeConstant() {}

    /// 导航栏右侧按钮事件
    func rightNavButtonPressed() {
    }

    /// 错误抖动
    /// - Parameter view: 需要抖动的view
    class func failAnimation(view: UIView) {
        let animation = CAKeyframeAnimation()
        animation.keyPath = "transform.translation.x"
        let s = 2
        animation.values = [-s, 0, s, 0, -s, 0, s, 0]
        animation.duration = 0.25
        animation.repeatCount = 1
        animation.isRemovedOnCompletion = true
        view.layer.add(animation, forKey: "shake")
        feedBackAweak()
    }

    /// 手机号码344
    /// - Parameter phoneNumber: 11位手机号
    /// - Returns: 该格式
    func formatPhoneNumber(_ phoneNumber: String) -> String {
        var formattedNumber = ""
        var index = 0
        if phoneNumber.count != 11 {
            return phoneNumber
        }
        // 遍历字符串，按344格式排列
        for char in phoneNumber {
            switch index {
            case 3, 7:
                formattedNumber += " " // 在第4位和第8位之后添加空格
                fallthrough
            default:
                formattedNumber.append(char)
            }

            index += 1
        }

        return formattedNumber
    }
}

extension SignInBaseVC {
    class func generatePasswordField() -> SIPasswordField {
        let textField = SIPasswordField()
        textField.font = .xLight(18)
        textField.isSecureTextEntry = true
        let placeholder = R.string.localizable.loginPassWordFieldPlaceholder()
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14.fit),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 60)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .always
        textField.tintColor = .black
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 24, height: 30)
        textField.visiButton.setImage(R.image.account_password_close(), for: .selected)
        textField.visiButton.setImage(R.image.account_password_open(), for: .normal)
        textField.visiButton.isSelected = true
        return textField
    }
}
