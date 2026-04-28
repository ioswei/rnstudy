//
//  SICGIPBannerCCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// IP楼层

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SICGIPBannerCCell: SICGBaseCollectionCell, UIScrollViewDelegate {
    static let itemAllWidth: CGFloat = QWidthScreen - SpacingMacro.spacing_s * 2.0 - SpacingMacro.spacing_xs * 3.0
    /// item的宽度
    static let itemWidth: CGFloat = itemAllWidth / 4.0

    lazy var mainView = UIScrollView().then { view in
        view.showsHorizontalScrollIndicator = false
        view.delegate = self
    }

    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SICartoonIPListModel {
                ipList = data.ipFloorList
            }
        }
    }

    private var ipList: [SICartoonAdvModel] = [SICartoonAdvModel]() {
        didSet {
            if oldValue == ipList {
                return
            }
            setupItems()
            indicatorView.isHidden = ipList.count > 4 ? false : true
        }
    }

    /// 指示器
    private let indicatorView = SICGIPIndicatorView()

    // MARK: - init funcs

    override func mounted() {
    }

    override func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(146.sfit)
        }

        contentView.addSubview(indicatorView)
        indicatorView.snp.makeConstraints { make in
            make.size.equalTo(SICGIPIndicatorView.contentSize)
            make.centerX.bottom.equalToSuperview()
        }
    }

    override func bind() {
        setupItems()
    }

    // MARK: - funcs

    func setupItems() {
        mainView.removeSubviews()
        var lastView: UIImageView?
        ipList.enumerated().forEach { index, item in
            let itemView = UIImageView()
            itemView.contentMode = .scaleAspectFill
            itemView.clipsToBounds = true
            itemView.cornerRadius = SpacingMacro.radius_m
            itemView.contentMode = .scaleAspectFit
            itemView.si.loadImagePath(path: item.imgUrl, placeholder: UIImage(named: "s_empty_image"), imageBack: { image in
                if image != nil {
                    itemView.contentMode = .scaleAspectFill
                } else {
                    itemView.contentMode = .scaleAspectFit
                }
            })
            mainView.addSubview(itemView)
            itemView.snp.makeConstraints { make in
                make.height.equalTo(146.sfit)
                make.width.equalTo(SICGIPBannerCCell.itemWidth)
                make.centerY.equalToSuperview()
                if let last = lastView {
                    make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_xs)
                } else {
                    // 第一个
                    make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                }
                if index == ipList.count - 1 {
                    /// 最后
                    make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
                }
            }

            itemView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.delegate?.action?(model: item)
            }).disposed(by: rx.disposeBag)
            lastView = itemView
        }
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let scrolRadio = scrollView.contentOffset.x / (scrollView.contentSize.width - QWidthScreen)
        indicatorView.updated(scrolRadio)
    }

    // MARK: - class funcs

    /// 无分页的高度
    override class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: 146.sfit)
    }

    /// 有分页时的高度
    class func cellHighSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: 146.sfit + SpacingMacro.spacing_s)
    }
}

// MARK: - banner指示器

class SICGIPIndicatorView: UIView {
    /// 指示器宽度
    static let contentSize = CGSize(width: 36.sfit, height: 4.sfit)
    /// 选中的宽度
    private var itemsWidth = 12.sfit

    /// 当前选中
    private var currentLine: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_1
        view.cornerRadius = 2.sfit
        return view
    }()

    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 2.sfit
        backgroundColor = .color_line_gray_2
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - 布局

    func viewLayout() {
        addSubview(currentLine)
        currentLine.snp.makeConstraints { make in
            make.height.centerY.equalToSuperview()
            make.width.equalTo(itemsWidth)
            make.left.equalTo(0)
        }
    }

    /// 更新选中样式
    func updated(_ radio: CGFloat) {
        let leftOffset = radio * 24.sfit
        layoutIfNeeded()
        UIView.animate(withDuration: 0) {
            self.currentLine.snp.updateConstraints { make in
                make.left.equalTo(leftOffset)
            }
            self.layoutIfNeeded()
        }
    }
}
