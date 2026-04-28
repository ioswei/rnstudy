//
//  CartBubbleView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/8/28.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit

class CartBubbleView: UIView {

    lazy var bubbleImageView = UIImageView(image: R.image.cart_bubble_bg()).then {
        $0.isUserInteractionEnabled = true
    }

    lazy var tipLabel = UILabel().then { (label) in
        label.numberOfLines = 0
        label.textColor = .xD7A462
        label.font = .xRegular(12)
        label.textAlignment = .left
        label.text = "有12件商品尚未选中，请选择商品规格"
    }

    lazy var closeButton = QButton().then { (button) in
        button.setImage(R.image.cart_bubble_close(), for: .normal)
        button.rx.tap.subscribe(onNext: { (_) in
            self.close()
        }).disposed(by: self.rx.disposeBag)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubview(self.bubbleImageView)
        self.bubbleImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.bubbleImageView.addSubview(self.tipLabel)
        self.tipLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(5)
            maker.leading.equalToSuperview().offset(8)
            maker.trailing.equalToSuperview().offset(-34)
        }

        self.bubbleImageView.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 12, height: 12))
            maker.trailing.equalToSuperview().offset(-8)
            maker.centerY.equalTo(self.tipLabel.snp.centerY)
        }
        self.isHidden = true
    }

    func show(_ amount: Int) {
        if amount <= 0 { return }
        let text = "有\(amount)件商品尚未选中，请选择商品规格"
        let textSizeWidth = text.si.widthForComment(font: .xRegular(12))
        self.snp.updateConstraints { (maker) in
            maker.size.equalTo(CGSize(width: textSizeWidth + 46, height: 34))
        }
        self.tipLabel.text = text
        self.isHidden = false
    }

    func close() {
        self.isHidden = true
    }
}
