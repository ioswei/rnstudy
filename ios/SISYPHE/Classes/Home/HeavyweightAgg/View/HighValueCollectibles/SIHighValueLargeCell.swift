//
//  SIHighValueLargeCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/9.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SIHighValueLargeCell: BaseCollectionCell {
    class func cellSize() -> CGSize {
        return CGSize(width: SIHighValueLargeCell.cardWitdh, height: SIHighValueLargeCell.cardHeight)
    }
    
    static let cardWitdh: CGFloat = QWidthScreen
    static let cardHeight: CGFloat = ceil(448.sfit)
    
    var timer: Timer?
    var playCellAction: Function?
    
    private lazy var shadowView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_m
    }
    
    /// 整体内容
    private lazy var moduleView = UIView().then { view in
        view.cornerRadius = SpacingMacro.radius_m
    }
    
    /// 底部信息显示层
    private lazy var infoModuleView = UIStackView().then { view in
        view.backgroundColor = .clear
        view.axis = .vertical
        view.distribution = .equalSpacing
        view.alignment = .leading
        view.spacing = SpacingMacro.spacing_xxs
    }
    
    /// 标题
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_serif_01_600(), textColor: .color_text_icon_white_1, text: "雪国千鹤")
        label.numberOfLines = 1
        return label
    }()
    
    /// 作者
    private lazy var authorLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_03_300(), textColor: .color_text_icon_white_3, text: "作者名称,作者名称 ｜ 出版社名称")
        label.numberOfLines = 1
        return label
    }()
    
    /// 副标题
    private lazy var subTitleLabel: SILabel = {
        let label = SILabel.siLabel(.font_body_03_400(), textColor: .color_text_icon_white_3, text: "盘点2000年中国建筑之美，溯源8000年华夏文明，137处代表性中国建筑，一书看尽中国建筑，超大8开精装，608页重磅巨制，687张全彩高清大图盘点2000年中国建筑之美，溯源8000年华夏文明，137处代表性中国建筑，一书看尽中国建筑，超大8开精装，608页重磅巨制，687张全彩高清大图")
        label.numberOfLines = 3
        return label
    }()
    
    /// 视频
    lazy var videoContentView: BlockbusterVideoView = {
        let view = BlockbusterVideoView()
        view.playButtonSize = CGSize(width: 72.sfit, height: 72.sfit)
        view.playBtnClickBlock = { [weak self] isHidden in
            if let temp = (isHidden as? Bool) {
                if temp == true {
                    self?.playCellAction?()
                }
            }
        }
        view.backgroundColor = UIColor.clear
        return view
    }()
    
    private lazy var bottomView = UIView()
    private lazy var bottomMaskView = UIView()
    private var bottomGradientLayer: CAGradientLayer?
    
    /// 数据
    private var dataModel = SIHighValueCollectiblesModel() {
        didSet {
            if oldValue == dataModel {
                updateModel()
            } else {
                updateModel()
                updateGradientLayer()
            }
        }
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIHighValueCollectiblesModel else { return }
            dataModel = model
        }
    }
    
    // MARK: - func super
    
    override func viewLayout() {
        contentView.addSubviews([shadowView, moduleView])
        shadowView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m))
        }
        moduleView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m))
        }
        
        moduleView.addSubview(videoContentView)
        
        /// 底部渐变
        moduleView.addSubview(bottomMaskView)
        moduleView.addSubview(bottomView)
        /// 底部信息
        moduleView.addSubview(infoModuleView)
        
        videoContentView.snp.makeConstraints { make in
            make.top.left.right.width.equalToSuperview()
            make.bottom.equalTo(bottomMaskView.snp.bottom)
        }
        
        /// 底部渐变
        bottomMaskView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(72.sfit)
            make.bottom.equalTo(-83.sfit)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(bottomMaskView.snp.bottom)
        }
        
        /// 底部信息
        infoModuleView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        
        //        infoModuleView.addSubviews([titleLabel, authorLabel, subTitleLabel])
        
        titleLabel.snp.makeConstraints { make in
            //            make.left.right.equalToSuperview()
            make.height.equalTo(titleLabel.font.slineHeight)
            //            make.top.equalToSuperview()
        }
        
        authorLabel.snp.makeConstraints { make in
            //            make.left.right.equalTo(titleLabel)
            //            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(authorLabel.font.slineHeight)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            //            make.left.right.equalTo(titleLabel)
            //            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            //            make.bottom.equalToSuperview()
            make.height.lessThanOrEqualTo(54.sfit)
        }
        
        layoutIfNeeded()
    }
    
    // MARK: - funcs
    
    /// 更新UI
    private func updateModel() {
        videoContentView.imageView.si.loadImagePath(path: dataModel.imgUrl, type: .ad_1_1, true, isAddPercentEncoding: true, .scaleAspectFill)
        videoContentView.videoUrl = dataModel.videoUrl ?? ""
        shadowView.backgroundColor = UIColor.adapterColor(dataModel.cardBackgroundColor)
        bottomView.backgroundColor = UIColor.adapterColor(dataModel.cardBackgroundColor)
        infoModuleView.removeArrangedSubviews()
        if !dataModel.spuName.isEmpty {
            infoModuleView.addArrangedSubview(titleLabel)
        }
        if !dataModel.authorName.isEmpty && !dataModel.pressName.isEmpty {
            authorLabel.text = "\(dataModel.authorName) ｜ \(dataModel.pressName)"
            infoModuleView.addArrangedSubview(authorLabel)
        } else {
            authorLabel.text = ""
        }
        
        if !dataModel.recommendText.isEmpty {
            infoModuleView.addArrangedSubview(subTitleLabel)
        }
        
        titleLabel.text = dataModel.spuName
        subTitleLabel.text = dataModel.recommendText
        
        subTitleLabel.isHidden = dataModel.recommendText.isEmpty
        titleLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
        authorLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
        subTitleLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
    }
    
    /// 刷新渐变层
    private func updateGradientLayer() {
        bottomGradientLayer?.removeFromSuperlayer()
        let bottomLayer = CAGradientLayer().then { layer in
            layer.frame = CGRect(x: 0, y: 0, width: SIHighValueLargeCell.cardWitdh, height: ceil(72.sfit))
            layer.locations = [0, 1]
            layer.startPoint = CGPoint(x: 0.5, y: 0)
            layer.endPoint = CGPoint(x: 0.5, y: 1)
            layer.colors = [UIColor.adapterColor(dataModel.cardBackgroundColor, 0).cgColor, UIColor.adapterColor(dataModel.cardBackgroundColor, 1).cgColor]
        }
        bottomGradientLayer = bottomLayer
        bottomMaskView.layer.addSublayer(bottomLayer)
    }
    
    /// 开始视频
    func starPlayVideo() {
        if dataModel.videoUrl == nil {
            return
        }
        videoContentView.playBtnClick()
    }
    
    /// 结束视频
    func stopPlayVideo() {
        if dataModel.videoUrl == nil {
            return
        }
        videoContentView.stopPlayVideo()
    }
    
    /// 暂停
    func reusePlayVideo() {
        if dataModel.videoUrl == nil {
            return
        }
        videoContentView.reusePlay()
    }
}
