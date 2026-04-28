//
//  QOrderNavBarView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit


enum NavBarViewType {
    case order, personPage
}
class QOrderNavBarView: UIView {
    deinit {
        self.scrollView?.removeObserver(self, forKeyPath: "contentOffset")
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    func viewLayout() {
        self.backgroundColor = UIColor.clear
        self.addSubview(backView)
        backView.snp.makeConstraints { (make) in
            make.left.right.top.equalTo(0)
            make.height.equalTo(NavBarHeight)
        }
        self.addSubview(navbarView)
        navbarView.snp.makeConstraints { (make) in
            make.left.right.top.equalTo(0)
            make.height.equalTo(NavBarHeight)
        }
        navbarView.addSubview(leftButton)
        navbarView.addSubview(titleLabel)
        navbarView.addSubview(rightButton)
    }
    weak var scrollView: UIScrollView? {
        willSet {
            self.scrollView?.removeObserver(self, forKeyPath: "contentOffset")
        }
        didSet {
            self.scrollView?.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)
        }
    }
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        if self.noNetwork {
            return
        }
        if let currentScrollView = self.scrollView {
            let currentOffsetY = currentScrollView.contentOffset.y
            let offsetHeight = (navType == .order) ? (NavBarHeight * 2 - 10) : NavBarHeight
            let flag = currentOffsetY > (self.scrollLopHeight - offsetHeight)
            self.viewBarStyle = flag
            if currentOffsetY < 0 {
                self.navbarView.backgroundColor = .clear
                let height = ( currentOffsetY > 0 ? NavBarHeight : NavBarHeight + abs(currentOffsetY))
                self.backView.snp.remakeConstraints { (make) in
                    make.left.right.top.equalTo(0)
                    make.height.equalTo(height)
                }
            } else {
                let startCalculateY = self.scrollLopHeight - NavBarHeight*2
                if currentOffsetY != 0 {
                    if currentOffsetY > startCalculateY {
                        let viewDefaultAlpha = (navType == .order) ? 0.999 : 0.1
                        var viewalpha = (currentOffsetY - startCalculateY) / NavBarHeight
                        viewalpha = viewalpha < 1 ? viewDefaultAlpha * ((2 * viewalpha) > 1 ? 1 : (2 * viewalpha)) : 1
                        if viewalpha > 0 {
                            self.navbarView.backgroundColor = UIColor.white.withAlphaComponent(viewalpha)
                        } else {
                            self.navbarView.backgroundColor = .clear
                        }
                    } else {
                        self.navbarView.backgroundColor = .clear
                    }
                } else {
                    self.navbarView.backgroundColor = .clear
                }
                let height = (NavBarHeight - currentOffsetY > 0 ? (NavBarHeight - currentOffsetY) : 0)
                self.backView.snp.remakeConstraints { (make) in
                    make.left.right.top.equalTo(0)
                    make.height.equalTo(height)
                }
            }
        }
    }
    var navType:NavBarViewType = .order

    // MARK: - view style
    private var _viewBarStyle: Bool?
    var  viewBarStyle: Bool {
        get {
            return _viewBarStyle ?? false
        }
        set {
            if _viewBarStyle != newValue {
                _viewBarStyle = newValue
                self.updateBarStyle(flag: _viewBarStyle ?? false)
                self.si.getCurrentVC()?.setNeedsStatusBarAppearanceUpdate()
            }
        }
    }
    func updateBarStyle(flag: Bool) {
        self.translateSubject.onNext(flag)
        debugPrint("$$$$$$$$:\(flag)")
        if flag {
            self.titleLabel.textColor = UIColor.black
            self.titleLabel.alpha = 1
            let leftButtonImage = EFIconFontSisypheTool.imageBackColor(.black)
            self.leftButton.setImage(leftButtonImage, for: .normal)
            let rightButtonImage = EFIconFontSisypheTool.imageIMIcon()
            self.rightButton.setImage(rightButtonImage, for: .normal)
        } else {
            self.titleLabel.textColor = UIColor.white
            self.titleLabel.alpha = 0
            let leftButtonImage = EFIconFontSisypheTool.imageBackColor(.white)
            self.leftButton.setImage(leftButtonImage, for: .normal)
            let rightButtonImage = EFIconFontSisypheTool.imageIMIcon(false)
            self.rightButton.setImage(rightButtonImage, for: .normal)
        }
    }
    // MARK: - properties
    var scrollLopHeight: CGFloat = 0
    var styleColor: UIColor? {
        didSet {
            self.backView.backgroundColor = styleColor
        }
    }
    var noNetwork: Bool = false {
        didSet {
            self.updateBarStyle(flag: noNetwork)
            self.viewBarStyle = noNetwork
            if noNetwork {
                self.navbarView.backgroundColor = .white
            } else {
                self.navbarView.backgroundColor = .clear
            }
        }
    }
    // MARK: - lazy properties
    lazy var translateSubject = PublishSubject<Bool>()
    lazy var backView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.clear
        return view
    }()
    lazy var navbarView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.clear
        return view
    }()

    lazy var leftButton: QButton = {
        let leftBtn = QButton.init(frame: CGRect(x: 16, y: QHeightStatus, width: 54, height: 44))
        leftBtn.contentHorizontalAlignment = .left
        leftBtn.setImage(EFIconFontSisypheTool.imageBackColor(.black), for: .normal)
        leftBtn.adjustsImageWhenHighlighted = false
        return leftBtn
    }()

    lazy var titleLabel: UILabel = {
        let label = UILabel.label(.xRegular(18), textColor: .black, text: "")
        label.frame = CGRect(x: (QWidthScreen-200)/2, y: QHeightStatus, width: 200, height: 44)
        label.textAlignment = .center
        return label
    }()

    lazy var rightButton: QButton = {
        let rightBtn = QButton.init(frame: CGRect(x: (QWidthScreen - 54 - 16), y: QHeightStatus, width: 54, height: 44))
        rightBtn.setImage(EFIconFontSisypheTool.imageIMIcon(false), for: .normal)
        rightBtn.contentHorizontalAlignment = .right
        navbarView.addSubview(rightBtn)
        rightBtn.adjustsImageWhenHighlighted = false
        return rightBtn
    }()
}
