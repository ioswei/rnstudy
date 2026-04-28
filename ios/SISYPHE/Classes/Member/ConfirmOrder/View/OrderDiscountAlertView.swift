//
//  OrderDiscountAlertView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit

class OrderDiscountAlertView: UIView {

    lazy var contentView = UIView().then {
        $0.backgroundColor = UIColor(hex: 0xF2F2F2)
        $0.cornerRadius = 14
        $0.alpha = 0
    }

    lazy var titleLabel = UILabel().then {
        $0.font = .xRegular(16)
        $0.textColor = .black
        $0.textAlignment = .center
        $0.text = "优惠明细"
    }

    lazy var confirmButton = UIButton().then {
        $0.titleLabel?.font = .xRegular(14)
        $0.setTitleColor(UIColor(hex: 0x2A8449), for: .normal)
        $0.setTitle("确定", for: .normal)
    }

    private var itemArray = [("商品优惠", ""), ("商品特殊优惠", ""), ("运费优惠", ""), ("运费特殊优惠", "")]

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.registerAction()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func viewLayout() {
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.height.equalTo(253)
            maker.width.equalToSuperview().offset(-105)
            maker.center.equalToSuperview()
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalToSuperview().offset(20)
            maker.height.equalTo(24)
        }

        self.contentView.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(42)
        }

        let separator = UIView()
        separator.backgroundColor = UIColor.adapterColor("#3C3C43", 0.28)
        self.contentView.addSubview(separator)
        separator.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalTo(self.confirmButton.snp.top)
            maker.height.equalTo(0.5)
        }
    }

    private func registerAction() {
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
        self.confirmButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    private func setupData(_ orderInfo: QOrderInfoModel) {
        for index in 0 ..< 4 {
            switch index {
            case 0:
                if orderInfo.productDiscountAmount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.productDiscountAmount))"
                }
            case 2:
                if orderInfo.freightDiscountAmount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.freightDiscountAmount))"
                }
            default:
                break
            }
        }
        self.layoutDiscountItems()
    }

    private func setupData(_ orderInfo: OrderInfoModel) {
        for index in 0 ..< 4 {
            switch index {
            case 0:
                if orderInfo.discountAmount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.discountAmount))"
                }
            case 1:
                if orderInfo.productPeculiarDiscount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.productPeculiarDiscount))"
                }
            case 2:
                if orderInfo.freightDiscountAmount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.freightDiscountAmount))"
                }
            case 3:
                if orderInfo.freightPeculiarDiscount > 0 {
                    self.itemArray[index].1 = "-￥\(String(format: "%.2f", orderInfo.freightPeculiarDiscount))"
                }
            default:
                break
            }
        }
        self.layoutDiscountItems()
    }

    private func layoutDiscountItems() {
        let validArray = self.itemArray.filter({ $0.1.count > 0 })
        for (index, item) in validArray.enumerated() {
            let itemLabel = OrderDiscountAlertView.createItemLabel()
            itemLabel.text = item.0
            let discountLabel = OrderDiscountAlertView.createDiscountLabel()
            discountLabel.text = item.1
            self.contentView.addSubview(itemLabel)
            self.contentView.addSubview(discountLabel)
            itemLabel.snp.makeConstraints { (maker) in
                maker.leading.equalToSuperview().offset(20)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(18 + index * 34)
                maker.height.equalTo(22)
            }

            discountLabel.snp.makeConstraints { (maker) in
                maker.trailing.equalToSuperview().offset(-20)
                maker.firstBaseline.equalTo(itemLabel)
            }
        }

        let contentHeight: CGFloat = validArray.count.cgFloat * 22.0 + (validArray.count.cgFloat - 1.0) * 12.0 + 128.0
        self.contentView.snp.updateConstraints { (maker) in
            maker.height.equalTo(contentHeight)
        }

    }

    private func dismiss() {
        UIView.animate(withDuration: 0.2, animations: {
            self.backgroundColor = .clear
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
        }, completion: { (_) in
            self.removeFromSuperview()
        })
    }

    class func show(_ orderInfo: QOrderInfoModel) {
        guard let currentWindow = UIWindow.key else { return }
        let alertView = OrderDiscountAlertView()
        alertView.setupData(orderInfo)
        currentWindow.addSubview(alertView)
        alertView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        alertView.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.25,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10, options: .curveEaseInOut, animations: {
                        alertView.backgroundColor = UIColor(white: 0, alpha: 0.3)
                        alertView.contentView.transform = .identity
                        alertView.contentView.alpha = 1
        })
    }

    class func show(_ orderInfo: OrderInfoModel) {
        guard let currentWindow = UIWindow.key else { return }
        let alertView = OrderDiscountAlertView()
        alertView.setupData(orderInfo)
        currentWindow.addSubview(alertView)
        alertView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        alertView.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.25,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10, options: .curveEaseInOut, animations: {
                        alertView.backgroundColor = UIColor(white: 0, alpha: 0.3)
                        alertView.contentView.transform = .identity
                        alertView.contentView.alpha = 1
        })
    }
}

extension OrderDiscountAlertView {

    class func createItemLabel() -> UILabel {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x666666
        label.textAlignment = .left
        return label
    }

    class func createDiscountLabel() -> UILabel {
        let label = UILabel()
        label.font = .xMedium(14)
        label.textColor = .x333333
        label.textAlignment = .right
        label.text = "-￥0.00"
        return label
    }

}
