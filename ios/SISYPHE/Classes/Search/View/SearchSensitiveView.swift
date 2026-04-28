//
//  SearchSensitiveView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/2/25.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SearchSensitiveView: UIView {

    @objc static var shared : SearchSensitiveView {
        struct StaticSensitiveView {
            static let instance : SearchSensitiveView = SearchSensitiveView()
        }
        return StaticSensitiveView.instance
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func show(view: UIView) {
        if self.superview == nil {
            view.addSubview(self)
            self.snp.makeConstraints { (maker) in
                maker.edges.equalToSuperview()
            }
        }
    }

    func diss() {
        self.removeFromSuperview()
    }

    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.imageView)
        self.imageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize.init(width: 130, height: 130))
            maker.centerX.equalToSuperview()
            maker.top.equalTo(184.fit)
        }

        self.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(self.imageView.snp.bottom).offset(14)
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
        }
    }

    lazy var imageView = UIImageView().then { (image) in
        image.image = R.image.no_contentList()
    }

    lazy var describeLabel = UILabel().then { (label) in
        label.text = "根据相关法律法规和政策，搜索结果不予显示"
        label.textColor = UIColor.black.withAlphaComponent(0.25)
        label.font = .xLight(14)
        label.textAlignment = .center
        label.numberOfLines = 2
    }
}
