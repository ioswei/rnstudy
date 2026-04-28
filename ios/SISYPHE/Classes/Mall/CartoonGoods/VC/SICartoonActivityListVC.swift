//
//  SICartoonAcitvityListVC.swift
//  SISYPHE
//
//  Created by awl on 2024/5/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import JXSegmentedView
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QiPhoneX

import SiSYPHEBase
import SiSYPHEUIKit
import Then
import UIKit

class SICartoonActivityListVC: BaseViewController {
    // MARK: - Lazy

    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.si.bottomView(bottom: QiPhoneX ? QHeightBottom - 15.sfit : 0)
        tableView.si.headerView()
        tableView.si.registerCellClass(SICartoonActivityListCell.self)
        tableView.si.registerHeaderFooterClass(UITableViewHeaderFooterView.self)
        tableView.si.addDelegate(self)
    }

    lazy var topMainView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()

    lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let titleArray = ["进行中", "已结束"]
        let titleSource = SISegmentTool.generateSegmentDataSource(type: .text, titleArray: titleArray)
        titleSource.titleNormalFont = UIFont.font_label_02_400()
        titleSource.titleSelectedFont = UIFont.font_label_02_500()
        return titleSource
    }()

    let viewModel = SICartoonActivityModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }

    // MARK: - ViewLayout

    func viewLayout() {
        title = "全部活动页"
        customNavBarView.titleLabel.font = UIFont.font_body_01_500()
        view.backgroundColor = .white
        view.addSubviews([topMainView, tableView])
        view.bringSubviewToFront(topMainView)
        topMainView.snp.makeConstraints { make in
            make.top.equalTo(self.customNavBarView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(36.sfit)
        }
        tableView.snp.makeConstraints { make in
            make.top.equalTo(topMainView.snp.bottom)
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview().inset(8.sfit)
        }
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.getData(true)
        }

        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        }
    }

    // MARK: - bind

    private func bind() {
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.view.dismissHud()
            self.topMainView.isHidden = false
            switch action {
            case .next:
                self.tableView.si.reloadData()
            case .refresh:
                self.tableView.si.reloadData()
            case .failed:
                if viewModel.dataArray.count == 0 {
                    self.topMainView.isHidden = true
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        view.addHud()
        viewModel.getData(true)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SICartoonActivityListVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.dataArray.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SICartoonActivityListCell.self)
        cell.model = viewModel.dataArray[indexPath.section]
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return SpacingMacro.spacing_l
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: UITableViewHeaderFooterView.self)
        header.contentView.backgroundColor = .white
        return header
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = viewModel.dataArray[indexPath.section]
        model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "动漫馆全部活动页")
    }
}

extension SICartoonActivityListVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        viewModel.status = index
        viewModel.getData(true)
        tableView.contentOffset.y = 0
    }
}
