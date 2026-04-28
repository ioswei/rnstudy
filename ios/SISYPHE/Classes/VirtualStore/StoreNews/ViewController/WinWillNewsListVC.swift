//
//  WinWillNewsListVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  概念店店铺动态

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen

import UIKit


class WinWillNewsListVC: SBaseViewController {

    lazy var viewModel = VirtualStoreNewsViewModel().then { model in
        model.stationCode = self.stationCode
    }
    var newsArray = [VirtualStoreNewsModel]()
    var stationCode: String = ""

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.pageViewName = "概念店店铺动态"
        self.bind()
        self.viewModel.loadNewsList(firstPage: true)

    }

    lazy var newsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.contentInset = UIEdgeInsets(top: 18, left: 0, bottom: 0, right: 0)
        collectionView.backgroundColor = .clear
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: VirtualStoreNewsHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: VirtualStoreNewsFooterView.self)
        collectionView.register(cellWithClass: VirtualStoreNewsListCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.alwaysBounceVertical = true
        collectionView.empty_verticalOffset = -40
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }

    lazy var backgroundIMG = UIImageView(image: R.image.store_news_bg()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }

    lazy var maskingView = UIView().then { view in
        view.backgroundColor = UIColor.white.withAlphaComponent(0.5)
    }

    func viewLayout() {
        self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
        self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        self.customNavBarView.isHidden = false
        self.view.backgroundColor = .white
        self.view.addSubviews([self.backgroundIMG, self.maskingView, self.newsCollectionView])
        
        
        
        self.backgroundIMG.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.maskingView.snp.makeConstraints { maker in
            maker.edges.equalTo(backgroundIMG)
        }
        self.newsCollectionView.snp.makeConstraints { (maker) in
            maker.edges.equalTo(backgroundIMG)
        }

    }

    func bind() {

        self.newsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadNewsList(firstPage: false)

        }
        self.newsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadNewsList(firstPage: true)
        }

        self.viewModel.newsVariable.asDriver().skip(1).drive(onNext: { [weak self] modelArray in
            guard let self = self else { return }
            self.newsArray = modelArray
            self.newsCollectionView.si.reloadDataWithStyle()
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.newsCollectionView.si.closeLoading()
            case .endFooterRefresh:
                self.newsCollectionView.si.closeLoading()
            case .noMoreData:
                self.newsCollectionView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

    }

    func jumpMoreNewsVC(section: Int) {
        let moreNewsVC = VirtualStoreMoreNewsVC()
        let moreNewsViewModel = VirtualStoreNewsViewModel()
        moreNewsViewModel.stationCode = self.stationCode
        if self.newsArray.count > 0 {
            moreNewsViewModel.arrivalDate = self.newsArray[section].arrivalTime
        }
        moreNewsVC.viewModel = moreNewsViewModel
        self.navigationController?.pushViewController(moreNewsVC, animated: true)
    }

}

extension WinWillNewsListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.newsArray.count
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if self.newsArray.count > 0 {
            return 1
        } else {
            return 0
        }

    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: VirtualStoreNewsListCell.self, for: indexPath)
        cell.sectionIndex = indexPath.section
        if self.newsArray.count > 0 {
            let model = self.newsArray[indexPath.section]
            cell.modelArray = model.goodsList
        }
        return cell

    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = self.newsArray[indexPath.section]
        if model.goodsList.count > 0 {
            let goods = model.goodsList[indexPath.row]
            let size = VirtualStoreNewsListSubCell.cellSize(model: goods)
            return CGSize(width: (QWidthScreen - 32), height: size.height)
        } else {
            return CGSize.zero
        }

    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: VirtualStoreNewsHeaderView.self, for: indexPath)
            if self.newsArray.count > 0 {
                let model = self.newsArray[indexPath.section]
                header.timeTuple = (model.monthStr, model.dayStr, indexPath.section)
            }
            header.actionClosure = { [weak self] in
                guard let self = self else { return }
                self.jumpMoreNewsVC(section: indexPath.section)

                //埋点
                let params = ["cardIndex": "\(indexPath.section)"]
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_card.rawValue, properties: params)
            }
            return header
        } else if kind == UICollectionView.elementKindSectionFooter {
            let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: VirtualStoreNewsFooterView.self, for: indexPath)
            footer.actionBlock = { [weak self] in
                guard let self = self else { return }
                self.jumpMoreNewsVC(section: indexPath.section)

                //埋点
                let params = ["cardIndex": "\(indexPath.section)"]
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_card_more.rawValue, properties: params)
            }
            return footer
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        return VirtualStoreNewsHeaderView.size
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        return VirtualStoreNewsFooterView.size
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {

    }
}
