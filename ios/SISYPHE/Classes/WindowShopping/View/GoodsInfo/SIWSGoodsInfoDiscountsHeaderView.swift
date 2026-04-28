//
//  SIWSGoodsInfoDiscountsHeaderView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/11.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import JXSegmentedView
import let SiSYPHEBase.QWidthScreen
import UIKit

protocol SIWSGoodsInfoDiscountsHeaderViewDelegate: AnyObject {
    
    func selectedItem(_ type: SIWSStronglyGoodsInfoDiscountsType)
}

class SIWSGoodsInfoDiscountsHeaderView: UITableViewHeaderFooterView {
    
    public weak var delegate: SIWSGoodsInfoDiscountsHeaderViewDelegate?
    
    /// 当前选中的优惠类型
    var selectDiscountsType: SIWSStronglyGoodsInfoDiscountsType = .activity {
        didSet {
            let maskPath = UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s * 2, height: Self.height()),
                byRoundingCorners: [.topLeft, .topRight],
                cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))
            let shape = CAShapeLayer()
            shape.path = maskPath.cgPath
            containerView.layer.mask = shape
            segmentedView.isHidden = !SiSYPHEAuth.isSignIn
            if oldValue == selectDiscountsType {
                return
            }
            segmentedView.defaultSelectedIndex = selectDiscountsType == .activity ? 0 : 1
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var topTitles: SITextBlockSegmentedDataSource = {  //顶部标题栏数据源
        let titleArray = ["商品活动", "优惠券"]
        let title = SISegmentTool.generateTextBlockDarkDataSource(titleArray: titleArray)
        title.backgroundNormalColor = UIColor.color_background_gray_1
        return title
    }()
    
    private lazy var segmentedView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .clear
        view.contentEdgeInsetLeft = SpacingMacro.spacing_s
        view.contentEdgeInsetRight = SpacingMacro.spacing_s
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_2
        label.text = "优惠"
        return label
    }()
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        
        contentView.addSubview(containerView)
        
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubviews([titleLabel,
                                   segmentedView])
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
        
        segmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(28.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func height() -> CGFloat {
        if !SiSYPHEAuth.isSignIn {
            return SpacingMacro.spacing_s * 3.0 + UIFont.font_title_04_500().slineHeight
        }
        return 28.sfit + SpacingMacro.spacing_s * 4.0 + UIFont.font_title_04_500().slineHeight
    }
}

extension SIWSGoodsInfoDiscountsHeaderView: JXSegmentedViewDelegate {
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        self.delegate?.selectedItem(index == 0 ? .activity : .coupon)
    }
    
}
