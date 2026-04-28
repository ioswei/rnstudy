//
//  SIHeavyweightListSmallCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SIHeavyweightListSmallCell: BaseCollectionCell {
    private var gradientLayer: CAGradientLayer?
    /// 数据
    var busterModel = SIHeavyweightAggModel() {
        didSet {
            if oldValue == busterModel {
                return
            }
            titleLabel.text = busterModel.title
            if busterModel.noSalesStatus == .noTime {
                timeLabel.text = "\(busterModel.releaseMonth)月敬请期待"
            } else {
                timeLabel.text = "\(busterModel.releaseShowTime)发售"
            }
            wantLabel.text = "\(busterModel.wantedNum)人想要"
            playImageView.isHidden = busterModel.videoUrl?.isEmpty ?? true ? true : false
            titleLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
            timeLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
            wantLabel.textColor = busterModel.textColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
            coverImaeView.si.loadImagePath(path: busterModel.imageUrl, placeholder: UIImage(named: "blockbuster_placeholder"))
//            coverImaeView.si.loadImagePath(path: busterModel.imageUrl)
            gradientLayer?.removeFromSuperlayer()
            let topLayer = CAGradientLayer().then { layer in
                layer.frame = gradientLayerView.bounds
                layer.locations = [0, NSNumber(value: 38 / 80.0), 1]
                layer.colors = [UIColor.adapterColor(busterModel.backgroundColor).withAlphaComponent(0).cgColor,
                                UIColor.adapterColor(busterModel.backgroundColor).cgColor,
                                UIColor.adapterColor(busterModel.backgroundColor).cgColor]
            }
            gradientLayerView.layer.addSublayer(topLayer)
            gradientLayer = topLayer
            setupTags()
        }
    }

    override func viewLayout() {
        contentView.backgroundColor = .white
        contentView.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.06).cgColor
        contentView.layer.shadowOpacity = 1
        contentView.layer.shadowRadius = SpacingMacro.radius_m
        contentView.layer.shadowOffset = CGSize(width: 0, height: 1)

        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        containerView.addSubview(coverImaeView)
        containerView.addSubview(playImageView)
        coverImaeView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 42.sfit, right: 0))
        }
        playImageView.snp.makeConstraints { make in
            make.center.equalTo(coverImaeView)
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
        }
        containerView.addSubview(gradientLayerView)
        containerView.addSubview(tagsModuleView)
        containerView.addSubview(timeLabel)
        containerView.addSubview(wantLabel)
        containerView.addSubview(titleLabel)

        gradientLayerView.frame = CGRect(x: 0, y: SIHeavyweightListSmallCell.cellSize().height - 80.sfit, width: SIHeavyweightListSmallCell.cellSize().width, height: 80.sfit)
//        gradientLayerView.snp.makeConstraints { make in
//            make.bottom.left.right.equalToSuperview() // 渐变颜色 38
//            make.height.equalTo(80.sfit)
//        }
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        wantLabel.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        tagsModuleView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.bottom.equalTo(timeLabel.snp.top).offset(-SpacingMacro.spacing_xxs)
            make.height.equalTo(14.sfit)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.bottom.equalTo(tagsModuleView.snp.top).offset(-SpacingMacro.spacing_xxs)
        }
//        let topLayer = CAGradientLayer().then { layer in
//            layer.frame = gradientLayerView.bounds
//            layer.locations = [0, NSNumber(value: 38 / 80.0), 1]
//        }
//        gradientLayerView.layer.addSublayer(topLayer)
//        gradientLayer = topLayer
        layoutIfNeeded()
    }

    /// 更新想要数据
    /// - Parameter itemModel: 更新想要数据
    func updateWanted(_ itemModel: SIHeavyweightAggModel) {
        wantLabel.text = "\(busterModel.wantedNum)人想要"
    }

    /// 设置底部标签
    private func setupTags() {
        tagsModuleView.removeSubviews()
        if busterModel.saleTagList.count == 0 {
            return
        }
        var lastLabel: PaddingLabel?
        // 显示宽度
        let showWidth: CGFloat = SIHeavyweightListSmallCell.cellSize().width - SpacingMacro.spacing_xs * 2
        var lastEndX: CGFloat = 0.0
        let space: CGFloat = SpacingMacro.spacing_xxs
        busterModel.saleTagList.forEach { item in
            let tagLabel = PaddingLabel(text: "\(item) ")
            tagLabel.textColor = busterModel.textColor == 1 ? .xWhite(0.7) : .xBlack(0.7)
            tagLabel.font = .font_label_05_400()
            tagLabel.textAlignment = .center
            tagLabel.backgroundColor = busterModel.textColor == 1 ? .xWhite(0.1) : .xBlack(0.1)
            tagLabel.textInsets = UIEdgeInsets(horizontal: SpacingMacro.spacing_xxxs, vertical: 0)
            tagLabel.si.viewRadius(SpacingMacro.radius_s)
            tagsModuleView.addSubview(tagLabel)
            let tagWidth = min(showWidth, item.si.widthForComment(font: .font_label_04_400()) + SpacingMacro.spacing_xxxs * 2.0)
            if let last = lastLabel {
                if lastEndX + space >= showWidth || lastEndX + space + tagWidth >= showWidth {
                    return
                }
                tagLabel.snp.makeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalTo(last.snp.right).offset(space)
                    make.width.equalTo(tagWidth)
                }
            } else {
                tagLabel.snp.makeConstraints { make in
                    make.left.top.bottom.equalToSuperview()
                    make.width.equalTo(tagWidth)
                }
            }
            lastEndX = tagWidth + lastEndX
            lastLabel = tagLabel
        }
    }

    class func cellSize() -> CGSize {
        return CGSize(width: floor(179.sfit), height: 237.sfit)
    }

    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.cornerRadius = 4.sfit
        view.clipsToBounds = true
        return view
    }()

    /// coverImaeView
    private lazy var coverImaeView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        return view
    }()

    /// 渐变层
    private lazy var gradientLayerView: UIView = {
        let view = UIView()
        return view
    }()

    private lazy var tagsModuleView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()

    /// 标题
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siContentVerticalLabel(.font_title_serif_03_600(), textColor: .color_text_icon_white_1, text: "河边的错误")
        return label
    }()

    /// 发售时间
    private lazy var timeLabel: SILabel = {
        let label = SILabel.siContentVerticalLabel(.font_label_05_400(), textColor: .color_text_icon_white_3.withAlphaComponent(0.6), text: "1月2日发售")
        return label
    }()

    /// 想要
    private lazy var wantLabel: SILabel = {
        let label = SILabel.siContentVerticalLabel(.font_label_05_400(), textColor: .color_text_icon_white_3.withAlphaComponent(0.6), text: "3781人想要")
        return label
    }()

    /// 播放图片
    private lazy var playImageView: UIImageView = {
        let imageView = UIImageView(image: R.image.pub_video_play())
        return imageView
    }()
}
