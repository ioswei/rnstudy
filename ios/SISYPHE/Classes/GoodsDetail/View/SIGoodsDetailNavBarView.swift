//
//  SIGoodsDetailNavBar.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SiSYPHEBase
import typealias SiSYPHEBase.Function
import UIKit

class SIGoodsDetailNavBarView: UIView {
    
    var backBlock: Function?
    var shareBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.bottom.right.left.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func change(_ alpha: CGFloat) {
        shareButton.isHidden = false
        backgroundColor = .white.withAlphaComponent(alpha)
        customNav.titleColor = .color_text_icon_black_1.withAlphaComponent(alpha)
        if alpha <= 0 {
            leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).withTintColor(.color_text_icon_white_1))
            shareButton.udpateButtonImage(UIImage.kitIcon(.share).withTintColor(.color_text_icon_white_1))
            leftButton.backgroundColor = .black.withAlphaComponent(0.3)
            shareButton.backgroundColor = .black.withAlphaComponent(0.3)
        } else {
            let buttonColor = UIColor.interpolateColor(fromColor: .color_text_icon_white_1, toColor: .color_text_icon_black_1, progress: alpha)
            leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).withTintColor(buttonColor))
            shareButton.udpateButtonImage(UIImage.kitIcon(.share).withTintColor(buttonColor))
            let colorAlpha = (1 - alpha) > 0.3 ? 0.3 : (1 - alpha)
            leftButton.backgroundColor = .black.withAlphaComponent(colorAlpha)
            shareButton.backgroundColor = .black.withAlphaComponent(colorAlpha)
        }
    }
    
    func playerIsFullscreen() {
        leftButton.image = UIImage.kitIcon(.arrow_left).withTintColor(.color_text_icon_white_1)
        leftButton.backgroundColor = .clear
        shareButton.isHidden = true
    }
    
    /// 导航栏
    lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = ""
        navBar.titleColor = .color_text_icon_black_1.withAlphaComponent(0.0)
        navBar.backgroundColor = .clear
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.backBlock?()
        }
        navBar.addRightButton(barButton: shareButton) { [weak self] in
            guard let `self` = self else { return }
            /// 分享
            self.shareBlock?()
        }
    }
    
    /// 返回按钮
    private lazy var leftButton: SIBarButton = {
        var button = SIBarButton(image: UIImage.kitIcon(.arrow_left).withTintColor(.color_text_icon_white_1))
        button.backgroundColor = .black.withAlphaComponent(0.3)
        button.si.cornerRadius = 32.0/2.0
        return button
    }()
    
    /// 分享按钮
    public lazy var shareButton: SIBarButton = {
        var button = SIBarButton(image:  UIImage.kitIcon(.share).withTintColor(.color_text_icon_white_1))
        button.backgroundColor = .black.withAlphaComponent(0.3)
        button.si.cornerRadius = 32.0/2.0
        return button
    }()
}
