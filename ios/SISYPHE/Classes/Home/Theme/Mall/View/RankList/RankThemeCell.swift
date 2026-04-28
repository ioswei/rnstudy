//
//  RankThemeCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import DynamicBlurView
import class SiSYPHEBase.BaseCell
import SiSYPHEUrlRoutes
import UIKit

class RankThemeCell: BaseCell {
    /// subcell相关
    let cellWidth: CGFloat = 166.fit
    let cellHeight: CGFloat = 166.fit

    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16).fit
        label.textColor = .black
        label.text = "主题畅销榜"
    }

    lazy var collectionView = UIView()

    override func mounted() {
        backgroundColor = .white
        clipsToBounds = true
    }

    @objc func clickRankCell(sender: UIControl) {
        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                   ["code": self.rankList[sender.tag].subjectCode, "type": NewTotalRankDetailType.subject])
    }

    var rankList = [RankThemeBookModel]() {
        didSet {
            if oldValue == rankList {
                return
            }
            setupCellUI()
        }
    }

    func setupCellUI() {
        collectionView.removeSubviews()
        for (index, item) in rankList.enumerated() {
            let row: Int = index / 2
            let col: Int = index % 2
            let frame = CGRect(x: 16.fit + (12.fit + cellWidth) * CGFloat(col), y: 0 + (12.fit + cellHeight) * CGFloat(row), width: cellWidth, height: cellHeight)
            let cell = RankThemeSubCell(frame: frame)
            cell.model = item
            cell.tag = index
            collectionView.addSubview(cell)
            cell.addTarget(self, action: #selector(clickRankCell), for: .touchUpInside)
        }
    }

    override func viewLayout() {
        self.contentView.addSubviews([self.titleLabel, self.collectionView])

        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16.fit)
            make.top.equalToSuperview().offset(16.fit)
            make.height.equalTo(22.fit)
        }

        self.collectionView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(15.fit)
            make.bottom.equalToSuperview()
        }
    }

    class func fetchCellHeight(cellCount: Int) -> CGFloat {
        let row: Int = (cellCount - 1) / 2 + 1
        return (16 + 22 + 15 + 20).fit + kRankSectionMargin + CGFloat(row) * 166.fit + CGFloat(row - 1) * 12.fit
    }
}

class RankThemeSubCell: UIControl {
    lazy var backImgView = UIImageView().then { imageView in
        imageView.cornerRadius = 2.fit
        imageView.contentMode = .scaleAspectFill
    }

    lazy var gridLayerView: UIView = UIView().then({ view in
        view.frame = self.bounds
        view.alpha = 0.5
        view.isUserInteractionEnabled = false
    })

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(15.fit), title: "探索思考榜", fontColor: .white)
        label.numberOfLines = 2
        label.textAlignment = .center
    }

    lazy var leftLine = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 16.fit, height: 1)
        view.si.addGradientColor(to: CGRect(x: 0, y: 0, width: 16.fit, height: 1), colors: [UIColor.adapterColor("#C8C8C8", 0).cgColor, UIColor.adapterColor("#FFFFFF", 1).cgColor], locations: [0, 1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 1, y: 0))
    }

    lazy var rightLine = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 16.fit, height: 1)
        view.si.addGradientColor(to: CGRect(x: 0, y: 0, width: 16.fit, height: 1), colors: [UIColor.adapterColor("#FFFFFF", 1).cgColor, UIColor.adapterColor("#C8C8C8", 0).cgColor], locations: [0, 1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 1, y: 0))
    }

//    lazy var listContentView = UIView()

    lazy var leftBook = RankGoodsView().then { view in
        view.titleLabel.isHidden = true
        view.bookImage.style = ImageShadowBaseViewStyle.themeRank.shadowLayerType
        view.isUserInteractionEnabled = false
    }

    lazy var middleBook = RankGoodsView().then { view in
        view.titleLabel.isHidden = true
        view.bookImage.style = ImageShadowBaseViewStyle.themeRank.shadowLayerType
        view.isUserInteractionEnabled = false
    }

    lazy var rightBook = RankGoodsView().then { view in
        view.titleLabel.isHidden = true
        view.bookImage.style = ImageShadowBaseViewStyle.themeRank.shadowLayerType
        view.isUserInteractionEnabled = false
    }

    var model: RankThemeBookModel = RankThemeBookModel() {
        didSet {
            self.titleLabel.text = model.subjectName
            if let item = model.goodsList.first {
                leftBook.isHidden = true
                rightBook.isHidden = true
                middleBook.bookImage.exp_loadImagePath(path: item.appImgUrl) { [weak self] image in
                    guard let self = self else { return }
                    var colorType: ColorType = .gray
                    self.backImgView.image = image
                    if let image = image {
                        colorType = ColorTypeManager.shared.fetchColorType(iconStr: item.appImgUrl ?? "", image: image)
                    }

                    self.layoutIfNeeded()
                    // 绘制渐变颜色
                    self.gridLayerView.si.addGradientColor(colors: colorType.getRankCategoryBookcCgcolor(), locations: [0, 1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 0, y: 1))
                }
                for (index, book) in model.goodsList.enumerated() {
                    if index == 1 {
                        leftBook.isHidden = false
                        leftBook.bookImage.exp_loadImagePath(path: book.appImgUrl)
                    } else if index == 2 {
                        rightBook.isHidden = false
                        rightBook.bookImage.exp_loadImagePath(path: book.appImgUrl)
                    }
                }
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 2.fit
        addSubviews([backImgView, titleLabel, leftLine, rightLine])

        backImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        backImgView.addSubview(self.gridLayerView)
        self.gridLayerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        backImgView.si.addCoverBlur(.dark)

        leftLine.snp.makeConstraints { make in
            make.left.equalTo(19.fit)
            make.top.equalTo(31.5.fit)
            make.size.equalTo(CGSize(width: 16.fit, height: 1))
        }

        titleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(leftLine)
            make.left.equalTo(42.fit)
            make.right.equalTo(-42.fit)
        }

        rightLine.snp.makeConstraints { make in
            make.right.equalTo(-19.fit)
            make.top.equalTo(31.5.fit)
            make.size.equalTo(CGSize(width: 16.fit, height: 1))
        }

        let stationView = UIView()
        stationView.backgroundColor = .adapterColor("#959595")
        addSubview(stationView)
        stationView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(6.fit)
        }

        addSubviews([leftBook, rightBook, middleBook])
        let rankOneImg = UIImageView(image: R.image.rank_one())
        let rankTwoImg = UIImageView(image: R.image.rank_two())
        middleBook.snp.makeConstraints { make in
            make.top.equalTo(59.fit + 6.5.fit)
            make.centerX.equalToSuperview()
            make.width.equalTo(64.fit)
            make.bottom.equalToSuperview().offset(-4.fit)
        }
        middleBook.addSubview(rankOneImg)
        rankOneImg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 26.fit * 0.8, height: 29.fit * 0.8))
            make.top.equalToSuperview().offset(-5.fit * 0.8)
            make.left.equalToSuperview().offset(2.fit)
        }

        leftBook.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.top.equalTo(middleBook.snp.top).offset(19.fit)
            make.width.equalTo(51.fit)
            make.bottom.equalToSuperview().offset(-4.fit)
        }
        leftBook.addSubview(rankTwoImg)
        rankTwoImg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 36.fit * 0.67, height: 39.fit * 0.67))
            make.top.equalToSuperview().offset(-12.fit * 0.67)
            make.left.equalToSuperview().offset(-2.fit)
        }

        rightBook.snp.makeConstraints { make in
            make.right.equalTo(-16.fit)
            make.top.equalTo(middleBook.snp.top).offset(19.fit)
            make.width.equalTo(51.fit)
            make.bottom.equalToSuperview().offset(-4.fit)
        }

//        let color = ["#FFFFFF","#D8D8D8","#B1B1B1"]
//        for (index, item) in ["","",""].enumerated() {
//            let cellView = RankListTitleView()
//            cellView.rankImgView.image = UIImage.init(named: "mall-rank-0-\(index)")?.si.imageWithTintColor(color: .adapterColor(color[index])) ?? UIImage.init(named: "mall-rank-0-\(index)")
//            listContentView.addSubview(cellView)
//            cellView.snp.makeConstraints { make in
//                make.left.equalToSuperview()
//                make.top.equalTo(CGFloat(index)*19.fit)
//                make.height.equalTo(19.fit)
//                make.right.equalToSuperview()
//            }
//        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
