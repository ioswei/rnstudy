//
//  ImageShadowBaseView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/10.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import Then
import UIKit

/// 书封大小设定
class ImageShadowSizeConfig {
    /// 宽高比例
    static let bookRatio: CGFloat = 80.0 / 120.0
    static let childrenRatio: CGFloat = 100.0 / 118.0
    static let culturalRatio: CGFloat = 1

    /// 根据书本比例获取宽度
    /// - Parameter height: 高度
    /// - Returns: 宽度
    static func bookWidth(height: CGFloat) -> CGFloat {
        return height * ImageShadowSizeConfig.bookRatio
    }

    /// 根据书本比例获取高度
    /// - Parameter width: 宽度
    /// - Returns: 高度
    static func bookHeight(width: CGFloat) -> CGFloat {
        return width / ImageShadowSizeConfig.bookRatio
    }

    /// 根据少儿图书比例获取宽度
    /// - Parameter height: 高度
    /// - Returns: 宽度
    static func childrenWidth(height: CGFloat) -> CGFloat {
        return height * ImageShadowSizeConfig.childrenRatio
    }

    /// 根据少儿图书比例获取高度
    /// - Parameter width: 宽度
    /// - Returns: 高度
    static func childrenHeight(width: CGFloat) -> CGFloat {
        return width / ImageShadowSizeConfig.childrenRatio
    }

    /// 根据文创比例获取宽度
    /// - Parameter height: 高度
    /// - Returns: 宽度
    static func culturalWidth(height: CGFloat) -> CGFloat {
        return height
    }

    /// 根据文创比例获取高度
    /// - Parameter height: 宽度
    /// - Returns: 高度
    static func culturalHeight(width: CGFloat) -> CGFloat {
        return width
    }

    /// 根据商品类型、和商品显示高度获取显示宽度
    /// - Parameters:
    ///   - height: 高度
    ///   - spuType: spuType类型
    /// - Returns: 宽度
    static func goodsWidth(height: CGFloat, spuType: Int) -> CGFloat {
        if spuType == 1 || spuType == 4 { // 书类商品
            return height * ImageShadowSizeConfig.bookRatio
        }
        return height
    }

    /// 根据商品类型、和商品显示高度获取显示宽度
    /// - Parameters:
    ///   - width: 宽度
    ///   - spuType: spuType类型
    /// - Returns: 高度
    static func goodsHeight(width: CGFloat, spuType: Int) -> CGFloat {
        if spuType == 1 || spuType == 4 { // 书类商品
            return width / ImageShadowSizeConfig.bookRatio
        }
        return width
    }
}

class ImageShadowConfig {
    /// 书本轻阴影
    static let bookLight: ShadowLayerType = .init(radius: 0,
                                                  shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                                  offsetSize: CGSize(width: 0, height: 4),
                                                  shadowRadius: 4,
                                                  opacity: 0.6)

    /// 书本重阴影
    static let bookWeight: ShadowLayerType = .init(radius: 0,
                                                   shadowColor: UIColor.adapterColor("#808080").withAlphaComponent(0.7),
                                                   offsetSize: CGSize(width: 4.fit, height: 4.fit),
                                                   shadowRadius: 2.5,
                                                   opacity: 1)

    /// 少儿
    static let children: ShadowLayerType = .init(radius: 8,
                                                 shadowColor: UIColor.adapterColor("#7A7A7A").withAlphaComponent(0.15),
                                                 offsetSize: CGSize(width: 0, height: 4),
                                                 shadowRadius: 6,
                                                 opacity: 1)

    /// 文创轻阴影
    static let culturalLight: ShadowLayerType = .init(radius: 8,
                                                      shadowColor: UIColor.adapterColor("#7A7A7A").withAlphaComponent(0.24),
                                                      offsetSize: CGSize(width: 0, height: 4),
                                                      shadowRadius: 4,
                                                      opacity: 1)

    /// 文创重阴影
    static let culturalWeight: ShadowLayerType = .init(radius: 2,
                                                       shadowColor: UIColor.adapterColor("#808080").withAlphaComponent(0.7),
                                                       offsetSize: CGSize(width: 4.fit, height: 4.fit),
                                                       shadowRadius: 2.5,
                                                       opacity: 1)
    /// 订单书本
    static let orderBook = ShadowLayerType(radius: 2,
                                           shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                           offsetSize: CGSize(width: 0, height: 4),
                                           shadowRadius: 4,
                                           opacity: 0.6)

    /// 订单文创
    static let orderCultural = ShadowLayerType(radius: 4,
                                               shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                               offsetSize: CGSize(width: 0, height: 4),
                                               shadowRadius: 4,
                                               opacity: 0.6)

    /// 科幻月
    static let scienceFiction = ShadowLayerType(radius: 0,
                                                shadowColor: UIColor.adapterColor("#000000").withAlphaComponent(0.2),
                                                offsetSize: CGSize(width: 4, height: 4),
                                                shadowRadius: 14,
                                                opacity: 1)

    /// 阅历主页
    static let calendarBook = ShadowLayerType(radius: 0,
                                              shadowColor: UIColor.adapterColor("#000000").withAlphaComponent(0.4),
                                              offsetSize: CGSize(width: 2, height: 2),
                                              shadowRadius: 2.5,
                                              opacity: 1)
}

enum ImageCommodityScene {
    case normal
    case children
}

struct ShadowLayerType {
    var radius: CGFloat = 0
    var shadowColor: UIColor = .adapterColor("#7A7A7A", 0.7)
    var offsetSize: CGSize = .init(width: 1, height: 1)
    var shadowRadius = 1.9
    var opacity: Float = 1
    init(radius: CGFloat, shadowColor: UIColor, offsetSize: CGSize, shadowRadius: CGFloat, opacity: Float) {
        self.radius = radius
        self.shadowColor = shadowColor
        self.offsetSize = offsetSize
        self.shadowRadius = shadowRadius
        self.opacity = opacity
    }
}

enum ImageShadowBaseViewStyle {
    case large // 8px 2 少儿使用
    case high // 大于48x74
    case low // 48x74 8
    case travelCustom // ?
    case newMall // 2px 5
    case newChildren // 新品少儿
    case newLife // 新品文创 1
    case messageComment // 1
    case booksingle // 1
    case UGCSingle // 单书摘 1
    case UGCBook // 广场 2
    case none // 无阴影
    case calendar // 阅历 3
    case rank // 新书排行榜 1
    case themeRank // 主题排行榜 1
    case themeRankNone // 主题排行榜 3
    case storeDetail // 镜像店铺 6
    case drawingTopic // 画题 1

    var shadowLayerType: ShadowLayerType {
        switch self {
        case .large:
            return ShadowLayerType(radius: 8,
                                   shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                   offsetSize: CGSize(width: 0, height: 8),
                                   shadowRadius: 8,
                                   opacity: 0.6)
        case .high:
            return ShadowLayerType(radius: 4,
                                   shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                   offsetSize: CGSize(width: 0, height: 4),
                                   shadowRadius: 4, opacity: 0.6)
        case .low:
            return ShadowLayerType(radius: 3,
                                   shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                   offsetSize: CGSize(width: 0, height: 3),
                                   shadowRadius: 3, opacity: 0.6)
        case .travelCustom:
            return ShadowLayerType(radius: 3,
                                   shadowColor: UIColor.adapterColor("#DFDFDF"),
                                   offsetSize: CGSize(width: 0, height: 0),
                                   shadowRadius: 3, opacity: 1)
        case .newMall:
            return ShadowLayerType(radius: 2.fit,
                                   shadowColor: UIColor.adapterColor("#808080").withAlphaComponent(0.7),
                                   offsetSize: CGSize(width: 4.fit, height: 4.fit), shadowRadius: 2.5,
                                   opacity: 1)
        case .newChildren:
            return ShadowLayerType(radius: 8,
                                   shadowColor: UIColor.adapterColor("#7A7A7A", 0.15),
                                   offsetSize: CGSize(width: 0, height: 7),
                                   shadowRadius: 11,
                                   opacity: 1)
        case .newLife:
            return ShadowLayerType(radius: 4,
                                   shadowColor: UIColor.adapterColor("#7A7A7A", 0.15),
                                   offsetSize: CGSize(width: 0, height: 4),
                                   shadowRadius: 7,
                                   opacity: 1)
        case .messageComment:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                   offsetSize: CGSize(width: 0, height: 2),
                                   shadowRadius: 2,
                                   opacity: 0.6)
        case .booksingle:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.adapterColor("#5b5b5b").withAlphaComponent(0.7),
                                   offsetSize: CGSize(width: -2, height: 2),
                                   shadowRadius: 2,
                                   opacity: 1)
        case .UGCSingle:
            return ShadowLayerType(radius: 2.fit,
                                   shadowColor: UIColor.adapterColor("#BAAD91"),
                                   offsetSize: CGSize(width: 0, height: 4),
                                   shadowRadius: 12,
                                   opacity: 1)
        case .UGCBook:
            return ShadowLayerType(radius: 1,
                                   shadowColor: UIColor.adapterColor("#7A7A7A", 0.7),
                                   offsetSize: CGSize(width: 1, height: 1),
                                   shadowRadius: 1.9,
                                   opacity: 1)
        case .calendar:
            return ShadowLayerType(radius: 0,
                                   shadowColor: UIColor.adapterColor("#000000", 0.3),
                                   offsetSize: CGSize(width: 2, height: 2),
                                   shadowRadius: 4,
                                   opacity: 1)
        case .rank:
            return ShadowLayerType(radius: 4,
                                   shadowColor: UIColor.adapterColor("#0C0C0C", 0.7),
                                   offsetSize: CGSize(width: 4, height: 4),
                                   shadowRadius: 5,
                                   opacity: 1)
        case .themeRank:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.adapterColor("#000000", 1.0),
                                   offsetSize: CGSize(width: 0, height: -4),
                                   shadowRadius: 8, opacity: 1)
        case .storeDetail:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.adapterColor("#808080", 0.7),
                                   offsetSize: CGSize(width: 4, height: 4),
                                   shadowRadius: 5,
                                   opacity: 1)
        case .drawingTopic:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.adapterColor("#000000", 0.3),
                                   offsetSize: CGSize(width: 4, height: 4),
                                   shadowRadius: 5,
                                   opacity: 1)
        case .themeRankNone:
            return ShadowLayerType(radius: 2,
                                   shadowColor: UIColor.clear,
                                   offsetSize: CGSize(width: 0, height: 0),
                                   shadowRadius: 0,
                                   opacity: 1)
        case .none:
            return ShadowLayerType(radius: 0,
                                   shadowColor: UIColor.adapterColor("#707070").withAlphaComponent(0.24),
                                   offsetSize: CGSize(width: 0, height: 0),
                                   shadowRadius: 0,
                                   opacity: 0.6)
        }
    }
}

class ImageShadowBaseView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        backgroundView.layer.shadowPath = UIBezierPath(rect: bounds).cgPath
    }

    func viewLayout() {
        isSkeletonable = true
        backgroundColor = .clear
        addSubview(backgroundView)
        backgroundView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        addSubview(coverImageView)
        coverImageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        addShadow(shadowLayerType: style)
        for subview in subviews {
            subview.isSkeletonable = true
        }

        addSubview(tagLabel)
        tagLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(8.fit)
            make.size.equalTo(CGSize(width: 28, height: 13).fit)
        }
    }

    let backgroundView = UIView().then { view in
        view.isHiddenWhenSkeletonIsActive = true
    }

    lazy var coverImageView = ImageCommodityView().then { imageView in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.store_goods_pld()
        imageView.tag = 19999
    }

    /// 打标view
    lazy var tagLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(9).fit, title: "", fontColor: .white)
        label.textAlignment = .center
        label.backgroundColor = .adapterColor("#D81616")
        label.isHidden = true
    }

    var style: ShadowLayerType = ImageShadowBaseViewStyle.high.shadowLayerType {
        didSet {
            addShadow(shadowLayerType: style)
        }
    }

    /// 设置阴影
    /// - Parameters:
    ///   - style: = high 当书本宽高大于48x74 = low  当书本宽高小于48x74
    func addShadow(shadowLayerType: ShadowLayerType = ImageShadowBaseViewStyle.high.shadowLayerType) {
        coverImageView.si.viewRadius(style.radius)
        backgroundView.cornerRadius = style.radius
        backgroundView.addShadow(ofColor: style.shadowColor,
                                 radius: style.shadowRadius,
                                 offset: style.offsetSize,
                                 opacity: style.opacity)
    }

    /// 初始化tag标签
    func setupTagInfo(operationType: GoodsOperationType) {
        switch operationType {
        case .hot:
            tagLabel.isHidden = false
            tagLabel.text = "人气"
        case .new:
            tagLabel.isHidden = false
            tagLabel.text = "新品"
        case .none:
            tagLabel.text = ""
            tagLabel.isHidden = true
        }
    }

    /// 初始化tag标签
    func setupTagString(tagName: String) {
        tagLabel.isHidden = false
        tagLabel.text = tagName
        let width = tagName.si.widthForComment(font: .xMedium(9).fit)
        tagLabel.snp.remakeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(8.fit)
            make.size.equalTo(CGSize(width: width + 16.fit, height: 15.fit))
        }
    }

    @objc func exp_loadImagePath(path: String?,
                                 placeholder: UIImage? = UIImage(named: "store_goods_pld"),
                                 _ cache: Bool = true,
                                 isAddPercentEncoding: Bool = true, imageBack: ((UIImage?) -> Void)? = nil)
    {
        var urlString = path ?? ""
        if urlString.containsChineseCharacters && isAddPercentEncoding {
            urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        }
        let url = URL(string: urlString)
        if cache {
            coverImageView.kf.setImage(
                with: url,
                placeholder: placeholder,
                options: [
                    .transition(.fade(0.25)),
                ]
            ) { [weak self] result in
                if self?.coverImageView.commodityScene == .children {
                    self?.coverImageView.contentMode = .scaleAspectFill
                    return
                }
                logger.debug("图片链接地址：\(urlString)")
                switch result {
                case let .success(imageResult):
                    let size = imageResult.image.size
                    if size.width >= size.height {
                        self?.coverImageView.contentMode = .scaleAspectFit
                    } else {
                        self?.coverImageView.contentMode = .scaleAspectFill
                    }
                    imageBack?(imageResult.image)
                default:
                    self?.coverImageView.contentMode = .scaleAspectFill
                    imageBack?(nil)
                }
            }
        } else {
            coverImageView.kf.setImage(with: url, placeholder: placeholder, options: [.transition(.fade(0.25)), .forceRefresh]) { [weak self] result in
                if self?.coverImageView.commodityScene == .children {
                    self?.coverImageView.contentMode = .scaleAspectFill
                    return
                }
                switch result {
                case let .success(imageResult):
                    let size = imageResult.image.size
                    if size.width >= size.height {
                        self?.coverImageView.contentMode = .scaleAspectFit
                    } else {
                        self?.coverImageView.contentMode = .scaleAspectFill
                    }
                    imageBack?(imageResult.image)
                default:
                    self?.coverImageView.contentMode = .scaleAspectFill
                    imageBack?(nil)
                }
            }
        }
        if placeholder == R.image.virtual_incentive_order() ||
            placeholder == R.image.virtual_incentive_list()
        {
            backgroundView.isHidden = true
        } else {
            backgroundView.isHidden = false
        }
    }
}

class ImageCommodityView: UIImageView {
    /// 封面场景
    var commodityScene: ImageCommodityScene = .normal {
        didSet {
            if commodityScene == .children {
                contentMode = .scaleAspectFill
            }
        }
    }

    override var image: UIImage? {
        didSet {
            backgroundColor = .white
        }
    }

    /// 添加封面图边框
    /// - Parameters:
    ///   - color: 颜色
    ///   - width: 宽度
    func addBorder(color: UIColor? = nil, width: CGFloat = 0.5) {
        if let color = color {
            layer.borderColor = color.cgColor
        } else {
            layer.borderColor = UIColor(hex: 0xD1D1D1)!.cgColor
        }
        layer.borderWidth = width
    }
}
