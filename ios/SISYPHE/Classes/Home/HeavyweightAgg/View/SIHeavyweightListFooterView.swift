//
//  SIHeavyweightListFooterView.swift
//  SISYPHE
//
//  Created by blank on 2024/6/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SIHeavyweightListFooterView: UICollectionReusableView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(footerView)
        footerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    class func size() -> CGSize {
        return CGSize(width: QWidthScreen, height: SIFooterView.height())
    }

    private lazy var footerView: UIView = {
        let view = SIFooterView()
        return view
    }()
}

class SIFooterView: UIView {
    class func height() -> CGFloat {
        return UIFont.font_body_03_400().lineHeight + SpacingMacro.spacing_xxl * 2
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func viewLayout() {
        addSubview(leftLineView)
        addSubview(titleLabel)
        addSubview(rightLineView)
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.height.equalTo(UIFont.font_body_03_400().lineHeight)
            make.top.equalTo(SpacingMacro.spacing_xxl)
            make.bottom.equalTo(-SpacingMacro.spacing_xxl)
        }
        leftLineView.snp.makeConstraints { make in
            make.right.equalTo(titleLabel.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 4.sfit, height: 1.sfit))
        }
        rightLineView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 4.sfit, height: 1.sfit))
        }
    }

    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_body_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "到底了"
        return label
    }()

    private lazy var leftLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_text_icon_black_5
        return view
    }()

    private lazy var rightLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_text_icon_black_5
        return view
    }()
}
