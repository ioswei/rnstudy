//
//  RankCategroyCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEUrlRoutes
import UIKit
import DynamicBlurView


let kGradlayerAlp = 0.7
class RankCategroyCell: BaseCell {
    /// subcell相关
    let cellWidth: CGFloat = 166.fit
    let cellHeight: CGFloat = 154.fit
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16).fit
        label.textColor = .black
        label.text = "分类畅销榜"
    }

    private let graySectionView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF7F7F7
        return view
    }()
    
    lazy var collectionView = UIView()

    override func mounted() {
        backgroundColor = .white
        clipsToBounds = true
    }
    
    @objc func clickRankCell(sender: UIControl) {
        let item = self.rankList[sender.tag]
        if item.isBr == true { /// 文创，跳转文创
            routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue)
        }else{
            routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                       ["fatherCode": self.rankList[sender.tag].categoryCode, "type": NewTotalRankDetailType.category])
        }
    }
    
    var rankList = [RankNewBookModel]() {
        didSet {
            if oldValue == rankList {
                return
            }
            setupRankBook()
        }
    }
    
    func setupRankBook() {
        collectionView.removeSubviews()
        for (index, item) in rankList.enumerated() {
            let row: Int = index / 2
            let col: Int = index % 2
            let frame = CGRect(x: 16.fit+(12.fit+cellWidth)*CGFloat(col), y: 0+(12.fit+cellHeight)*CGFloat(row), width: cellWidth, height: cellHeight)
            
            let cell = RankCategroySubCell.init(frame: frame)
            cell.tag = index
            cell.model = item
            collectionView.addSubview(cell)
            cell.addTarget(self, action: #selector(clickRankCell), for: .touchUpInside)
        }
    }
    
    override func viewLayout() {
        self.contentView.addSubviews([self.titleLabel, self.collectionView, graySectionView])
        
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16.fit)
            make.top.equalToSuperview().offset(16.fit)
            make.height.equalTo(22.fit)
        }

        self.collectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(15.fit)
            make.bottom.equalTo(self.graySectionView.snp.top).offset(-20.fit)
        }
        
        self.graySectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(kRankSectionMargin)
        }
    }

    class func fetchCellHeight(cellCount: Int) -> CGFloat {
        let row:Int = (cellCount-1)/2 + 1
        return (16+22+15+20).fit + kRankSectionMargin + CGFloat(row)*154.fit + CGFloat(row-1)*12.fit
    }
}


class RankCategroySubCell: UIControl {
    lazy var backImgView = UIImageView().then { imageView in
        imageView.cornerRadius = 2.fit
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var gridLayerView: UIView = UIView().then({ view in
        view.frame = self.bounds
        view.alpha = kGradlayerAlp
        view.isUserInteractionEnabled = false
    })
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(16.fit), title: "新品畅销榜", fontColor: .white)
        label.numberOfLines = 2
        label.lineBreakMode = .byTruncatingTail
    }
    
    lazy var listContentView = UIView()
    
    var model: RankNewBookModel = RankNewBookModel() {
        didSet {
            // 书摘
            lazy var arrowIconView = NSTextAttachment().then { attachment in
                attachment.image = EFIconFontSisypheTool.imageArrowRight(color: .white, size: 16.fit)
                attachment.bounds = CGRect(x: 0, y: -2.fit, width: 16.fit, height: 16.fit)
            }

            var nameString: String = model.categoryName
            if nameString.count > 12 {
                nameString = nameString.prefix(10) + "..."
            }

            let attr = NSMutableAttributedString(string: "")
            attr.append(NSAttributedString.init(string: "\(nameString) "))
            attr.append(NSAttributedString(attachment: arrowIconView))
            attr.addAttribute(.font, value: titleLabel.font as Any, range: NSMakeRange(0, attr.length))
            titleLabel.attributedText = attr
            
            if let item = model.goodsList.first {
                backImgView.si.loadImagePath(path: item.appImgUrl) { [weak self] image in
                    guard let self = self else { return }
                    var colorType: ColorType = .gray
                    if let image = image {
                        colorType = ColorTypeManager.shared.fetchColorType(iconStr: item.appImgUrl ?? "", image: image)
                    }
                    self.layoutIfNeeded()

                    // 绘制渐变颜色
                    self.gridLayerView.si.addGradientColor(colors: colorType.getRankCategoryBookcCgcolor(), locations: [0,1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 0, y: 1))
                }
                setupRankBookName()
            }
        }
    }
    
    func setupRankBookName() {
        listContentView.removeSubviews()
        let color = ["#FFFFFF","#D8D8D8","#B1B1B1"]
        for (index, item) in model.goodsList.enumerated() {
            if index > 2 {
                break
            }
            let cellView = RankListTitleView()
            cellView.rankImgView.image = UIImage.init(named: "mall-rank-0-\(index)")?.si.imageWithTintColor(color: .adapterColor(color[index])) ?? UIImage.init(named: "mall-rank-0-\(index)")
            cellView.titleLabel.text = item.appShowName
            listContentView.addSubview(cellView)
            cellView.snp.makeConstraints { make in
                make.left.equalToSuperview()
                make.top.equalTo(CGFloat(index)*19.fit)
                make.height.equalTo(19.fit)
                make.right.equalToSuperview()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([backImgView, titleLabel,listContentView])
        listContentView.isUserInteractionEnabled = false
        backImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        backImgView.addSubview(self.gridLayerView)
        self.gridLayerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        backImgView.si.addCoverBlur(.dark,0.7)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(10.fit)
            make.top.equalTo(21.fit)
            make.right.equalTo(-10.fit)
        }
        
        listContentView.snp.makeConstraints { make in
            make.left.equalTo(11.fit)
            make.right.equalTo(-6.fit)
            make.top.equalTo(79.fit)
            make.bottom.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

class RankListTitleView : UIView {
    lazy var rankImgView = UIImageView()
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "", fontColor: .adapterColor("#F0F0F0"))
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([rankImgView, titleLabel])
        isUserInteractionEnabled = false
        rankImgView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 22.fit, height: 9.fit))
        }
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(28)
            make.right.equalToSuperview().offset(-6)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
