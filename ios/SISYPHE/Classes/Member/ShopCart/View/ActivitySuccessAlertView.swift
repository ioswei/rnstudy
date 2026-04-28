//
//  ActivitySuccessAlertView.swift
//  SISYPHE
//
//  Created by awl on 2022/12/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then


class ActivitySuccessAlertView: UIView {

    private lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
        view.cornerRadius = 12
    }

    lazy var contentBackIMG = UIImageView(ossImageName: "activity_alertSuccess_bg").then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    lazy var successIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    lazy var successLabel = UILabel.label(.xMedium(22), textColor: UIColor.adapterColor("#794A07"), text: "优惠券领取成功！")
    lazy var goLabel = UILabel.label(.xRegular(14), textColor: UIColor.adapterColor("#513204"), text: "请前往「底部我的>优惠券」查看")

    private lazy var closeButton = UIButton().then { (button) in
        button.setImage(R.image.activity_alert_close(), for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }

    private lazy var confirmButton = UIButton().then { (button) in
        let attributedText = NSAttributedString(string: "立即查看", attributes: [.kern: 1,.font: UIFont.xMedium(14),.foregroundColor: UIColor.white])
        button.setAttributedTitle(attributedText, for: .normal)
        button.addTarget(self, action: #selector(confirm), for: .touchUpInside)
        button.cornerRadius = 4.0
        button.backgroundColor = .x046626
    }

    private var confirmClosure: (() -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in

            maker.centerY.equalToSuperview()
            maker.centerX.equalToSuperview()
            //376 + 24 + 26
            maker.height.equalTo(426)
            maker.width.equalTo(299)
        }

        self.contentView.addSubview(self.contentBackIMG)
        self.contentBackIMG.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(376)
        }

        self.contentView.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(contentBackIMG).offset(-20)
            maker.height.equalTo(44)
            maker.left.equalTo(35)
            maker.right.equalTo(-35)
        }
        
        self.contentView.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.width.height.equalTo(26)
            maker.centerX.equalToSuperview()
        }
        
        self.contentView.addSubviews([successIMG, successLabel, goLabel])
        successIMG.snp.makeConstraints { maker in
            maker.top.equalTo(80)
            maker.width.height.equalTo(52)
            maker.centerX.equalToSuperview()
        }
        
        successLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview().offset(8)
            maker.top.equalTo(successIMG.snp.bottom).offset(24)
        }
        
        goLabel.snp.makeConstraints { maker in
            maker.top.equalTo(successLabel.snp.bottom).offset(12)
            maker.centerX.equalToSuperview()
        }

    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
            self.backgroundColor = .clear
        } completion: { (_) in
            self.removeFromSuperview()
        }
    }

    @objc func confirm() {
        self.dismiss()
        self.confirmClosure?()
    }
    
    func show(confirm: (() -> Void)? = nil) {
        guard let currentWindow = UIWindow.key else { return }
        self.confirmClosure = confirm
        currentWindow.addSubview(self)
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10,
                       options: .curveEaseOut) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.6)
            self.contentView.transform = .identity
        }
    }

}

extension ActivitySuccessAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}
