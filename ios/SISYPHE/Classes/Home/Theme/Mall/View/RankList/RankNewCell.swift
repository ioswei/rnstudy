//
//  RankNewCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import SiSYPHEUrlRoutes
import UIKit
import SnapKit
import Then


class RankNewCell: BaseCell {
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16).fit
        label.textColor = .black
        label.text = "新品畅销榜"
    }
    
    /// 排行榜模型，用于刷新数据
    var viewModel = NewTotalRankViewModel()
    
    private let graySectionView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF7F7F7
        return view
    }()

    /// 分类view
    lazy var buttonContentView = RankCategroyView().then { cateView in
        cateView.selCategroyIndex = { [weak self] index in
            guard let self = self else { return }
            self.loadRankBook(index: index)
        }
    }

    lazy var rankBackgroundView = UIImageView().then { imageView in
        imageView.cornerRadius = 4.fit
        imageView.image = grayBack
    }
    
    lazy var grayBack = R.image.rank_new_back_gray()
    lazy var blueBack = R.image.rank_new_back_blue()
    lazy var greenBack = R.image.rank_new_back_green()
    lazy var purpleBack = R.image.rank_new_back_purple()
    lazy var redBack = R.image.rank_new_back_red()
    lazy var yellowBack = R.image.rank_new_back_yellow()

    lazy var leftBook = RankGoodsView()
    lazy var middleBook = RankGoodsView()
    lazy var rightBook = RankGoodsView()
    
    lazy var rankContentView = UIView()
    
    var rankList = [RankNewBookModel]() {
        didSet {
            buttonContentView.setupSelIndex(index: 0)
            if oldValue == rankList {
                return
            }
            var cateNames = [String]()
            for item in rankList {
                cateNames.append(item.categoryName)
            }
            buttonContentView.cateNames = cateNames
            setupRankBookView()
        }
    }
    
    func loadRankBook(index: Int) {
        self.viewModel.fetchNewBookRankGoods(for: self.rankList[index]) { [weak self] goods in
            guard let self = self else { return }
            self.setupRankBookView()
        }
    }
    
    /// 初始化三本书内容
    func setupRankBookView() {
        if rankList.count > buttonContentView.selButton.tag {
            let rank = rankList[buttonContentView.selButton.tag]
            leftBook.isHidden = true
            middleBook.isHidden = true
            rightBook.isHidden = true
            for (index, good) in rank.goodsList.enumerated() {
                if index == 0 {
                    middleBook.isHidden = false
                    middleBook.titleLabel.text = good.appShowName
                    middleBook.bookImage.exp_loadImagePath(path: good.appImgUrl) { [weak self] image in
                        guard let self = self else { return }
                        var colorType: ColorType = .gray
                        if let image = image {
                            colorType = ColorTypeManager.shared.fetchColorType(iconStr: good.appImgUrl ?? "", image: image)
                        }
                        let transition = CATransition()
                        transition.duration = 0.2
                        transition.timingFunction = CAMediaTimingFunction.init(name: .easeInEaseOut)
                        transition.type = .fade
                        self.rankBackgroundView.layer.add(transition, forKey: "animation")
                        switch colorType {
                        case .none,.gray:
                            self.rankBackgroundView.image = self.grayBack
                        case .red:
                            self.rankBackgroundView.image = self.redBack
                        case .blue:
                            self.rankBackgroundView.image = self.blueBack
                        case .yellow:
                            self.rankBackgroundView.image = self.yellowBack
                        case .purple:
                            self.rankBackgroundView.image = self.purpleBack
                        case .green:
                            self.rankBackgroundView.image = self.greenBack
                        }
                    }
                } else if index == 1 {
                    leftBook.isHidden = false
                    leftBook.titleLabel.text = good.appShowName
                    leftBook.bookImage.exp_loadImagePath(path: good.appImgUrl)
                } else if index == 2 {
                    rightBook.isHidden = false
                    rightBook.titleLabel.text = good.appShowName
                    rightBook.bookImage.exp_loadImagePath(path: good.appImgUrl)
                }
            }
        }
    }
    
    @objc func clickRank() {
        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                   ["code": self.rankList[buttonContentView.selButton.tag].categoryCode, "type": NewTotalRankDetailType.newBook])
    }

    func setupUI() {
        contentView.addSubviews([titleLabel, rankBackgroundView, buttonContentView, graySectionView, rankContentView])
        rankContentView.isUserInteractionEnabled = true
        rankContentView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickRank)))

        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16.fit)
            make.top.equalToSuperview().offset(16.fit)
            make.height.equalTo(22.fit)
        }

        buttonContentView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(12.fit)
            make.height.equalTo(28)
        }

        rankContentView.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.right.equalTo(-16.fit)
            make.top.equalTo(self.buttonContentView.snp.bottom).offset(12.fit)
            make.height.equalTo(194.fit)
        }
        
        rankContentView.addSubviews([leftBook,middleBook,rightBook])
        let rankOneImg = UIImageView.init(image: R.image.rank_one())
        let rankTwoImg = UIImageView.init(image: R.image.rank_two())
        let rankThreeImg = UIImageView.init(image: R.image.rank_three())
        middleBook.snp.makeConstraints { make in
            make.top.equalTo(19.fit)
            make.centerX.equalToSuperview()
            make.width.equalTo(88.fit)
            make.bottom.equalToSuperview()
        }
        middleBook.addSubview(rankOneImg)
        rankOneImg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 26.fit, height: 29.fit))
            make.top.equalToSuperview().offset(-5.fit)
            make.left.equalToSuperview().offset(4.fit)
        }
        
        leftBook.snp.makeConstraints { make in
            make.right.equalTo(middleBook.snp.left).offset(-20.fit)
            make.top.equalTo(32.fit)
            make.width.equalTo(79.fit)
            make.bottom.equalToSuperview()
        }
        leftBook.addSubview(rankTwoImg)
        rankTwoImg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 36.fit, height: 39.fit))
            make.top.equalToSuperview().offset(-12.fit)
            make.left.equalToSuperview().offset(-3.fit)
        }
        
        rightBook.snp.makeConstraints { make in
            make.left.equalTo(middleBook.snp.right).offset(20.fit)
            make.top.equalTo(32.fit)
            make.width.equalTo(79.fit)
            make.bottom.equalToSuperview()
        }
        rightBook.addSubview(rankThreeImg)
        rankThreeImg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 26.fit, height: 29.fit))
            make.top.equalToSuperview().offset(-5.fit)
            make.left.equalToSuperview()
        }

        rankBackgroundView.snp.makeConstraints { make in
            make.edges.equalTo(rankContentView)
        }
        
        graySectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(kRankSectionMargin)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .white
        self.clipsToBounds = true
        setupUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    class func fetchCellHeight() -> CGFloat {
        return 300.fit - 28.fit + 28 + kRankSectionMargin
    }
}
