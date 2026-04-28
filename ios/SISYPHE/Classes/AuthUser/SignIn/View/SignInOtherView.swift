//
//  SignInOtherView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SnapKit
import SwifterSwift
import Then
import UIKit

class SignInOtherView: UIView {
    static let height: CGFloat = 114 + QHeightBottom

    var viewModel = ThirdPartSignInViewModel()

    /// 是否显示一键登录按钮
    var showsOneLogin = false {
        didSet {
            if self.showsOneLogin {
                self.oneLoginButton.isHidden = false
                self.oneLoginImgView.isHidden = false
                if #available(iOS 13, *) {
                    self.appleButton.snp.updateConstraints { make in
                        make.centerX.equalToSuperview()
                    }
                    self.wechatButton.snp.updateConstraints { make in
                        make.right.equalTo(self.appleButton.snp.left).offset(-39)
                    }
                    self.oneLoginButton.snp.updateConstraints { make in
                        make.left.equalTo(self.appleButton.snp.right).offset(39)
                    }
                } else {
                    self.wechatButton.snp.updateConstraints { make in
                        make.right.equalTo(self.appleButton.snp.left).offset(-39 * 0.5 + 16)
                    }
                    self.oneLoginButton.snp.updateConstraints { make in
                        make.left.equalTo(self.appleButton.snp.right).offset(39 * 0.5 - 16)
                    }
                }
            } else {
                self.oneLoginButton.isHidden = true
                self.oneLoginImgView.isHidden = true
                self.appleButton.isHidden = false
                self.appleButton.snp.updateConstraints { make in
                    make.centerX.equalToSuperview().offset(16 + 39 * 0.5)
                }
            }
        }
    }

    lazy var wechatButton = QButton().then { button in
        button.setImage(R.image.btnSignInWechat(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.viewModel.callWechatApp()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var appleButton = QButton().then { button in
        button.setImage(R.image.btnSignInApple(), for: .normal)
        if #available(iOS 13, *) {
            button.isHidden = false
        } else {
            button.isHidden = true
        }
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.viewModel.callAplleSignIn()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var oneLoginButton = QButton().then { button in
        button.setImage(R.image.btnSignInOneLogin(), for: .normal)
    }

    // 一键登录
    lazy var oneLoginImgView = UIImageView(image: R.image.icon_one_tip()).then {
        $0.contentMode = .scaleAspectFill
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubviews([self.appleButton, self.wechatButton, self.oneLoginButton, self.oneLoginImgView])
        self.appleButton.snp.makeConstraints { make in
            make.width.height.equalTo(40)
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-26 - QHeightBottom)
        }

        self.wechatButton.snp.makeConstraints { make in
            make.size.centerY.equalTo(self.appleButton)
            make.right.equalTo(self.appleButton.snp.left).offset(-39)
        }

        self.oneLoginButton.snp.makeConstraints { make in
            make.size.centerY.equalTo(self.appleButton)
            make.left.equalTo(self.appleButton.snp.right).offset(39)
        }

        self.oneLoginImgView.snp.makeConstraints { make in
            make.centerX.equalTo(oneLoginButton)
            make.bottom.equalTo(oneLoginButton.snp.top).offset(-4)
        }
    }
}
