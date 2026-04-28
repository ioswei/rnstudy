//
//  QAboutVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import RxCocoa
import RxGesture
import SnapKit
import SwifterSwift
import Then
import StoreKit


class QAboutVC: SBaseViewController {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .xFAFAFA
        tableView.showsVerticalScrollIndicator = false
        tableView.separatorInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        tableView.separatorColor = .xF0F0F0
        tableView.tableHeaderView = self.headerView
        tableView.tableFooterView = self.footerView
        tableView.rowHeight = AboutItemCell.height
        tableView.register(cellWithClass: AboutItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    let headerView = UIView(
        frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 164)
    ).then { view in
        view.backgroundColor = .xFAFAFA
        let logo = UIImageView(image: R.image.ic_about_logo())
        view.addSubview(logo)
        logo.snp.makeConstraints { make in
            make.width.height.equalTo(100)
            make.center.equalToSuperview()
        }
    }
    lazy var footerView = UIView().then { view in
//        let viewHeight = QHeightScreen - QHeightStatus - QHeightNavigation - QHeightBottom
//        let itemCount = VersionUpdateManager.instance.shouldDisplayUpdate ? self.titles.count : self.titles.count - 1
//        let remain = viewHeight - 164 - AboutItemCell.height * itemCount.cgFloat
        let footerHeight:CGFloat = 140.0
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: footerHeight)
        view.backgroundColor = .xFAFAFA
        let copyrightLabel = UILabel()
        copyrightLabel.font = .xRegular(13)
        copyrightLabel.textColor = .x7A7A7A
        copyrightLabel.numberOfLines = 2
        let text = "Copyright © 2019-2023\n重庆西西弗网络有限公司 All Rights Reserved"
        let attributedText = NSMutableAttributedString(string: text)
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineHeightMultiple = 1.5
        paragraphStyle.alignment = .center
        attributedText.addAttribute(
            .paragraphStyle, value: paragraphStyle,
            range: NSRange(location: 0, length: text.count)
        )
        copyrightLabel.attributedText = attributedText
        view.addSubview(copyrightLabel)

        
        view.addSubview(self.beianBtn)
        self.beianBtn.snp.makeConstraints { make in
            make.top.equalTo(35)
            make.centerX.equalToSuperview()
        }

        copyrightLabel.snp.makeConstraints { make in
            make.top.equalTo(beianBtn.snp.bottom).offset(-2)
            make.centerX.equalToSuperview()
        }
    }
    
    lazy var beianBtn = UIButton().then { button in
        button.setTitle("ICP备案号：渝ICP备20001350号-2A", for: .normal)
        button.setImage(R.image.setting_icon_beian(), for: .normal)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.addTarget(self, action: #selector(beianClick), for: .touchUpInside)
        button.titleLabel?.font = .xRegular(13)
    }
    
    let titles = ["用户协议", "隐私政策", "第三方共享信息清单",
                  "收集个人信息清单", "账号注销须知","社区公约", "公司证照", "检查更新"]
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "关于我们页"
        self.customTitle = R.string.localizable.settingAboutTitle()
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
#if DEBUG
        self.footerView.rx.tapGesture(configuration: { gestureRecognizer, _ in
            gestureRecognizer.numberOfTapsRequired = 3
        }).when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.navigationController?.pushViewController(QaConfigVC(), animated: true)
        }).disposed(by: self.rx.disposeBag)
#endif
    }
    
    @objc func beianClick() {
        let webVC = QWebVC()
        webVC.urlString = QWebUrl.settingBeian
        webVC.naviTitle = "ICP/IP地址/域名信息备案管理系统"
        self.navigationController?.pushViewController(webVC, animated: true)
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        self.beianBtn.si.imagePosition(at: .right, space: 1)
    }
}

extension QAboutVC: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        var count = self.titles.count
        if VersionUpdateManager.instance.versionInfo.iosAudit == 1 {
            count -= 1
        }
        return count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: AboutItemCell.self)
        cell.titleLabel.text = self.titles[indexPath.row]
        if indexPath.row < 7 {
            cell.disclosure.isHidden = false
            cell.descriptionLabel.isHidden = true
            cell.dot.isHidden = true
        } else {
            cell.disclosure.isHidden = true
            cell.descriptionLabel.isHidden = false
            cell.descriptionLabel.text = QInfo.currentVersion ?? ""
            cell.dot.isHidden = !VersionUpdateManager.instance.shouldDisplayRedDot
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row < 7 {
            switch indexPath.row {
            case 0:
                let webVC = QWebVC()
                webVC.urlString = QWebUrl.userProtocol
                webVC.naviTitle = R.string.localizable.userProtocolTitle()
                self.navigationController?.pushViewController(webVC, animated: true)
                Tracker.track(event: SysAnalyticsSettingEventName.clickSettingAboutAgreement.rawValue)
            case 1:
                let webVC = QWebVC()
                webVC.urlString = QWebUrl.userPrivacy
                webVC.naviTitle = R.string.localizable.userPrivacyTitle()
                self.navigationController?.pushViewController(webVC, animated: true)
                Tracker.track(event: SysAnalyticsSettingEventName.clickSettingAboutPrivacy.rawValue)
            case 2:
                let webVC = QWebVC()
                webVC.naviTitle = R.string.localizable.userRuleThirdPartTitle()
                webVC.urlString = QWebUrl.thirdPart
                self.navigationController?.pushViewController(webVC, animated: true)
            case 3:
                let webVC = QWebVC()
                webVC.naviTitle = R.string.localizable.userCollectionInfoTitle()
                webVC.urlString = QWebUrl.collectionInfo
                self.navigationController?.pushViewController(webVC, animated: true)
            case 4:
                routeToURL(SiSYPHEURLPathMap.routeLogoutProtocol.rawValue, ["hybridUrl": QWebUrl.logoutAgreement, "hybridTitle": R.string.localizable.userCancelAcountTitle()])
                Tracker.track(event: SysAnalyticsSettingEventName.clickSettingAboutAccountNotice.rawValue)
            case 5:
                let webVC = QWebVC()
                webVC.urlString = QWebUrl.communityConvention
                webVC.naviTitle = R.string.localizable.userRuleCommunityTitle()
                self.navigationController?.pushViewController(webVC, animated: true)
            case 6:
                routeToURL(SiSYPHEURLPathMap.routeUserLicensed.rawValue)
                Tracker.track(event: SysAnalyticsSettingEventName.clickSettingAboutCompanyCertificates.rawValue)
            default:
                break
            }
        } else {
            if VersionUpdateManager.instance.shouldDisplayRedDot {
                VersionUpdateAlertView.display()
            } else {
                QToast(message: "当前已是最新版本")
            }
        }
    }
}
