//
//  SISwitchBrowseButton.swift
//  SISYPHE
//
//  Created by blank on 2024/6/4.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SISwitchBrowseButton: UIView {
    private var selectIndex: Int = 0

    var selectItmeBlock: ((Int) -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor.color_background_gray_1
        addSubview(sliderView)
        addSubview(largeImageView)
        addSubview(miniImageView)
        addSubview(button)
        sliderView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalToSuperview().multipliedBy(0.5)
        }
        miniImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().multipliedBy(0.5)
            make.centerY.equalToSuperview()
        }
        largeImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().multipliedBy(1.5)
            make.centerY.equalToSuperview()
        }
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        layer.borderWidth = 1
        layer.borderColor = UIColor.color_line_gray_2.cgColor
    }

    func setCornerRadius(_ radius: CGFloat) {
        cornerRadius = radius
        sliderView.cornerRadius = radius
    }

    @objc private func switchAction() {
        if selectIndex == 0 {
            UIView.animate(withDuration: 0.2) {
                self.sliderView.snp.remakeConstraints { make in
                    make.right.equalToSuperview()
                    make.top.bottom.equalToSuperview()
                    make.width.equalToSuperview().multipliedBy(0.5)
                }
                self.layoutIfNeeded()
            } completion: { _ in
                self.selectIndex = 1
                self.selectItmeBlock?(1)
            }
        } else {
            UIView.animate(withDuration: 0.2) {
                self.sliderView.snp.remakeConstraints { make in
                    make.left.top.bottom.equalToSuperview()
                    make.width.equalToSuperview().multipliedBy(0.5)
                }
                self.layoutIfNeeded()
            } completion: { _ in
                self.selectIndex = 0
                self.selectItmeBlock?(0)
            }
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    /// 大图
    private lazy var largeImageView: UIImageView = {
        let imageView = UIImageView(image: UIImage(named: "large_image"))
        return imageView
    }()

    /// 小图
    private lazy var miniImageView: UIImageView = {
        let imageView = UIImageView(image: UIImage(named: "mini_image"))
        return imageView
    }()

    /// 滑块
    private lazy var sliderView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()

    private lazy var button: NoHighlightButton = {
        let button = NoHighlightButton(frame: .zero)
        button.addTarget(self, action: #selector(switchAction), for: .touchUpInside)
        return button
    }()
}
