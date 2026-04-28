//
//  SIHWCalendarCollectionReusableView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 日历 节头 节尾

import UIKit
import SiSYPHEUIKit
import SwifterSwift
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval

class SIHWCalendarCollectionHeader: UICollectionReusableView {
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_black_1
        label.font = .font_title_04_500()
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
    }
    
    /// 更新显示日期
    /// - Parameter date: 日期
    public func updateDate(_ date: Date?) {
        if let current = date {
            titleLabel.text = "\(current.year)年\(current.month)月"
        } else {
            titleLabel.text = ""
        }
    }
    
    /// 修改标题
    /// - Parameter title: 标题
    public func setTitle(_ title: String) {
        titleLabel.text = title
    }
    
    class func headerHeight() -> CGFloat {
        return SpacingMacro.spacing_s * 2.0 + UIFont.font_title_04_500().slineHeight
    }
    
}

class SIHWCalendarCollectionFooter: UICollectionReusableView {
    
    /// 点击回调
    var tapItemBlock: ((SIHWCalendarListItemModel) -> Void)?
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.text = "敬请期待"
        label.textColor = .color_text_icon_black_3
        label.font = .font_title_04_500()
        return label
    }()
    
    private lazy var mainView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    /// 底部分割线
    private lazy var bottomLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = true
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubviews([titleLabel, mainView, bottomLine])
        
        bottomLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(13.5.sfit)
            make.right.equalToSuperview().inset(13.5.sfit)
            make.height.equalTo(1)
            make.bottom.equalToSuperview().inset(SpacingMacro.spacing_s)
        }
        
        mainView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
            make.bottom.equalTo(bottomLine.snp.top).offset(-SpacingMacro.spacing_s - SpacingMacro.spacing_xs)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(titleLabel.lineHeight)
            make.bottom.equalTo(mainView.snp.top).offset(-SpacingMacro.spacing_s - SpacingMacro.spacing_xxs)
        }
        
    }
    
    public func updateModels(_ models: [SIHWCalendarListItemModel]) {
        mainView.removeSubviews()
        var lastView: SIHWCalendarCCellThingItem?
        models.enumerated().forEach { (index, item) in
            let itemView = SIHWCalendarCCellThingItem()
            itemView.updateModel(item)
            mainView.addSubview(itemView)
            itemView.snp.makeConstraints { make in
                if let last = lastView {
                    if index % 7 == 0 {
                        make.top.equalTo(last.snp.bottom).offset(SpacingMacro.spacing_xs)
                        make.left.equalToSuperview()
                    } else {
                        make.top.equalTo(last)
                        make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_xs)
                    }
                } else {
                    make.left.top.equalToSuperview()
                }
                
                if index == models.count - 1 {
                    ///最后
                    make.bottom.equalToSuperview()
                }
            }
            itemView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                ///点击
                tapItemBlock?(item)
            }).disposed(by: rx.disposeBag)
            lastView = itemView
        }
        
    }
    
    public func updateTitle(_ date: Date?) {
        ///title
        if let month = date?.month {
            titleLabel.text = "\(month)月敬请期待"
        } else {
            titleLabel.text = "敬请期待"
        }
    }
    
    
    class func footerHeight(_ num: Int) -> CGFloat {
        let sections = (num / 7 + (num % 7 > 0 ? 1 : 0)).cgFloat
        let itemsHeight = 36.sfit * sections
        let itemsSpacings = SpacingMacro.spacing_xs * (sections - 1)
        let moreSectionHeight = itemsHeight + itemsSpacings
        ///固定默认
        let defaultHeight = SpacingMacro.spacing_s * 2.0 + 1.0
        ///事件列表 - 1行
        let thingsHeight = SpacingMacro.spacing_xs + SpacingMacro.spacing_xxs + moreSectionHeight
        ///标题
        let titleHeight = SpacingMacro.spacing_s * 2.0 + UIFont.font_title_04_500().slineHeight + SpacingMacro.spacing_m
        return defaultHeight + thingsHeight + titleHeight
    }
    
    class func footerMinHeight() -> CGFloat {
        return SpacingMacro.spacing_s * 2.0 + 1.0
    }
    
}
