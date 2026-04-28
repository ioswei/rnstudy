//
//  VersionUpdateManager.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Alamofire
import SnapKit
import SwifterSwift
import Then
import SiSYPHENetworkCache


class VersionUpdateAlertView: UIView {
    
    private static var displayed = false
    
    let contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 10
        let background = UIImageView(image: R.image.pop_version_back())
        background.contentMode = .scaleAspectFill
        view.addSubview(background)
        background.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(152)
        }
    }
    let titleLabel = UILabel().then { label in
        label.font = .xSemibold(20)
        label.textColor = .black
        label.textAlignment = .center 
        label.text = "发现新版本"
    }
    lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.pop_version_close_icon(), for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    let newestLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .adapterColor("#004F23")
        label.text = ""
        label.backgroundColor = .adapterColor("#F2F7F4")
        label.borderWidth = 0.3
        label.borderColor = .adapterColor("#046626")
        label.cornerRadius = 9
        label.textAlignment = .center
    }
    lazy var contentTextView = ContentTextView().then { textView in
        textView.backgroundColor = .clear
        textView.font = .xLight(14)
        textView.textColor = .x333333
        textView.isEditable = false
        textView.textContainer.lineBreakMode = .byCharWrapping
        textView.showsVerticalScrollIndicator = false
        textView.showsHorizontalScrollIndicator = false
        textView.delegate = self
    }
    lazy var updateButton = UIButton().then { button in
        button.titleLabel?.font = .xMedium(14)
        button.si.backgroundColor(.adapterColor("#046626"), for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("立即升级", for: .normal)
        button.addTarget(self, action: #selector(openAppStore), for: .touchUpInside)
        button.cornerRadius = 4
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.45)
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 300, height: 456))
            make.center.equalToSuperview()
        }
        self.contentView.addSubviews([
            self.titleLabel, self.newestLabel,
            self.contentTextView, self.updateButton
        ])
        
        self.addSubview(self.closeButton)
        
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(160)
            make.height.equalTo(28)
        }
        
        self.closeButton.snp.makeConstraints { make in
            make.width.height.equalTo(44)
            make.bottom.equalTo(contentView.snp.top)
            make.right.equalTo(contentView).offset(9)
        }
        
        self.newestLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(4)
            make.centerY.equalTo(self.titleLabel)
            make.height.equalTo(18)
            make.width.equalTo(50)
        }
        self.updateButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-18)
            make.height.equalTo(44)
        }
        self.contentTextView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(11)
            make.trailing.equalToSuperview().offset(-11)
            make.top.equalTo(self.newestLabel.snp.bottom).offset(6)
            make.bottom.equalTo(self.updateButton.snp.top).offset(-20)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func show() {
        DispatchQueue.main.async {
            if Self.displayed {
                return
            }
            Self.displayed = true
            let versionInfo = VersionUpdateManager.instance.versionInfo
//            self.titleLabel.text = versionInfo.title
            self.newestLabel.text = "V\(versionInfo.versionNo)"
            self.contentTextView.text = versionInfo.versionExplain
            if versionInfo.updateStrategy == 1 {
                self.closeButton.isHidden = false
            } else if versionInfo.updateStrategy == 3 {
                self.closeButton.isHidden = true
                SiSYPHENetworkCache.clearAllCaches()
            }
            self.frame = UIScreen.main.bounds
            guard let window = QMainWindow else { return }
            window.addSubview(self)
            self.alpha = 0
            UIView.animate(withDuration: 0.25) {
                self.alpha = 1
            }
        }
    }
    
    @objc func dismiss() {
        DispatchQueue.main.async {
            UIView.animate(withDuration: 0.25) {
                self.alpha = 0
            } completion: { _ in
                self.removeFromSuperview()
                Self.displayed = false
            }
        }
    }

    /// 跳转到苹果商店
    @objc func openAppStore() {
        if let url = URL(string: "itms-apps://itunes.apple.com/app/\(QUnion.appId.appstore)"),
           UIApplication.shared.canOpenURL(url) {
            if #available(iOS 10.0, *) {
                UIApplication.shared.open(url)
            } else {
                UIApplication.shared.openURL(url)
            }
        } else {
            QToast(message: "无法打开App Store, 请自行前往并更新！")
        }
    }
    
    class func display() {
        
        
        QData.cache.set(string: VersionUpdateManager.instance.versionInfo.versionNo,forKey: QKeys.updateVersion.rawValue)

        let alertView = VersionUpdateAlertView()
        alertView.show()
    }
}

extension VersionUpdateAlertView: UITextViewDelegate {
    func textViewDidChangeSelection(_ textView: UITextView) {
        textView.selectedRange = NSRange(location: 0, length: 0)
    }
}

internal class ContentTextView: UITextView {
    override func canPerformAction(_ action: Selector, withSender sender: Any?) -> Bool {
        return false
    }
    
    override func addGestureRecognizer(_ gestureRecognizer: UIGestureRecognizer) {
        if gestureRecognizer.isKind(of: UILongPressGestureRecognizer.self) {
            gestureRecognizer.isEnabled = false
        }
        super.addGestureRecognizer(gestureRecognizer)
    }
}
