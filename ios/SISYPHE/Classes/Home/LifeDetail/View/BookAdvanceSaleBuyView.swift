//
//  BookAdvanceSaleBuyView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/3/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit
import SnapKit


class BookAdvanceSaleBuyView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if self.width > 0 {
            let leftX = (self.width - self.leftView.selfWidth - self.rightView.selfWidth)/4.0
            self.leftView.snp.remakeConstraints { make in
                make.centerY.height.equalToSuperview()
                make.left.equalTo(leftX)
                make.width.equalTo(self.leftView.selfWidth)
            }
            self.rightView.snp.remakeConstraints { make in
                make.centerY.equalToSuperview()
                make.left.equalTo(leftView.snp.right)
                make.width.equalTo(self.rightView.selfWidth+leftX*2+0.5)
            }

            if leftX > 0 {
                self.rightView.updateSubViewLayoutBlock?(leftX)
            }
        }
    }

    func viewLayout() {
        self.addSubview(self.leftView)
        self.addSubview(self.rightView)
    }

    var viewModel: PreSalesDetailModel =  PreSalesDetailModel() {
        didSet {
            self.leftView.viewModel = self.viewModel
            self.rightView.viewModel = self.viewModel
            if self.viewModel.viewType == .started {
                self.backgroundColor = .x046626
            } else if self.viewModel.viewType == .end ||
                        self.viewModel.viewType == .soldOut ||
                        self.viewModel.viewType == .cancel {
                self.backgroundColor = .xCCCCCC
            } else {
                self.backgroundColor = .xD7A462
            }
        }
    }

    lazy var leftView = BookAdvanceSaleBuyLeftView()
    lazy var rightView = BookAdvanceSaleBuyRightView().then { view in
        view.updateViewLayoutBlock = {[weak self] in
            self?.setNeedsLayout()
        }
    }
}

enum BookAdvanceSaleBuyLeftViewType {
    case unStart, startCountdown, started, soldOut, cancel, end
}

//MARK: -  预售按钮左视图
class BookAdvanceSaleBuyLeftView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var selfWidth: CGFloat = 30
    var viewModel: PreSalesDetailModel =  PreSalesDetailModel() {
        didSet {
            if self.viewModel.viewType == .unStart {
                self.titleLabel.text = "\(self.viewModel.showAdvanceTime)"
            } else if self.viewModel.viewType == .startCountdown {
                self.titleLabel.text = "\(self.viewModel.showAdvanceTime) 开始"
            } else {
                self.titleLabel.text = "\(self.viewModel.showFinishTime) 结束"
            }

            if self.viewModel.viewType == .unStart {
                self.desLabel.text = "开始预售"
            } else if self.viewModel.viewType == .startCountdown {
                self.desLabel.text = "倒计时"
            } else {
                self.desLabel.text = "\(self.viewModel.showEstimateDate) 开始发货"
            }
            self.leftViewType = self.viewModel.viewType
        }
    }

    private var leftViewType: BookAdvanceSaleBuyLeftViewType = .unStart {
        didSet {
            switch self.leftViewType {
            case .unStart,
                    .started,
                    .soldOut,
                    .end,
                    .cancel:
                self.dateView.isHidden = true
                self.dateView.viewModel = self.viewModel
                self.titleLabel.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(15)
                    make.top.equalTo(6)
                }
                self.desLabel.snp.remakeConstraints { make in
                    make.left.right.equalTo(self.titleLabel)
                    make.height.equalTo(15)
                    make.top.equalTo(self.titleLabel.snp.bottom).offset(2)
                }

                //计算宽度
                let titleStr = self.titleLabel.text ?? ""
                let width = titleStr.si.widthForComment(font: self.titleLabel.font)
                self.selfWidth = width

            case .startCountdown:
                self.dateView.viewModel = self.viewModel
                self.dateView.isHidden = false
                self.dateView.snp.remakeConstraints { make in
                    make.right.equalToSuperview()
                    make.width.equalTo(self.dateView.selfWidth())
                    make.bottom.equalTo(-6)
                    make.height.equalTo(18)
                }
                self.titleLabel.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(12)
                    make.bottom.equalTo(self.dateView.snp.top).offset(-4)
                }

                self.desLabel.snp.remakeConstraints { make in
                    make.right.equalTo(self.dateView.snp.left).offset(-8)
                    make.centerY.equalTo(self.dateView.snp.centerY)
                }

                //计算宽度
                let titleStr = self.desLabel.text ?? ""
                let width = titleStr.si.widthForComment(font: self.desLabel.font)
                self.selfWidth = (width + 8 + self.dateView.selfWidth())
            }
        }
    }

    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.addSubview(self.desLabel)
        self.addSubview(self.dateView)
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.right.equalTo(-8)
            make.top.equalTo(6)
        }
        self.desLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(6)
        }
        self.dateView.snp.makeConstraints { make in
            make.right.equalTo(-8)
            make.width.equalTo(self.dateView.selfWidth())
            make.height.equalTo(16)
        }
    }

    lazy var titleLabel = SISLabel().then { (label) in
        label.font = .xRegular(10)
        label.textColor = .white
        label.textAlignment = .left
        label.verticalAlignment = .VerticalAlignmentMiddle
    }

    lazy var desLabel = SISLabel().then { (label) in
        label.font = .xRegular(10)
        label.textColor = .white
        label.textAlignment = .left
        label.verticalAlignment = .VerticalAlignmentMiddle
    }

    lazy var dateView = BookAdvanceSaleBuyDateView().then { (dateView) in
        dateView.isHidden = true
    }
}

//MARK:  预售按钮右视图
class BookAdvanceSaleBuyRightView: UIView {
    var updateViewLayoutBlock: Function?
    var updateSubViewLayoutBlock: FunctionParam?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.updateSubViewLayoutBlock = { [weak self] (leftX) in
            guard let self = self else { return}
            if let padding = leftX as? CGFloat {
                self.lineView.snp.updateConstraints { make in
                    make.left.equalToSuperview().offset(padding)
                }
                self.titleLabel.snp.updateConstraints { make in
                    make.left.equalTo(self.lineView.snp.right).offset(padding)
                }
            }
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.height.equalTo(20)
            make.centerY.equalToSuperview()
            make.width.equalTo(0.5)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.lineView.snp.right).offset(8)
            make.right.centerY.equalToSuperview()
        }
    }
    var viewModel: PreSalesDetailModel =  PreSalesDetailModel() {
        didSet {
            if self.viewModel.viewType == .end {
                self.titleLabel.text = "预售已结束"
            } else if viewModel.viewType == .soldOut {
                self.titleLabel.text = "预售已售罄"
            } else if viewModel.viewType == .cancel {
                self.titleLabel.text = "预售已取消"
            } else if viewModel.viewType == .started {
                self.titleLabel.text = "预售购买"
            } else {
                if !self.viewModel.isRemind {
                    self.titleLabel.text = "开售提醒"
                } else {
                    self.titleLabel.text = "取消提醒"
                }
            }
            //计算宽度
            let titleStr = self.titleLabel.text ?? ""
            let width = titleStr.si.widthForComment(font: UIFont.xMedium(14))
            self.selfWidth = width
            self.updateViewLayoutBlock?()
        }
    }
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xMedium(14)
        label.textColor = .white
        label.text = ""
    }

    lazy var lineView = UIView().then { (view) in
        view.backgroundColor = UIColor.white.withAlphaComponent(0.3)
    }
    var selfWidth: CGFloat = 30
}


//MARK:  倒计时时分秒视图
class BookAdvanceSaleBuyDateView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var buyTimer: DispatchSourceTimer?
    ///倒计时
    var viewModel: PreSalesDetailModel =  PreSalesDetailModel() {
        didSet {
            self.buyTimer?.cancel()
            self.buyTimer = nil
            if self.viewModel.countdownTime > 0 {
                self.buyTimerTimeChange()
            }
        }
    }
    func viewLayout() {
        self.addSubview(self.hourSeglabel)
        self.addSubview(self.minuteSeglabel)
        self.addSubview(self.hourButton)
        self.addSubview(self.minuteButton)
        self.addSubview(self.secondsButton)
        self.hourButton.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.width.equalTo(16)
            make.height.equalTo(18)
        }

        self.hourSeglabel.snp.makeConstraints { make in
            make.left.equalTo(self.hourButton.snp.right).offset(2)
            make.centerY.equalTo(self.hourButton.snp.centerY)
            make.width.equalTo(6)
        }

        self.minuteButton.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(self.hourButton.snp.right).offset(10)
            make.height.width.equalTo(self.hourButton)
        }

        self.minuteSeglabel.snp.makeConstraints { make in
            make.left.equalTo(self.minuteButton.snp.right).offset(2)
            make.centerY.equalTo(self.minuteButton.snp.centerY)
            make.width.equalTo(6)
        }

        self.secondsButton.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(self.minuteButton.snp.right).offset(10)
            make.height.width.equalTo(self.hourButton)
        }
    }

    func buyTimerTimeChange() {
        if self.buyTimer == nil {
            self.buyTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
            self.buyTimer?.schedule(deadline: .now(), repeating: .milliseconds(1000))  //此处方法与Swift 3.0 不同
            self.buyTimer?.setEventHandler {[weak self] in
                guard let self = self else { return }
                self.viewModel.countdownTime -= 1
                if self.viewModel.countdownTime < 0 {
                    self.self.buyTimer?.cancel()
                    // 时间结束
                    QNotification.post(name: QNotificationKey.productPreSaleDetailRefresh.name, object: nil)
                    return
                }
                DispatchQueue.main.async {
                    var tempTime = self.viewModel.countdownTime
                    // 时
                    let hour = tempTime / 3600
                    tempTime = tempTime % 3600
                    // 分
                    let minute = tempTime / 60
                    tempTime = tempTime % 60
                    // 秒
                    let second = tempTime
                    self.hourButton.setTitle(String(format: "%02d", hour), for: .normal)
                    self.minuteButton.setTitle(String(format: "%02d", minute), for: .normal)
                    self.secondsButton.setTitle(String(format: "%02d", second), for: .normal)
                }
            }
            if #available(iOS 10.0, *) {
                self.buyTimer?.activate()
            }
        }
    }
    
    lazy var hourSeglabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .white
        label.textAlignment = .center
        label.text = ":"
    }

    lazy var minuteSeglabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .white
        label.textAlignment = .center
        label.text = ":"
    }

    lazy var hourButton = UIButton().then { (button) in
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xMedium(11)
        button.isUserInteractionEnabled = false
        button.setTitle("00", for: .normal)
        button.setBackgroundImage(R.image.dvanceSaleDateIcon(), for: .normal)
    }

    lazy var minuteButton = UIButton().then { (button) in
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xMedium(11)
        button.isUserInteractionEnabled = false
        button.setTitle("00", for: .normal)
        button.setBackgroundImage(R.image.dvanceSaleDateIcon(), for: .normal)
    }

    lazy var secondsButton = UIButton().then { (button) in
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xMedium(11)
        button.isUserInteractionEnabled = false
        button.setTitle("00", for: .normal)
        button.setBackgroundImage(R.image.dvanceSaleDateIcon(), for: .normal)
    }

    func selfWidth() -> CGFloat {
        return 76 - 8
    }
}
