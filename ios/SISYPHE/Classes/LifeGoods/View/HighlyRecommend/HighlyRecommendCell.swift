//
//  HighlyRecommendCell.swift
//  SISYPHE
//
//  Created by Link on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class HighlyRecommendCell: UITableViewCell {
    var isFullscreen: Bool = false
    var playVideoCellClick: Function? {
        didSet {
            videoView.playVideoCellClick = playVideoCellClick
        }
    }

    var jumpToDetailBlock: (() -> Void)? {
        didSet {
            videoView.jumpToDetailBlock = jumpToDetailBlock
        }
    }

    var lifeAddCartBlock: Function?
    var lifeBuyBlock: Function?

    let tagTitleColors: [UIColor] = [.adapterColor("#A66C21"), .x046626, .adapterColor("#B01616"), .adapterColor("#155993"), .adapterColor("#7B55B3")]
    let tagBackColors: [UIColor] = [.adapterColor("##EEB56B", 0.1), .adapterColor("#ECF4F0"), .adapterColor("#FAF2F2"), .adapterColor("#E3F2FF"), .adapterColor("#F3EEFB")]

    var model: LifeModel = LifeModel() {
        didSet {
            let paramsArray = getImgAndVideoArray()
            videoView.adaptData(paramsArray.0, paramsArray.1.first ?? "")

            goodPv = model.pv

            nameLabel.text = model.appShowName
            if model.spuAdvanceSale == 0 {
                advanceBuyLabel.isHidden = true
                activityDisplayLableView.snp.remakeConstraints { make in
                    make.left.equalTo(priceLabel.snp.right).offset(8)
                    make.right.equalTo(-16)
                    make.centerY.equalTo(priceLabel)
                }
                buyButton.setTitle("立即购买", for: .normal)
            } else {
                advanceBuyLabel.isHidden = false
                activityDisplayLableView.snp.makeConstraints { make in
                    make.left.equalTo(advanceBuyLabel.snp.right).offset(4)
                    make.right.equalTo(-16)
                    make.centerY.equalTo(priceLabel)
                }
                buyButton.setTitle("预售购买", for: .normal)
            }

            activityDisplayLableView.models = model.goodsActivityDTOS
            let count = model.goodsActivityDTOS?.count ?? 0
            activityDisplayLableView.isHidden = count > 0 ? false : true

            if model.minSalePrice == model.maxSalePrice {
                priceLabel.text = String(format: "%.2f", model.minSalePrice)
            } else {
                priceLabel.text = String(format: "%.2f-%.2f", model.minSalePrice, model.maxSalePrice)
            }

            tagView.removeSubviews()
            if model.lightSpots.count != 0 {
                lineView.snp.makeConstraints { make in
                    make.left.right.equalTo(nameLabel)
                    make.top.equalTo(tagView.snp.bottom).offset(10)
                    make.height.equalTo(1)
                }
                setupTags()
            } else {
                lineView.snp.remakeConstraints { make in
                    make.left.right.equalTo(nameLabel)
                    make.top.equalTo(tagView.snp.top).offset(4)
                    make.height.equalTo(1)
                }
                tagView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
            }
        }
    }

    var goodPv = "0" {
        didSet {
            model.pv = goodPv
            if goodPv == "0" {
                likeButton.isHidden = true
            } else {
                likeButton.isHidden = false
                likeButton.setTitle("\(goodPv)人感兴趣", for: .normal)
            }
        }
    }

    func setupTags() {
        var x: CGFloat = 0
        var y: CGFloat = 0
        let height: CGFloat = 21.fit

        var preCell = UIButton()
        for (index, spotString) in model.lightSpots.enumerated() {
            let titleWidth = NSString(string: spotString).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: 16.0.fit),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(11.fit)],
                context: nil
            ).width
            let width = titleWidth + 24.fit
            let maxX = x + width
            if maxX > QWidthScreen - 40 {
                x = 0
                y = y + height + 6.fit
                if y > (height + 6.fit) {
                    break
                }
            }
            let frame = CGRect(x: x, y: y, width: titleWidth + 24.fit, height: height)
            x = x + width + 6.fit

            let i = index % 5

            let cellButton = UIButton(frame: frame)
            cellButton.qk.setProperty(font: .xRegular(11.fit), title: spotString, fontColor: tagTitleColors[i])
            cellButton.backgroundColor = tagBackColors[i]
            cellButton.tag = index
            cellButton.isUserInteractionEnabled = false
            cellButton.cornerRadius = height * 0.5
            preCell = cellButton
            tagView.addSubview(cellButton)
        }

        tagView.snp.updateConstraints { make in
            make.height.equalTo(preCell.bottom)
        }
    }

    func setupUI() {
        contentView.addSubview(backShadowView)
        backShadowView.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.right.equalTo(-8)
            make.top.equalTo(6)
            make.bottom.equalTo(-6)
        }

        backShadowView.addSubviews([videoView, priceTag, priceLabel, originalLabel, advanceBuyLabel, activityDisplayLableView])
        videoView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(videoView.snp.width)
        }

        priceTag.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.top.equalTo(videoView.snp.bottom).offset(8.fit)
            make.height.equalTo(28.fit)
        }

        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(priceTag.snp.right)
            make.top.equalTo(videoView.snp.bottom).offset(8.fit)
            make.height.equalTo(28.fit)
        }

        originalLabel.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(5.fit)
            make.centerY.equalTo(priceLabel)
            make.height.equalTo(20.fit)
        }

        // 预售标识
        backShadowView.addSubview(advanceBuyLabel)
        advanceBuyLabel.snp.makeConstraints { make in
            make.width.equalTo(48.fit)
            make.height.equalTo(16.fit)
            make.left.equalTo(priceLabel.snp.right).offset(8.fit)
            make.centerY.equalTo(priceLabel)
        }

        backShadowView.addSubview(activityDisplayLableView)
        activityDisplayLableView.snp.makeConstraints { make in
            make.left.equalTo(advanceBuyLabel.snp.right).offset(4.fit)
            make.right.equalTo(-16.fit)
            make.centerY.equalTo(priceLabel)
        }

        backShadowView.addSubview(nameLabel)
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.right.equalTo(-16.fit)
            make.top.equalTo(priceLabel.snp.bottom).offset(5.fit)
        }

        backShadowView.addSubview(tagView)
        tagView.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.right.equalTo(-12.fit)
            make.top.equalTo(nameLabel.snp.bottom).offset(5.fit)
            make.height.equalTo(0)
        }

        backShadowView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.right.equalTo(nameLabel)
            make.top.equalTo(tagView.snp.bottom).offset(10.fit)
            make.height.equalTo(1)
        }

        backShadowView.addSubviews([likeButton, buyButton, cartButton])
        buyButton.snp.makeConstraints { make in
            make.right.equalTo(-16.fit)
            make.top.equalTo(lineView.snp.bottom).offset(9.5.fit)
            make.size.equalTo(CGSize(width: 99, height: 34).fit)
            make.bottom.equalTo(-16.fit)
        }

        cartButton.snp.makeConstraints { make in
            make.right.equalTo(buyButton.snp.left)
            make.centerY.equalTo(buyButton)
            make.size.equalTo(CGSize(width: 44, height: 34).fit)
        }

        likeButton.snp.makeConstraints { make in
            make.left.equalTo(14.fit)
            make.centerY.equalTo(buyButton)
        }
        likeButton.si.imagePosition(at: .left, space: 4.fit)
    }

    func getImgAndVideoArray() -> ([String], [String]) {
        var bannerArray = [String]()
        var videoArray = [String]()

        for value in model.videos {
            videoArray.append(value.mediaUrl ?? "")
        }

        for value in model.bannerImage {
            bannerArray.append(value.mediaUrl ?? "")
        }

        if videoArray.count > 0 {
            bannerArray.insert(bannerArray.first ?? "", at: 0)
        }

        return (bannerArray, videoArray)
    }

    func starPlayVideo() {
        if model.videos.count == 0 || videoView.scrolView.contentOffset.x >= QWidthScreen - 40 {
            return
        }
        videoView.videoContentView.playBtnClick()
    }

    func stopPlayVideo() {
        if model.videos.count == 0 {
            return
        }
        videoView.videoContentView.stopPlayVideo()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    /// 加入购物车
    @objc func addCartAction() {
        lifeAddCartBlock?()
    }

    /// 立即购买
    @objc func buyAction() {
        lifeBuyBlock?()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        setupUI()
        selectionStyle = .none
        backgroundColor = .clear
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    let lineView = UIView().then { lineV in
        lineV.backgroundColor = .xF0F0F0
    }

    lazy var priceTag = UILabel().then { label in
        label.qk.setProperty(font: .sBold(18.fit), title: "¥", fontColor: .xC50000)
    }

    lazy var priceLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(20.fit), title: "500", fontColor: .xC50000)
    }

    lazy var originalLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14.fit), title: "50", fontColor: UIColor.adapterColor("#000000", 0.25))
        label.isHidden = true
    }

    lazy var backShadowView: UIView = UIView().then { view in
        view.backgroundColor = .white
        view.si.addShadowRoundCorner(corner: 12)
    }

    lazy var videoView: ListVideoPlayView = { // 视频轮播
        let video = ListVideoPlayView(frame: CGRect.zero)
        video.cornerRadius = 12
        video.parentVC = self
        /// 点击视频跳转详情页
        video.clickToDetail = { [weak self] in
            guard let self = self else { return }
            let goods = self.model
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "重磅推荐")
            QLink.linkGoodsVC(from: vcModel)
        }
        return video
    }()

    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
        label.isHiddenWhenSkeletonIsActive = true
        let model = ProductActivityModel()
        model.frontDisplayLabel = "满200元减20元"
        label.models = [model]
    }

    lazy var nameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(16.fit), title: "惜福系列珍藏时礼阅历惜福系列珍藏时礼阅历珍藏时礼阅历", fontColor: .black)
        label.numberOfLines = 2
    }

    /// 标签view
    lazy var tagView = UIView().then { _ in
    }

    lazy var likeButton = NoHighlightButton().then { button in
        button.qk.setProperty(font: .xRegular(12.fit), title: "102人感兴趣", fontColor: .x7A7A7A)
        button.setImage(R.image.life_recommend_like(), for: .normal)
    }

    lazy var cartButton = NoHighlightButton().then { button in
        button.frame = CGRect(x: 0, y: 0, width: 44.fit, height: 34.fit)
        button.setImage(ImageFromViewManager.instance.cartMediumWhite, for: .normal)
        button.backgroundColor = .adapterColor("#D7A462")
        button.addTarget(self, action: #selector(addCartAction), for: .touchUpInside)
        button.si.roundCorners([.topLeft, .bottomLeft], radius: 17.fit)
    }

    lazy var buyButton = NoHighlightButton().then { button in
        button.frame = CGRect(x: 0, y: 0, width: 99.fit, height: 34.fit)
        button.qk.setProperty(font: .xMedium(12).fit, title: "立即购买", fontColor: .white)
        button.backgroundColor = .x046626
        button.addTarget(self, action: #selector(buyAction), for: .touchUpInside)
        button.si.roundCorners([.topRight, .bottomRight], radius: 17.fit)
    }
   
    var advanceBuyLabel: UILabel = UILabel.advanceBuyLabel()

    deinit {
        print("cell销毁")
    }
}

extension HighlyRecommendCell: BMPlayerDelegate {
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
