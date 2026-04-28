//
//  SIWSGoodsInfoIntroduceCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/16.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

protocol SIWSGoodsInfoIntroduceCellDelegate: BaseCellDelegate {
    
    /// 跳转到AI
    func goToAI()
    
    /// 展开
    /// - Parameter open: 是否展开
    func open(_ open: Bool)
}

class SIWSGoodsInfoIntroduceCell: BaseCell {
    
    weak var baseDelegate: SIWSGoodsInfoIntroduceCellDelegate? {
        delegate as? SIWSGoodsInfoIntroduceCellDelegate
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoIntroModel else { return }
            aiIconImageView.isHidden = !model.aiChatEnable
            aiMoreImageView.isHidden = !model.aiChatEnable
            aiMoreArrowImageView.isHidden = !model.aiChatEnable
            updataData(model.productIntroTitleArray, model.productIntroContentArray)
        }
    }
    
    var didSelectedOpenBlock: ((Bool) -> Void)?
    
//    /// 内容显示最大高度
//    private let dataMaxHeight: CGFloat = 240.sfit
    
    /// 整体高度
    private let maxHeight: CGFloat = 142.sfit + 32.sfit + SpacingMacro.spacing_xs * 2 + 20.sfit
    
    /// 内容显示的高度
    private var allHeight: CGFloat = 0.0
    
    /// 是否为展开状态
    var isOpen: Bool = false {
        didSet {
            bottomTitleLabel.text = isOpen ? "收起内容" : "展开更多"
            let openImage = UIImage.kitIcon(.chevron_down).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_down).withTintColor(.color_text_icon_black_3)
            let foldImage = UIImage.kitIcon(.chevron_up).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_up).withTintColor(.color_text_icon_black_3)
            chevronRightImageView.image = isOpen ? foldImage : openImage
            updataDataHeight()
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var topView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_2
        return view
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_2
        label.text = "商品介绍"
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
        imageView.image = UIImage.init(named: "wx_ai_more")
        imageView.image = UIImage.kitIcon(.chevron_right).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_3)
        return imageView
    }()
    
    private lazy var dataView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical       // 垂直排列
        stackView.spacing = SpacingMacro.spacing_m           // 设置视图之间的间距为 spacing_m
        stackView.alignment = .fill      // 填充子视图
        stackView.distribution = .fill  // 子视图占满 StackView 的空间
        stackView.translatesAutoresizingMaskIntoConstraints = false
        return stackView
    }()
        
    private lazy var bottomView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var gradientLayerView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var bottomTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_3
        label.text = "展开更多"
        return label
    }()
    
    private lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_black_3)
        return view
    }()
    
    override func layoutSubviews() {
        super.layoutSubviews()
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
        
        containerView.addSubviews([topView,
                                   lineView,
                                   dataView,
                                   gradientLayerView,
                                   bottomView])
        
        topView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(32.sfit)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(CGFloat.onePixel)
            make.top.equalTo(topView.snp.bottom)
        }
        
        gradientLayerView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(52.sfit)
            make.bottom.equalToSuperview()
        }
        
        let layer = CAGradientLayer()
        layer.colors = [
        UIColor(red: 1, green: 1, blue: 1, alpha: 0).cgColor,
        UIColor(red: 1, green: 1, blue: 1, alpha: 1).cgColor
        ]
        layer.locations = [0, 0.3]
        layer.startPoint = CGPoint(x: 0.5, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s * 2.0, height: 52.sfit)
        gradientLayerView.layer.addSublayer(layer)
        
        dataView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        
        bottomView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
//            make.top.equalTo(dataView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
            make.height.equalTo(20.sfit)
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
        
        bottomView.addSubviews([bottomTitleLabel,
                                chevronRightImageView])
        
        bottomTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        chevronRightImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.left.equalTo(bottomTitleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview()
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.centerY.equalToSuperview()
        }
        
        aiMoreImageView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.baseDelegate?.goToAI()
        }).disposed(by: rx.disposeBag)
    }
    
    override func bind() {
        super.bind()
        bottomView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.baseDelegate?.open(!isOpen)
        }).disposed(by: rx.disposeBag)
    }
    
    private func updataData(_ titleArray: [String], _ array: [String]) {
        for subview in dataView.arrangedSubviews {
            // 从 StackView 中移除子视图
            dataView.removeArrangedSubview(subview)
            // 可选：如果你希望子视图从父视图中完全移除，调用 removeFromSuperview
            subview.removeFromSuperview()
        }
        var height = 0.0
        array.enumerated().forEach { (index, value)  in
            let view = SIWSGoodsInfoIntroduceItemView()
            view.titleLabel.text = titleArray[index]
            view.desLabel.text = value
            height = height + SIWSGoodsInfoIntroduceItemView.getHeight(value)
            view.setContentHuggingPriority(.defaultHigh, for: .vertical)
            dataView.addArrangedSubview(view)
        }
        allHeight = height
    }
    
    private func updataDataHeight() {
        if allHeight > maxHeight {
            gradientLayerView.isHidden = isOpen
            bottomView.isHidden = false
            dataView.snp.remakeConstraints { make in
                make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_m)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                if isOpen {
                   make.bottom.equalTo(-SpacingMacro.spacing_xs - 20.sfit - SpacingMacro.spacing_xxs)
                }
            }
            containerView.snp.remakeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                                left: SpacingMacro.spacing_s,
                                                bottom: 0,
                                                right: SpacingMacro.spacing_s))
                if !isOpen {
                    make.height.equalTo(maxHeight)
                }
            }
        } else {
            gradientLayerView.isHidden = true
            bottomView.isHidden = true
            dataView.snp.remakeConstraints { make in
                make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_m)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.bottom.equalTo(-SpacingMacro.spacing_xs)
            }
            containerView.snp.remakeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                                left: SpacingMacro.spacing_s,
                                                bottom: 0,
                                                right: SpacingMacro.spacing_s))
            }
        }
    }
//    private func getDataHeight() -> CGFloat {
//        let width = QWidthScreen - SpacingMacro.spacing_s * 4.0
//        guard let attrStr = dataLabel.attributedText else { return 0.0 }
//        let contentHegiht = attrStr.boundingRect(with: CGSize(width: width, height: CGFloat(MAXFLOAT)), options: [.usesLineFragmentOrigin, .usesFontLeading], context: nil).height
//        return contentHegiht
//    }
}

class SIWSGoodsInfoIntroduceItemView: UIView {
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_black_2
        label.text = "内容简介"
        label.setContentHuggingPriority(.defaultHigh, for: .vertical)
        return label
    }()
    
    fileprivate lazy var desLabel: UILabel = {
        let label = UILabel()
        label.font = .font_body_02_400()
        label.numberOfLines = 0
        label.textColor = .color_text_icon_black_3
        label.setContentHuggingPriority(.defaultHigh, for: .vertical)
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([titleLabel,
                     desLabel])
        
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_03_500().slineHeight)
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.right.equalToSuperview()
        }
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalToSuperview()
            make.right.equalToSuperview()
            make.bottom.equalToSuperview()
        }
    }
    
    class func getDataHeight(_ text: String) -> CGFloat {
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
    
    class func getHeight(_ text: String) -> CGFloat {
        return getDataHeight(text) + SpacingMacro.spacing_m + UIFont.font_label_03_500().slineHeight
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
