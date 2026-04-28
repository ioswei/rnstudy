//
//  SIHomeKingKongCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.QWidthScreen
import UIKit

import SiSYPHEUIKit

import SiSYPHEUrlRoutes

public class SIHomeKingKongCell: CardCell<SIHomeKingKongModel> {
    override var model: SIHomeKingKongModel? {
        didSet {
            guard let model = model else { return }
            setupItemModels(models: model.kingKongList)
        }
    }

    /// 按钮数据
    lazy var itemModels = [SIHomeKingKongInfoModel]()

    /// 是否可以上报曝光埋点
    public var isBuryPoint: Bool = true

    private lazy var stackView = UIStackView().then {
        $0.spacing = SpacingMacro.spacing_s
        $0.distribution = .equalSpacing
        $0.alignment = .center
        $0.axis = .horizontal
        $0.backgroundColor = .clear
    }

    /// 主
    private lazy var mainView = UIScrollView().then {
        $0.backgroundColor = .clear
        $0.showsHorizontalScrollIndicator = false
        $0.clipsToBounds = false
    }

    override public func mounted() {
        layer.zPosition = 1000
    }

    override public func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(SIHomeKingKongCell.cellHeight())
        }

        mainView.addSubview(stackView)
    }

    // MARK: - 数据

    private func setupItemModels(models: [SIHomeKingKongInfoModel]) {
        itemModels = models
        for arrangedSubview in stackView.arrangedSubviews {
            stackView.removeArrangedSubview(arrangedSubview)
            arrangedSubview.removeFromSuperview()
        }
        setupItems()
    }

    public func setupItems() {
        /// 展示数量 - 屏宽
        let showNum = itemModels.count > 5 ? 5 : itemModels.count
        /// 默认4个按钮 内容宽度
        var stackWidth = QWidthScreen - SpacingMacro.spacing_m * 2.0
        /// 按钮间距
        let space = stackWidth / (showNum - 1).cgFloat

        if itemModels.count > 5 {
            let moreWidth = (SIHomeKingKongItem.itemSize().width + space) * (itemModels.count - 5).cgFloat
            stackWidth = stackWidth + moreWidth
        }

        stackView.snp.remakeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
            make.width.equalTo(stackWidth)
        }

        for (index, obj) in itemModels.enumerated() {
            let item = SIHomeKingKongItem(url: obj.imgUrl, title: obj.name)
            item.isRedPoint = obj.floatingRed
            stackView.addArrangedSubview(item)
            item.snp.makeConstraints { make in
                make.size.equalTo(SIHomeKingKongItem.itemSize())
            }
            item.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                self?.buryPoint(item: obj)
                /// 金刚区点击
                obj.linkType.linkJump(name: obj.skipName, skipValue: obj.skipValue, subSkipType: obj.subSkipType, pageName: "首页")
            }).disposed(by: self.rx.disposeBag)
            buryPointExposure(item: obj)
            if index == itemModels.count - 1 {
                isBuryPoint = false
            }
        }
    }

    /// 埋点(曝光)
    /// - Parameter itme: buryPoint
    private func buryPointExposure(item: SIHomeKingKongInfoModel) {
        if !isBuryPoint {
            return
        }
        /// 埋点
        /// 底部名称
        let name = item.name
        guard let number = itemModels.firstIndex(of: item) else { return }
        let JumpType = item.linkType.rawValue
        let JumpCode = item.skipValue.isEmpty ? item.subSkipValue : item.skipValue
        let JumpName = item.skipName
        Tracker.track(
            event: QBuryPoint.MainPageShardAreaButtonView,
            properties: [
                "ButtonName": name,
                "JumpType": JumpType,
                "JumpCode": JumpCode,
                "JumpName": JumpName,
                "DisplaySortNo": "\(number + 1)"
            ]
        )
    }

    /// 埋点
    /// - Parameter itme: buryPoint
    private func buryPoint(item: SIHomeKingKongInfoModel) {
        /// 埋点
        /// 底部名称
        let name = item.name
        guard let number = itemModels.firstIndex(of: item) else { return }
        let JumpType = item.linkType.rawValue
        let JumpCode = item.skipValue
        let JumpName = item.skipName
        Tracker.track(
            event: QBuryPoint.MainPageShardAreaButtonClick,
            properties: [
                "ButtonName": name,
                "JumpType": JumpType,
                "JumpCode": JumpCode,
                "JumpName": JumpName,
                "DisplaySortNo": "\(number + 1)"
            ]
        )
    }

    /// cell高度
    class func cellHeight() -> CGFloat {
        return SIHomeKingKongItem.itemSize().height + SpacingMacro.spacing_xs
    }
}

// MARK: - 首页金刚区按钮

class SIHomeKingKongItem: UIView {
    /// 红点🔴
    private var redPoint = UIView().then {
        $0.cornerRadius = 3
        $0.backgroundColor = .color_background_brand_tertiary_6
//        $0.si.boderColor(.white, boderWidth: 1)
        $0.isHidden = true
    }

    private var icon = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.clipsToBounds = true
    }

    /// 是否显示红点
    public var isRedPoint: Bool = false {
        didSet {
            redPoint.isHidden = !isRedPoint
        }
    }

    init(icon: UIImage, title: String) {
        super.init(frame: .zero)
        self.icon.image = icon
        backgroundColor = .white
        viewLayout()
    }

    init(url: String, title: String) {
        super.init(frame: .zero)
        icon.si.loadImagePath(path: url, placeholder: UIImage(named: "home_king_place"))
        backgroundColor = .white
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        addSubviews([icon])
        icon.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }

        addSubview(redPoint)
        redPoint.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 6, height: 6))
            make.top.equalToSuperview().offset(7.sfit)
            make.right.equalToSuperview().inset(8.5.sfit)
        }
    }

    /// 金刚按钮size
    class func itemSize() -> CGSize {
        return CGSize(width: 62.sfit, height: 62.sfit)
    }
}
