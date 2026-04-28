//
//  MyExpressUnsendTopView.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  无物流信息_头部


import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit
import SnapKit
import Then


class MyExpressUnsendTopView: UIView {

    static let viewHeight: CGFloat = 76 + 32

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.copyIMG.rx.tap().subscribe(onNext: {
            UIPasteboard.general.string = self.deliveryModel.orderCode
            QToast(message: "已复制")
        }).disposed(by: self.rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var heightBlock: FunctionParam?

    var deliveryModel: AppOrderDeliveryDetailsDTO = AppOrderDeliveryDetailsDTO() {
        didSet {
            self.orderNumberLabel.text = deliveryModel.orderCode
            self.adressLabel.text = deliveryModel.address
            self.setNeedsLayout()
            self.layoutIfNeeded()
            self.heightBlock?(adressLabel.frame.maxY + 12 + 16 * 2)
        }
    }

    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(contentView)
        contentView.addSubviews([self.leftOrderNumberLabel, self.leftAdressLabel, self.orderNumberLabel, self.adressLabel, self.copyIMG])


        contentView.snp.makeConstraints { make in
            make.top.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-kMargin).priority(.high)
        }

        self.leftOrderNumberLabel.snp.makeConstraints { make in
            make.top.left.equalTo(12)
            make.height.equalTo(22)
        }
        leftOrderNumberLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

        self.leftAdressLabel.snp.makeConstraints { make in
            make.top.equalTo(leftOrderNumberLabel.snp.bottom).offset(8)
            make.left.height.equalTo(leftOrderNumberLabel)
        }
        leftAdressLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

        self.orderNumberLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(leftOrderNumberLabel)
            maker.left.equalTo(leftOrderNumberLabel.snp.right)
            maker.height.equalTo(leftOrderNumberLabel)

        }

        self.copyIMG.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.left.equalTo(orderNumberLabel.snp.right).offset(4)
            maker.centerY.equalTo(orderNumberLabel)
        }

        self.adressLabel.snp.makeConstraints { maker in
            maker.top.equalTo(leftAdressLabel)
            maker.left.equalTo(leftAdressLabel.snp.right)
            maker.right.equalTo(-12)
            maker.bottom.equalToSuperview().offset(-12)
        }

        adressLabel.setContentCompressionResistancePriority(.required, for: .vertical)

    }

    let contentView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.si.viewRadius(8)
    }

    let leftOrderNumberLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.text = "订单编号:   "
    }

    let orderNumberLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor.black
    }

    let copyIMG = UIImageView.init(image: R.image.orderAfter_copyicon())

    let leftAdressLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.text = "收货地址:   "
    }

    let adressLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.numberOfLines = 0
        label.textColor = UIColor.black
    }


}
