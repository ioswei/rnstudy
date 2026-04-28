//
//  SIHomeHeaderCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/8.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public protocol SIHomeHeaderCellDelegate: CardCellDelegate {
    func cell(_ cell: SIHomeHeaderCell, moreWith model: SIHomeHeaderModel)
}

public class SIHomeHeaderCell: CardCell<SIHomeHeaderModel> {
    static let headerMarginTop = SpacingMacro.spacing_xxl
    static let headerMainHeight = 26.sfit
    static let headerHeight = headerMarginTop + UIFont.font_title_serif_02_600().lineHeight

    weak var delegate: SIHomeHeaderCellDelegate? {
        baseDelegate as? SIHomeHeaderCellDelegate
    }

    override var model: SIHomeHeaderModel? {
        didSet {
            guard let model = model else { return }
            titleLabel.text = model.title
            moreButton.isHidden = model.hasMore ? false : true
        }
    }

    public lazy var mainView = UIView().then {
        $0.backgroundColor = .clear
    }

    override public func viewLayout() {
        contentView.backgroundColor = .white
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(SIHomeHeaderCell.headerHeight)
        }

        mainView.addSubviews([titleLabel, moreButton])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SIHomeHeaderCell.headerMarginTop)
        }

        moreButton.snp.makeConstraints { make in
            make.bottom.equalTo(titleLabel.snp.bottom)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
    }

    @objc func moreAction() {
        if let model = model {
            delegate?.cell(self, moreWith: model)
        }
    }

    fileprivate let titleLabel = SILabel.siContentVerticalLabel(.font_title_serif_02_600(), textColor: .color_text_icon_black_1, text: "精选新书")
    fileprivate lazy var moreButton: SIButton = {
        let textNoraml = SIButton(type: .text, size: .M, customSpacing: 0)
        textNoraml.append("更多", UIColor.color_text_icon_black_3, .normal)
        textNoraml.append(SIKitIcon(.chevron_right).si.imageWithTintColor(color: UIColor.color_text_icon_black_3), .normal)
        textNoraml.addTarget(self, action: #selector(moreAction), for: .touchUpInside)
        return textNoraml
    }()
}

// MARK: - 首页 重磅发售 头部

class SIHomeBlockHeaderCell: SIHomeHeaderCell {
    static let headerBlockMarginTop = SpacingMacro.spacing_s.sfit
    static let headerBlockHeight = headerBlockMarginTop + headerMainHeight.sfit

    /// 是否可以上报曝光埋点
    public var isBuryPoint: Bool = true
    
    let viewModel = SIHomeViewModel()

    /// 贴片
    lazy var bannerContentView = UIView().then {
        $0.clipsToBounds = true
    }
    
    override func viewLayout() {
        super.viewLayout()
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        mainView.backgroundColor = .clear
        
        contentView.addSubview(bannerContentView)
        bannerContentView.snp.makeConstraints { make in
            make.width.equalTo(270.sfit)
            make.height.equalTo(SIHomeBlockHeaderCell.headerBlockHeight)
            make.bottom.equalToSuperview()
            make.right.equalTo(moreButton.snp.left)
        }
        
        mainView.snp.updateConstraints { make in
            make.height.equalTo(SIHomeBlockHeaderCell.headerBlockHeight)
        }
        
        titleLabel.snp.updateConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s.sfit)
        }
    }

    override func bind() {
        viewModel.blockBusterTilesRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            created()
        }).disposed(by: rx.disposeBag)
        viewModel.fetchHeavySellingPatch()
    }

    /// 图片加载
    func created() {
        moreButton.isHidden = false
        bannerContentView.removeSubviews()
        var lastView: UIImageView?
        for (index,item) in viewModel.blockBusterTilesRelay.value.enumerated() {
            let cellImageView = UIImageView.init()
            cellImageView.isUserInteractionEnabled = true
            cellImageView.tag = index
            cellImageView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickBanner)))
            bannerContentView.addSubview(cellImageView)
            cellImageView.snp.makeConstraints { make in
                make.height.equalTo(40.sfit)
                make.width.equalTo(0)
                make.bottom.equalToSuperview()
                if index == 0 {
                    make.left.equalTo(titleLabel.snp.right).offset(8)
                } else if let last = lastView {
                    make.left.equalTo(last.snp.right)
                }
            }
            cellImageView.si.loadImagePath(path: item.patchImage, placeholder: nil) { image in
                if let img = image, cellImageView.superview != nil {
                    let radio = img.size.width / img.size.height
                    let cellWidth = radio * 40.sfit
                    cellImageView.snp.updateConstraints { make in
                        make.width.equalTo(cellWidth)
                    }
                }
            }
            lastView = cellImageView
            if isBuryPoint {
                ///埋点
                let arr = ["JumpCode": item.skipValue,
                           "JumpName": item.skipName,
                           "JumpType": item.linkType.rawValue,
                           "DisplaySortNo": index + 1] as [String: Any]
                Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaStickerButtonView, properties: arr)
                if index == viewModel.blockBusterTilesRelay.value.count - 1 {
                    isBuryPoint = false
                }
            }
        }
    }

    /// 重磅瓦片区域点击跳转
    @objc func clickBanner(tapGesture: UITapGestureRecognizer) {
        let index = tapGesture.view?.tag ?? 0
        let banner = viewModel.blockBusterTilesRelay.value[safe: index]
        if let item = banner {
            // GIO事件埋点 - 商城页焦点区点击
            let arr = ["JumpCode": item.skipValue,
                       "JumpName": item.skipName,
                       "JumpType": item.linkType.rawValue,
                       "DisplaySortNo": index + 1] as [String: Any]
            Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaStickerButtonClick, properties: arr)

            item.linkType.linkJump(name: item.skipName, skipValue: item.skipValue, subSkipType: item.subSkipType ?? 0, pageName: "首页")
        }
    }
}

// MARK: - 小标题

public class SIHomeHeaderSmallCell: CardCell<SIHomeHeaderModel> {
    static let headerHeight = UIFont.font_title_04_500().lineHeight + SpacingMacro.spacing_s

    override var model: SIHomeHeaderModel? {
        didSet {
            guard let model = model else { return }
            titleLabel.text = model.title
        }
    }
    
    override public func viewLayout() {
        contentView.backgroundColor = .white
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalToSuperview()
        }
    }

    private let titleLabel = SILabel.siContentVerticalLabel(.font_title_04_500(), textColor: .color_text_icon_black_1, text: "精选新书")
}
