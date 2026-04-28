//
//  SICGEnumListCCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 分类列表cell

import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import SwifterSwift
import UIKit

class SICGEnumListCCell: SICGBaseCollectionCell {
    lazy var allButton = NoHighlightButton()

    lazy var allIcon = UIImageView().then { view in
        view.image = SIKitIcon(.hamburger).si.imageWithTintColor(color: .color_text_icon_white_1)
    }

    lazy var allTitle = SILabel().then { label in
        label.text = "全部"
        label.textAlignment = .center
        label.textColor = .color_text_icon_white_1
        label.font = .font_label_05_500()
    }

    lazy var mainView = UIScrollView().then { view in
        view.showsVerticalScrollIndicator = false
        view.showsHorizontalScrollIndicator = false
    }

    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SICartoonCategoryListModel {
                categoryList = data.categoryList
            }
        }
    }

    private var categoryList: [SICartoonAdvModel] = [SICartoonAdvModel]() {
        didSet {
            if oldValue == categoryList {
                return
            }
            setupItems()
        }
    }

    override func mounted() {
    }

    override func viewLayout() {
        contentView.addSubviews([mainView, allButton])
        allButton.snp.makeConstraints { make in
            make.height.equalTo(SICGEnumListCCell.itemSize().height)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
            make.width.equalTo(24.sfit)
        }

        mainView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.right.equalTo(allButton.snp.left).offset(-SpacingMacro.spacing_s)
        }

        allButton.addSubviews([allIcon, allTitle])
        allIcon.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24.sfit, height: 24.sfit))
            make.top.centerX.equalToSuperview()
        }

        allTitle.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(allIcon.snp.bottom)
            make.height.equalTo(UIFont.font_label_05_500().slineHeight)
        }
        allButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self, let model = model, let data = model as? SICartoonCategoryListModel else { return }
            routeToURL(SiSYPHEURLPathMap.routeAllCategoryToMain.rawValue, ["categoryCurrentCode": data.animeCategoryCode, "categoryName": "动漫"])
        }).disposed(by: rx.disposeBag)
    }

    override func bind() {
        setupItems()
    }

    /// 定义数据
    private func setupItems() {
        mainView.removeSubviews()
        var lastView: UIImageView?
        categoryList.enumerated().forEach { index, item in
            let itemView = UIImageView()
            itemView.contentMode = .scaleAspectFill
            itemView.clipsToBounds = true
            itemView.si.loadImagePath(path: item.imgUrl, placeholder: UIImage(named: "cartoon_enum_empty_image"))
            itemView.cornerRadius = SpacingMacro.radius_m
            mainView.addSubview(itemView)
            itemView.snp.makeConstraints { make in
                make.centerY.equalToSuperview()
                make.size.equalTo(SICGEnumListCCell.itemSize())
                if let last = lastView {
                    make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_s)
                } else {
                    make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                }
                if index == categoryList.count - 1 {
                    // 最后
                    make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
                }
            }
            itemView.rx.tap().subscribe(onNext: { [weak self] in
                guard let self = self else { return }
                self.delegate?.action?(model: item)
            }).disposed(by: rx.disposeBag)
            if index == categoryList.count - 1 {
                return
            }
            lastView = itemView
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        allButton.si.imagePosition(at: .top, space: 0)
    }

    // MARK: - class

    override class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: SICGEnumListCCell.itemSize().height + 2.sfit)
    }

    class func itemSize() -> CGSize {
        return CGSize(width: 66.sfit, height: 36.sfit)
    }
}
