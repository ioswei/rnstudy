//
//  SIHeavyweightListCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import class SiSYPHEBase.BaseCollectionCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SIHeavyweightListCell: BaseCollectionCell {
    class func cellSize() -> CGSize {
        return CGSize(width: SIHeavyweightListCell.cardWitdh, height: SIHeavyweightListCell.cardHeight)
    }

    static let cardWitdh: CGFloat = QWidthScreen
    static let cardHeight: CGFloat = ceil(476.sfit)

    var timer: Timer?
    var playCellAction: Function?
    var wantedBlock: ((SIHeavyweightAggModel) -> Void)?

    private lazy var shadowView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_m
    }

    /// 整体内容
    private lazy var moduleView = UIView().then { view in
        view.cornerRadius = SpacingMacro.radius_m
    }

    /// 底部信息显示层
    private lazy var infoModuleView = UIView().then { view in
        view.backgroundColor = .clear
    }

    /// 卡片底部标签列表
    private lazy var tagsModuleView = UIView().then { view in
        view.backgroundColor = .clear
    }

    /// 从详情返回刷新Model
    private var refreshModel: SIHeavyweightAggModel = SIHeavyweightAggModel() {
        didSet {
            likeButton.isSelected = busterModel.currentUserWanted
            likeButton.num = busterModel.wantedNum
        }
    }

    /// 标题
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_serif_01_600(), textColor: .color_text_icon_white_1, text: "雪国千鹤")
        return label
    }()

    /// 副标题
    private lazy var subTitleLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_03_400(), textColor: .color_text_icon_white_3, text: "莫言、余华挚爱｜川端5大名片都在定5大名片都在呀")
        return label
    }()

    /// 想要按钮
    private lazy var likeButton = SILikeButton(currentType: .white).then { button in
        button.delegate = self
        button.autoIncrement = true
    }

    /// 视频
    lazy var videoContentView: BlockbusterVideoView = {
        let view = BlockbusterVideoView()
        view.playButtonSize = CGSize(width: 72.sfit, height: 72.sfit)
        view.playBtnClickBlock = { [weak self] isHidden in
            if let temp = (isHidden as? Bool) {
                if temp == true {
                    self?.playCellAction?()
                    self?.topMaskView.isHidden = true
                    self?.preSaleModuleView.isHidden = true

                } else {
                    self?.topMaskView.isHidden = false
                    self?.preSaleModuleView.isHidden = false
                }
            }
        }
        view.backgroundColor = UIColor.clear
        return view
    }()

    // 发售时间相关
    private lazy var preSaleModuleView = SIHeavyweightReleaseTimeView()
    lazy var topMaskView = UIView()
    private var topGradientLayer: CAGradientLayer?

    lazy var bottomMaskView = UIView()
    private var bottomGradientLayer: CAGradientLayer?

    /// 数据
    private var busterModel = SIHeavyweightAggModel() {
        didSet {
            if oldValue == busterModel {
                updateModel()
            } else {
                updateModel()
                updateGradientLayer()
            }
        }
    }

    override var model: Any? {
        didSet {
            guard let model = model as? SIHeavyweightAggModel else { return }
            busterModel = model
        }
    }

    // MARK: - funcs super

    override func viewLayout() {
        contentView.addSubviews([shadowView, moduleView])
        shadowView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m))
        }
        moduleView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m))
        }

        moduleView.addSubview(videoContentView)
        moduleView.addSubview(topMaskView)
        moduleView.addSubview(preSaleModuleView)

        /// 底部渐变
        moduleView.addSubview(bottomMaskView)
        /// 底部信息
        moduleView.addSubview(infoModuleView)

        videoContentView.snp.makeConstraints { make in
            make.top.left.right.width.equalToSuperview()
            make.bottom.equalTo(bottomMaskView.snp.bottom)
        }

        topMaskView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(52.sfit)
        }

        preSaleModuleView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalTo(topMaskView.snp.centerY)
            make.height.equalTo(18.sfit)
        }

        /// 底部渐变
        bottomMaskView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(72.sfit)
            make.bottom.equalTo(-83.sfit)
        }
        
        /// 底部信息
        infoModuleView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
//            make.height.equalTo(102.sfit)
        }
        infoModuleView.addSubviews([titleLabel, subTitleLabel, tagsModuleView, likeButton])
        likeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.height.equalTo(24.sfit)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
        }

        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(titleLabel.font.slineHeight)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
        }

        subTitleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.height.equalTo(subTitleLabel.font.slineHeight)
        }

        tagsModuleView.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.height.equalTo(18.sfit)
            make.top.equalTo(subTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        layoutIfNeeded()
    }

    // MARK: - funcs

    /// 更新UI
    private func updateModel() {
        videoContentView.imageView.si.loadImagePath(path: busterModel.imageUrl, placeholder: UIImage(named: "blockbuster_placeholder"))
        videoContentView.videoUrl = busterModel.videoUrl ?? ""
        shadowView.backgroundColor = UIColor.adapterColor(busterModel.backgroundColor)

        titleLabel.text = busterModel.title
        subTitleLabel.text = busterModel.subTitle

        titleLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
        subTitleLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
        likeButton.num = busterModel.wantedNum
        likeButton.isSelected = busterModel.currentUserWanted
        likeButton.currentType = busterModel.textColor == 1 ? SILikeButton.SILikeEnum.white : SILikeButton.SILikeEnum.black

        // 暂时本地记录点赞情况 - 以期以后接口更新 替换
        busterModel.currentUserWanted = QData.cache.bool(forKey: "\(busterModel.releaseCalendarId)\(SiSYPHEAuth.userModel?.userCode ?? "")")
        topMaskView.isHidden = false
        preSaleModuleView.isHidden = false
        preSaleModuleView.model = busterModel

        /// 更新标题宽度限制
        let rightMargin = "\(busterModel.wantedNum)".si.widthForComment(font: likeButton.font) + 18.sfit + SpacingMacro.spacing_s + SpacingMacro.spacing_xs
        titleLabel.snp.updateConstraints { make in
            make.right.equalToSuperview().offset(-rightMargin)
        }

        setupTags(rightMargin: rightMargin)
    }

    /// 刷新渐变层
    private func updateGradientLayer() {
        bottomGradientLayer?.removeFromSuperlayer()
        let bottomLayer = CAGradientLayer().then { layer in
            layer.frame = CGRect(x: 0, y: 0, width: SIHeavyweightListCell.cardWitdh, height: ceil(72.sfit))
            layer.locations = [0, 1]
            layer.startPoint = CGPoint(x: 0.5, y: 0)
            layer.endPoint = CGPoint(x: 0.5, y: 1)
            layer.colors = [UIColor.adapterColor(busterModel.backgroundColor, 0).cgColor, UIColor.adapterColor(busterModel.backgroundColor, 1).cgColor]
        }
        bottomGradientLayer = bottomLayer
        bottomMaskView.layer.addSublayer(bottomLayer)

        topGradientLayer?.removeFromSuperlayer()
        let topLayer = CAGradientLayer().then { layer in
            layer.frame = CGRect(x: 0, y: 0, width: SIHeavyweightListCell.cardWitdh, height: ceil(52.sfit))
            layer.locations = [0, 1]
            layer.startPoint = CGPoint(x: 0.5, y: 0)
            layer.endPoint = CGPoint(x: 0.5, y: 1)
            layer.colors = [UIColor.adapterColor(busterModel.backgroundColor, 0.4).cgColor, UIColor.adapterColor(busterModel.backgroundColor, 0).cgColor]
        }
        topGradientLayer = topLayer
        topMaskView.layer.addSublayer(topLayer)
    }

    /// 设置底部标签
    private func setupTags(rightMargin: CGFloat) {
        tagsModuleView.removeSubviews()
        if busterModel.saleTagList.count == 0 {
            return
        }
        var lastLabel: PaddingLabel?
        // 显示宽度
        let showWidth: CGFloat = BlockbusterCardCell.cardWitdh - rightMargin - SpacingMacro.spacing_s
        var lastEndX: CGFloat = 0.0
        let space: CGFloat = SpacingMacro.spacing_xxs
        busterModel.saleTagList.forEach { item in
            let tagLabel = PaddingLabel(text: "\(item) ")
            tagLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
            tagLabel.font = .font_label_04_400()
            tagLabel.textAlignment = .center
            tagLabel.backgroundColor = busterModel.textColor == 1 ? .xWhite(0.1) : .xBlack(0.1)
            tagLabel.textInsets = UIEdgeInsets(horizontal: SpacingMacro.spacing_xxxs, vertical: 0)
            tagLabel.si.viewRadius(SpacingMacro.radius_xs)
            tagsModuleView.addSubview(tagLabel)
            let tagWidth = min(showWidth, item.si.widthForComment(font: .font_label_04_400()) + SpacingMacro.spacing_xxxs * 2.0)
            if let last = lastLabel {
                if lastEndX + space >= showWidth || lastEndX + space + tagWidth >= showWidth {
                    return
                }
                tagLabel.snp.makeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalTo(last.snp.right).offset(space)
                    make.width.equalTo(tagWidth)
                }
            } else {
                tagLabel.snp.makeConstraints { make in
                    make.left.top.bottom.equalToSuperview()
                    make.width.equalTo(tagWidth)
                }
            }
            lastEndX = tagWidth + lastEndX
            lastLabel = tagLabel
        }
    }

    /// 开始视频
    func starPlayVideo() {
        if busterModel.videoUrl == nil {
            return
        }
        videoContentView.playBtnClick()
    }

    /// 结束视频
    func stopPlayVideo() {
        if busterModel.videoUrl == nil {
            return
        }
        videoContentView.stopPlayVideo()
    }

    /// 暂停
    func reusePlayVideo() {
        if busterModel.videoUrl == nil {
            return
        }
        videoContentView.reusePlay()
    }

    // 处理喜欢不喜欢的情况，滚动列表处理
    func handlyLikeAvatarShow() {
        if likeButton.isSelected {
            busterModel.wantedNum += 1
        } else {
            busterModel.wantedNum -= 1
        }
        self.wantedBlock?(busterModel)
    }

    /// 想要操作
    func likeActionRequest() {
        // 暂时本地记录点赞情况 - 以期以后接口更新 替换
        QData.cache.set(value: likeButton.isSelected, forKey: "\(busterModel.releaseCalendarId)\(SiSYPHEAuth.userModel?.userCode ?? "")")
    }

    /// 更新想要数据
    /// - Parameter itemModel: 更新想要数据
    func updateWanted(_ itemModel: SIHeavyweightAggModel) {
        likeButton.isSelected = busterModel.currentUserWanted
        likeButton.num = busterModel.wantedNum
    }
}

// MARK: - 想要按钮

extension SIHeavyweightListCell: SILikeButtonSenderDelegate {
    func beforTouchUpInSidePressed() -> Bool {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return false
        }
        return true
    }

    func touchUpInSidePressed(_ isSeleted: Bool) {
        busterModel.currentUserWanted = isSeleted
        likeActionRequest()
        handlyLikeAvatarShow()
//        /// 埋点
//        let majorReleaseId = busterModel.releaseCalendarId
//        Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaGoodsCardWantButtonClick, properties: ["MajorReleaseId": majorReleaseId])
    }
}
