//
//  StoreLabelMoreView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import UIKit


class StoreLabelMoreView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.addSubview(self.arrowRightImageView)

        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.height.equalTo(24)
            maker.center.equalToSuperview()
        }

        self.addSubview(self.arrowRightImageView)
        self.arrowRightImageView.snp.makeConstraints { maker in
            maker.left.equalTo(titleLabel.snp.right).offset(4)
            maker.centerY.equalTo(titleLabel.snp.centerY)
            maker.height.width.equalTo(12)
        }
    }

    lazy var titleLabel = SISLabel().then { (maker) in
        maker.setContentHuggingPriority(.required, for: .horizontal)
        maker.textColor = .x7A7A7A
        maker.font = .xRegular(12)
        maker.numberOfLines = 1
        maker.textAlignment = .center
        maker.verticalAlignment = .VerticalAlignmentMiddle
        maker.lineBreakMode = .byTruncatingTail
        maker.text = "查看更多"
    }

    lazy var arrowRightImageView: UIImageView = {
        let view = UIImageView.init()
        view.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.black.withAlphaComponent(0.3))
        return view
    }()
}
