//
//  QExpressCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import TTTAttributedLabel
import let SiSYPHEBase.kMargin


let kPHONEREGULAR = "\\d{3,4}[- ]?\\d{7,8}"

class MyExpressCell: UITableViewCell {

    var isLast = false

    func setModelData(_ model: DeliveryDetailsRunningWaterDTO, _ indexPath: IndexPath, _ isLast: Bool, _ status: LogisticsPackageStatusType) {

        let row = indexPath.row
        self.isLast = isLast


        self.infoLabel.text = model.content
        self.timeLabel.text = model.time.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy年MM月dd日 HH:mm:ss")


        self.dotView.isHidden = false
        self.lineView.isHidden = false

        if status != .UNSEND && row == 0{
            self.dotView.isHidden = true
        }

        addLinkWithStr(text: self.infoLabel.text)

        // 最后一条添加半截虚线
        if status == .UNSEND && isLast {
            lineView.snp.updateConstraints { make in
                make.top.equalTo(4)
                make.height.equalTo(6)
            }
        } else if isLast {
            self.lineView.isHidden = true
        } else {
            lineView.snp.updateConstraints { make in
                make.top.equalTo(2)
                make.height.equalTo(400)
            }
        }

    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if isLast {
            marginContentView.layoutIfNeeded()
            marginContentView.si.roundCorners([.bottomLeft, .bottomRight], radius: 8.0)
        }

    }

    /** 设置信息，检测是否有有手机号。有则添加拨打电话事件 */
    func addLinkWithStr(text: Any?) {
        guard let text = text as? String else { return }

        let stringRange: NSRange = NSRange.init(location: 0, length: text.count)

        //匹配号码
        let strRegex = kPHONEREGULAR

        let regexps: NSRegularExpression? = try? NSRegularExpression.init(pattern: strRegex, options: NSRegularExpression.Options(rawValue: 0))
        if regexps != nil {
            regexps?.enumerateMatches(in: text,
                                      options: NSRegularExpression.MatchingOptions.init(rawValue: 0),
                                      range: stringRange,
                                      using: { (result: NSTextCheckingResult?, _: NSRegularExpression.MatchingFlags, _) in

                                        //可能为电话号码的字符串及其所在位置
                                        let phoneRange: NSRange = (result?.range)!
                                        let  phone = NSString.init(string: text).substring(with: phoneRange)
                                        infoLabel.addLink(toPhoneNumber: phone, with: phoneRange)

            })
        }

    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        backgroundColor = .clear
        marginContentView.backgroundColor = UIColor.white
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none

        contentView.addSubview(marginContentView)
        marginContentView.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin).priority(.high)
            make.top.bottom.equalToSuperview()
        }

        marginContentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.top.equalTo(2)
            make.left.equalTo(22)
            make.width.equalTo(1)
            make.height.equalTo(400)
        }
        self.layoutIfNeeded()
        QTools.drawLineDashByCAShapeLayer(lineView, 2, 4, UIColor.adapterColor("#CCCCCC"), false)

        marginContentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { (make) in
            make.top.equalToSuperview()
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
        }

        marginContentView.addSubview(dotView)
        dotView.snp.makeConstraints { (make) in
            make.top.equalTo(infoLabel).offset(7)
            make.centerX.equalTo(lineView)
            make.width.height.equalTo(8)
        }

        marginContentView.addSubview(timeLabel)
        timeLabel.snp.makeConstraints { (make) in
            make.top.equalTo(infoLabel.snp.bottom).offset(5)
            make.left.equalTo(infoLabel)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-16)
        }
        self.clipsToBounds = true

    }

    // MARK: - lazy properties
    lazy var sectionView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .white

        return view
    }()

    lazy var dotView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xC1C1C1
        view.cornerRadius = 4

        return view
    }()

    lazy var lineView: UIView = {

        let view = UIView()
        //防止虚线穿透下去
        view.clipsToBounds = true
        return view
    }()

    lazy var marginContentView: UIView = {

        let view = UIView()
        return view
    }()

    lazy var infoLabel: TTTAttributedLabel = {

        let label = TTTAttributedLabel(text: "")
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.lineSpacing = 5

        label.numberOfLines = 0
        label.delegate = self
        label.linkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xD7A462]
        label.activeLinkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xD7A462]
        label.inactiveLinkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xD7A462]
        return label
    }()

    lazy var timeLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .xCCCCCC

        return view
    }()

}
extension MyExpressCell: TTTAttributedLabelDelegate {

    //拨打电话
    func attributedLabel(_ label: TTTAttributedLabel!, didSelectLinkWithPhoneNumber phoneNumber: String!) {
        QTools.callPhone(phoneNumber!)
    }
}
