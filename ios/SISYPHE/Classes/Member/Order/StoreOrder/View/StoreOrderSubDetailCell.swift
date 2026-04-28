//
//  StoreOrderSubDetailCell.swift
//  SISYPHE
//
//  Created by Link on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit


class StoreOrderSubDetailCell: UITableViewCell {

    let kTopBottomMagin: CGFloat = 6
    var subItemModel = SubMyOrderDetailCellItem()
    var model: OfflineOrderModel = OfflineOrderModel() {
        didSet {
            let type = subItemModel.subIdentifyType
            self.titleLabel.text = type.getTitleString()
            self.topMargin = 0
            self.bottomMargin = 0
            self.infoLabel.font = .xRegular(14)
            self.infoLabel.textColor = .x7A7A7A
            self.infoLabel.text = subItemModel.content
            
            switch type {
            case .deliveryWay,.deliveryStore,.openTime,.phone,.deliveryTime:
                if subItemModel.isFirst {
                    self.topMargin = kTopBottomMagin
                } else if subItemModel.isLast {
                    self.bottomMargin = kTopBottomMagin
                }
                infoLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(titleLabel.snp.right)
                    maker.centerY.equalTo(titleLabel)
                }
            case .prePayDelivery,.preDeliveryTime:
                self.bottomMargin = 31
                infoLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(titleLabel)
                    maker.right.equalToSuperview().offset(-10)
                    maker.bottom.equalTo(-12)
                    maker.height.equalTo(22)
                }
            default:
                break
            }
        }
    }

    var topMargin: CGFloat = 0 {
        willSet {
            titleLabel.snp.updateConstraints { maker in
                maker.top.equalTo(newValue)
                maker.bottom.equalTo(0)
            }
        }
    }

    var bottomMargin: CGFloat = 0 {
        willSet {
            self.titleLabel.snp.updateConstraints { maker in
                maker.bottom.equalTo(-newValue)
                maker.top.equalTo(0)
            }
        }
    }

//    lazy var separatorLine = UIView().then { view in
//        view.backgroundColor = .xF0F0F0
//        view.isHidden = true
//    }

    lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
    }

    lazy var infoLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

//    lazy var subInfoLabel = UILabel().then { label in
//        label.textColor = .black
//        label.font = .xRegular(12)
//        label.isHidden = true
//    }
//
//    let desLabel = UILabel().then { label in
//        label.textColor = .x7A7A7A
//        label.font = .xRegular(10)
//        label.text = "确认收货7天后到账"
//        label.isHidden = true
//    }
//
//    // 线下订单
//    lazy var offlineOrderNo = NoHighlightButton().then { button in
//        button.qk.setProperty(font: .xRegular(14), title: "查看订单编码", fontColor: .x046626)
//        button.setImage(EFIconFontSisypheTool.imageArrowRight(color: .x046626, size: 12), for: .normal)
//        button.isHidden = true
//        button.isUserInteractionEnabled = false
////        button.addTarget(self, action: #selector(orderNoShowClick), for: .touchUpInside)
//    }
//
//    lazy var iconButton = QButton().then { button in
//        button.setImage(R.image.ic_order_integral(), for: .normal)
//        button.isUserInteractionEnabled = false
//        button.isHidden = true
//    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
//        contentView.addSubview(separatorLine)
//        separatorLine.snp.makeConstraints { maker in
//            maker.left.equalTo(kMargin)
//            maker.right.equalTo(-kMargin)
//            maker.top.equalToSuperview()
//            maker.height.equalTo(0.5)
//        }

        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.top.equalTo(0)
            maker.bottom.equalTo(0)
            maker.height.equalTo(34).priority(.high)
        }

//        contentView.addSubview(offlineOrderNo)
//        offlineOrderNo.snp.makeConstraints { make in
//            make.centerY.equalTo(titleLabel)
//            make.right.equalToSuperview().offset(-kMargin)
//        }
//        offlineOrderNo.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
//        offlineOrderNo.si.imagePosition(at: .right, space: 2)

        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { maker in
            maker.left.equalTo(titleLabel.snp.right)
            maker.centerY.equalTo(titleLabel)
        }

//        contentView.addSubview(subInfoLabel)
//        subInfoLabel.snp.makeConstraints { maker in
//            maker.right.equalTo(infoLabel.snp.left).offset(-8)
//            maker.centerY.equalTo(titleLabel)
//        }
//        contentView.addSubview(desLabel)
//        desLabel.snp.makeConstraints { make in
//            make.centerY.equalTo(titleLabel.snp.centerY)
//            make.left.equalTo(titleLabel.snp.right).offset(8)
//        }
//        contentView.addSubview(iconButton)
//        iconButton.snp.makeConstraints { maker in
//            maker.centerY.equalTo(titleLabel)
//            maker.left.equalTo(titleLabel.snp.right).offset(4)
//        }
    }

    func addAttributed(location: Int, text: String, font: UIFont = .sMedium12) {
        let attributedInfo = NSMutableAttributedString(string: text)
        let range = NSRange(location: location, length: 1)
        attributedInfo.addAttribute(.font, value: font, range: range)
        infoLabel.attributedText = attributedInfo
    }

}
