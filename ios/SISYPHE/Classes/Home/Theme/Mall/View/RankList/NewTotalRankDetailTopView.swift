//
//  NewTotalRankDetailTopView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class NewTotalRankDetailTopView: UIView {
    
    var model:(topModel: NewTotalRankDetailTopModel, selCode: String) = (NewTotalRankDetailTopModel(),""){
        didSet {
            let topModel = model.topModel
            if topModel.name.count > 5 {
                let shadow = NSShadow()
                shadow.shadowColor = UIColor.adapterColor("#000000",0.64)
                shadow.shadowOffset = CGSize(width: 0, height: 2)
                shadow.shadowBlurRadius = 4
                let attr = NSMutableAttributedString(string: "\(topModel.name)\nTOP \(topModel.top)")
                attr.addAttribute(.font, value: UIFont.sBold(22), range: NSRange(location: 0, length: topModel.name.count))
                attr.addAttribute(.font, value:UIFont.sBold(18), range: NSRange(location: topModel.name.count, length: attr.length - topModel.name.count))
                attr.addAttribute(.shadow, value: shadow, range: NSRange(location: 0, length: attr.length))
                attr.addAttribute(.kern, value: 2.5, range:NSRange(location: 0, length: attr.length))
                self.titleLabel.attributedText = attr
            } else {
                titleLabel.snp.updateConstraints { make in
                    make.top.equalTo(NavBarHeight+6)
                }
                
                let sub = "\(topModel.name) TOP \(topModel.top)"
                let attr = NSMutableAttributedString(string: sub)
                attr.addAttribute(.kern, value: 2.5, range: NSMakeRange(0, attr.length))
                self.titleLabel.attributedText = attr
                self.titleLabel.font = .sBold(22)
            }
            
            let attr = NSMutableAttributedString(string: topModel.description)
            attr.addAttribute(.kern, value: 2.5, range: NSMakeRange(0, attr.length))
            self.subLabel.attributedText = attr
            
            if topModel.categorys.count == 0 {
                rankCategroyView.isHidden = true
                rankCategroyView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
                allFilterHeight = allFilterHeight - NewTotalRankDetailTopView.rankCategroyViewHeight
            } else {
                
                var cates = [String]()
                var selIndex = 0
                for (index, item) in topModel.categorys.enumerated() {
                    cates.append(item.name)
                    if model.selCode == item.code {
                        selIndex = index
                    }
                }
                if self.rankCategroyView.cateNames == cates {
                    return
                }
                self.rankCategroyView.cateNames = cates
                self.rankCategroyView.setupSelIndex(index: selIndex)
            }
        }
    }
    
    var imageUrl:String = ""{
        didSet {
            self.bgImageView.si.loadImagePath(path: imageUrl) { [weak self] image in
                guard let self = self else { return }
                var colorType: ColorType = .red
                if let image = image {
                    colorType = ColorTypeManager.shared.fetchColorType(iconStr: self.imageUrl, image: image)
                }
                self.layoutIfNeeded()
                // 绘制渐变颜色
                self.bgMaskView.si.addGradientColor(colors: colorType.getRankCategoryBookcCgcolor(), locations: [0,1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 0, y: 1))
            }
        }
    }
    
    var filterBlock:FunctionParam?
    
    var categroyBlock: ((Int) -> Void)?
    
    static let bgImageViewHeight:CGFloat = NavBarHeight + 121
    
    static let rankCategroyViewHeight:CGFloat = 52
    
    static let filterHeight:CGFloat = 40
        
    var allFilterHeight:CGFloat = 0
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .red
        addSubview(bgImageView)
        addSubview(bgMaskView)
        addSubview(leftImageView)
        addSubview(rightImageView)
        addSubview(titleLabel)
        addSubview(subLabel)
        addSubview(rankCategroyView)
        
        bgImageView.snp.makeConstraints { make in
            make.left.right.top.equalTo(self)
            make.size.equalTo(CGSize(width: QWidthScreen, height: NewTotalRankDetailTopView.bgImageViewHeight))
        }
        
        bgMaskView.snp.makeConstraints { make in
            make.edges.equalTo(bgImageView)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        
        leftImageView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight+22)
            make.left.equalTo(40)
            make.size.equalTo(CGSize(width: 23, height: 38))
        }
        
        rightImageView.snp.makeConstraints { make in
            make.top.equalTo(leftImageView)
            make.right.equalTo(-40)
            make.size.equalTo(CGSize(width: 23, height: 38))
        }
        
        subLabel.snp.makeConstraints { make in
            make.left.equalTo(leftImageView.snp.left).offset(-20)
            make.right.equalTo(rightImageView.snp.right).offset(20)
            make.top.equalTo(titleLabel.snp.bottom).offset(15)
        }
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var type = NewTotalRankDetailType.category {
        didSet {
            switch type {
            case .nowRank,.weekRank,
                    .year:
                //rankCategroy
                bgImageView.snp.remakeConstraints { make in
                    make.left.right.top.equalTo(self)
                    make.height.equalTo(NewTotalRankDetailTopView.bgImageViewHeight)
                }
                
                rankCategroyView.snp.remakeConstraints { make in
                    make.top.equalTo(bgImageView.snp.bottom)
                    make.left.right.bottom.equalTo(self)
                    make.height.equalTo(NewTotalRankDetailTopView.rankCategroyViewHeight)
                }
                
                self.allFilterHeight = NewTotalRankDetailTopView.rankCategroyViewHeight
                break
            case .subject:
                //没有
                bgImageView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                    make.height.equalTo(NewTotalRankDetailTopView.bgImageViewHeight)
                }
                
//                filterView.snp.remakeConstraints { make in
//                    make.left.bottom.right.equalTo(self)
//                    make.top.equalTo(bgImageView.snp.bottom)
//                    make.height.equalTo(NewTotalRankDetailTopView.filterHeight)
//                }
                
                self.allFilterHeight = 0//NewTotalRankDetailTopView.filterHeight
            case .category,
                 .newBook:
                //rankCategroy time
                
                bgImageView.snp.remakeConstraints { make in
                    make.left.right.top.equalTo(self)
                    make.height.equalTo(NewTotalRankDetailTopView.bgImageViewHeight)
                }
                
                rankCategroyView.snp.remakeConstraints { make in
                    make.left.right.equalTo(self)
                    make.top.equalTo(bgImageView.snp.bottom)
                    make.height.equalTo(NewTotalRankDetailTopView.rankCategroyViewHeight)
                }

                filterView.snp.remakeConstraints { make in
                    make.left.bottom.right.equalTo(self)
                    make.top.equalTo(rankCategroyView.snp.bottom)
                    make.height.equalTo(NewTotalRankDetailTopView.filterHeight)
                }
                
                self.allFilterHeight =  NewTotalRankDetailTopView.rankCategroyViewHeight + NewTotalRankDetailTopView.filterHeight
                
                break
            case .none:
                break
            }
        }
    }
    
    lazy var bgImageView: UIImageView = {
        let bgImageView = UIImageView()
        bgImageView.contentMode = .scaleAspectFill
        bgImageView.layer.masksToBounds = true
        _ = bgImageView.si.addCoverBlur(.dark, 0.7)
        return bgImageView
    }()
    
    private lazy var bgMaskView = UIView().then { view in
        view.backgroundColor = .clear
        view.alpha = kGradlayerAlp
    }
    
    private lazy var leftImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "rank_detail_top_left")
        return imageView
    }()
    
    private lazy var rightImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.init(named: "rank_detail_top_right")
        return imageView
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.text = ""
        label.font = .sBold(22)
        label.textColor = .white
        label.textAlignment = .center
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
        return label
    }()
    
    private lazy var subLabel: UILabel = {
        let label = UILabel()
        label.text = ""
        label.font = .sBold12
        label.textColor = .white
        label.textAlignment = .center
        return label
    }()
    
    private lazy var rankCategroyView: RankCategroyView = {
        let view = RankCategroyView()
        view.backgroundColor = .white
        view.selCategroyIndex = {[weak self] (index) in
            self?.categroyBlock?(index)
        }
        self.addSubview(view)
        return view
    }()
    
    private lazy var filterView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF7F7F7
        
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
