//
//  PersonalLikeArticleVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import JXSegmentedView
import UIKit


class PersonalLikeArticleVC: SBaseViewController {
    lazy var articleTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.tableFooterView = UIView()
        tableView.register(cellWithClass: ArticleCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.accessibilityValue = kContentListValue
    }

    let viewModel = PersonalLikeArticleViewModel()

    var userCode: String? {
        didSet {
            self.viewModel.userCode = self.userCode
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(articleTableView)
        articleTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    func bind() {
        articleTableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.loadArticleList(refresh: true)
        }
        articleTableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadArticleList()
        }

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(sender):
                let allow = (sender as? Bool) ?? true
                self.articleTableView.accessibilityValue = allow ? kContentListValue : kPersonPageAuthValue
                self.articleTableView.si.reloadDataWithStyle()
            case let .refresh(index):
                if let row = index as? Int {
                    self.viewModel.articleList.remove(at: row)
                    self.articleTableView.deleteRows(at: [IndexPath(row: row, section: 0)], with: .automatic)
                    if self.viewModel.articleList.count <= 0 {
                        self.viewModel.loadArticleList(refresh: true)
                    }
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshObject.subscribe(onNext: { [weak self] sender in
            guard let self = self else { return }
            if let index = sender as? Int {
                let indexPath = IndexPath(row: index, section: 0)
                self.articleTableView.reloadRows(at: [indexPath], with: .none)
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.articleTableView.si.closeLoading()
            case .endFooterRefresh:
                self.articleTableView.si.closeLoading()
            case .noMoreData:
                self.articleTableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.loadArticleList(refresh: true, showsLoading: true)
    }
}

extension PersonalLikeArticleVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.articleList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ArticleCell.self)
        cell.briefLabel.numberOfLines = 2
        cell.model = viewModel.articleList[indexPath.row]
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = viewModel.articleList[indexPath.row]

        if model.status == .release {
            let detailVC = ArticleDetailVC()
            detailVC.OriginPage_Pvar = "我的点赞页"
            detailVC.model = model
            navigationController?.pushViewController(detailVC, animated: true)
        } else {
            var titleStr = ""
            if model.status == .delete {
                titleStr = "文章已被删除，是否需要取消点赞"
            } else {
                titleStr = "文章已被撤回，是否需要取消点赞"
            }

            if userCode == nil || userCode == SiSYPHEAuth.userModel?.userCode {
                CommonAlertView.exp_show(titleStr, nil, "保留", "取消点赞") { [weak self] result in
                    if result {
                        self?.viewModel.deleteArticle(at: indexPath.row)
                    }
                }
            }
        }
    }

    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        if let code = userCode {
            return code == (SiSYPHEAuth.userModel?.userCode ?? "")
        }
        return true
    }

    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            viewModel.deleteArticle(at: indexPath.row)
        }
    }

    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let action = UIContextualAction(style: .normal, title: "取消\n点赞") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        action.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [action])
        return configuration
    }
}

extension PersonalLikeArticleVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
