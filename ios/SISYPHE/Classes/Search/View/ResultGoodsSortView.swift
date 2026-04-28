//
//  ResultGoodsSortView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.SortDirection


import UIKit
import SnapKit
import SwifterSwift
import Then


enum SortType: Int {
    case normal = 1
    case priceAsc = 2
    case priceDesc = 3
    case volume = 4
    
    func sortName() -> String {
        switch self {
        case .normal:
            return "默认排序"
        case .priceAsc:
            return "价格由低到高"
        case .priceDesc:
            return "价格由高到低"
        case .volume:
            return "销量由高到低"
        }
    }
}

enum SortViewType {
    case article
    case goods
}

enum SortViewAppearance {
    case light
    case dark
}

class ResultGoodsSortView: UIView {
    
    var isFromArticle = false
    var isFromNewSearch = false // 1.7.1 新版搜索接口 - 商品和文章 的筛选
    var newSearchViewModel = NewSearchViewModel()

    lazy var defaultButton = self.createButton().then { button in
        button.setTitle("默认", for: .normal)
        button.isSelected = true
    }

    lazy var priceButton = self.createButton().then { button in
        button.setTitle("价格", for: .normal)
        button.setImage(R.image.sort_none(), for: .normal)
        button.imageView?.isSkeletonable = true
    }

    lazy var volumeButton = self.createButton().then { button in
        button.setTitle("销量", for: .normal)
    }

    var sortType = BehaviorRelay<SortType>(value: .normal)

    var sortViewType = SortViewType.goods {
        didSet {
            if self.sortViewType == oldValue { return }
            if self.sortViewType == .goods {
                self.priceButton.setTitle("价格", for: .normal)
                self.volumeButton.setTitle("销量", for: .normal)
            } else {
                self.priceButton.setTitle("热度", for: .normal)
                self.volumeButton.setTitle("最新", for: .normal)
            }
        }
    }

    var appearance = SortViewAppearance.light {
        didSet {
            if self.appearance != oldValue {
                self.backgroundColor = self.appearance == .light ? .xFAFAFA : .black
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bindActions()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(5)) {
            self.priceButton.si.imagePosition(at: .right, space: 4)
        }
    }

    private func createButton() -> NoHighlightButton {
        let button = NoHighlightButton()
        button.isSkeletonable = true
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(UIColor.xD7A462, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.isSkeletonable = true
        button.titleLabel?.lastLineFillPercent = 100
        return button
    }

    func viewLayout() {
        self.backgroundColor = .xFAFAFA
        self.isSkeletonable = true
        self.addSubviews([self.defaultButton, self.priceButton, self.volumeButton])
        self.defaultButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
        }
        self.priceButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.defaultButton.snp.right)
            maker.top.bottom.width.equalTo(self.defaultButton)
        }
        self.volumeButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceButton.snp.right)
            maker.top.bottom.width.equalTo(self.priceButton)
            maker.trailing.equalToSuperview()
        }
    }
    
    func updateComboUI() {
        self.priceButton.snp.remakeConstraints { maker in
            maker.left.equalTo(self.defaultButton.snp.right)
            maker.top.bottom.width.equalTo(self.defaultButton)
            maker.right.equalToSuperview()
        }
    }

    private func bindActions() {
        self.defaultButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self, !self.defaultButton.isSelected else { return }
            self.defaultButton.isSelected = true
            self.priceButton.isSelected = false
            self.volumeButton.isSelected = false
            self.sortType.accept(.normal)
            
            self.newSearchViewModel.orderDirection = nil
            self.newSearchViewModel.orderField = nil
            if self.isFromNewSearch {
                if self.isFromArticle {
                    self.newSearchViewModel.getSearchResult(firstPage: true)
                } else {
                    self.newSearchViewModel.getSearchResult(firstPage: true)
                }
            }

        }).disposed(by: self.rx.disposeBag)
        self.priceButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.priceButton.isSelected = true
            self.defaultButton.isSelected = false
            self.volumeButton.isSelected = false
            switch self.sortType.value {
            case .priceAsc:
                self.sortType.accept(.priceDesc)
                if self.isFromNewSearch {
                    if self.sortViewType == .goods {
                        self.newSearchViewModel.orderDirection = SortDirection.DESC.rawValue
                        self.newSearchViewModel.orderField = [SortEntity.PRICE.rawValue]
                    } else {
                        self.newSearchViewModel.orderDirection = SortDirection.DESC.rawValue
                        self.newSearchViewModel.orderField = [SortEntity.HEAT.rawValue]
                    }
                    self.newSearchViewModel.getSearchResult(firstPage: true)
                }
            default:
                self.sortType.accept(.priceAsc)
                if self.isFromNewSearch {
                    if self.sortViewType == .goods {
                        self.newSearchViewModel.orderDirection = SortDirection.ASC.rawValue
                        self.newSearchViewModel.orderField = [SortEntity.PRICE.rawValue]
                    } else {
                        self.newSearchViewModel.orderDirection = SortDirection.ASC.rawValue
                        self.newSearchViewModel.orderField = [SortEntity.HEAT.rawValue]
                    }
                    self.newSearchViewModel.getSearchResult(firstPage: true)
                }
            }
            let image = self.sortType.value == .priceAsc ? R.image.sort_asc() : R.image.sort_desc()
            self.priceButton.setImage(image, for: .selected)
        }).disposed(by: self.rx.disposeBag)
        self.volumeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self, !self.volumeButton.isSelected else { return }
            self.volumeButton.isSelected = true
            self.defaultButton.isSelected = false
            self.priceButton.isSelected = false
            
            if self.isFromNewSearch {
                if self.sortViewType == .goods {
                    self.newSearchViewModel.orderDirection = SortDirection.DESC.rawValue
                    self.newSearchViewModel.orderField = [SortEntity.SOLD_VOLUME.rawValue]
                } else {
                    self.newSearchViewModel.orderDirection = SortDirection.DESC.rawValue
                    self.newSearchViewModel.orderField = [SortEntity.LAST_RELEASE_TIME.rawValue]
                }
                self.newSearchViewModel.getSearchResult(firstPage: true)
            } else {
                self.sortType.accept(.volume)
            }
        }).disposed(by: self.rx.disposeBag)
    }

    /// 排序条件重置
    func resetSortFilter() {
        self.defaultButton.isSelected = true
        self.priceButton.isSelected = false
        self.volumeButton.isSelected = false
        self.sortType.accept(.normal)
    }
}
