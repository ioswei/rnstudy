//
//  SIWSPromotionView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/3.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWSPromotionView: UIView {
    
    /// 本店优惠    array    StoreMarketingActivityResponse
    var model: [SIWSHomeActivityModel]? {
        didSet {
            guard let model = model else { return }
            noDataView.snp.removeConstraints()
            noDataView.isHidden = true
            titleLabel.isHidden = false
            activityMoreView.isHidden = false
            addData(model)
        }
    }
    
    private lazy var noDataView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_03_500()
        label.textColor = .color_text_icon_white_1
        label.text = "本店优惠"
        label.numberOfLines = 1
        return label
    }()
    
    private lazy var activityMoreView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .horizontal
        stackView.spacing = SpacingMacro.spacing_xxs
        stackView.alignment = .center
        stackView.distribution = .fill // 或者根据你的需求设置

        let leftView = UILabel()
        leftView.text = "查看更多"
        leftView.font = .font_label_03_400()
        leftView.textColor = .color_text_icon_white_3
        
        let rightView = UIImageView()
        rightView.image = UIImage.kitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.withTintColor(.color_text_icon_white_3) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_white_3)

        stackView.addArrangedSubview(leftView)
        stackView.addArrangedSubview(rightView)
        return stackView
    }()
    
    private var itemViews: [SIWSPromotionItemView] = []
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        cornerRadius = .radius_m
        addSubview(noDataView)
        noDataView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.height.equalTo(132.sfit)
        }
        addSubviews([titleLabel,
                     activityMoreView])

        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.top.equalTo(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        activityMoreView.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel.snp.centerY)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        titleLabel.isHidden = true
        activityMoreView.isHidden = true
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func addData(_ array: [SIWSHomeActivityModel]) {
        itemViews.forEach { view in
            view.removeFromSuperview()
        }
        itemViews.removeAll()
        if array.count == 0 {
            return
        }
        var lastView: SIWSPromotionItemView?
        let count = min(3, array.count)
        for index in 0 ..< count {
            let view = SIWSPromotionItemView()
            view.stateImageView.image = array[index].marketingCategory.image
            view.titleLabel.text = array[index].activityName
            view.lineView.isHidden = index == count - 1
            addSubview(view)
            view.snp.makeConstraints { make in
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
                if let lastView = lastView {
                    make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalTo(titleLabel.snp.bottom).offset(10.sfit)
                }
                if index == count - 1 {
                    make.bottom.equalToSuperview()
                }
            }
            lastView = view
            itemViews.append(view)
        }
    }
}

class SIWSPromotionItemView: UIView {
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = SILabel()
        label.font = .font_label_03_400()
        label.numberOfLines = 1
        label.textColor = .color_line_white_1
        label.text = "名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称"
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    fileprivate lazy var stateImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "ws_tag1")
        view.contentMode = .scaleAspectFit
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    fileprivate lazy var rightImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_white_3)
        imageView.setContentHuggingPriority(.required, for: .horizontal)
        return imageView
    }()
    
    fileprivate lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_white_3
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([titleLabel,
                     stateImageView,
                     lineView,
                     rightImageView])
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.top.equalToSuperview()
            make.left.equalTo(stateImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(rightImageView.snp.left).offset(-SpacingMacro.spacing_xs)
        }
        stateImageView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalTo(titleLabel.snp.centerY)
            make.height.equalTo(14.sfit)
        }
        rightImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.right.equalToSuperview()
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        lineView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(CGFloat.onePixel)
        }
        // 绿色
//        label.backgroundColor = .adapterColor("#008A07")
//        label.textColor = .color_text_icon_white_1
        // 橙色
//        label.backgroundColor = .adapterColor("#D7A462")
//        label.textColor = .color_text_icon_black_4
        
        // 红色
//        label.backgroundColor = .adapterColor("#D90000")
//        label.textColor = .color_text_icon_white_1
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension CGFloat {
    static var onePixel: CGFloat {
        return 1.0 / UIScreen.main.scale
    }
}
