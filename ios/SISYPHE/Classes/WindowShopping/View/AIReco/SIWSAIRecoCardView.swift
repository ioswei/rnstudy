//
//  SIWSAIRecoCardView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/9.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import Kingfisher
import struct SiSYPHEBase.SIWrapper

protocol SIWSAIRecoCardViewDelegate: AnyObject {
    
    /// 收藏
    func collect(_ spuCode: String, _ collected: Bool)
    
    /// 不喜欢
    func dislike(_ spuCode: String, _ cancel: Bool)
    
    /// 查看落位信息
    func position(_ spuCode: String)

}

class SIWSAIRecoCardView: UIView {
    
    public weak var delegate: SIWSAIRecoCardViewDelegate?
    
    var stationCode: String = ""

    var model: SIWSAIRecoGoodsModel? {
        didSet {
            reloadData()
        }
    }
    
    private lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    /// 背景底纹背景图片
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.image = UIImage(named: "ws_goodsInfo_top_bg")
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var bookImageView: UIImageView = {
        let view = UIImageView()
        view.backgroundColor = .white
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
        return view
    }()
    
    private lazy var rankLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_secondary
        label.textAlignment = .center
        label.text = "文学畅销榜第60名"
        return label
    }()
    
    private lazy var authorLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "简介"
        return label
    }()
    
    private lazy var titleView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .horizontal            // 纵向排列
        stackView.spacing = SpacingMacro.spacing_xxs                // 子视图之间的间距为 4
        stackView.distribution = .equalSpacing // 可选：不强制拉伸
        stackView.alignment = .center
        
        // 添加子视图
        stackView.addArrangedSubview(titleLabel)
        stackView.addArrangedSubview(titleRightImageView)
        titleRightImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_serif_02_600().slineHeight)
        }
        return stackView
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_serif_02_600()
        label.textColor = .color_text_icon_black_1
        label.text = "使女的故事使女的故事使女的故事使女的故事使女的故事使女的故事使女的故事使女的故事"
        return label
    }()
    
    private lazy var titleRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.left).si.imageWithTintColor(color: .color_text_icon_black_1)
        return view
    }()
    
    private lazy var positionView: UIView = {
        let view = UIView()
        view.backgroundColor = .white.withAlphaComponent(0.7)
        view.cornerRadius = .radius_s
        return view
    }()
    
    private lazy var positionTopImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_rec_top")
        return view
    }()
    
    private lazy var positionLeftImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_rec_left")
        return view
    }()
    
    private lazy var positionRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_rec_right")
        return view
    }()
    
    private lazy var positionRightArrowImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_brand_primary)
        return view
    }()
    
    private lazy var positionLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_brand_primary
        label.text = "店内位置：文学-重点畅销B.002文学-重点畅销B.002文学-重点畅销B.002文学-重点畅销B.002文学-重点畅销B.002文学-重点畅销B.002"
        return label
    }()
    
    private lazy var positionButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ai_cion")
        return view
    }()
    
    private lazy var titleImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_rec_title")
        return view
    }()
    
    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.numberOfLines = 4
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "由中央电视台倾力打造的大型文博探索节目《国家宝藏》官方授权书籍正式面世，这部凝聚中华文明精髓的典藏之作，以九大国家级重点博物馆镇馆之宝为核心脉络"
        return label
    }()
    
    private lazy var dislikeView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical            // 纵向排列
        stackView.spacing = SpacingMacro.spacing_xxs                // 子视图之间的间距为 4
        stackView.distribution = .equalSpacing // 可选：不强制拉伸
        stackView.alignment = .center
        
        // 添加子视图
        stackView.addArrangedSubview(dislikeBgView)
        stackView.addArrangedSubview(dislikeLabel)
        dislikeBgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40, height: 40).sfit)
        }
        
        dislikeLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_05_400().slineHeight)
        }
        
        let button = UIButton()
        button.addTarget(self, action: #selector(dislike), for: .touchUpInside)
        stackView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        return stackView
    }()
    
    private lazy var dislikeImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "ws_ai_rec_dislike")?.scaled(toWidth: 24.sfit)
        return imageView
    }()
    
    private lazy var dislikeBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_gray_1
        view.cornerRadius = 40.sfit / 2.0
        view.addSubview(dislikeImageView)
        dislikeImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
        }
        return view
    }()
    
    private lazy var dislikeLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        label.text = "不感兴趣"
        label.textAlignment = .center
        return label
    }()
    
    private lazy var collectView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical            // 纵向排列
        stackView.spacing = SpacingMacro.spacing_xxs                // 子视图之间的间距为 4
        stackView.distribution = .equalSpacing // 可选：不强制拉伸
        stackView.alignment = .center
        
        // 添加子视图
        stackView.addArrangedSubview(collectBgView)
        stackView.addArrangedSubview(collectLabel)
        collectBgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40, height: 40).sfit)
        }
        
        collectLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_05_400().slineHeight)
        }
        
        let button = UIButton()
        button.addTarget(self, action: #selector(collect), for: .touchUpInside)
        stackView.addSubview(button)
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        return stackView
    }()
    
    private lazy var collectImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.save_line).scaled(toWidth: 24.sfit)?.si.imageWithTintColor(color: .color_text_icon_black_3)
        return imageView
    }()

    private lazy var collectBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_gray_1
        view.cornerRadius = 40.sfit / 2.0
        view.addSubview(collectImageView)
        collectImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
        }
        return view
    }()
    
    private lazy var collectLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        label.text = "收藏"
        return label
    }()
    
    private lazy var gradientLayer = CAGradientLayer().then { (layer) in
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 0, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: 324.sfit, height: 324.sfit)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
        bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        backgroundColor = .clear
        contentView.layer.addSublayer(self.gradientLayer)
        contentView.cornerRadius = .radius_s

        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        contentView.addSubviews([bgImageView,
                     bookImageView,
                     titleView,
                     rankLabel,
                     authorLabel,
                     positionTopImageView,
                     positionView,
                     iconImageView,
                     titleImageView,
                     desLabel,
                     dislikeView,
                     collectView])
        
        bgImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(self.snp.width)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.top.equalTo(24.sfit)
            make.centerX.equalToSuperview()
            make.width.equalTo(120.sfit)
            make.height.equalTo(SIImageType.book.getHeight(120.sfit))
        }
        
        titleView.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.centerX.equalToSuperview()
            make.left.greaterThanOrEqualTo(SpacingMacro.spacing_m)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
            make.height.equalTo(UIFont.font_title_serif_02_600().slineHeight)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.left.greaterThanOrEqualTo(SpacingMacro.spacing_m)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
            make.centerX.equalToSuperview()
        }
        
        rankLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.left.greaterThanOrEqualTo(SpacingMacro.spacing_m)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
            make.centerX.equalToSuperview()
        }
        
        positionTopImageView.snp.makeConstraints { make in
            make.top.equalTo(rankLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 16, height: 8).sfit)
        }
        
        positionView.snp.makeConstraints { make in
            make.top.equalTo(positionTopImageView.snp.bottom)
            make.height.equalTo(28.sfit)
            make.left.greaterThanOrEqualTo(SpacingMacro.spacing_m)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
            make.centerX.equalToSuperview()
        }
        
        positionView.addSubviews([positionLeftImageView,
                                  positionLabel,
                                  positionRightArrowImageView,
                                  positionRightImageView,
                                  positionButton])
        
        
        positionLeftImageView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 12.5, height: 12.5).sfit)
        }
        
        positionLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
        }
        
        positionRightArrowImageView.snp.makeConstraints { make in
            make.left.equalTo(positionLabel.snp.right).offset(10.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.centerY.equalToSuperview()
        }
        
        positionRightImageView.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
            make.size.equalTo(CGSize(width: 12.5, height: 12.5).sfit)
        }
        
        positionButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.centerY.equalTo(titleImageView.snp.centerY)
            make.right.equalTo(titleImageView.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
        
        titleImageView.snp.makeConstraints { make in
            make.top.equalTo(bgImageView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalTo(34.sfit)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(titleImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        dislikeView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.bottom.equalTo(-SpacingMacro.spacing_s - 4.sfit)
        }
        
        collectView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.left.equalTo(dislikeView.snp.right)
            make.width.equalTo(dislikeView.snp.width)
            make.bottom.equalTo(-SpacingMacro.spacing_s - 4.sfit)
        }
    }
    
    private func bind() {
        SIWindowShoppingManager.instance.collectRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self, let value = value else { return }
            if self.model?.spuCode == value.spuCode && self.stationCode == value.staionCode {
                self.model?.collected = value.collect
                self.updateCollect(collect: value.collect)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    /// 收藏
    @objc private func collect() {
        guard let model = model else { return }
        model.collected.toggle()
        updateCollect(collect: model.collected)
        self.delegate?.collect(model.spuCode, model.collected)
    }
    
    /// 不喜欢 文案会更改 取消不感兴趣
    @objc private func dislike() {
        // 不感兴趣 传spuCode + cancel=false
        // 取消不感兴趣 传spuCode+cancel=true
        // uninterested true 取消不感兴趣 false 不感兴趣
        guard let model = model else { return }
        model.uninterested.toggle()
        updateUninterested(uninterested: model.uninterested)
        self.delegate?.dislike(model.spuCode, model.uninterested ? false : true)
    }
    
    /// 落位信息
    @objc private func positionAction() {
        guard let model = model else { return }
        self.delegate?.position(model.spuCode)
    }
    
    private func updateBackgoundColors(color: UIColor) {
        self.gradientLayer.colors = [color.cgColor, color.cgColor]
        self.setNeedsLayout()
    }
    
    private func updateCollect(collect: Bool) {
        let collectImage = collect ? UIImage.kitIcon(.save_filled).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_background_brand_tertiary_6) : UIImage.init(named: "ws_ai_rec_save_line")
        self.collectImageView.image = collectImage?.scaled(toWidth: 24.sfit)
        self.collectLabel.text = collect ? "已收藏" : "收藏"
    }
    
    private func updateUninterested(uninterested: Bool) {
        dislikeLabel.text = uninterested ? "取消不感兴趣" : "不感兴趣"
        let disLikeImage = uninterested ? UIImage.init(named: "ws_ai_rec_dislike_filled") : UIImage.init(named: "ws_ai_rec_dislike")
        dislikeImageView.image = disLikeImage?.scaled(toWidth: 24.sfit)
    }
    
    func reloadData() {
        guard let model = model else { return }
        
        // 书封
        bookImageView.si.loadImagePath(path: model.appImageUrl.resizeImage(120.sfit, 60, 1.5), type: model.spuType == 3 ? .cultural : .book)
        if QData.isFindNewProdctDetailbackColor(url: model.appImageUrl.resizeImage(120.sfit, 60, 1.5)) {
            updateBackgoundColors(color: UIColor.adapterColor(QData.fetchNewProdctDetailbackColor(url: model.appImageUrl)))
        } else {
            if let url = URL(string: model.appImageUrl.resizeImage(120.sfit, 60, 1.5)) {
                KingfisherManager.shared.retrieveImage(with: url) { [weak self] result in
                    guard let self = self else { return }
                    switch result {
                    case let .success(imageResult):
                        let color = QTools.newBookDetailGetTintColor(image: imageResult.image)
                        QData.insertNewProdctDetailbackColor(url: model.appImageUrl, adapterColor: color)
                        self.updateBackgoundColors(color: .adapterColor(color))
                    default:
                        break
                    }
                }
            } else {
                updateBackgoundColors(color: .adapterColor("#FAFAFA"))
            }
        }
        
        titleLabel.text = model.title
   
        // 榜单 作者
        if let labelType = model.label.labelType, !model.label.label.isEmpty {
            rankLabel.isHidden = false
            rankLabel.textColor = labelType == .RANK ? .color_text_icon_brand_secondary : .color_text_icon_black_1
            rankLabel.text = model.label.label
        } else {
            rankLabel.isHidden = true
        }
        
        authorLabel.isHidden = model.author.isEmpty
        authorLabel.text = model.author
        
        rankLabel.snp.remakeConstraints { make in
            if model.author.isEmpty {
                make.top.equalTo(titleView.snp.bottom).offset(SpacingMacro.spacing_xxs)
            } else {
                make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            }
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.left.greaterThanOrEqualTo(SpacingMacro.spacing_m)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
            make.centerX.equalToSuperview()
        }
        
        // 落位信息
        positionTopImageView.snp.remakeConstraints { make in
            if rankLabel.isHidden && authorLabel.isHidden {
                make.top.equalTo(titleView.snp.bottom)
            } else if rankLabel.isHidden && !authorLabel.isHidden {
                make.top.equalTo(authorLabel.snp.bottom)
            } else {
                make.top.equalTo(rankLabel.snp.bottom)
            }
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 16, height: 8).sfit)
        }
        
        positionLabel.text = "店内位置：\(model.storeLocation)"
        positionView.isHidden = model.storeLocation.isEmpty
        positionTopImageView.isHidden = model.storeLocation.isEmpty
        
        // 商品介绍
        desLabel.text = model.productIntro
        if model.productIntro.isEmpty {
            desLabel.isHidden = true
            iconImageView.isHidden = true
            titleImageView.isHidden = true
        } else {
            desLabel.isHidden = false
            iconImageView.isHidden = model.productIntroType == .NORMAL
            titleImageView.isHidden = model.productIntroType == .NORMAL
            desLabel.snp.remakeConstraints { make in
                make.left.equalTo(SpacingMacro.spacing_m)
                make.right.equalTo(-SpacingMacro.spacing_m)
                if model.productIntroType == .AI {
                    make.top.equalTo(titleImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalTo(bgImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
                }
            }
            desLabel.numberOfLines = model.productIntroType == .NORMAL ? 5 : 4
        }
        
        // uninterested true 取消不感兴趣 false 不感兴趣
        dislikeLabel.text = model.uninterested ? "取消不感兴趣" : "不感兴趣"
        let disLikeImage = model.uninterested ? UIImage.init(named: "ws_ai_rec_dislike_filled") : UIImage.init(named: "ws_ai_rec_dislike")
        dislikeImageView.image = disLikeImage?.scaled(toWidth: 24.sfit)
        updateCollect(collect: self.model?.collected ?? false)
    }
    
    class func size() ->CGSize {
        return CGSize(width: 324.sfit, height: 519.sfit)
    }
}
