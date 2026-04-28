//
//  SIWSPriceSortButton.swift
//  SISYPHE
//
//  Created by yh on 2025/4/23.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

enum SIWSPriceSortButtonState {
    case normal
    case up
    case down
}

class SIWSPriceSortButton: UIView {
    
    var title: String = "" {
        didSet {
            titleLabel.text = title
        }
    }
    
    var state: SIWSPriceSortButtonState = .normal {
        didSet {
            if oldValue == state {
                return
            }
            update()
        }
    }
    
    var titleSelectColor: UIColor = UIColor.color_text_icon_white_1 {
        didSet {
            if state != .normal {
                update()
            }
        }
    }
    
    var titleNormalColor: UIColor = UIColor.color_text_icon_white_3 {
        didSet {
            if state == .normal {
                update()
            }
        }
    }
    
    var imageSelectColor: UIColor = UIColor.color_text_icon_white_1 {
        didSet {
            if state != .normal {
                update()
            }
        }
    }
    
    var imageNormalColor: UIColor = UIColor.color_text_icon_white_3 {
        didSet {
            if state == .normal {
                update()
            }
        }
    }
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_white_3
        label.text = "价格"
        return label
    }()
    
    private lazy var rightView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var upImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "ws_up")?.si.imageWithTintColor(color: imageNormalColor)
        return imageView
    }()
    
    private lazy var downImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "ws_down")?.si.imageWithTintColor(color: imageNormalColor)
        return imageView
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    private func viewLayout() {
        addSubviews([titleLabel,
                     rightView])
        
        titleLabel.snp.makeConstraints { make in
            make.top.left.centerY.equalToSuperview()
        }
        
        rightView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
        }
        
        rightView.addSubviews([upImageView,
                               downImageView])
        upImageView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(8.sfit)
            make.right.equalTo(-8.sfit)
            make.size.equalTo(CGSize(width: 4.5, height: 3.5).sfit)
        }
        
        downImageView.snp.makeConstraints { make in
            make.top.equalTo(upImageView.snp.bottom).offset(3.sfit)
            make.left.equalTo(8.sfit)
            make.size.equalTo(CGSize(width: 4.5, height: 3.5).sfit)
            make.bottom.equalToSuperview()
        }
    }
    
    private func update() {
        switch state {
        case .normal:
            titleLabel.textColor = titleNormalColor
            upImageView.image = UIImage.init(named: "ws_up")?.si.imageWithTintColor(color: imageNormalColor)
            downImageView.image = UIImage.init(named: "ws_down")?.si.imageWithTintColor(color: imageNormalColor)
        case .up:
            titleLabel.textColor = titleSelectColor
            upImageView.image = UIImage.init(named: "ws_up")?.si.imageWithTintColor(color: imageSelectColor)
            downImageView.image = UIImage.init(named: "ws_down")?.si.imageWithTintColor(color: imageNormalColor)
        case .down:
            titleLabel.textColor = titleSelectColor
            upImageView.image = UIImage.init(named: "ws_up")?.si.imageWithTintColor(color: imageNormalColor)
            downImageView.image = UIImage.init(named: "ws_down")?.si.imageWithTintColor(color: imageSelectColor)
        }
    }
}
