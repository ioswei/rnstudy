//
//  CouponGiftRecordCell.swift
//  SISYPHE
//
//  Created by blank on 2024/3/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import UIKit

class CouponGiftRecordCell: UITableViewCell {
    /// 取消
    var cancleBlock: ((CouponGiftRecordModel) -> Void)?
    
    /// 分享
    var shareBlock: ((CouponGiftRecordModel) -> Void)?
    
    var model: CouponGiftRecordModel = CouponGiftRecordModel() {
        didSet {
            contentLabel.text = model.memberCouponInfoDTO.visibleName
            timeLabel.text = "赠送时间：\(model.sendTime)"
            if  model.donateStatus == .DONATE_SUCCESS {
                recipientLabel.isHidden = false
                let dateFormatter = DateFormatter()
                dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
                dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
                if let date = dateFormatter.date(from: model.receiveTime) {
                    dateFormatter.dateFormat = "yyyy-MM-dd"
                    let dateString = dateFormatter.string(from: date)
                    recipientLabel.text = "领取人：\(model.receiveUserName) \(dateString)领取"
                } else {
                    recipientLabel.text = "领取人：\(model.receiveUserName)"
                }
            } else {
                recipientLabel.isHidden = true
            }
            recipientStatus = model.donateStatus
        }
    }

    private var recipientStatus: CouponGiftRecordModelStatus = .DONATE_RECEIVE {
        didSet {
            recipientLabel.textColor = .x999999
            lineView.isHidden = true
            cancelButton.isHidden = true
            shareButton.isHidden = true
            shareButton.snp.removeConstraints()
            switch recipientStatus {
            case .DONATE_SUCCESS: // 已领取
                timeLabel.snp.remakeConstraints { make in
                    make.left.equalTo(contentLabel.snp.left)
                    make.top.equalTo(contentLabel.snp.bottom).offset(6)
                    make.right.equalTo(-12)
                }
                recipientLabel.snp.remakeConstraints { make in
                    make.left.equalTo(contentLabel.snp.left)
                    make.top.equalTo(timeLabel.snp.bottom).offset(6)
                    make.right.equalTo(-12)
                    make.bottom.equalTo(-12)
                }
                lineView.isHidden = true
                receiveStatusLabel.textColor = .x999999
                receiveStatusLabel.text = "已领取"
            case .DONATE_RECEIVE: // 未领取
                timeLabel.snp.remakeConstraints { make in
                    make.left.equalTo(contentLabel.snp.left)
                    make.top.equalTo(contentLabel.snp.bottom).offset(6)
                    make.right.equalTo(-12)
                }
                shareButton.snp.makeConstraints { make in
                    make.right.equalTo(-12)
                    make.size.equalTo(CGSize(width: 75.fit, height: 27.fit))
                    make.top.equalTo(lineView.snp.bottom).offset(7)
                    make.bottom.equalTo(-12)
                }
                lineView.isHidden = false
                cancelButton.isHidden = false
                shareButton.isHidden = false
                receiveStatusLabel.textColor = .adapterColor("#D7A462")
                receiveStatusLabel.text = "未领取"
            case .EXPIRED: // 超时未领取，已取消
                timeLabel.snp.remakeConstraints { make in
                    make.left.equalTo(contentLabel.snp.left)
                    make.top.equalTo(contentLabel.snp.bottom).offset(6)
                    make.right.equalTo(-12)
                    make.bottom.equalTo(-12)
                }
                receiveStatusLabel.textColor = .x999999
                receiveStatusLabel.text = "超时未领取，已取消"
            case .DONATE_CANCEL: // 已取消赠送
                timeLabel.snp.remakeConstraints { make in
                    make.left.equalTo(contentLabel.snp.left)
                    make.top.equalTo(contentLabel.snp.bottom).offset(6)
                    make.right.equalTo(-12)
                    make.bottom.equalTo(-12)
                }
                receiveStatusLabel.textColor = .x999999
                receiveStatusLabel.text = "已取消赠送"
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        contentView.backgroundColor = .xF7F7F7
        viewLayout()
        clipsToBounds = true
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func viewLayout() {
        contentView.addSubview(bgView)

        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 8, left: 8, bottom: 0, right: 8))
        }

        bgView.addSubviews([contentLabel, timeLabel, recipientLabel, receiveStatusLabel, lineView, cancelButton, shareButton])

        contentLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(12)
            make.right.equalTo(receiveStatusLabel.snp.left).offset(-8)
        }

        receiveStatusLabel.snp.makeConstraints { make in
            make.centerY.equalTo(contentLabel.snp.centerY)
            make.right.equalTo(-12)
        }

        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(contentLabel.snp.left)
            make.top.equalTo(contentLabel.snp.bottom).offset(6)
            make.right.equalTo(-12)
        }

        recipientLabel.snp.makeConstraints { make in
            make.left.equalTo(contentLabel.snp.left)
            make.top.equalTo(timeLabel.snp.bottom).offset(6)
            make.right.equalTo(-12)
        }

        lineView.snp.makeConstraints { make in
            make.left.equalTo(contentLabel.snp.left)
            make.top.equalTo(timeLabel.snp.bottom).offset(8)
            make.right.equalTo(-12)
            make.height.equalTo(1)
        }

        shareButton.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.size.equalTo(CGSize(width: 75.fit, height: 27.fit))
            make.top.equalTo(lineView.snp.bottom).offset(7) // 12
        }

        cancelButton.snp.makeConstraints { make in
            make.right.equalTo(shareButton.snp.left).offset(-10)
            make.size.equalTo(CGSize(width: 75.fit, height: 27.fit))
            make.top.equalTo(lineView.snp.bottom).offset(7)
        }
    }

    @objc func cancelAction() {
        cancleBlock?(model)
    }

    @objc func shareAction() {
        shareBlock?(model)
    }

    // MARK: - lazy properties

    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.si.viewRadius(4.fit)
        return view
    }()

    /// 显示文案
    private lazy var contentLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x333333
        label.font = .xMedium(14.fit)
        label.text = "西西弗APP全场满80减8西西弗APP全场满80减8西西弗APP全场满80减8西西弗APP全场满80减8西西弗APP全场满80减8"
        return label
    }()

    /// 赠送时间
    private lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x999999
        label.font = .xRegular(12.fit)
        label.text = "赠送时间：2023-12-25 22:12:34"
        return label
    }()

    /// 领取人
    private lazy var recipientLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x999999
        label.font = .xRegular(12.fit)
        label.text = "领取人：小小驴"
        return label
    }()

    /// 领取状态
    private lazy var receiveStatusLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x999999 // 已经领取#D7A462
        label.font = .xMedium(12.fit)
        label.text = "已领取"
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return label
    }()

    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F0F0F0")
        return view
    }()

    /// 取消赠送
    private lazy var cancelButton: UIButton = {
        let button = UIButton()
        button.setTitle("取消赠送", for: .normal)
        button.setTitle("取消赠送", for: .selected)
        button.setTitleColor(.adapterColor("#2D2D2D"), for: .normal)
        button.titleLabel?.font = .xRegular(12.fit)
        button.addTarget(self, action: #selector(cancelAction), for: .touchUpInside)
        button.si.viewRadius(14.fit)
        button.layer.borderColor = UIColor.adapterColor("#C3C3C3").cgColor
        button.layer.borderWidth = 0.8
        return button
    }()

    /// 再次分享
    private lazy var shareButton: UIButton = {
        let button = UIButton()
        button.setTitle("再次分享", for: .normal)
        button.setTitle("再次分享", for: .selected)
        button.setTitleColor(.adapterColor("#2D2D2D"), for: .normal)
        button.titleLabel?.font = .xRegular(12.fit)
        button.addTarget(self, action: #selector(shareAction), for: .touchUpInside)
        button.si.viewRadius(14.fit)
        button.layer.borderColor = UIColor.adapterColor("#C3C3C3").cgColor
        button.layer.borderWidth = 0.8
        return button
    }()
}
