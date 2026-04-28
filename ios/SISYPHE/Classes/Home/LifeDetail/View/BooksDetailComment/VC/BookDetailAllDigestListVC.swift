//
//  BookDetailAllDigestListVC.swift
//  SISYPHE
//
//  Created by Link on 2023/1/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit


class BookDetailAllDigestListVC: SBaseViewController {
    
    var spuCode: String = ""
    
    //    var goodsModel: GoodsResultModel = GoodsResultModel() {
    //        didSet{
    //            self.refresh()
    //        }
    //    }
    
    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 50))
        view.backgroundColor = .clear
        let lable = UILabel().then { (label) in
            label.text = "- 到底了 -"
            label.textColor = .x7A7A7A
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { (make) in
                make.top.equalTo(20)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()
    
    lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.delegate = self
        view.dataSource = self
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.backgroundColor = .xF7F7F7
        view.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        view.register(cellWithClass: BookDetailAllDigestListCell.self)
        view.accessibilityValue = kContentListValue
        //        view.contentInset = UIEdgeInsets(top: 12, left: 0, bottom: 0, right: 0)
        view.tableFooterView = self.tableViewFooterView
        return view
    }()
    
    var isSortRefresh = false
    
    lazy var headSetion = BookDetailTopHeaderSection().then { headView in
        headView.titleLbl.text = "书摘"
        headView.isAllDigest = true
        headView.sortBlock = { [weak self] type in
            guard let self = self else { return }
            if type == .normal {
                self.sortType = .zanCount
            }else{
                self.sortType = .newSort
            }
            self.isSortRefresh = true
            self.refresh()
        }
    }
    
    /// 当前评论排序
    var sortType: ReviewOrderType = .zanCount
    var viewModel = BooksDetailCommentViewModel()
    var refType: CommentRefType = .bookComment
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.addSubview(tableView)
        customTitle = "全部书摘"
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        bind()
        
        NotificationCenter.default.addObserver(self,
                                               selector: #selector(refreshData),
                                               name: QNotificationKey.deleteDigestComment.name,
                                               object: nil)
        NotificationCenter.default.addObserver(self,
                                               selector: #selector(refreshData),
                                               name: QNotificationKey.refreshBookDetailDigestComment.name,
                                               object: nil)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.refreshData()
    }
    
    @objc func refreshData() {
        self.viewModel.fetchDigestList(spuCode: spuCode)
        self.viewModel.fetchPublicReviewPageList(spuCode: spuCode, reviewOrder: self.sortType, refresh: true)
        //        self.viewModel.fetchDigestList(spuCode: goodsModel.spuCode)
        //        self.viewModel.fetchPublicReviewPageList(spuCode: goodsModel.spuCode, reviewOrder: self.sortType, refresh: true)
    }
    
    func bind() {
        viewModel.totalDigestVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.headSetion.setCommentCount(count: count)
        }).disposed(by: rx.disposeBag)
        
        viewModel.totalDigestListVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.tableView.si.reloadDataWithStyle()
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.05) { [weak self] in
                guard let self = self else { return }
                if self.isSortRefresh {
                    self.isSortRefresh = false
                    self.tableView.scrollToRow(at: IndexPath.init(row: 0, section: 0), at: .top, animated: false)
                }
            }
        }).disposed(by: rx.disposeBag)
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchAllDigestList(spuCode: self.spuCode,reviewOrder: self.sortType, refresh: true)
            //            self.viewModel.fetchAllDigestList(spuCode: self.goodsModel.spuCode,reviewOrder: self.sortType, refresh: true)
        }
        
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchAllDigestList(spuCode: self.spuCode, reviewOrder: self.sortType, refresh: false)
            //            self.viewModel.fetchAllDigestList(spuCode: self.goodsModel.spuCode, reviewOrder: self.sortType, refresh: false)
        }
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            self.tableViewFooterView.isHidden = true
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, false)
                self.tableViewFooterView.isHidden = self.viewModel.totalDigestListVariable.value.count <= 5
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        refresh()
    }
    
    func refresh() {
        self.viewModel.fetchAllDigestList(spuCode: spuCode, reviewOrder: self.sortType, refresh: true)
        
        //        self.viewModel.fetchAllDigestList(spuCode: goodsModel.spuCode, reviewOrder: self.sortType, refresh: true)
    }
}


extension BookDetailAllDigestListVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.totalDigestListVariable.value.count
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if viewModel.totalDigestListVariable.value.count == 0 {
            return nil
        }
        return headSetion
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if viewModel.totalDigestListVariable.value.count == 0 {
            return 0.01
        }
        return 54
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let listModel = viewModel.totalDigestListVariable.value[indexPath.row]
        let cell = tableView.dequeueReusableCell(withClass: BookDetailAllDigestListCell.self)
        cell.separator.isHidden = indexPath.row == viewModel.totalDigestListVariable.value.count-1
        cell.config(model: listModel)
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.totalDigestListVariable.value[indexPath.item]
        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": model.reviewAbstract.reviewId, "refType": 9])
        //
        //        let vc = ReviewDetailVC()
        //        vc.refTuple = (model.reviewAbstract.reviewId,9)
        //        QLink.link(vc)
    }
}
