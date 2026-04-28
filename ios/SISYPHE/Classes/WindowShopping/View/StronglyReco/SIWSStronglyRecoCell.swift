//
//  SIWSStronglyRecoCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class SIWSStronglyRecoCell: BaseCell {
    
    override var model: Any? {
        didSet {
            guard let model = model as? (SIWSGoodsListModel, String) else { return }
            topView.model = model
            setUpActivityView(model.0.marketingActivityList)
            layoutIfNeeded()
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var topView: SIWSBaseListView = {
        let view = SIWSBaseListView()
        view.delegate = self
        return view
    }()
    
    private lazy var activityView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var activityTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_2
        label.text = "商品活动"
        return label
    }()
    
    private lazy var activityMoreView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .horizontal
        stackView.spacing = SpacingMacro.spacing_xxs
        stackView.alignment = .center
        stackView.distribution = .fill // 或者根据你的需求设置

        let leftView = UILabel()
        leftView.text = "更多活动"
        leftView.font = .font_label_05_400()
        leftView.textColor = .color_text_icon_black_3
        
        let rightView = UIImageView()
        rightView.image = UIImage.kitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.withTintColor(.color_text_icon_black_4) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_4)

        stackView.addArrangedSubview(leftView)
        stackView.addArrangedSubview(rightView)
        return stackView
    }()
    
    private var activityItmeArray: [UIView] = []
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        containerView.cornerRadius = .radius_m
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubviews([topView,
                                   activityView])
        
        topView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(SpacingMacro.spacing_s)
        }
       
        activityView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        
        activityView.addSubviews([activityTitleLabel,
                                  activityMoreView])
        
        activityTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview()
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
        }
        
        activityMoreView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalTo(activityTitleLabel)
        }
    }
    
    @objc private func activityMoreAction() {
        
    }
    
    private func setUpActivityView(_ data: [String]) {
        activityItmeArray.forEach { view in
            view.removeFromSuperview()
        }
        activityItmeArray.removeAll()
        if data.count == 0 || !SiSYPHEAuth.isSignIn {
            activityView.snp.removeConstraints()
            activityView.isHidden = true
            topView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_s)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.bottom.right.equalTo(-SpacingMacro.spacing_s)
            }
            return
        } else {
            activityView.isHidden = false
            topView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_s)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
            }
            activityView.snp.remakeConstraints { make in
                make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.bottom.equalTo(-SpacingMacro.spacing_s)
            }
        }
        var lastView: UIView?
        data.enumerated().forEach { (index, value) in
            let view = SIWSStronglyRecoActivityItemView()
            view.titleLabel.text = value
            activityView.addSubview(view)
            view.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                if let lastView = lastView {
                    make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalTo(activityTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                }
                if index == data.count - 1 {
                    make.bottom.equalToSuperview()
                }
            }
            lastView = view
            activityItmeArray.append(view)
        }
    }
}

class SIWSStronglyRecoActivityItemView: UIView {
    
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_activity_bg")
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_05_500()
        label.textColor = .color_text_icon_black_2
        label.text = "名称名称名称名称名称名称"
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 8.sfit
        layer.borderColor = UIColor.color_background_brand_tertiary_2.cgColor
        layer.borderWidth = 1
        backgroundColor = .white
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.right.bottom.equalToSuperview()
        }
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_05_500().slineHeight)
            make.left.top.equalTo(SpacingMacro.spacing_s)
            make.right.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension SIWSStronglyRecoCell: SIWSBaseListViewDelegate {
    func goodsCollection(_ model: SIWSGoodsListModel, _ stationCode: String) {
        self.delegate?.action?(model: model)
    }
}
