//
//  SIWSStronglyGoodsInfoAICell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

protocol SIWSStronglyGoodsInfoAICellDelegate: BaseCellDelegate {
    
    /// AI
    func showAIView()
    
    /// 点赞
    /// - Parameter like: 是否为点赞
    func like(_ type: SIWSGoodsInfoAIRecommendTextReviewType)
}
    
class SIWSStronglyGoodsInfoAICell: BaseCell {
    
    weak var baseDelegate: SIWSStronglyGoodsInfoAICellDelegate? {
        delegate as? SIWSStronglyGoodsInfoAICellDelegate
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoIntroModel else { return }
            dataLabel.text = model.aiRecommendText
            bottomTitleLabel.text = model.aiModelName
            aiIconImageView.isHidden = !model.aiChatEnable
            aiMoreImageView.isHidden = !model.aiChatEnable
            aiMoreArrowImageView.isHidden = !model.aiChatEnable
            switch model.aiRecommendTextReviewType {
            case .DISLIKE:
                thumbsUpButton.isSelected = false
                thumbsDownButton.isSelected = true
            case .LIKE:
                thumbsUpButton.isSelected = true
                thumbsDownButton.isSelected = false
            case .NONE:
                thumbsUpButton.isSelected = false
                thumbsDownButton.isSelected = false
            }
            updateRoundCorners()
            updateGradientLayer()
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var topView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_2
        label.text = "AI助手小西为你解读"
        return label
    }()
    
    private lazy var aiIconImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "ai_cion")
        return imageView
    }()
    
    private lazy var aiMoreImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "wx_ai_more")
        imageView.contentMode = .scaleAspectFit
        return imageView
    }()
    
    private lazy var aiMoreArrowImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.chevron_right).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_3)
        return imageView
    }()
    
    private lazy var dataLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_02_400()
        label.numberOfLines = 0
        label.text = "《活着》是一部关于命运与生命韧性的作品，能让人在苦难中看到生命的顽强。我推荐给你，是因为你喜欢宏大的文明和深刻的人性观察，或许能让你某个瞬间产生共鸣。"
        return label
    }()
    
    private lazy var bottomView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var dataView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var gradientLayer: CAGradientLayer = {
        let layer = CAGradientLayer()
        layer.colors = [
            UIColor(red: 0.828, green: 1, blue: 0.887, alpha: 1).cgColor,
            UIColor(red: 1, green: 0.929, blue: 0.929, alpha: 1).cgColor
        ]
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0.25, y: 0.5)
        layer.endPoint = CGPoint(x: 0.75, y: 0.5)
        return layer
    }()
    
    private lazy var thumbsUpButton: UIButton = {
        let button = UIButton()
        button.setImage(UIImage.kitIcon(.thumbs_up_line).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_black_3), for: .normal)
        button.setImage(UIImage.kitIcon(.thumbs_up_filled).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_brand_primary), for: .selected)
        button.addTarget(self, action: #selector(thumbsUpAction), for: .touchUpInside)
        button.si.setEnlargeEdge(top: Float(10.sfit), bottom: Float(10.sfit), left: 0, right: Float(24.sfit))
        return button
    }()
    
    private lazy var thumbsUpLabel: UILabel = {
        let label = UILabel()
        label.text = "点赞"
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        return label
    }()
    
    private lazy var thumbsDownButton: UIButton = {
        let button = UIButton()
        button.setImage(UIImage.init(named: "ws_thumbs_down_line")?.withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_black_3), for: .normal)
        button.setImage(UIImage.init(named: "ws_thumbs_down_filled")?.withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_brand_primary), for: .selected)
        button.addTarget(self, action: #selector(thumbsDownAction), for: .touchUpInside)
        button.si.setEnlargeEdge(top: Float(10.sfit), bottom: Float(10.sfit), left: 0, right: Float(44.sfit))
        return button
    }()
    
    private lazy var thumbsDownLabel: UILabel = {
        let label = UILabel()
        label.text = "回答不准"
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        return label
    }()
    
    private lazy var bottomTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = ""
        return label
    }()
    
    override func bind() {
        super.bind()
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.cornerRadius = .radius_m
        contentView.addSubview(containerView)
        
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.layer.addSublayer(gradientLayer)
        
        containerView.addSubviews([topView,
                                   dataView,
                                   dataLabel,
                                   bottomView])
        
        topView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(32.sfit)
        }
        
        dataView.snp.makeConstraints { make in
            make.left.equalTo(1)
            make.right.equalTo(-1)
            make.bottom.equalTo(-1)
            make.top.equalTo(topView.snp.bottom)
        }
        
        dataLabel.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(dataLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
            make.height.equalTo(14.sfit)
        }
        
        topView.addSubviews([titleLabel,
                             aiIconImageView,
                             aiMoreImageView,
                             aiMoreArrowImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        aiMoreArrowImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
        }
        
        aiMoreImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(aiMoreArrowImageView.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.height.equalTo(18.sfit)
        }
        
        aiIconImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(aiMoreImageView.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 14, height: 14).sfit)
        }
        
        bottomView.addSubviews([thumbsUpButton,
                                thumbsDownButton,
                                thumbsUpLabel,
                                bottomTitleLabel,
                                thumbsDownLabel])
        
        thumbsUpButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.bottom.equalToSuperview()
            make.width.equalTo(14.sfit)
        }
        
        thumbsUpLabel.snp.makeConstraints { make in
            make.centerY.equalTo(thumbsUpButton.snp.centerY)
            make.left.equalTo(thumbsUpButton.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        
        thumbsDownButton.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(thumbsUpLabel.snp.right).offset(SpacingMacro.spacing_m)
            make.width.equalTo(14.sfit)
        }
        
        thumbsDownLabel.snp.makeConstraints { make in
            make.centerY.equalTo(thumbsDownButton.snp.centerY)
            make.left.equalTo(thumbsDownButton.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        
        bottomTitleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        aiMoreImageView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.baseDelegate?.showAIView()
        }).disposed(by: rx.disposeBag)
    }
    
    private func updateRoundCorners() {
        guard let model = model as? SIWSGoodsInfoIntroModel else { return }
        let maskPath = UIBezierPath(
            roundedRect: CGRectMake(0, 0, QWidthScreen - SpacingMacro.spacing_s * 2.0 - 2, getDataHeight(model.aiRecommendText) + 14.sfit + SpacingMacro.spacing_xs * 3.0),
            byRoundingCorners: [.bottomLeft, .bottomRight],
            cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))

        let shape = CAShapeLayer()
        shape.path = maskPath.cgPath
        dataView.layer.mask = shape
    }
    
    private func updateGradientLayer() {
        let width = QWidthScreen - SpacingMacro.spacing_s * 2.0
        gradientLayer.frame = CGRect(x: 0, y: 0, width: width, height: calculateContainerViewHeight())
    }
    
    private func calculateContainerViewHeight() -> CGFloat {
        var height = 14.sfit + 32.sfit + SpacingMacro.spacing_xs * 3.0
        guard let model = model as? SIWSGoodsInfoIntroModel else { return height }
        height = height + getDataHeight(model.aiRecommendText)
        return height
    }
    
    private func getDataHeight(_ text: String) -> CGFloat {
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.minimumLineHeight = UIFont.font_body_02_400().slineHeight
        paragraphStyle.maximumLineHeight = UIFont.font_body_02_400().slineHeight
        paragraphStyle.lineHeightMultiple = 0  // 确保一致性
        let font = UIFont.font_body_02_400()
        // 创建带有段落样式和字体的富文本
        let attributes: [NSAttributedString.Key: Any] = [
            .font: font,
            .paragraphStyle: paragraphStyle
        ]
        let attrStr = NSMutableAttributedString(string: text, attributes: attributes)
        let width = QWidthScreen - SpacingMacro.spacing_s * 4.0
        let contentHegiht = attrStr.boundingRect(with: CGSize(width: width, height: CGFloat(MAXFLOAT)), options: [.usesLineFragmentOrigin, .usesFontLeading], context: nil).height
        return contentHegiht
    }
    
    @objc private func thumbsUpAction() {
        guard let model = model as? SIWSGoodsInfoIntroModel else { return }
        switch model.aiRecommendTextReviewType {
        case .DISLIKE:
            self.baseDelegate?.like(.LIKE)
        case .LIKE:
            self.baseDelegate?.like(.NONE)
        case .NONE:
            self.baseDelegate?.like(.LIKE)
        }
    }
    
    @objc private func thumbsDownAction() {
        guard let model = model as? SIWSGoodsInfoIntroModel else { return }
        switch model.aiRecommendTextReviewType {
        case .DISLIKE:
            self.baseDelegate?.like(.NONE)
        case .LIKE:
            self.baseDelegate?.like(.DISLIKE)
        case .NONE:
            self.baseDelegate?.like(.DISLIKE)
        }
    }
    
}
