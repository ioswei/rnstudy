//
//  HomeSearchNavView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit
import class SiSYPHEUIKit.FSPagerView
import SnapKit
import SiSYPHEUrlRoutes

import SiSYPHEUIKit

class HomeSearchNavView: UIView {
    /// 因为初始化时机的问题，这里不能使用let常量，否则高度会矮一点
    static var height: CGFloat {
        NavBarHeight
    }
    
    let viewModel = SIHomeViewModel()
    
    var searchAction: Function?
    var messageAction: Function?
    var scannerAction: Function?
    var calendarAction: Function?
    var clickText = ""
    var dataArr = [ShadingWordModel]() {
        didSet {
            self.searchView.dataArray = dataArr
        }
    }

    lazy var searchView = QSearchView().then { view in
        view.edges = UIEdgeInsets.zero
        view.searchBgColor = .color_background_gray_2
        view.bgColor = .clear
        view.isShowCartButton = false
        view.iconView.image =  R.image.home_icon_search()?.scaled(toWidth: 20)?.si.imageWithTintColor(color: .color_text_icon_black_4)
        let scannerIcon = R.image.home_scanner_icon()?.si.imageWithTintColor(color: .color_text_icon_black_2)
        view.scannerButton.setImage(scannerIcon, for: .normal)
        view.searchLabelColor = .color_text_icon_black_4
        view.searchButton.addShadow(ofColor: .clear)
    }
    
    lazy var actionButton = UIButton().then { button in
        button.setImage(messageBlackIcon, for: .normal)
        button.addTarget(self, action: #selector(messageButtonClicked), for: .touchUpInside)
    }

    lazy var calendarButton = NoHighlightButton().then { button in
        button.setImage(calendarBlackIcon, for: .normal)
        button.addTarget(self, action: #selector(calendarButtonClicked), for: .touchUpInside)
    }
    
    /// 阅历红点🔴
    lazy var calendarRedPoint = UIView().then { view in
        view.backgroundColor = .color_background_brand_tertiary_6
        view.cornerRadius = 3
        view.isHidden = true
    }
    
    private let messageBlackIcon = R.image.home_message_icon()?.si.imageWithTintColor(color: .black)
    private let calendarBlackIcon = R.image.home_nav_calendar()?.si.imageWithTintColor(color: .black)

    private lazy var countLabel = UILabel().then { label in
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 8
        label.font = .xRegular(11)
        label.textColor = .white
        label.textAlignment = .center
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        
        addSubviews([actionButton, countLabel, searchView, calendarButton, calendarRedPoint])

        searchView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.bottom.equalToSuperview().offset(-8)
            make.height.equalTo(QSearchView.searchHeight)
        }
        
        searchView.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.clickText = string
        }

        searchView.searchAction = { [weak self] in
            guard let `self` = self else { return }
            self.searchAction?()
        }
        
        searchView.scannerAction = { [weak self] in
            guard let `self` = self else { return }
            self.scannerAction?()
        }
        
        calendarButton.snp.makeConstraints { make in
            make.width.height.equalTo(24)
            make.left.equalTo(searchView.snp.right).offset(16)
            make.centerY.equalTo(searchView)
        }
        
        actionButton.snp.makeConstraints { make in
            make.width.height.equalTo(24)
            make.trailing.equalToSuperview().offset(-16)
            make.left.equalTo(calendarButton.snp.right).offset(16)
            make.centerY.equalTo(searchView)
        }
                
        countLabel.snp.makeConstraints { maker in
            maker.width.height.equalTo(16)
            maker.top.equalTo(actionButton.snp.top).offset(-6)
            maker.left.equalTo(self.actionButton.snp.right).offset(-10).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
        
        calendarRedPoint.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 6, height: 6))
            make.left.equalTo(calendarButton.snp.right).offset(-2)
            make.bottom.equalTo(calendarButton.snp.top).offset(2)
        }
        
        fetchCalendarRedPoint()
        
        ///小红点隐藏
        QNotification.addObserver(self, selector: #selector(updateCalendarRedPoint), name: QNotificationKey.navCalendarRedPointKey.name, object: nil)
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 获取阅历小红点开关
    func fetchCalendarRedPoint() {
        viewModel.calendarRedPiontRelay.subscribe(onNext: { [weak self] flag in
            guard let self = self else { return }
            ///一天内只显示一次
            if flag {
                self.checkCalendarRedPoint()
            }
        }).disposed(by: rx.disposeBag)
        viewModel.fetchCalendarRedPoint()
    }

    /// 检查小红点本地状态
    func checkCalendarRedPoint() {
        if let cacheDate = QData.cache.date(forKey: QKeys.indexNavCalendarRedPoint.rawValue) {
            // 检查两个 Date 是否在同一天
            let isSameDay = Calendar.current.isDate(cacheDate, inSameDayAs: QSign.shared.getSystemTime())
            self.calendarRedPoint.isHidden = isSameDay
        } else {
            self.calendarRedPoint.isHidden = false
        }
    }
    
    @objc private func messageButtonClicked() {
        messageAction?()
        ///埋点
        Tracker.track(event: QBuryPoint.MainPageNoticeButtonClick, properties: nil)
    }

    @objc private func calendarButtonClicked() {
        calendarAction?()
        ///埋点
        Tracker.track(event: QBuryPoint.MainPageCalendarButtonClick, properties: nil)
    }
    
    func setCount(_ count: Int) {
        if count > 0 {
            countLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(11))
            countLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
        } else {
            countLabel.isHidden = true
        }
    }
    
    /// 更新阅历小红点状态
    @objc func updateCalendarRedPoint() {
        calendarRedPoint.isHidden = true
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}
