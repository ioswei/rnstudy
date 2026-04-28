//
//  IntegralRecordEntityCell.swift
//  SISYPHE
//
//  Created by alw on 2023/3/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  中奖记录->实体cell

import protocol RxSwift.ReactiveCompatible
import UIKit


class IntegralRecordEntityCell: UITableViewCell {

    var winModel = WinListModel()

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .clear
        contentView.backgroundColor = .white
        contentView.addSubviews([prizeImgView, titleLabel, abandonLabel, nameLabel, phoneLabel, addressLabel, expressCompanyLabel, trackingNumberLabel, copyIMG, expressInfoLabel, detailLabel, lineView, timeLabel, addressBtn, tipsBtn])

        setUI()
        self.copyIMG.rx.tap().subscribe(onNext: {
            UIPasteboard.general.string = self.winModel.logisticsCode
            QToast(message: "已复制")
        }).disposed(by: self.rx.disposeBag)
    }

    // MARK: 数据配置
    func config(_ model: WinListModel) {

        winModel = model
        if let value = model.prizeGrade["value"] as? String {
            if value == IntegralGrade.ONE.rawValue {
                prizeImgView.image = R.image.integral_record_price_one()
                prizeLabel.text = "一等奖"
                prizeLabel.textColor = UIColor.adapterColor("#C50000")
            } else if value == IntegralGrade.TWO.rawValue {
                prizeImgView.image = R.image.integral_record_price_two()
                prizeLabel.text = "二等奖"
                prizeLabel.textColor = UIColor.adapterColor("#C37510")
            } else if value == IntegralGrade.THREE.rawValue {
                prizeImgView.image = R.image.integral_record_price_three()
                prizeLabel.text = "三等奖"
                prizeLabel.textColor = UIColor.adapterColor("#046626")
            } else if value == IntegralGrade.FOUR.rawValue {
                prizeImgView.image = R.image.integral_record_price_four()
                prizeLabel.text = "四等奖"
                prizeLabel.textColor = UIColor.adapterColor("#165F82")
            } else if value == IntegralGrade.FIVE.rawValue {
                prizeImgView.image = R.image.integral_record_price_five()
                prizeLabel.text = "五等奖"
                prizeLabel.textColor = UIColor.adapterColor("#333333")
            }
            prizeImgView.isHidden = false
            titleLabel.snp.remakeConstraints { make in
                make.centerY.equalTo(prizeImgView)
                make.left.equalTo(prizeImgView.snp.right).offset(6)
            }
        } else {
            prizeImgView.isHidden = true
            titleLabel.snp.remakeConstraints { make in
                make.centerY.equalTo(prizeImgView)
                make.left.equalTo(16)
            }
        }

        var lastView: UIView = addressLabel
        if model.hasLogistics {
            if model.logisticsCompany.isEmpty && model.logisticsCode.isEmpty {
                expressInfoLabel.isHidden = false
                expressCompanyLabel.isHidden = true
                trackingNumberLabel.isHidden = true
                lastView = expressInfoLabel
            } else {
                expressInfoLabel.isHidden = true
                expressCompanyLabel.isHidden = false
                trackingNumberLabel.isHidden = false
                lastView = trackingNumberLabel
            }
        } else {
            expressCompanyLabel.isHidden = true
            trackingNumberLabel.isHidden = true
            copyIMG.isHidden = true
            if model.consigneeAddress.count > 0 {
                expressInfoLabel.isHidden = false
                lastView = expressInfoLabel
            } else {
                expressInfoLabel.isHidden = true
            }
        }
        
        if model.consigneeAddress.count > 0 {
            addressBtn.isHidden = true
            tipsBtn.isHidden = true
            abandonLabel.isHidden = true
            nameLabel.isHidden = false
            phoneLabel.isHidden = false
            addressLabel.isHidden = false

            let leftName = "收件人 "
            let leftPhone = "联系电话 "
            let leftAdress = "收货地址 "
            let leftExpressCompany = "快递公司 "
            let leftTrackingNumber = "快递单号 "
            // 电话号码脱敏
            var phoneText = ""
            // 分割电话号码字符串，来脱敏
            let arr = model.consigneeTel.components(separatedBy: " ")

            if let frontStr = arr.first, var behindStr = arr.last {
                let start = behindStr.index(behindStr.startIndex, offsetBy: 3)
                let end = behindStr.index(behindStr.endIndex, offsetBy: -5)
                behindStr.replaceSubrange(start...end, with: String(repeating: "*", count: behindStr.count - 7))
                phoneText = frontStr + " " + behindStr
            }

            let attributedName = NSMutableAttributedString(string: "\(leftName)\(model.consigneeName)")
            let attributedPhone = NSMutableAttributedString(string: "\(leftPhone)\(phoneText)")
            let attributedAdress = NSMutableAttributedString(string: "\(leftAdress)\(model.consigneeAddress)")
            let attributedExpressCompany = NSMutableAttributedString(string: "\(leftExpressCompany)\(model.logisticsCompany)")
            let attributedTrackingNumber = NSMutableAttributedString(string: "\(leftTrackingNumber)\(model.logisticsCode)")

            let attributes: [NSAttributedString.Key: Any] = [.font: UIFont.xMedium(12)]
            attributedName.addAttributes(attributes, range: NSRange(location: 0,
                                                                    length: leftName.count))
            attributedPhone.addAttributes(attributes, range: NSRange(location: 0,
                                                                     length: leftPhone.count))
            attributedAdress.addAttributes(attributes, range: NSRange(location: 0,
                                                                      length: leftAdress.count))
            nameLabel.attributedText = attributedName
            phoneLabel.attributedText = attributedPhone
            addressLabel.attributedText = attributedAdress
            if model.hasLogistics {
                expressCompanyLabel.attributedText = attributedExpressCompany
                trackingNumberLabel.attributedText = attributedTrackingNumber
            }

            detailLabel.snp.remakeConstraints { make in
                make.left.equalTo(prizeImgView)
                make.right.equalTo(-16)
                make.top.equalTo(lastView.snp.bottom).offset(4)
            }

        } else {
            if let status = model.activityStatus["value"] as? String {
                if status == "OVER" {
                    abandonLabel.isHidden = false
                    addressBtn.isHidden = true
                    tipsBtn.isHidden = true
                    nameLabel.isHidden = true
                    phoneLabel.isHidden = true
                    addressLabel.isHidden = true
                    
                    detailLabel.snp.remakeConstraints { make in
                        make.left.equalTo(prizeImgView)
                        make.right.equalTo(-16)
                        make.top.equalTo(abandonLabel.snp.bottom).offset(4)
                    }
                } else {
                    abandonLabel.isHidden = true
                    addressBtn.isHidden = false
                    tipsBtn.isHidden = false
                    nameLabel.isHidden = true
                    phoneLabel.isHidden = true
                    addressLabel.isHidden = true
                    
                    detailLabel.snp.remakeConstraints { make in
                        make.left.equalTo(prizeImgView)
                        make.right.equalTo(-16)
                        make.top.equalTo(addressBtn.snp.bottom).offset(6)
                    }
                }
            }
        
        }

        titleLabel.text = model.prizeName
        timeLabel.text = model.createTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "YYYY年MM月dd日 HH:mm")
        detailLabel.text = model.remark
    }

    private func setUI() {

        prizeImgView.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.width.equalTo(52)
            make.height.equalTo(22)
            make.left.equalTo(16)
        }

        titleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(prizeImgView)
            make.left.equalTo(prizeImgView.snp.right).offset(6)
        }

        abandonLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(prizeImgView.snp.bottom).offset(5)
        }

        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(prizeImgView.snp.bottom).offset(5)
        }

        nameLabel.setContentHuggingPriority(.required, for: .horizontal)
        nameLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

        phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(nameLabel.snp.bottom).offset(5)
        }

        addressLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(phoneLabel.snp.bottom).offset(5)
            make.right.equalToSuperview().offset(-16)
        }

        expressInfoLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(addressLabel.snp.bottom).offset(5)
            make.right.equalToSuperview().offset(-16)
        }
        
        expressCompanyLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(addressLabel.snp.bottom).offset(5)
            make.right.equalToSuperview().offset(-16)
        }
        
        trackingNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(expressCompanyLabel.snp.bottom).offset(5)
            make.right.lessThanOrEqualToSuperview().offset(-34)
        }
        
        self.copyIMG.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.left.equalTo(trackingNumberLabel.snp.right).offset(4)
            maker.centerY.equalTo(trackingNumberLabel)
        }
        
        // 添加收货地址 按钮
        addressBtn.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.width.equalTo(80)
            make.height.equalTo(24)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
        }

        // 红色感叹号和提示文字
        tipsBtn.snp.makeConstraints { make in
            make.left.equalTo(addressBtn.snp.right).offset(6)
            make.centerY.equalTo(addressBtn)
        }
        
        detailLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.right.equalTo(-16)
            make.top.equalTo(tipsBtn.snp.bottom).offset(6)
        }

        lineView.snp.makeConstraints { make in
            make.top.equalTo(detailLabel.snp.bottom).offset(6)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
        }

        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(6)
            make.left.equalTo(prizeImgView)
            make.bottom.equalTo(-10)
        }

        addressBtn.si.imagePosition(at: .left, space: 2.fit)
        tipsBtn.si.imagePosition(at: .left, space: 2.fit)
    }

    // MARK: Action

    @objc func addressBtnClick() { // 点击 收货地址
        let addressListVC = QAddressListVC()
        addressListVC.fromView = "积分抽奖活动页中奖记录"
        addressListVC.winRecordId = winModel.activityId
        self.si.getCurrentVC()?.navigationController?.pushViewController(addressListVC, animated: true)
    }
    
    // MARK: 控件
    
    lazy var prizeImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.addSubview(prizeLabel)
        prizeLabel.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
        }
        return imgView
    }()

    lazy var prizeLabel = UILabel.label(.xMedium(11), textColor: UIColor.adapterColor("#C50000"), text: "一等奖")

    private let titleLabel = UILabel.label(.xMedium(14), textColor: .x333333, text: "")

    private let nameLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "")

    private let phoneLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "")

    private let addressLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "").then { label in
        label.numberOfLines = 0
    }
    
    private let expressCompanyLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "")

    private let expressInfoLabel = UILabel.label(.xRegular(12), textColor: .x999999, text: "快递信息 商品准备中，快递信息稍后更新").then { label in
        let attributedString = NSMutableAttributedString(string: "快递信息 商品准备中，快递信息稍后更新")
        let attributes: [NSAttributedString.Key: Any] = [.font: UIFont.xMedium(12)]
        attributedString.addAttributes(attributes, range: NSRange(location: 0,
                                                                  length: 5))
        attributedString.addAttribute(.foregroundColor, value: UIColor.x333333, range: NSRange(location: 0, length: 5))
        label.attributedText = attributedString
    }
    
    private let trackingNumberLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "")

    private let copyIMG = UIImageView.init(image: R.image.orderAfter_copyicon())
    
    private let detailLabel: UILabel =  {
        let label = UILabel()
        label.font = .xLight(11)
        label.textColor = .x7A7A7A
        label.numberOfLines = 2
        label.text = "*如有疑问，请联系在线客服，或拨打客服电话：023-6323 5674 客服时间：工作日9:00-18:00"
        return label
    }()

    private let abandonLabel: UILabel =  {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.text = "活动已结束，由于您未填写收货地址，根据活动规则，您已被视为放弃获奖资格"
        label.isHidden = true
        return label
    }()

    private let lineView = UIView().then { view in
        view.backgroundColor = .xE6E6E6
    }

    private let timeLabel = UILabel.label(.xRegular(11), textColor: .x7A7A7A, text: "")

    private lazy var addressBtn = UIButton().then { (btn) in
        btn.setTitleColor(.white, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.contentHorizontalAlignment = .center
        btn.setTitle("收货地址", for: .normal)
        btn.setImage(UIImage(named: "whiteEditBtn"), for: .normal)
        btn.backgroundColor = .x046626
        btn.cornerRadius = 2.0
        btn.addTarget(self, action: #selector(addressBtnClick), for: .touchUpInside)
    }

    private lazy var tipsBtn = UIButton().then { (btn) in
        btn.setTitleColor(.adapterColor("#C50000"), for: .normal)
        btn.titleLabel?.font = .xRegular(11)
        btn.contentHorizontalAlignment = .left
        btn.setTitle("请在活动结束前填写完毕", for: .normal)
        btn.setImage(UIImage(named: "redTips"), for: .normal)
    }

}
