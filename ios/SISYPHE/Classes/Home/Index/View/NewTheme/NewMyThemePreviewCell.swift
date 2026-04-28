//
//  NewMyThemePreviewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class NewMyThemePreviewCell: UICollectionViewCell {
    
    // MARK: - Custom Functions
    
    func config(model: NewThemeSubscribeModel) {
        self.model = model
        
        self.titleLbl.text = model.topicName
        self.descLbl.text = model.topicPath
        self.countLbl.text = "共\(model.goodsCount)本"
        
        updateNewCount(count: model.updateCount)
        
        imageGroupView.imageArray = model.topicImage
        if model.topicName.count > 12 {
            setupUpdateImageGroupSnp()
        }
    }
    
    func configTheme(model: ThemeModel) {
        if searchWord.isEmpty {
            self.titleLbl.text = model.tagName
            self.descLbl.text = model.categoryPath
        } else {
            self.titleLbl.attributedText = setupColorLabel(text: model.tagName)
            self.descLbl.attributedText = setupColorLabel(text: model.categoryPath)
        }
        
        self.countLbl.text = "共\(model.amount)本"
        
        self.newCountLbl.isHidden = true
        self.newCountLbl.isHidden = true
        self.newBgView.isHidden = true
        imageGroupView.imageArray = model.appImgUrl
        if model.tagName.count > 12 {
            setupUpdateImageGroupSnp()
        }
    }
    
    //更新显示数量
    public func updateNewCount(count: Int) {
        newCountLbl.isHidden = count == 0
        newBgView.isHidden = count == 0
        if count == 0 {
            titleLbl.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(12)
                make.top.equalToSuperview().offset(14)
                make.right.equalToSuperview().inset(10)
            }
        } else {
            titleLbl.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(12)
                make.top.equalToSuperview().offset(14)
                make.right.equalTo(newBgView.snp.left).offset(-6)
            }
            newCountLbl.text = " +\(count > 999 ? 999 : count)本 "
        }
    }
    
    static private let CellWidth = (QWidthScreen-16*2-12)/2.0
    class func cellSize() -> CGSize {
        return CGSize(width: CellWidth, height: CellWidth * (166 / 160.0))
    }
    
    // MARK: - Properties
    
    var model: NewThemeSubscribeModel?
    
    /// 内容
    lazy var mainView = UIView().then { view in
        view.si.viewRadius(8)
    }
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "诺贝尔文学奖"
        label.textColor = .black
        label.font = .xMedium(12.fit)
        label.numberOfLines = 2
    }
    
    lazy var descLbl = UILabel().then { label in
        label.text = "文学与想象/世界文学大奖"
        label.textColor = .black
        label.font = .xRegular(11.fit)
    }
    
    lazy var countLbl = UILabel().then { label in
        label.text = "  共12本 "
        label.paddingInsets = UIEdgeInsets(top: 0, left: -16, bottom: 0, right: -16)
        label.textColor = .x333333
        label.font = .xRegular(11.fit)
        label.textAlignment = .center
    }
    lazy var newCountLblView = UIView().then { view in
        view.backgroundColor = .xWhite(0.6)
        view.layer.cornerRadius = 12
        view.layer.maskedCorners = [.layerMaxXMaxYCorner,.layerMaxXMinYCorner]
        view.clipsToBounds = true
    }
    
    let imageGroupView = ThemeImageGroupView(frame: .zero, style: .theme).then { imgsView in
        imgsView.firstIMG.cornerRadius = 2.0
        imgsView.secondIMG.cornerRadius = 2.0
        imgsView.thirdIMG.cornerRadius = 2.0
    }
    
    lazy var newCountLbl = UILabel().then { label in
        label.text = "+11本"
        label.textColor = .white
        label.font = .xLight(9)
        label.textAlignment = .center
        label.isHidden = true
    }
    lazy var newBgView = UIView().then { view in
        view.backgroundColor = UIColor(0xE91331)
        view.si.viewRadius(7)
        view.isHidden = true
    }
    
    
    /// 排行名称iconView
    lazy var rankIcon = UIImageView().then { imageView in
        imageView.isHidden = true
        imageView.addSubview(rankLabel)
        rankLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(3)
            make.bottom.equalToSuperview().offset(-6)
            make.left.equalToSuperview().offset(5)
            make.right.equalToSuperview().offset(-0.5)
        }
    }

    /// 排行名次
    lazy var rankLabel = UILabel().then { label in
        label.qk.setProperty(font: .xSemibold(15), title: "", fontColor: .white)
        label.textAlignment = .center
    }
    
    /// 关键词
    lazy var searchWord = ""
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        mainView.backgroundColor = UIColor(0xF2E7E6)
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        contentView.addSubviews([rankIcon])
        mainView.addSubviews([titleLbl,descLbl,countLbl,imageGroupView, newCountLbl, newBgView, newCountLblView])
        
        titleLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalToSuperview().offset(14)
            make.right.equalToSuperview().inset(10)
        }
       
        newCountLbl.snp.makeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(14)
        }
        mainView.insertSubview(newBgView, belowSubview: newCountLbl)
        newBgView.snp.makeConstraints { make in
            make.centerY.equalTo(newCountLbl)
            make.right.equalTo(newCountLbl.snp.right).offset(6)
            make.height.equalTo(14)
            make.left.equalTo(newCountLbl.snp.left).offset(-6)
        }
        
        descLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
            make.top.equalTo(titleLbl.snp.bottom).offset(1)
        }
        
        countLbl.snp.makeConstraints { make in
            make.height.equalTo(24)
            make.left.equalToSuperview().offset(12)
            make.bottom.equalToSuperview().inset(18)
        }
        
        mainView.insertSubview(newCountLblView, belowSubview: countLbl)
        newCountLblView.snp.makeConstraints { make in
            make.centerY.equalTo(countLbl)
            make.right.equalTo(countLbl.snp.right).offset(8)
            make.height.equalTo(24)
            make.left.equalToSuperview()
        }
        
        imageGroupView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalToSuperview().offset(-12)
            make.size.width.equalTo(ThemeImageGroupView.viewSize(style: .theme))
        }
        
        rankIcon.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(8)
            make.top.equalToSuperview().offset(-6)
            make.width.equalTo(28.5)
            make.height.equalTo(24)
        }
    }
    
    ///主标题 两行时
    func setupUpdateImageGroupSnp() {
        imageGroupView.style = .smallTheme
        imageGroupView.addShadow()
        imageGroupView.snp.remakeConstraints { make in
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalToSuperview().offset(-12)
            make.size.width.equalTo(ThemeImageGroupView.viewSize(style: .smallTheme))
        }
    }
    
    /// 排行榜设置名次
    func setRankIndex(index: Int) {
        rankIcon.isHidden = false
        rankLabel.text = "\(index)"
        if index < 4 {
            rankIcon.image = UIImage(named: "theme_rank_list_index_\(index)")
        } else {
            rankIcon.image = R.image.theme_rank_list_index_normal()
        }
        if index < 10 {
            rankLabel.font = UIFont.systemFont(ofSize: 15, weight: .bold)
        } else if index < 100 {
            rankLabel.font = UIFont.systemFont(ofSize: 13, weight: .bold)
        } else {
            rankLabel.font = UIFont.systemFont(ofSize: 11, weight: .bold)
        }
    }
    
    ///关键词选中
    func setupColorLabel(text: String) -> NSAttributedString {
        let attStr = NSMutableAttributedString.init(string: text)
        // 1.7.2先用旧版本
        if let rang = text.range(of: searchWord) {
            let nsRang = text.si.nsRange(from: rang)
            attStr.addAttribute(.foregroundColor, value: UIColor.xC50000, range: nsRang)
        }
        return attStr
    }
    
}
