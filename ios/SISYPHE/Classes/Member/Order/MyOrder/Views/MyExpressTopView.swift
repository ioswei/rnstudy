//
//  QExpressTopView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//  有物流信息_头部

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import UIKit
import let SiSYPHEBase.kMargin

class MyExpressTopView: UIView {
    var tradeNo: String!

    class func viewHeight(model: OrderLocalLogisticsModel)-> CGFloat {
        let viewHeight: CGFloat = 159

        let showTrade:Bool = model.deliveryMode == LogisticsDeliveryMode.EXPRESS ? true : false
        if !showTrade {
            return viewHeight - 20 - 8
        }
        return viewHeight
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.copyIMG.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIPasteboard.general.string = self.tradeNo ?? ""
            QToast(message: "已复制")
        }).disposed(by: self.rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model = OrderLocalLogisticsModel() {
        didSet {
            let leftDeliveryMode = "配送方式:   "
            let leftCompany = "快递公司:   "
            let leftRrade = "物流单号:   "

            let attributedDeliveryMode = NSMutableAttributedString(string: "\(leftDeliveryMode)\(model.deliveryModeDesc)")
            let attributedCompany = NSMutableAttributedString(string: "\(leftCompany)\(model.logisticsCompanyName)")
            let attributedTrade = NSMutableAttributedString(string: "\(leftRrade)\(model.packageInfoNo)")
            
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.black,
                                                             .font: UIFont.xRegular(14)]
            
            attributedDeliveryMode.addAttributes(attributes, range: NSRange(location: leftDeliveryMode.count,
                                                                       length: model.deliveryModeDesc.count))
            attributedCompany.addAttributes(attributes, range: NSRange(location: leftCompany.count,
                                                                       length: model.logisticsCompanyName.count))
            attributedTrade.addAttributes(attributes, range: NSRange(location: leftRrade.count,
                                                                     length: model.packageInfoNo.count))
            self.deliveryModeLabel.attributedText = attributedDeliveryMode
            self.companyLabel.attributedText = attributedCompany
            self.tradeLabel.attributedText = attributedTrade
            self.contactLabel.text = "联系电话:"
            let phone = model.logisticsCompanyPhone
            self.contactDetailLabel.text = "   \(phone)"
            self.tradeNo = model.packageInfoNo

            self.contactDetailLabel.rx.tap().asObservable().subscribe(onNext: { (_) in
                QTools.callPhone(phone)
            }).disposed(by: rx.disposeBag)

            self.statusLabel.text = model.deliveryTypeDesc
            self.statusLabel.textColor = model.topInfo(status: model.logisticsTrackingStatus).1
            
            if model.isChange == "YES" {
                self.changeLabel.isHidden = false
            } else {
                self.changeLabel.isHidden = true
            }
            
            self.tradeLabel.isHidden = model.deliveryMode == LogisticsDeliveryMode.EXPRESS ? false : true
            self.copyIMG.isHidden = self.tradeLabel.isHidden
            
            if tradeLabel.isHidden {
                self.contactLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.companyLabel)
                    maker.top.equalTo(self.companyLabel.snp.bottom).offset(8)
                }
            }
        }
    }

    func viewLayout() {
        self.cornerRadius = 8
        self.backgroundColor = .white
        self.addSubviews([self.statusLabel, self.changeLabel, self.deliveryModeLabel, self.companyLabel, self.tradeLabel,
                          self.copyIMG, self.contactLabel, self.contactDetailLabel])
        self.statusLabel.snp.makeConstraints { maker in
            maker.top.leading.equalToSuperview().offset(12)
        }
        self.changeLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.width.equalTo(76)
            make.height.equalTo(24)
            make.centerY.equalTo(statusLabel)
        }
        
        self.deliveryModeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.statusLabel)
            maker.top.equalTo(self.statusLabel.snp.bottom).offset(8)
        }
        
        self.companyLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.deliveryModeLabel)
            maker.top.equalTo(self.deliveryModeLabel.snp.bottom).offset(8)
        }
        self.tradeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.companyLabel)
            maker.top.equalTo(self.companyLabel.snp.bottom).offset(8)
        }
        self.copyIMG.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.left.equalTo(tradeLabel.snp.right).offset(4)
            maker.centerY.equalTo(tradeLabel)
        }
        self.contactLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.tradeLabel)
            maker.top.equalTo(self.tradeLabel.snp.bottom).offset(8)
        }
        self.contactDetailLabel.snp.makeConstraints { maker in
            maker.firstBaseline.equalTo(self.contactLabel)
            maker.left.equalTo(self.contactLabel.snp.right)
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    let deliveryModeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x999999
    }
    
    let companyLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    let tradeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    let contactLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    let contactDetailLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .xD7A462
    }

    let iconView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let statusLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
    }
    
    let changeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.text = "包裹已改签"
        label.textAlignment = .center
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 2.0
    }

    let copyIMG = UIImageView.init(image: R.image.orderAfter_copyicon())

}
