//
//  CalendarArtShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/2/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class CalendarArtShareView: UIView {
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .cardCalendar
    }

    lazy var logoTopImageView: UIImageView = {
        let logoTopImageView = UIImageView()
        return logoTopImageView
    }()

    /// 生肖背景纹理
    lazy var zodbgImageView: UIImageView = {
        let bgImageView = UIImageView(ossImageName: "cherish_share_bg")
        bgImageView.contentMode = .scaleToFill
        return bgImageView
    }()

    /// 阅历主界面 - 标准
    lazy var normView = NCCalendarNormView().then { view in
        view.isHidden = true
        view.bottomView.dragImgView.isHidden = true
    }

    /// 阅历主界面 - 生肖 - 内容
    lazy var zodContentView = NCCalendarZodiacView().then { view in
        view.si.boderColor(.x333333, boderWidth: 0.5)
    }

    /// 阅历主界面 - 生肖
    lazy var zodView = UIView().then { view in
        view.isHidden = true
        view.addSubview(zodContentView)
        view.backgroundColor = .white
        zodContentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 32, left: 20, bottom: 20, right: 20))
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .x046626
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }


    func viewLayout() {
        addSubviews([zodbgImageView, logoTopImageView, normView, zodView, qrCodeView])

        zodbgImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(qrCodeView.snp.top)
        }

        normView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(112)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(normView.snp.width).multipliedBy(526.0 / 343.0)
        }

        zodView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(112)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(zodView.snp.width).multipliedBy(526.0 / 343.0)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }

        logoTopImageView.snp.makeConstraints { make in
            make.bottom.equalTo(normView.snp.top).offset(-15)
            make.centerX.equalToSuperview()
        }
    }

    /// 高度
    var viewHight: CGFloat = (QWidthScreen - 32)*(526.0 / 343.0) + 112 + ShareKitQrCodeView.height + 88

    func refreshLayout() {
        setNeedsLayout()
        layoutIfNeeded()

//        self.viewHight = artView.frame.maxY + 110
    }

    var model: FocusConfigCalendarModel? {
        didSet {
            updateCalendarType(type: model?.calendarType)
            normView.dataModel = model ?? FocusConfigCalendarModel()
            zodContentView.dataModel = model ?? FocusConfigCalendarModel()
            let type = model?.calendarType ?? .norm
            var qrcodeUrl = "\(QWebUrl.cherishCalendarShareUrl)?calendarDate=\(model?.shareCalendarDate ?? "")"
            if type == .zodiac {
                qrcodeUrl = qrcodeUrl + "&type=dragon"
            }
            qrCodeView.shareDateStr = qrcodeUrl

            refreshLayout()
        }
    }

    /// 设置样式类型
    /// - Parameter type: 类型
    /// - Parameter data: 数据
    private func updateCalendarType(type: NCCalendarType? = .norm) {
        normView.isHidden = type != .norm
        zodView.isHidden = type != .zodiac
        zodbgImageView.isHidden = type != .zodiac
        backgroundColor = type == .norm ? .x046626 : .adapterColor("#2C2F2D")
        if type == .norm {
            logoTopImageView.image = R.image.cherish_top_logo_green()
        } else {
            logoTopImageView.image = R.image.cherish_top_logo_golden()
        }
    }
}
