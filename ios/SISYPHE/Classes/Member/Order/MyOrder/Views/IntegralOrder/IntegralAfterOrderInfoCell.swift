//
//  IntegralAfterOrderInfoCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class IntegralAfterOrderInfoCell: UITableViewCell {
    var rowType: IntegralAfterOrderRowType = .returnIntegral

    var isLast: Bool = false {
        didSet {
            containerView.frame = CGRect(x: SpacingMacro.spacing_s, y: 0, width: QWidthScreen - SpacingMacro.spacing_s * 2, height: ceil(20.sfit + SpacingMacro.spacing_s * 2))

            containerView.si.roundCorners([.bottomLeft, .bottomRight], radius: isLast ? 4.sfit : 0)
        }
    }

    var model: IntegralAfterOrderModel = IntegralAfterOrderModel() {
        didSet {
            titleLabel.isHidden = false
            switch rowType {
            case .oddNumbers:
                titleLabel.text = "售后单号"
                infoLabel.textColor = .color_text_icon_black_4
                infoLabel.font = .font_label_02_400()
                infoLabel.text = model.afterSaleOrderCode
            case .time:
                titleLabel.text = "售后时间"
                infoLabel.textColor = .color_text_icon_black_4
                infoLabel.font = .font_label_02_400()
                infoLabel.text = model.createTime
            case .returnIntegral:
                if model.orderStatus == 6 {
                    titleLabel.text = "实际退回积分"
                    infoLabel.text = "\(model.actualRefundIntegralAmount.handlingDecimalPoints())积分"
                } else {
                    titleLabel.text = "预计退回积分"
                    infoLabel.text = "\(model.applyRefundIntegralAmount.handlingDecimalPoints())积分"
                }
                infoLabel.textColor = .color_background_brand_secondary_6
                infoLabel.font = .font_label_02_400()
            case .returnMoney:
                if model.orderStatus == 6 {
                    titleLabel.text = "实际退回运费"
                    addAttributed(location: 0, text: "￥ \(model.actualFreightRefundAmount)")
                } else {
                    titleLabel.text = "预计退回运费"
                    addAttributed(location: 0, text: "￥ \(model.applyFreightRefundAmount)")
                }
                infoLabel.textColor = .color_text_icon_brand_tertiary
                infoLabel.font = .font_label_02_400()
            case .expire:
                titleLabel.text = "积分到期时间"
                infoLabel.textColor = .color_text_icon_black_4
                infoLabel.font = .font_label_02_400()
                infoLabel.text = model.expireTime
            case .open:
                titleLabel.isHidden = true
                infoLabel.textColor = .color_text_icon_black_1
                infoLabel.font = .font_label_03_400()
                let attachment = NSTextAttachment()
                attachment.image = model.isOpen ? UIImage.kitIcon(.chevron_up) : UIImage.kitIcon(.chevron_down)
                attachment.bounds = CGRect(x: 0, y: -4, width: 16.sfit, height: 16.sfit)
                let attributedString = NSMutableAttributedString(string: "")
                attributedString.append(NSAttributedString(string: model.isOpen ? "收起" : "展开"))
                attributedString.append(NSAttributedString(attachment: attachment))
                infoLabel.attributedText = attributedString
            default:
                break
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    private func viewLayout() {
        selectionStyle = .none
        contentView.backgroundColor = .color_line_gray_2
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.bottom.equalToSuperview()
        }

        containerView.addSubview(titleLabel)

        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_s)
            maker.top.equalTo(SpacingMacro.spacing_s)
            maker.bottom.equalTo(-SpacingMacro.spacing_s)
            maker.height.equalTo(20.sfit).priority(.high)
        }

        containerView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            maker.centerY.equalTo(titleLabel)
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    private lazy var titleLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_2
        label.font = .font_label_02_400()
    }

    private lazy var infoLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_02_400()
    }

    private lazy var containerView = UIView().then { view in
        view.backgroundColor = .white
    }

    private func addAttributed(location: Int, text: String) {
        let attributedInfo = NSMutableAttributedString(string: text)
        let range = NSRange(location: location, length: 1)
        attributedInfo.addAttribute(.font, value: UIFont.xRegular(12.sfit), range: range)
        infoLabel.attributedText = attributedInfo
    }
}
