//
//  LifeLibraryRecommendMainCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEUIKit.FSPagerView
import enum SiSYPHEBase.ActivityTaggingStyle
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

class LifeLibraryRecommendMainCell: UITableViewCell {
    static let cardViewItmeWidth: CGFloat = QWidthScreen - 64 * 2

    var selectItmeBlock: ((LifeModel) -> Void)?

    var data: [LifeModel] = [LifeModel]() {
        didSet {
            if oldValue == data {
                return
            }
            cardView.isInfinite = data.count > 2 ? true : false
            cardView.reloadData()
        }
    }

    var cardHeight: CGFloat = 0.0 {
        didSet {
            if oldValue == cardHeight {
                return
            }
            self.cardView.itemSize = CGSize(width: LifeLibraryRecommendMainCell.cardViewItmeWidth, height: cardHeight)
            self.cardView.decelerationDistance = FSPagerView.automaticDistance
            self.cardView.snp.updateConstraints { make in
                make.height.equalTo(cardHeight + kMargin * 2)
            }
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        clipsToBounds = true
        backgroundColor = .white
        setUpUI()
    }

    private func setUpUI() {
        contentView.addSubview(titleLabel)
        contentView.addSubview(lookMoreView)
        contentView.addSubview(cardView)

        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(24)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
        }

        lookMoreView.snp.makeConstraints { make in
            make.centerY.equalTo(self.titleLabel.snp.centerY)
            make.right.equalTo(-kMargin)
        }

        cardView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(kMargin)
            make.height.equalTo(0)
            make.bottom.equalToSuperview()
        }
    }

    private lazy var titleLabel = UILabel().then { label in
        label.text = "重点推荐"
        label.textColor = .black
        label.font = .xMedium(17)
    }

    private lazy var lookMoreView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .x999999
        label.text = "查看更多"

        let arrow = UIImageView()
        let image = R.image.home_card_more_arrow()?.si.imageWithTintColor(color: .x999999)
        arrow.image = image
        view.addSubviews([label, arrow])
        arrow.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.right.equalToSuperview()
        }
        label.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
            maker.right.equalTo(arrow.snp.left).offset(-2.fit)
            maker.centerY.equalToSuperview()
        }
    }

    private lazy var cardView = FSPagerView().then { pagerView in
        pagerView.register(LifeLibraryRecommendSubView.self, forCellWithReuseIdentifier: "LifeLibraryRecommendSubView")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.transformer = self.transformer
    }

    private lazy var transformer: FSPagerViewTransformer = {
        let transformer = CustomTransLinearFormer(type: .linear)
        transformer.minimumAlpha = 1
        transformer.minimumScale = 248.0 / 281.0
        return transformer
    }()
}

extension LifeLibraryRecommendMainCell: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return data.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "LifeLibraryRecommendSubView", at: index) as! LifeLibraryRecommendSubView
        cell.contentView.layer.shadowColor = UIColor.clear.cgColor
        cell.data = data[index]
        cell.selectItmeBlock = { [weak self] data in
            self?.selectItmeBlock?(data)
        }
        return cell
    }

    func pagerView(_ pagerView: FSPagerView, willDisplay cell: FSPagerViewCell, forItemAt index: Int) {
    }

    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        selectItmeBlock?(data[index])
    }
}

class LifeLibraryRecommendSubView: FSPagerViewCell {
    static let titleFont: UIFont = .xMedium(14)
    static let priceFont: UIFont = .sBold15
    static let activityTop: CGFloat = 10
    static let activityHeight: CGFloat = ActivityTaggingStyle.redBorderHeightLow.height
    static let sapce: CGFloat = 3 + 2 + 15
    static let titleSapce: CGFloat = 9

    var selectItmeBlock: ((LifeModel) -> Void)?

    var data: LifeModel = LifeModel() {
        didSet {
            let paramsArray = getImgAndVideoArray(images: data.bannerImage)
            videoView.adaptData(paramsArray.0, paramsArray.1.first)
            videoView.videoContentView.playBtn.isUserInteractionEnabled = false
            videoView.videoContentView.isUserInteractionEnabled = false
            videoView.scrolView.subviews.forEach { view in
                view.removeGestureRecognizers()
            }
            videoView.indexLbl.isHidden = true
            videoView.videoContentView.playBtn.isHidden = true

            activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(data.spuAdvanceSale == 0), goodsActivityDTOS: data.goodsActivityDTOS ?? [ProductActivityModel]())

            if !activityDisplayAndAdvanceLableView.isShowTag {
                priceLabel.snp.remakeConstraints { make in
                    make.left.right.equalTo(self.titleLabel)
                    make.top.equalTo(self.videoView.snp.bottom).offset(8)
                }
            } else {
                priceLabel.snp.remakeConstraints { make in
                    make.left.right.equalTo(self.titleLabel)
                    make.top.equalTo(self.activityDisplayAndAdvanceLableView.snp.bottom).offset(2)
                }
            }
            // 价格

            var price = ""
            if data.minSalePrice == data.maxSalePrice {
                price = "￥\(String(format: "%.2f", data.minSalePrice))"
            } else {
                price = "￥\(String(format: "%.2f", data.minSalePrice))-\(String(format: "%.2f", data.maxSalePrice))"
            }
            let attributedPrice = NSMutableAttributedString(
                string: price)
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold15, range: NSRange(location: 1, length: price.count - 1))
            priceLabel.attributedText = attributedPrice
            titleLabel.text = data.appShowName
        }
    }

    /// 拼接处理图片url和视频url
    /// - Parameter images: 图片url
    /// - Returns: 图片url和视频url
    private func getImgAndVideoArray(images: [LifeBannerModel]) -> ([String], [String]) {
        var bannerArray = [String]()
        var videoArray = [String]()

        for value in data.videos {
            videoArray.append(value.mediaUrl ?? "")
        }

        for value in images {
            bannerArray.append(value.mediaUrl?.resizeImage(LifeLibraryRecommendMainCell.cardViewItmeWidth) ?? "")
        }

        if videoArray.count > 0 {
            bannerArray.insert(bannerArray.first ?? "", at: 0)
        }

        return (bannerArray, videoArray)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }

    private func layoutUI() {
        contentView.layer.cornerRadius = 8
        contentView.backgroundColor = .white

        advanceBuyLabel.font = UIFont.sRegular(7)
        contentView.addSubview(bgView)
        bgView.snp.makeConstraints { make in
            make.left.right.top.equalTo(self.contentView)
        }

        bgView.addSubview(videoView)
        bgView.addSubview(titleLabel)
        bgView.addSubview(activityDisplayAndAdvanceLableView)
        bgView.addSubview(priceLabel)
        bgView.addSubview(advanceBuyLabel)

        videoView.snp.makeConstraints { make in
            make.height.equalTo(self.contentView.snp.width)
            make.top.left.right.equalToSuperview()
        }

        activityDisplayAndAdvanceLableView.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.videoView.snp.bottom).offset(10)
            make.right.equalTo(self.titleLabel)
        }

//        self.advanceBuyLabel.snp.makeConstraints { make in
//            make.left.equalTo(self.titleLabel)
//            make.height.equalTo(self.activityDisplayLableView)
//            make.width.equalTo(33)
//            make.top.equalTo(self.videoView.snp.bottom).offset(10)
//        }
//
//        self.activityDisplayLableView.snp.makeConstraints { make in
//            make.right.equalTo(self.titleLabel)
//            make.left.equalTo(self.advanceBuyLabel.snp.right).offset(3)
//            make.height.equalTo(LifeLibraryRecommendSubView.activityHeight)
//            make.top.equalTo(self.videoView.snp.bottom).offset(LifeLibraryRecommendSubView.activityTop)
//        }

        priceLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.activityDisplayAndAdvanceLableView.snp.bottom).offset(2)
        }

        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(LifeLibraryRecommendSubView.titleSapce)
            make.right.equalToSuperview().offset(-LifeLibraryRecommendSubView.titleSapce)
            make.top.equalTo(self.priceLabel.snp.bottom).offset(3)
            make.bottom.equalToSuperview().offset(-11)
        }
    }

    @objc func imageViewClick(tapGes: UITapGestureRecognizer) {
        selectItmeBlock?(data)
    }

    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor.adapterColor("#C9C9C9").cgColor
        view.layer.shadowRadius = 5
        view.layer.shadowOpacity = 1
        view.layer.shadowOffset = CGSize(width: 0, height: 3)
        view.layer.cornerRadius = 5
        return view
    }()

    private lazy var videoView: VideoPlayView = { // 视频轮播
        let video = VideoPlayView(frame: CGRect.zero)
        video.parentVC = self
        video.layer.cornerRadius = 5
        video.layer.masksToBounds = true
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick(tapGes:)))
        video.addGestureRecognizer(tapGes)
        video.isUserInteractionEnabled = false
        return video
    }()

    private lazy var titleLabel = UILabel().then { label in
        label.numberOfLines = 2
        label.textColor = .black
        label.font = LifeLibraryRecommendSubView.titleFont
    }

    /// 活动
    private lazy var activityDisplayAndAdvanceLableView = ActivityDisplayAndAdvanceLableView().then { _ in
    }

    private lazy var priceLabel = UILabel().then { label in
        label.textColor = .xC50000
        label.font = LifeLibraryRecommendSubView.priceFont
    }

    private lazy var advanceBuyLabel = UILabel.advanceBuyLabel()

    private lazy var isFullscreen: Bool = false
}

extension LifeLibraryRecommendSubView: BMPlayerDelegate {
    func bmPlayer(player: BMPlayer, playerOrientChanged isFullscreen: Bool) {
        self.isFullscreen = isFullscreen
        if isFullscreen {
//            tableView.scrollToTop()
//            tableView.snp.remakeConstraints { (make) in
//                make.bottom.left.top.right.equalToSuperview()
//            }
//            bottomView.isHidden = true
//            videoView.scrolView.isScrollEnabled = false//禁止横向滚动
//            self.topView.shareShadowBtn.isHidden = true
//            self.topView.cartShadowBtn.isHidden = true
//            videoView.frame = CGRect(x: 0, y: 0, width: self.view.width, height: QWidthScreen)
//            tableView.tableHeaderView = videoView
//            tableView.isScrollEnabled = false//禁止表格滚动
//            videoView.scrolView.addSubview(videoView.videoContentView)//放在最顶部

        } else {
//            videoView.scrolView.insertSubview(videoView.videoContentView, at: 0)//放在最底部
//            self.videoView.scrolView.isScrollEnabled = true
//            self.topView.shareShadowBtn.isHidden = false
//            self.topView.cartShadowBtn.isHidden = false
//            self.videoView.frame = CGRect(x: 0, y: 0, width: self.view.width, height: kBookAplaViewh)
//            self.videoView.layoutIfNeeded()
//            self.tableView.tableHeaderView = self.videoView
//            self.tableView.isScrollEnabled = true
//            self.tableView.snp.remakeConstraints { (make) in
//                make.left.top.right.equalToSuperview()
//                make.bottom.equalTo(self.bottomView.snp.top)
//            }
//            self.bottomView.isHidden = false
        }
    }

    // Call back when playing state changed, use to detect is playing or not
    func bmPlayer(player: BMPlayer, playerIsPlaying playing: Bool) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerIsPlaying | playing - \(playing)")
    }

    // Call back when playing state changed, use to detect specefic state like buffering, bufferfinished
    func bmPlayer(player: BMPlayer, playerStateDidChange state: BMPlayerState) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerStateDidChange | state - \(state)")
    }

    // Call back when play time change
    func bmPlayer(player: BMPlayer, playTimeDidChange currentTime: TimeInterval, totalTime: TimeInterval) {
        //        print("| BMPlayerDelegate | playTimeDidChange | \(currentTime) of \(totalTime)")
    }

    // Call back when the video loaded duration changed
    func bmPlayer(player: BMPlayer, loadedTimeDidChange loadedDuration: TimeInterval, totalDuration: TimeInterval) {
        //        print("| BMPlayerDelegate | loadedTimeDidChange | \(loadedDuration) of \(totalDuration)")
    }
}
