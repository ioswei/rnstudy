//
//  LifeLibraryRankHeaderView.swift
//  SISYPHE
//
//  Created by Link on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


class LifeLibraryRankHeaderView: UIView {

    var model:LifeLibraryRankTopModel = LifeLibraryRankTopModel() {
        didSet {
            let shadow = NSShadow()
            shadow.shadowColor = UIColor.adapterColor("#683F14",1.0)
            shadow.shadowOffset = CGSize(width: 0, height: 2)
            shadow.shadowBlurRadius = 4
            let attr = NSMutableAttributedString(string: "\(model.name)\nTOP \(model.top)")
            attr.addAttribute(.font, value: UIFont.sBold(22), range: NSRange(location: 0, length: model.name.count))
            attr.addAttribute(.font, value:UIFont.sBold(18), range: NSRange(location: model.name.count, length: attr.length - model.name.count))
            attr.addAttribute(.shadow, value: shadow, range: NSRange(location: 0, length: attr.length))
            attr.addAttribute(.kern, value: 2.5.fit, range:NSRange(location: 0, length: attr.length))
            self.titleLabel.attributedText = attr
            
            let attrSub = NSMutableAttributedString(string: model.description)
            attrSub.addAttribute(.kern, value: 2.fit, range: NSMakeRange(0, attrSub.length))
            self.subLabel.attributedText = attrSub
        }
    }
    
    var filterBlock:FunctionParam?
    
    var categroyBlock: ((Int) -> Void)?
    
    static let bgImageViewHeight:CGFloat = NavBarHeight + 112 - 56 + 56.fit
    
    static let filterHeight:CGFloat = 40
        
    var allFilterHeight:CGFloat = 40
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(bgImageView)
        addSubview(leftImageView)
        addSubview(rightImageView)
        addSubview(titleLabel)
//        addSubview(subTitleImageView)
        addSubview(subLabel)
        
        bgImageView.snp.makeConstraints { make in
            make.left.top.equalTo(self)
            make.right.equalTo(4.fit)
            make.height.equalTo(NewTotalRankDetailTopView.bgImageViewHeight)
        }
        
//        titleImageView.snp.makeConstraints { make in
//            make.centerX.equalToSuperview()
//            make.size.equalTo(CGSize(width: 224, height: 29).fit)
//            make.top.equalTo(NavBarHeight+5)
//        }
//
//        subTitleImageView.snp.makeConstraints { make in
//            make.centerX.equalToSuperview()
//            make.size.equalTo(CGSize(width: 75, height: 22).fit)
//            make.top.equalTo(titleImageView.snp.top).offset(34.fit)
//        }
//
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(NavBarHeight-8)
        }
        
        leftImageView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight+14)
            make.left.equalTo(40.fit)
            make.size.equalTo(CGSize(width: 23, height: 38).fit)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.top.equalTo(leftImageView)
            make.right.equalTo(-40.fit)
            make.size.equalTo(CGSize(width: 23, height: 38).fit)
        }
        
        subLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(15)
        }
        
        addSubview(filterView)
        filterView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(bgImageView.snp.bottom)
            make.height.equalTo(NewTotalRankDetailTopView.filterHeight)
            make.bottom.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var bgImageView: UIImageView = {
        let bgImageView = UIImageView()
        bgImageView.image = R.image.life_rank_background()
        bgImageView.contentMode = .scaleAspectFill
        return bgImageView
    }()
    
    private lazy var leftImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "life_rank_left")
        return imageView
    }()
    
    private lazy var rightImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "life_rank_right")
        return imageView
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.text = ""
        label.font = .sBold(22)
        label.textColor = .adapterColor("#FFFAAE")
        label.textAlignment = .center
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
        return label
    }()
    
    private lazy var subLabel: UILabel = {
        let label = UILabel()
        label.text = "* 排行榜数据根据西西弗全渠道销售数据实时统计"
        label.font = .sMedium(12)
        label.textColor = .white
        label.textAlignment = .center
        label.si.lineHeight(20, .center, kern: 0.4)
        return label
    }()
    
    private lazy var filterView: UIView = {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        
        view.addSubview(timeLabel)
        view.addSubview(filterButton)
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.centerY.equalTo(view)
        }
        
        filterButton.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(timeLabel)
        }
        self.addSubview(view)
        return view
    }()
    
    private lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.text = "时间筛选"
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        return label
    }()

    lazy var filterButton: FilterButton = {
        let filterButton = FilterButton()
        filterButton.setTitle("近24小时", for: .normal)
        filterButton.adjustsImageWhenHighlighted = false
        filterButton.setTitleColor(UIColor.adapterColor("#D7A462"), for: .normal)
        filterButton.setTitleColor(UIColor.adapterColor("#D7A462"), for: .selected)
        filterButton.setImage(R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462")), for: .normal)
        filterButton.setImage(R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462")), for: .selected)
        filterButton.titleLabel?.font = .xRegular(12)
        filterButton.rx.tap.subscribe(onNext: { [weak self] (sender) in
            guard let self = self else { return }
            self.filterBlock?(self.filterButton)
        }).disposed(by: self.rx.disposeBag)
        return filterButton
    }()
}
