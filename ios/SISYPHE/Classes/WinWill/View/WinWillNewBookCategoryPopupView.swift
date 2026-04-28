//
//  WinWillNewBookCategoryPopupView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.PublishSubject
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import func SiSYPHEBase.RGBA
import func SiSYPHEBase.RGB
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit


class WinWillNewBookCategoryPopupView: UIView {
    var disposeBag = DisposeBag()
    // MARK: - override
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        let backgoundView = UIView()
        backgoundView.backgroundColor = .clear
        backgoundView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        self.addSubview(backgoundView)
        
        let tapGestureRecognizer = UITapGestureRecognizer()
        tapGestureRecognizer.addTarget(self, action: #selector(dismiss))
        backgoundView.addGestureRecognizer(tapGestureRecognizer)
        
        self.addSubview(self.backgoundContentView)
        self.addSubview(self.contentView)
        
        self.menuButton.frame = CGRect(x: QWidthScreen - 75,
                                       y: QHeightStatus + QHeightNavigation,
                                       width: 75, height: 52)
        self.addSubview(self.menuButton)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.backgoundContentView.layer.shadowPath = UIBezierPath(rect: self.backgoundContentView.bounds).cgPath
    }
    // MARK: -  @objc func
    @objc func menuButtonAction() {
        Tracker.track(event: SysAnalyticsBookListEventName.clickBookListfold.rawValue)
        dismiss()
    }
    
    @objc func show() {
        guard let window = QMainWindow else { return }
        window.addSubview(self)
        self.y = QHeightScreen
        self.backgroundColor = RGBA(0, 0, 0, 0)
        if #available(iOS 12, *) {
            UIView.animate(withDuration: 0.4, delay: 0, usingSpringWithDamping: 0, initialSpringVelocity: 0, options: .curveEaseInOut, animations: {
                self.y = 0
                self.backgroundColor = RGBA(0, 0, 0, 0.0)
            }) { (_) in
                self.backgroundColor = RGBA(0, 0, 0, 0.0)
            }
        } else {
            
            self.y = -QHeightScreen
            UIView.animate(withDuration: 0.4, animations: {
                self.y = 0
                self.backgroundColor = RGBA(0, 0, 0, 0.0)
            }) { (_) in
                self.backgroundColor = RGBA(0, 0, 0, 0.0)
            }
        }
    }
    
    @objc func dismiss() {
        self.menuButton.isSelected = false
        self.removeFromSuperview()
    }
    var toolBarStyle: StoreToolBarStyle = .concept {
        didSet {
            if self.toolBarStyle == .concept {
                self.menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .xD7A462), for: .normal)
                self.menuButton.setTitleColor(.xD7A462, for: .normal)
            } else {
                self.menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .x046626), for: .normal)
                self.menuButton.setTitleColor(.x046626, for: .normal)
            }
        }
    }
    func layoutButtons() {
        // TODO: 后期找到合适方法取代下面方法，过于冗长
        guard let chipTitleArray = list else {
            return
        }
        /// 标签起始X坐标
        var chipOriginX: CGFloat = 16
        
        /// 标签起始Y坐标
        var chipOriginY: CGFloat = 8
        
        for index in 0...chipTitleArray.count {
            /// 标签文本
            var chipString = "全部"
            if index != 0 {
                chipString = chipTitleArray[index-1].categoryName
            }
            /// 标签宽度(文本宽度加左右16像素的间距)
            var chipStringWidth = chipString.si.widthForComment(font: .xRegular(14))
            chipStringWidth = max(52, chipStringWidth + 24)
            chipStringWidth = min(QWidthScreen - 32, chipStringWidth)//限制最大值
            //let chipStringWidth = (QWidthScreen - 15.fit * 2 - 10.fit * 3) / 4
            
            /// 处理标签坐标区域
            if chipOriginX + chipStringWidth + 12 > QWidthScreen {
                chipOriginX = 16
                chipOriginY += (32 + 12)
            }
            
            // 35.fit为控件30的高度加间距5
            contentView.snp.remakeConstraints { (maker) in
                maker.height.equalTo(chipOriginY + 35).priority(.high)
                maker.edges.equalTo(self)
            }
            
            // 标签样式
            let button = CategoryButton().then { (maker) in
                maker.frame = CGRect(x: chipOriginX, y: chipOriginY, width: chipStringWidth, height: 32)
                maker.cornerRadius = 16
                maker.borderWidth = 0.5
                maker.layer.masksToBounds = true
                maker.setTitleColor(.black, for: .normal)
                maker.adjustsImageWhenHighlighted = false
                maker.titleLabel?.font = .xRegular(14)
                maker.si.backgroundColor(UIColor.xF0F0F0, for: .normal)
                maker.toolBarStyle = self.toolBarStyle
                if self.toolBarStyle == .concept {
                    maker.setTitleColor(.xD7A462, for: .selected)
                    maker.si.backgroundColor(UIColor.xD7A462.withAlphaComponent(0.1), for: .selected)
                } else {
                    maker.setTitleColor(.x046626, for: .selected)
                    maker.si.backgroundColor(UIColor(hex: 0xECF4F0), for: .selected)
                }
                maker.tag = index
                maker.setTitle(chipString, for: .normal)
                // 默认勾选第一栏
                if index == selectedIndex {
                    lastSelectedButton = maker
                    maker.isSelected = true
                } else {
                    maker.isSelected = false
                }
                // 按钮点击处理
                maker.rx.tap.bind { [weak self] in
                    self!.lastSelectedButton.isSelected = false
                    maker.isSelected = true
                    self!.lastSelectedButton = maker
                    self?.selectedSubject.onNext(index)
                    self?.dismiss()
                }.disposed(by: rx.disposeBag)
                buttonArray.append(maker)
            }
            contentView.addSubview(button)
            chipOriginX = button.frame.maxX + 12
        }
        
        contentView.contentSize = CGSize.init(width: 0, height: chipOriginY + 30 + 12 + 10)
        contentView.snp.remakeConstraints { (maker) in
            maker.height.equalTo(min(QHeightScreen-QHeightBottom-NavBarHeight-46, chipOriginY + 30 + 12 + 10)).priority(.high)
            maker.top.equalTo(NavBarHeight+46)
            maker.left.equalTo(0)
            maker.right.equalTo(0)
        }
        backgoundContentView.snp.remakeConstraints { (maker) in
            maker.left.right.bottom.equalTo(contentView)
            maker.top.equalTo(NavBarHeight)
        }
        self.layoutIfNeeded()
    }
    // MARK: - Setter
    var list: [Category]? {
        didSet {
            if let typeModel = list, typeModel.count > 0 {
                _ = contentView.subviews.map { (subView) in
                    if subView is CategoryButton {
                        subView.removeFromSuperview()
                    }
                }
                layoutButtons()
            }
        }
    }
    // MARK: - lazy
    lazy var menuButton: NoHighlightButton = {
        let menuButton = NoHighlightButton()
        menuButton.addTarget(self, action: #selector(menuButtonAction), for: .touchUpInside)
        menuButton.setImage(R.image.icon_label_up()?.si.imageWithTintColor(color: .x046626), for: .normal)
        menuButton.setTitle("收起", for: .normal)
        menuButton.setTitleColor(.x046626, for: .normal)
        menuButton.titleLabel?.font = .xLight(12)
        menuButton.titleEdgeInsets = UIEdgeInsets(top: 0, left: -8, bottom: 0, right: 8)
        menuButton.imageEdgeInsets = UIEdgeInsets(top: 0, left: 32, bottom: 0, right: -32)
        return menuButton
    }()
    
    lazy var contentView = UIScrollView().then { (contentView) in
        contentView.backgroundColor = .clear
        contentView.showsVerticalScrollIndicator = false
    }
    
    lazy var backgoundContentView = UIView().then { (contentView) in
        contentView.backgroundColor = .white
        contentView.layer.shadowOffset = CGSize(width: 0, height: 5)
        contentView.layer.opacity = 1
        contentView.layer.shadowOpacity = 0.9
        contentView.layer.shadowColor = UIColor.adapterColor("#E5E5E5").withAlphaComponent(0.5).cgColor
    }
    
    // MARK: - Propertie
    /// 标签按钮数组
    private var buttonArray: [UIButton] = []
    /// 记录最后一个选中的按钮(标签按钮数组)
    private var lastSelectedButton = UIButton()
    var selectedSubject = PublishSubject<Int>()
    var selectedIndex: Int = 0
}

internal class CategoryButton: UIButton {
    var toolBarStyle: StoreToolBarStyle = .concept
    override var isSelected: Bool {
        didSet {
            if self.toolBarStyle == .concept {
                self.borderColor = self.isSelected ? .xD7A462 : .clear
            } else {
                self.borderColor = self.isSelected ? .x046626 : .clear
            }
        }
    }
}

