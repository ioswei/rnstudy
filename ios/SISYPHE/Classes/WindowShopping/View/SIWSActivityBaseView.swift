//
//  SIWSActivityBaseView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/22.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen
import UIKit
import CoreText

protocol SIWSActivityBaseViewDelegate: NSObject {
    
    /// 查看范围
    /// - Parameter model: 活动信息
    func viewRange(_ model: SIWSGoodsInfoDiscountsModel)
}

class SIWSActivityBaseView: UIView {
    
    weak var delegate: SIWSActivityBaseViewDelegate?
    
    var contentWidth: CGFloat = QWidthScreen - SpacingMacro.spacing_m - SpacingMacro.spacing_s * 2 - 72.sfit - SpacingMacro.spacing_m - SpacingMacro.spacing_s
    
    /// 是否显示商品范围
    var showRangeButton: Bool = true {
        didSet {
            if oldValue == showRangeButton {
                return
            }
            updateLeftView()
            rangeButton.isHidden = !showRangeButton
        }
    }
    
    var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
            let attributedString = tagLabel.configure(tagText: model.activityCategoryName, mainText: model.activityName)
            updateLeftView()
            if tagLabel.numberOfLines == 0 {
                // 文创打标富文本需要重新结算行数
                let label = UILabel()
                label.frame = CGRect(x: 0, y: 0, width: contentWidth, height: CGFloat(MAXFLOAT))
                label.attributedText = attributedString
                label.lineBreakMode = .byTruncatingTail
                label.numberOfLines = 0
                label.sizeToFit()
                
                let lines = ceil(label.height) > ceil(UIFont.font_title_04_500().slineHeight) ? 2 : 1
                if lines == 1 {
                    tagLabel.snp.remakeConstraints { make in
                        make.top.equalToSuperview().offset(15.sfit)
                        make.left.equalToSuperview()
                        make.right.lessThanOrEqualToSuperview()
                    }
                    
                    timeLabel.snp.remakeConstraints { make in
                        make.top.equalTo(tagLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                        make.left.equalToSuperview()
                        make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                        make.bottom.equalToSuperview().offset(-15.sfit)
                    }
                } else {
                    tagLabel.snp.remakeConstraints { make in
                        make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
                        make.left.equalToSuperview()
                        make.right.lessThanOrEqualToSuperview()
                    }
                    
                    timeLabel.snp.remakeConstraints { make in
                        make.top.equalTo(tagLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                        make.left.equalToSuperview()
                        make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                        make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs)
                    }
                }
            } else {
                tagLabel.snp.remakeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.equalToSuperview()
                    make.right.lessThanOrEqualToSuperview()
                }
                timeLabel.snp.remakeConstraints { make in
                    make.top.equalTo(tagLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                    make.left.equalToSuperview()
                    make.height.equalTo(UIFont.font_label_03_400().slineHeight)
                    make.bottom.equalToSuperview()
                }
            }
            timeLabel.text = "\(model.endDate)结束"
        }
    }
    
    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_activity_bg")
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    private lazy var leftDataView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    lazy var tagLabel: SIWSGoodsInfoActivityTagLabelView = {
        let tagLabel = SIWSGoodsInfoActivityTagLabelView()
        return tagLabel
    }()
    
    lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "2025.04.20 结束"
        return label
    }()
    
    lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
        return view
    }()
    
    lazy var rangeButton: SITextButton = {
        let button = SITextButton(size: .S)
        button.setTitle("商品范围", .normal)
        button.setBackgroundColor(.color_background_brand_tertiary_1, .selected)
        button.setBackgroundColor(.color_background_brand_tertiary_1, .highlight)
        button.setBackgroundColor(.color_background_brand_tertiary_1, .normal)
        button.setColor(.color_text_icon_brand_tertiary, .normal)
        button.setColor(.color_text_icon_brand_tertiary, .highlight)
        button.setColor(.color_text_icon_brand_tertiary, .selected)
        button.addTarget(self, action: #selector(rangeAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        button.cornerRadius = .radius_xs
        return button
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        bgView.cornerRadius = 4.sfit
        bgView.layer.borderColor = UIColor.color_background_brand_tertiary_2.cgColor
        bgView.layer.borderWidth = 1
        
        
        addSubviews([bgView])
        
        bgView.snp.makeConstraints { make in
            make.height.equalTo(72.sfit)
            make.edges.equalToSuperview()
        }
        
        bgView.addSubviews([bgImageView,
                            leftDataView,
                            rangeButton])
        
        leftDataView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-72.sfit - SpacingMacro.spacing_xs - SpacingMacro.spacing_s)
        }
        
        leftDataView.addSubviews([tagLabel,
                                  timeLabel,
                                  chevronRightImageView])
        
        tagLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.right.lessThanOrEqualToSuperview()
        }
        
        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(tagLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalToSuperview()
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.bottom.equalToSuperview()
        }
        
        chevronRightImageView.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel.snp.centerY)
            make.left.equalTo(timeLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
        
        bgImageView.snp.makeConstraints { make in
            //            make.top.equalTo(SpacingMacro.spacing_xs + 30.sfit)
            make.left.right.bottom.equalToSuperview()
        }
        
        rangeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 72.sfit, height: 24.sfit))
        }
    }
    
    private func updateLeftView() {
        if tagLabel.numberOfLines == 2 {
            bgView.snp.remakeConstraints { make in
                make.height.equalTo(72.sfit)
                make.edges.equalToSuperview()
            }
            leftDataView.snp.remakeConstraints { make in
                make.centerY.equalToSuperview()
                make.left.equalTo(SpacingMacro.spacing_m)
                if showRangeButton {
                    make.right.equalTo(-72.sfit - SpacingMacro.spacing_m - SpacingMacro.spacing_s)
                } else {
                    make.right.equalTo(-SpacingMacro.spacing_m)
                }
            }
        } else {
            bgView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
            leftDataView.snp.remakeConstraints { make in
                make.top.bottom.equalToSuperview()
                make.left.equalTo(SpacingMacro.spacing_m)
                if showRangeButton {
                    make.right.equalTo(-72.sfit - SpacingMacro.spacing_m - SpacingMacro.spacing_s)
                } else {
                    make.right.equalTo(-SpacingMacro.spacing_m)
                }
                make.height.greaterThanOrEqualTo(72.sfit)
            }
        }
    }
    
    @objc private func rangeAction() {
        guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
        self.delegate?.viewRange(model)
    }
}

class SIWSGoodsInfoActivityTagLabelView: UIView {
    
    public let label = UILabel()
    
    var numberOfLines: Int = 2 {
        didSet {
            label.numberOfLines = numberOfLines
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupLabel()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        setupLabel()
    }
    
    private func setupLabel() {
        label.numberOfLines = numberOfLines
        addSubview(label)
        label.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    /// 设置内容
    func configure(tagText: String, mainText: String) -> NSAttributedString? {
        let fullText = "\(tagText) \(mainText)"
        let attributedText = NSMutableAttributedString(string: fullText)
        // 正文部分样式
        let mainRange = NSRange(location: tagText.count + 1, length: mainText.count)
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.minimumLineHeight = UIFont.font_title_04_500().slineHeight
        paragraphStyle.maximumLineHeight = UIFont.font_title_04_500().slineHeight
        paragraphStyle.lineHeightMultiple = 0
        
        attributedText.addAttributes([
            .font: UIFont.systemFont(ofSize: 14),
            .foregroundColor: UIColor.black,
            .paragraphStyle: paragraphStyle
        ], range: mainRange)
        
        var tagImageString: NSAttributedString?
        // 给标签部分添加背景、圆角和边框（用 NSAttributedString 的 `.backgroundColor` 不支持圆角）
        // 所以我们用 `UILabel` 来承载这段内容更灵活
        // 下面是自定义标签效果
        if !tagText.isEmpty {
            let tagLabel = PaddingLabel()
            tagLabel.textInsets = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xxs, bottom: 0, right: SpacingMacro.spacing_xxs)
            tagLabel.text = tagText
            tagLabel.font = UIFont.font_label_05_400()
            tagLabel.textColor = UIColor.adapterColor("#D90000")
            tagLabel.layer.borderColor = UIColor.adapterColor("#D90000").cgColor
            tagLabel.layer.borderWidth = 1
            tagLabel.layer.cornerRadius = 2.sfit
            tagLabel.layer.masksToBounds = true
            tagLabel.backgroundColor = .clear
            tagLabel.sizeToFit()
            
            // 把 tagLabel 渲染成图片，作为 NSTextAttachment 插入前面
            UIGraphicsBeginImageContextWithOptions(tagLabel.bounds.size, false, 0)
            guard let context = UIGraphicsGetCurrentContext() else { return nil }
            tagLabel.layer.render(in: context)
            let tagImage = UIGraphicsGetImageFromCurrentImageContext()
            UIGraphicsEndImageContext()
            
            let attachment = NSTextAttachment()
            attachment.image = tagImage
            attachment.bounds = CGRect(x: 0, y: -2, width: tagLabel.bounds.width, height: tagLabel.bounds.height)
            
            tagImageString = NSAttributedString(attachment: attachment)
        }
        
        // 构造最终文本
        let finalText = NSMutableAttributedString()
        if let tagImageString = tagImageString {
            finalText.append(tagImageString)
            finalText.append(NSAttributedString(string: " ")) // 间隔
        }
        finalText.append(NSAttributedString(string: mainText, attributes: [
            .font: UIFont.font_title_04_500(),
            .foregroundColor: UIColor.color_text_icon_black_2,
            .paragraphStyle: paragraphStyle
        ]))
        
        label.attributedText = finalText
        return finalText
    }
}
