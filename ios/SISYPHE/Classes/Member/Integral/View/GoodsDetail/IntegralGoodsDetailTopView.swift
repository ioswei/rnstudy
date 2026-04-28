//
//  IntegralGoodsDetailTopView.swift
//  SISYPHE
//
//  Created by Link on 2021/10/20.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
class IntegralGoodsDetailTopView: UIView {
    var backShadowBtn: UIButton! // 有阴影背景按钮
    var backBtn: UIButton! // 白色View的返回按钮
    var titleLabel: UILabel!
    var backBlock: Function?
    let kTopViewH = 44.0

    lazy var shadowView = UIView().then { view in
        view.backgroundColor = .clear
    }

    lazy var lightView = UIView().then { view in
        view.backgroundColor = .white
        view.alpha = 0
    }

    lazy var statusBackView = UIView().then { view in
        view.backgroundColor = .white
        view.alpha = 0
    }

    var tableOffSetY: CGFloat? {
        didSet {
            var nowOffSetY = tableOffSetY ?? 0
            if nowOffSetY <= 0 {
                nowOffSetY = 0
                shadowView.alpha = 1.0
                lightView.alpha = 0
                statusBackView.alpha = 0
                return
            }
            let changeHeight = (QWidthScreen - self.height) / 2 // 开始切换显示的中间值
            // 当前显示阴影View，并且逐渐消失
            if nowOffSetY <= changeHeight {
                let shadowAlpha = 1 - (nowOffSetY / changeHeight)
                shadowView.alpha = shadowAlpha
                lightView.alpha = 0
                statusBackView.alpha = 0
            } else {
                var lightAlpha = ((nowOffSetY - changeHeight) / changeHeight)
                if lightAlpha > 1 {
                    lightAlpha = 1
                }
                lightView.alpha = lightAlpha
                statusBackView.alpha = lightAlpha
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)

        addSubviews([shadowView, lightView, statusBackView])
        shadowView.snp.makeConstraints { make in
            make.leading.right.bottom.equalToSuperview()
            make.height.equalTo(kTopViewH)
        }

        lightView.snp.makeConstraints { make in
            make.leading.right.bottom.equalToSuperview()
            make.height.equalTo(kTopViewH)
        }

        statusBackView.snp.makeConstraints { make in
            make.leading.right.top.equalToSuperview()
            make.bottom.equalTo(lightView.snp.top)
        }

        backShadowBtn = UIButton(type: .custom).then { btn in
            btn.setImage(EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconArrowLeft, 24, .white), for: .normal)
            btn.setBackgroundImage(UIImage(color: UIColor.black.withAlphaComponent(0.5), size: CGSize(width: 108, height: 108)).withRoundedCorners(), for: .normal)
            shadowView.addSubview(btn)
            btn.snp.makeConstraints { make in
                make.centerY.equalToSuperview()
                make.leading.equalTo(10)
                make.width.height.equalTo(36)
            }
            btn.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
        }

        backBtn = UIButton(type: .custom).then { btn in
            btn.setImage(EFIconFontSisypheTool.imageBackColor(.black), for: .normal)
            lightView.addSubview(btn)
            btn.snp.makeConstraints { make in
                make.centerY.equalToSuperview()
                make.leading.equalTo(kMargin)
                make.width.height.equalTo(24)
            }
            btn.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
        }

        titleLabel = UILabel().then({ label in
            label.qk.setProperty(font: .xRegular(18), title: "兑换礼品详情", fontColor: .black, superView: lightView, frame: CGRect.zero) { make in
                make.center.equalTo(self.lightView)
                make.width.equalTo(QWidthScreen - 90)
            }
            label.textAlignment = .center
        })
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func leftClick() {
        if backBlock != nil {
            backBlock!()
        }
    }
}
