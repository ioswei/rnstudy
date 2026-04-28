//
//  IntegralRecordVirtualCell.swift
//  SISYPHE
//
//  Created by alw on 2023/3/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 中奖记录->虚拟cell

import SiSYPHEUrlRoutes
import UIKit


class IntegralRecordVirtualCell: UITableViewCell {


    let cardViewModel = CardViewModel()
    let realNameViewModel = RealNameViewModel()
    private var submitView: RealNameSubmitView?

    private var dataSource = WinListModel()

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .clear
        contentView.backgroundColor = .white

        contentView.addSubviews([prizeImgView, titleLabel, codeLabel, copyBtn, lineView, timeLabel, rightBtn])

        setUI()
    }

    // MARK: 数据配置
    func config(_ model: WinListModel) {

        dataSource = model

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

        titleLabel.text = model.prizeName
        timeLabel.text = model.createTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "YYYY年MM月dd日 HH:mm")
        if model.redeemCode.count > 0 {
            rightBtn.setTitle("去兑换", for: .normal)
            codeLabel.isHidden = false
            copyBtn.isHidden = false
            // 兑换码
            var codeText = model.redeemCode
            let start = codeText.index(codeText.startIndex, offsetBy: 0)
            let end = codeText.index(codeText.endIndex, offsetBy: -5)
            codeText.replaceSubrange(start...end, with: String(repeating: "*", count: codeText.count - 4))

            let attributedName = NSMutableAttributedString(string: "\("兑换码 ")\(codeText)")
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.x333333]
            attributedName.addAttributes(attributes, range: NSRange(location: 4,
                                                                    length: codeText.count))
            codeLabel.attributedText = attributedName
            
            lineView.snp.remakeConstraints { make in
                make.top.equalTo(codeLabel.snp.bottom).offset(4)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(0.5)
            }
            
        } else {
            rightBtn.setTitle("去查看", for: .normal)
            codeLabel.isHidden = true
            copyBtn.isHidden = true
            
            lineView.snp.remakeConstraints { make in
                make.top.equalTo(prizeImgView.snp.bottom).offset(6)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(0.5)
            }
        }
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

        codeLabel.snp.makeConstraints { make in
            make.left.equalTo(prizeImgView)
            make.top.equalTo(prizeImgView.snp.bottom).offset(5)
        }

        copyBtn.snp.makeConstraints { make in
            make.centerY.equalTo(codeLabel)
            make.left.equalTo(codeLabel.snp.right).offset(4)
        }

        lineView.snp.makeConstraints { make in
            make.top.equalTo(codeLabel.snp.bottom).offset(6)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
        }

        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(6)
            make.left.equalTo(prizeImgView)
            make.bottom.equalTo(-10)
        }

        rightBtn.snp.makeConstraints { make in
            make.right.equalTo(-18)
            make.height.equalTo(24)
            make.centerY.equalTo(timeLabel)
        }

        rightBtn.si.imagePosition(at: .right, space: 4)
    }

    // MARK: 点击事件
    @objc func copyEvents() {
        let pasteboard = UIPasteboard.general
        pasteboard.string = dataSource.redeemCode
        QToast(message: "复制成功")
    }

    @objc func rightBtnClick() {

        let type = dataSource.prizeType["value"] as? String

        if type == "INTEGRAL" { // 积分明细页
            let vc = IntegralDetailVC()
            self.si.getCurrentVC()?.navigationController?.pushViewController(vc, animated: true)
        } else if type == "ELECTRONIC_CARD" { // 先鉴权，再去我的卡包页面
            goToCardBag()
        } else { // 优惠券 COUPON
            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
        }
    }

    private func goToCardBag() {
        if QLink.hasJumpLogin() {
            self.cardViewModel.queryCardAlertProtocolsRecord { [weak self] status in
                guard let self = self else { return }

                if status && SiSYPHEAuth.realNameAuthentication { // 两个条件都满足，进入我的卡包
                    self.cardViewModel.queryElectronicsCardStatus { status in
                        let cardListVC = CardsListController()
                        cardListVC.isSingleAddCard = status
                        QLink.link(cardListVC)
                    }
                } else { // 只要有一个不满足，关闭当前页面，返回 我的tab
                    QLink.linkHome(index: TabbarEnum.mine.rawValue)
                }
            }
        }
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

    private let codeLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        return label
    }()

    private lazy var copyBtn: UIButton = {
        let btn = UIButton()
        btn.setBackgroundImage(UIImage(named: "copyBtn"), for: .normal)
        btn.addTarget(self, action: #selector(copyEvents), for: .touchUpInside)
        return btn
    }()

    private let lineView = UIView().then { view in
        view.backgroundColor = .xE6E6E6
    }

    private let timeLabel = UILabel.label(.xRegular(11), textColor: .x7A7A7A, text: "")

    private lazy var rightBtn = UIButton().then { (btn) in
        btn.setImage(R.image.integralRecord_yellowArrow(), for: .normal)
        btn.setTitleColor(.adapterColor("#CE9853"), for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.contentHorizontalAlignment = .right
        btn.setTitle("去查看", for: .normal)
        btn.addTarget(self, action: #selector(rightBtnClick), for: .touchUpInside)
    }
}
