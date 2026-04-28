//
//  AppliedInfoView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class AppliedInfoView: UIView {
    var appliedInfoModal: AppliedInfoModel? {
        didSet {
            // 根据状态展示不同的页面
            setupInfoLayoutView()
            titleButton.setTitle(appliedInfoModal?.activityName ?? "", for: .normal)

            // 活动时间
            if let startTime = appliedInfoModal?.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
                , let endTime = appliedInfoModal?.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
                activityTimeLabel.text = startTime + " - " + endTime
            }
            activityLocationLabel.text = appliedInfoModal?.addressDetail
            var width: CGFloat = appliedInfoModal?.addressDetail.si.widthForComment(font: activityLocationLabel.font) ?? titleButtonW

            /// 处理偏差
            if width >= titleButtonW - 20.sfit {
                width = titleButtonW - 20.sfit
            }
        }
    }

    /// 设置详情框内内容
    func setupInfoLayoutView() {
        qrCodeImageView.isHidden = true
        activityIndicatorView.isHidden = true
        qrCodeLabel.isHidden = true
        refreshQrCodeButton.isHidden = true

        disableQrCodeImage.isHidden = true
        verificationImageView.isHidden = true
        cancelImageView.isHidden = true
        overImageView.isHidden = true
        deleteImageView.isHidden = true
        unreleseImageView.isHidden = true

        switch appliedInfoModal?.verifyStatus {
        case .notVerify: // 未核销

            qrCodeImageView.isHidden = false
            activityIndicatorView.isHidden = false

            // 创建二维码
            setupQrCode(codeSting: appliedInfoModal?.code ?? "")

            qrCodeLabel.isHidden = false
            refreshQrCodeButton.isHidden = false
            refreshQrCodeButton.si.imagePosition(at: .left, space: 3.sfit)
            break
        case .verify: // 已经核销

            disableQrCodeImage.isHidden = false
            verificationImageView.isHidden = false
            break

        case .canceled: // 已经取消
            disableQrCodeImage.isHidden = false
            cancelImageView.isHidden = false
            break
        case .outdate: // 活动结束
            disableQrCodeImage.isHidden = false
            overImageView.isHidden = false
            break

        case .delete: // 活动删除
            disableQrCodeImage.isHidden = false
            deleteImageView.isHidden = false
            break

        case .unrelese: // 活动下架
            disableQrCodeImage.isHidden = false
            unreleseImageView.isHidden = false
            break

        default:
            break
        }
    }

    func layoutView() {
        addSubview(titleButton)
        titleButton.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs + SpacingMacro.spacing_xxl)
            make.centerX.equalToSuperview()
            make.width.equalTo(titleButtonW)
        }

        addSubview(activityTimeLabel)
        activityTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleButton.snp.bottom).offset(16.sfit)
            make.centerX.equalToSuperview().offset(1.sfit)
        }
        addSubview(timeIcon)
        timeIcon.snp.makeConstraints { make in
            make.right.equalTo(activityTimeLabel.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.centerY.equalTo(activityTimeLabel)
            make.width.height.equalTo(12.sfit)
        }

        addSubview(locationIcon)
        addSubview(activityLocationLabel)
        locationIcon.snp.makeConstraints { make in
            make.right.equalTo(activityLocationLabel.snp.left).offset(-4.sfit)
            make.top.equalTo(activityLocationLabel).offset(3.sfit)
            make.width.height.equalTo(12.sfit)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.top.equalTo(timeIcon.snp.bottom).offset(8.sfit)
            make.centerX.equalToSuperview().offset(1.sfit)
        }

        addSubview(dashLine)

        dashLine.snp.makeConstraints { make in
            make.top.equalTo(activityLocationLabel.snp.bottom).offset(SpacingMacro.spacing_xxl)
            make.left.right.equalTo(titleButton)
            make.height.equalTo(1)
        }

        /// ==============报名未核销
        addSubview(qrCodeImageView)
        qrCodeImageView.snp.makeConstraints { make in
            make.top.equalTo(dashLine.snp.bottom).offset(SpacingMacro.spacing_xxl)
            make.centerX.equalToSuperview()
            make.width.height.equalTo(180.sfit)
        }

        addSubview(activityIndicatorView)
        activityIndicatorView.snp.makeConstraints { make in
            make.center.equalTo(qrCodeImageView)
            make.width.height.equalTo(24.sfit)
        }

        addSubview(qrCodeLabel)
        qrCodeLabel.snp.makeConstraints { make in
            make.left.equalTo(qrCodeImageView).offset(13.5.sfit)
            make.top.equalTo(qrCodeImageView.snp.bottom).offset(SpacingMacro.spacing_s)
        }

        addSubview(refreshQrCodeButton)
        refreshQrCodeButton.snp.makeConstraints { make in
            make.centerY.equalTo(qrCodeLabel)
            make.left.equalTo(qrCodeLabel.snp.right)
            make.height.equalTo(20.sfit)
            make.width.equalTo(60.sfit)
        }

        //===========已取消,已使用,已下架,已删除,已结束

        addSubview(disableQrCodeImage)
        disableQrCodeImage.snp.makeConstraints { make in
            make.top.equalTo(dashLine.snp.bottom).offset(SpacingMacro.spacing_xxl)
            make.centerX.equalToSuperview()
            make.width.height.equalTo(180.sfit)
        }

        disableQrCodeImage.addSubviews([verificationImageView, cancelImageView, overImageView, deleteImageView, unreleseImageView])
        verificationImageView.snp.makeConstraints { make in
            make.centerY.centerX.equalToSuperview()
            make.width.height.equalTo(128.sfit)
        }
        cancelImageView.snp.makeConstraints { make in
            make.edges.equalTo(verificationImageView)
        }
        overImageView.snp.makeConstraints { make in
            make.edges.equalTo(verificationImageView)
        }
        deleteImageView.snp.makeConstraints { make in
            make.edges.equalTo(verificationImageView)
        }
        unreleseImageView.snp.makeConstraints { make in
            make.edges.equalTo(verificationImageView)
        }

        layoutIfNeeded()
        // 设置边框颜色
        setupBackBorderView()
    }

    /// 初始化渐变背景框
    func setupBackBorderView() {
        let contentView = UIView(frame: bounds)
        contentView.cornerRadius = 12
        insertSubview(contentView, at: 0)
        contentView.snp.remakeConstraints { make in
            make.edges.equalToSuperview()
        }

        contentView.layer.addSublayer(gradientLayer)

        let backView = UIView(frame: CGRect(x: 8.sfit, y: 8.sfit, width: frame.width - 16.sfit, height: frame.height - 16.sfit))
        backView.cornerRadius = 8
        backView.backgroundColor = .white
        contentView.addSubview(backView)
        backView.snp.remakeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
    }

    lazy var gradientLayer = CAGradientLayer().then { containerViewLayer in
        containerViewLayer.colors = [UIColor.adapterColor("#046626", 0.6).cgColor, UIColor.adapterColor("#FFFFFF").cgColor]
        containerViewLayer.startPoint = CGPoint(x: 0.5, y: 0)
        containerViewLayer.endPoint = CGPoint(x: 0.5, y: 1)
        containerViewLayer.locations = [0, 1.0]
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        gradientLayer.frame = CGRect(x: 0, y: 0, width: bounds.width, height: bounds.height)
    }

    // 设置刷新二维码
    func setupQrCode(codeSting: String) {
        activityIndicatorView.startAnimating()
        DispatchQueue.global().async { [weak self] in
            let image = UIImage.createQrCodeColor(codeSting: codeSting, color: nil)
            DispatchQueue.main.async {
                self?.activityIndicatorView.stopAnimating()
                self?.qrCodeImageView.image = image
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 12
        layoutView()
    }

    /// 活动名称
    let titleButton = UIButton().then { button in
        button.qk.setProperty(font: UIFont.font_title_serif_01_600(), title: "", fontColor: UIColor.color_text_icon_black_1)
        button.titleLabel?.numberOfLines = 2
        button.titleLabel?.lineBreakMode = .byTruncatingMiddle
        button.titleLabel?.textAlignment = .center
    }

    let arrowImageView = UIImageView().then { imageView in
        imageView.image = EFIconFontSisypheTool.imageArrowRight(color: .black, size: 20.sfit)
    }

    /// 活动时间
    private lazy var activityTimeLabel = UILabel().then { label in
        label.font = UIFont.font_label_03_400()
        label.textColor = UIColor.color_text_icon_black_4
//        label.text = "2021.10.26 14:30 - 16:30"
    }

    /// 活动地点
    private lazy var activityLocationLabel = UILabel().then { label in
        label.font = UIFont.font_label_03_400()
        label.textColor = UIColor.color_text_icon_black_4
//        label.text = "天津市河西区乐园道9号万象城b1大地厅地址 最多写两排每一排最多20字"
        label.numberOfLines = 2
        label.textAlignment = .center
        label.lineBreakMode = .byTruncatingTail
        label.adjustsFontSizeToFitWidth = true
    }

    private lazy var timeIcon = UIImageView().then { timeIcon in
        timeIcon.image = SIKitIcon(.history).si.imageWithTintColor(color: UIColor.color_text_icon_black_4)
    }

    private lazy var locationIcon = UIImageView().then { locationIcon in
        locationIcon.image = SIKitIcon(.local_line).si.imageWithTintColor(color: UIColor.color_text_icon_black_4)
    }

    private lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }

    private lazy var qrCodeLabel = UILabel().then { label in
        label.font = UIFont.font_label_03_400()
        label.textColor = UIColor.color_text_icon_black_3
        label.text = "二维码有效期1分钟"
    }

    private lazy var activityIndicatorView = UIActivityIndicatorView().then { view in
        view.color = .x7A7A7A
    }

    /// 刷新二维码
    let refreshQrCodeButton = UIButton().then { button in
        button.qk.setProperty(font: UIFont.font_label_03_400(), title: "刷新", fontColor: UIColor.color_text_icon_black_1)
        let image = SIKitIcon(.refresh).si.imageWithTintColor(color: UIColor.color_text_icon_black_1).scaled(toWidth: 12.sfit)
        button.setImage(image, for: .normal)
    }

    /// 已核销View
    private lazy var verificationImageView = UIImageView().then { imageView in
        imageView.frame = CGRect(x: 22.sfit, y: titleButtonW, width: 171.sfit, height: 171.sfit)
        imageView.image = R.image.applied_info_arrive()
        imageView.isHidden = true
    }

    /// 已取消View
    private lazy var cancelImageView = UIImageView().then { imageView in
        imageView.frame = CGRect(x: dashLine.x + 52.5.sfit, y: dashLine.y + 37.sfit, width: 123.sfit, height: 107.sfit)
        imageView.image = R.image.applied_info_cancel()
        imageView.isHidden = true
    }

    /// 已结束View
    private lazy var overImageView = UIImageView().then { imageView in
        imageView.frame = CGRect(x: dashLine.x + 59.5.sfit, y: dashLine.y + 57.2.sfit, width: 145.3.sfit, height: 98.6.sfit)
        imageView.image = R.image.activity_over_comfirm()
        imageView.isHidden = true
    }

    /// 已删除View
    private lazy var deleteImageView = UIImageView().then { imageView in
        imageView.image = R.image.applied_info_delete()
        imageView.isHidden = true
    }

    /// 已下架View
    private lazy var unreleseImageView = UIImageView().then { imageView in
        imageView.image = R.image.applied_info_unrelese()
        imageView.isHidden = true
    }

    lazy var disableQrCodeImage = UIImageView(image: R.image.applied_info_disable_rqcode()).then { imageView in
        imageView.isHidden = true
    }

    let titleButtonW: CGFloat = 278.sfit

    /// 虚线
    lazy var dashLine: UIView = UIView().then { view in
        view.backgroundColor = UIColor.color_line_gray_2
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
