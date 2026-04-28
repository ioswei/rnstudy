//
//  SIHWCalendarAlertView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// - 重磅发售日历

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval

protocol SIHWCalendarAlertDelegate: AnyObject {
    /// 当前点击选择日期
    /// - Parameter model: 日期
    func calendarAlertSelected(_ model: SIHWCalendarListItemModel)
}

class SIHWCalendarAlertView: UIView {
    
    /// 点击回调代理
    weak var delegate: SIHWCalendarAlertDelegate?
    
    /// 内容
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_l
    }
    
    /// 导航栏
    lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "重磅推荐日历"
        navBar.titleColor = .color_text_icon_black_1
        navBar.backgroundColor = .white
        navBar.addRightButton(barButton: navCloseButton) { [weak self] in
            guard let `self` = self else { return }
            /// 关闭弹窗
            self.dismiss()
        }
    }
    
    /// 关闭按钮
    lazy var navCloseButton = SIBarButton(image: UIImage.kitIcon(.close_regular))
    
    lazy var mainView = SIHWCalendarContentView().then { view in
        view.backgroundColor = .white
    }
    
    //MAKR: - init funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        mounted()
        viewLayout()
        bind()
        
//        let dateFormatter = DateFormatter()
//        dateFormatter.dateFormat = "yyyyMM"
//        dateFormatter.locale = Locale(identifier: "en_US_POSIX")
//        dateFormatter.timeZone = TimeZone(secondsFromGMT: 0) // 根据需要设置时区
//        if let date = dateFormatter.date(from: "202308") {
//            mainView.setupCurrentDate(date)
//        }
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func mounted() {
        backgroundColor = .xBlack(0)
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.height.equalTo(560.sfit)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
        }
        
        contentView.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(customNav.snp.bottom)
        }
    }
    
    func bind() {
        ///选中日期回调
        mainView.selectedItemBlock = { [weak self] model in
            guard let `self` = self else { return }
            self.delegate?.calendarAlertSelected(model)
            self.dismiss()
        }
    }
    
    /// 设置当前日期
    /// - Parameter date: 日期
    /// - Parameter categoryId: 分类ID
    public func setupCurrentDate(_ date: String, _ categoryCode: Int?) {
        mainView.viewModel.categoryCode = categoryCode
        mainView.setupCurrentDate(date)
    }
    
    //MARK: - funcs
    public func show() {
        UIView.animate(withDuration: 0.3) {
            self.backgroundColor = .xBlack(0.5)
        }
        
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = 0.3
        anim.values = [1.0,1.05,1.0]
        anim.repeatCount = 1
        contentView.layer.add(anim, forKey: nil)
    }
    
    public func dismiss() {
        UIView.animate(withDuration: 0.3) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.6, y: 0.6)
            self.alpha = 0
        } completion: { finish in
            self.removeFromSuperview()
        }
    }
    
}
