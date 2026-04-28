//
//  AuthorExtensionCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol SiSYPHEBase.BaseCellDelegate
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification

import UIKit


class AuthorExtensionCell:  BaseCell {
    static let authorScrollNoticeName = "AuthorScrollLeveTopAction"
    private var completeAchievement: Bool = false
    
    override func viewLayout() {
        self.backgroundColor = .clear
        self.clipsToBounds = true
        self.selectionStyle = .none
        self.contentView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
            maker.height.equalTo(QHeightScreen-NavBarHeight).priority(.required)
        }
    }
    
    override func bind() {
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.authorViewModel.fetchAuthorByArticle(authorCode: self.authorViewModel.authorModel?.authorCode ?? "", firstPage: false)
        }
        self.authorViewModel.dataArticleListVariable.asDriver().drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.tableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        self.authorViewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                DispatchQueue.main.asyncAfter(deadline: .now()+0.15) {
                    switch status {
                    case .endFooterRefresh:
                        self?.tableView.si.closeLoading()
                    case .noMoreData:
                        self?.tableView.si.closeLoading(true, false)
                        if self?.authorViewModel.extensionViewModels.count ?? 0 > 0 {
                            self?.tableViewFooterView.isHidden = false
                        }
                    default:
                        break
                    }
                }
            }).disposed(by: rx.disposeBag)
    }
    
    override var model: Any? {
        didSet {
            if let viewModel = model as? AuthorViewModel {
                self.authorViewModel = viewModel
                self.bind()
                self.tableView.emptyDataSetView { [weak self ] emptyView in
                    guard let self = self else { return }
                    emptyView.isHidden =  self.authorViewModel.extensionViewModels.count > 0
                }
                DispatchQueue.main.async {
                    self.tableView.si.reloadDataWithStyle()
                    DispatchQueue.main.async {
                        self.exposureEvent()
                    }
                }
                if self.authorViewModel.dataArticleListVariable.value.isLastPage  {
                    self.authorViewModel.refreshStatus.accept(.noMoreData)
                }
            }
        }
    }
    private var authorViewModel: AuthorViewModel = AuthorViewModel()
    var cellCanScroll: Bool = false {
        didSet {
            if !cellCanScroll {
                self.tableView.contentOffset =  CGPoint.zero
            }
        }
    }
    // MARK: Properties
    fileprivate var honorCell = AuthorHonorCell()
    lazy var tableViewFooterView: UIView = {
        let footerView = UIView.tableViewFooterView()
        footerView.isHidden = true
        return footerView
    }()
    lazy var tableView: AuthorDetailBaseTablView = {
        let tableView = AuthorDetailBaseTablView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: AuthorArticleCell.self)
        tableView.register(cellWithClass: AuthorHonorCell.self)
        tableView.register(cellWithClass: AuthorGoodsCell.self)
        tableView.register(cellWithClass: AuthorGoodsListsCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.accessibilityValue = kContentListValue
        tableView.tableFooterView = self.tableViewFooterView
        tableView.delaysContentTouches = false
        tableView.canCancelContentTouches = false
        return tableView
    }()
}

extension AuthorExtensionCell: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.authorViewModel.extensionViewModels.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let viewModel = self.authorViewModel.extensionViewModels[section]
        if viewModel.type == .article {
            return self.authorViewModel.dataArticleListVariable.value.list?.count ?? 0
        }
        return viewModel.itemNum
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let viewModel = self.authorViewModel.extensionViewModels[indexPath.section]
        let cell = tableView.dequeueReusableCell(withIdentifier: viewModel.cellIdentifier, for: indexPath) as? BaseCell ?? BaseCell()
        cell.delegate = self
        if viewModel.type == .goods {
            if let goodsCell = cell as? AuthorGoodsListsCell {
                goodsCell.authorCode = self.authorViewModel.authorModel?.authorCode ?? ""
            }
            if let goodsCell = cell as? AuthorGoodsCell {
                goodsCell.authorCode = self.authorViewModel.authorModel?.authorCode ?? ""
            }
        }
        if viewModel.type == .honor {
            self.honorCell = cell as! AuthorHonorCell
            self.honorCell.expandButton.isHidden = !viewModel.honorisExpand
        }
        if viewModel.type != .article {
            cell.model = viewModel.model
        } else {
            if let articleModel = self.authorViewModel.dataArticleListVariable.value.list?[indexPath.row] {
                cell.model = articleModel
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let viewModel = self.authorViewModel.extensionViewModels[section]
        let headerView = AuthorExtensionHeaderView()
        headerView.sectionTitle = viewModel.sectionTitle
        if viewModel.type == .goods {
            headerView.additionalTitle = viewModel.additionalTitle
            headerView.moreClickBlock = { [weak self] in
                self?.delegate?.action?(model: self?.authorViewModel.authorModel)
            }
        }
        return headerView
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let viewModel = self.authorViewModel.extensionViewModels[section]
        return viewModel.sectionHeight
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let viewModel = self.authorViewModel.extensionViewModels[indexPath.section]
        if viewModel.type == .honor {
            if self.completeAchievement {
                return viewModel.honorMaxRowHight
            } else {
                return viewModel.honorMinRowHight
            }
        } else {
            return UITableView.automaticDimension
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let viewModel = self.authorViewModel.extensionViewModels[indexPath.section]
        if viewModel.type == .goods {
            //单个商品cell
            if let goodsModel = viewModel.model as? AuthorGoodsModel {
                self.delegate?.actionCell?(cell: self, model: goodsModel)
            }
        } else if viewModel.type == .article {
            if let articleModel = self.authorViewModel.dataArticleListVariable.value.list?[indexPath.row] {
                self.delegate?.actionCell?(cell: self, model: articleModel)

                let params = ["index": "\(indexPath.row)", "articleId": articleModel.articleId]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_superlist_card.rawValue, properties: params)
            }
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if !self.cellCanScroll {
            self.tableView.contentOffset = CGPoint.zero
        }
        if scrollView.contentOffset.y <= 0 {
            self.cellCanScroll = false
            QNotification.post(name: NSNotification.Name(rawValue: AuthorExtensionCell.authorScrollNoticeName), object: nil)
        } else {
            self.scrollEnabled(enabled: true)
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        self.scrollEnabled(enabled: true)
        let view = super.hitTest(point, with: event)
        return view
    }
    
    func scrollEnabled(enabled: Bool) {
        AuthorDetailBaseTablView.gestureRecognizer = true
        if let view = self.superview as? AuthorDetailBaseTablView {
            view.isScrollEnabled = enabled
        }
    }

    func exposureEvent() {
       if let cell =  self.tableView.visibleCells.first(where: {$0.isKind(of: AuthorGoodsCell.self)}) as? AuthorGoodsCell,
          let goodsModel = cell.model as? AuthorGoodsModel {
           let params = ["index": "0", "spuCode": goodsModel.spuCode]
           Tracker.track(event: SysAnalyticsExposureName.xxwriter_detail_explod_good.rawValue, properties: params)
        }

        for cell in self.tableView.visibleCells.filter({$0.isKind(of: AuthorArticleCell.self)}) {
            if let cell = cell as? AuthorArticleCell,
               let model = cell.model as?  ArticleListModel,
               let indexPath = self.tableView.indexPath(for: cell) {
                let params = ["index": "\(indexPath.row)", "articleId": model.articleId]
                Tracker.track(event: SysAnalyticsExposureName.xxwriter_detail_explod_superlist_card.rawValue, properties: params)
            }
        }
    }
}

extension AuthorExtensionCell: BaseCellDelegate {
    func action() {
        self.completeAchievement = !self.completeAchievement
        self.tableView.reloadRows(at: [IndexPath.init(row: 0, section: 0)], with: .fade)
        self.honorCell.expandButton.isSelected = self.completeAchievement
    }
    
    func actionCell(cell: Any?, model: Any?) {
        //多个商品cell
        self.delegate?.actionCell?(cell: cell, model: model)
    }
    
    func action(model: Any?) {
        self.delegate?.action?(model: model)
    }

    func commentAction() {
        self.delegate?.commentAction?()
    }
}
