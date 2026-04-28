//
//  UserReportHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class UserReportHeaderView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.top.equalTo(16)
        }
    }
    var userModel: FollowUserModel?
    var section: Int = 0 {
        didSet {
            if section == 0 {
                if let userName = self.userModel?.name {
                    self.titleLabel.text = "请选择举报“\(userName)”原因"
                } else {
                    self.titleLabel.text = "请选择举报原因"
                }
            } else if section == 1 {
                self.titleLabel.text = "*为帮助审核人员更快处理，请补充问题类型"
                let attributeString = NSMutableAttributedString.init(string: self.titleLabel.text ?? "")
                attributeString.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange.init(location: 0, length: 1))
                titleLabel.attributedText = attributeString
            } else {
                self.titleLabel.text = "添加证明图片"
            }
        }
    }
    // MARK: - Getter
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.textAlignment = .left
        return view
    }()
}
