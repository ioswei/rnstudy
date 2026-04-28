//
//  SIBackToTopView.swift
//  SISYPHE
//
//  Created by blank on 2024/6/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

/// 回到顶部
public class SIBackToTopView: UIView {
    var tapBlock: (() -> Void)?

    var isHot:Bool = true {
        didSet {
            if oldValue == isHot {
                return
            }
            if isHot {
                imageView.isHidden = false
                titleLabel.numberOfLines = 1
                titleLabel.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(imageView.snp.bottom)
                }
                titleLabel.text = "置顶"
            } else {
                imageView.isHidden = true
                titleLabel.numberOfLines = 2
                titleLabel.snp.remakeConstraints { make in
                    make.center.equalToSuperview()
                }
                titleLabel.text = "回到\n今天"
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(imageView)
        addSubview(titleLabel)
        imageView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.centerX.equalToSuperview()
        }
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(imageView.snp.bottom)
        }
        cornerRadius = 40.sfit / 2
        backgroundColor = .black.withAlphaComponent(0.5)
        alpha = 0
        rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.tapBlock?()
        }).disposed(by: rx.disposeBag)
    }

    public class func size() -> CGSize {
        return CGSize(width: 40.sfit, height: 40.sfit)
    }

    public class func addToSuperView(_ view: UIView, _ hasTabBar: Bool = false) -> SIBackToTopView {
        let topView = SIBackToTopView(frame: .zero)
        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.size.equalTo(SIBackToTopView.size())
            make.bottom.equalTo(hasTabBar ? -48.sfit : -48.sfit - QSafeHeightBottom())
        }
        return topView
    }

    func show() {
        self.alpha = 1.0
//        layer.removeAllAnimations()
//        if alpha == 1 {
//            return
//        }
//        UIView.animate(withDuration: 0.2) {
//            self.alpha = 1.0
//        } completion: { _ in
//        }
    }

    func dismiss() {
        self.alpha = 0
//
//        layer.removeAllAnimations()
//        if alpha == 0 {
//            return
//        }
//        UIView.animate(withDuration: 0.2) {
//            self.alpha = 0
//        } completion: { _ in
//            self.alpha = 0
//        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private lazy var imageView: UIImageView = {
        let view = UIImageView(image: UIImage(named: "back_to_top"))
        return view
    }()

    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_05_400(), textColor: .color_text_icon_white_1, text: "置顶")
        return label
    }()
}
