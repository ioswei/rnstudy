//
//  BlockbusterCardCell.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import class SiSYPHEBase.BaseCollectionCell
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class BlockbusterCardCell: BaseCollectionCell {
    static let cardWitdh: CGFloat = 200.sfit
    static let cardHeight: CGFloat = 318.sfit
    static let topHeight: CGFloat = UIFont.font_label_03_400().slineHeight + SpacingMacro.spacing_xs*2
    static let bottomHeight: CGFloat = BlockbusterCardCell.cardHeight - BlockbusterCardCell.topHeight
    
    var timer: Timer?

    /// 从详情返回刷新Model
    var refreshModel: SIHomeHeavyGoodsModel = SIHomeHeavyGoodsModel() {
        didSet {
            likeButton.isSelected = busterModel.wanted
            likeButton.num = busterModel.wantedNum
        }
    }

    /// 数据
    private var busterModel = SIHomeHeavyGoodsModel()

    override var model: Any? {
        didSet {
            guard let model = model as? SIHomeHeavyGoodsModel else { return }
            busterModel = model
            updateModel()
            /// 曝光
            Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaGoodsCardView, properties: ["MajorReleaseId": busterModel.releaseCalendarId])
        }
    }

    // MARK: - funcs super

    override func viewLayout() {
        contentView.addSubviews([timeContentView, moduleView])
        timeContentView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.right.left.equalToSuperview()
            make.height.equalTo(18.sfit)
        }

        timeContentView.addSubviews([preSaleModuleView, timeLineView])
        
        preSaleModuleView.snp.makeConstraints { make in
            make.left.centerY.equalToSuperview()
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
        }
        
        timeLineView.snp.makeConstraints { make in
            make.right.centerY.equalToSuperview()
            make.left.equalTo(preSaleModuleView.snp.right).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(0.5)
        }
        
        moduleView.snp.makeConstraints { make in
            make.top.equalTo(timeContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.left.right.equalToSuperview()
        }

        moduleView.addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.top.left.right.width.equalToSuperview()
            make.height.equalTo(bgImageView.snp.width).multipliedBy(220.0 / 200.0)
        }

        moduleView.addSubview(playImageView)
        playImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 48.sfit, height: 48.sfit))
            make.center.equalTo(bgImageView)
        }

        /// 底部渐变
        moduleView.addSubview(bottomMaskView)
        /// 底部信息
        moduleView.addSubview(infoModuleView)

        bottomMaskView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(infoModuleView.snp.top)
            make.height.equalTo(40.sfit)
        }

        let bottomLayer = CAGradientLayer().then { layer in
            layer.frame = CGRect(x: 0, y: 0, width: BlockbusterCardCell.cardWitdh, height: 40.sfit + 1)
            layer.locations = [0, 1]
            layer.startPoint = CGPoint(x: 0.5, y: 0)
            layer.endPoint = CGPoint(x: 0.5, y: 1)
        }
        bottomMaskView.layer.addSublayer(bottomLayer)
        bottomGradientLayer = bottomLayer

        infoModuleView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
        }

        infoModuleView.addSubviews([titleLabel, subTitleLabel, likeButton])
        likeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.height.equalTo(24.sfit)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
        }

        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(titleLabel.font.lineHeight)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
        }

        subTitleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.height.equalTo(subTitleLabel.font.lineHeight)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
    }

    // MARK: - funcs

    /// 更新UI
    func updateModel() {
        preSaleModuleView.model = busterModel
        bgImageView.si.loadImagePath(path: busterModel.homeImageUrl, placeholder: UIImage(named: "blockbuster_placeholder"))
        playImageView.isHidden = (busterModel.homeVideoUrl ?? "").isEmpty
        bottomGradientLayer?.colors = [UIColor.adapterColor(busterModel.homeBackgroundColor, 0).cgColor, UIColor.adapterColor(busterModel.homeBackgroundColor, 1).cgColor]

        moduleView.backgroundColor = UIColor.adapterColor(busterModel.homeBackgroundColor)

        titleLabel.text = busterModel.homeTitle
        subTitleLabel.text = busterModel.homeSubTitle

        titleLabel.textColor = busterModel.homeTextColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
        subTitleLabel.textColor = busterModel.homeTextColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
        likeButton.num = busterModel.wantedNum
        likeButton.isSelected = busterModel.wanted
        likeButton.currentType = busterModel.homeTextColor == 1 ? SILikeButton.SILikeEnum.white : SILikeButton.SILikeEnum.black

        // 暂时本地记录点赞情况 - 以期以后接口更新 替换
        busterModel.wanted = QData.cache.bool(forKey: "\(busterModel.releaseCalendarId)\(SiSYPHEAuth.userModel?.userCode ?? "")")

        /// 更新标题宽度限制
        let rightMargin = "\(busterModel.wantedNum)".si.widthForComment(font: likeButton.font) + 18.sfit + SpacingMacro.spacing_s + SpacingMacro.spacing_xs
        titleLabel.snp.updateConstraints { make in
            make.right.equalToSuperview().offset(-rightMargin)
        }
    }

    // 处理喜欢不喜欢的情况，滚动列表处理
    func handlyLikeAvatarShow() {
        if likeButton.isSelected {
            busterModel.wantedNum += 1
        } else {
            busterModel.wantedNum -= 1
        }
    }

    /// 想要操作
    func likeActionRequest() {
        // 暂时本地记录点赞情况 - 以期以后接口更新 替换
        QData.cache.set(value: likeButton.isSelected, forKey: "\(busterModel.releaseCalendarId)\(SiSYPHEAuth.userModel?.userCode ?? "")")
//        self.viewModel.wantBlockbuster(releaseCalendarId: "\(busterModel.releaseCalendarId)", wanted: likeButton.isSelected) {
//            // 请求失败回调
//
//        }
    }

    // MARK: - Lazy

    /// 时间轴
    private lazy var timeContentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    /// 时间
    private lazy var timeLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_1
        return view
    }()

    /// 整体内容
    private lazy var moduleView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_m
    }

    /// 底部信息显示层
    private lazy var infoModuleView = UIView().then { view in
        view.backgroundColor = .clear
    }

    /// 标题
    private lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_title_serif_03_600(), title: "雪国千鹤", fontColor: .color_text_icon_white_1)
    }

    /// 副标题
    private lazy var subTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_label_04_400(), title: "莫言、余华挚爱｜川端5大名片都在定5大名片都在呀", fontColor: .color_text_icon_white_3)
    }

    /// 想要按钮
    private lazy var likeButton = SILikeButton(currentType: .white).then { button in
        button.delegate = self
        button.autoIncrement = true
    }

    /// 图片
    private lazy var bgImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.contentMode = .scaleAspectFill
        return imageView
    }()

    /// 播放图片
    private lazy var playImageView: UIImageView = {
        let imageView = UIImageView(image: R.image.pub_video_play())
        return imageView
    }()

    // 发售时间相关
    private lazy var preSaleModuleView = BlockbusterTimeView()
    
    private lazy var bottomMaskView = UIView()
    private var bottomGradientLayer: CAGradientLayer?
}

// MARK: - SILikeButtonSenderDelegate 想要按钮

extension BlockbusterCardCell: SILikeButtonSenderDelegate {
    func beforTouchUpInSidePressed() -> Bool {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return false
        }
        return true
    }

    func touchUpInSidePressed(_ isSeleted: Bool) {
        busterModel.wanted = isSeleted
        likeActionRequest()
        handlyLikeAvatarShow()
        /// 埋点
        let majorReleaseId = busterModel.releaseCalendarId
        Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaGoodsCardWantButtonClick, properties: ["MajorReleaseId": majorReleaseId])
    }
}
