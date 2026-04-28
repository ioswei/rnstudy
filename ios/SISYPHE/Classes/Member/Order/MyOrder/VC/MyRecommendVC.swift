//
//  MyRecommendVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/11/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import UIKit


class MyRecommendVC: SBaseViewController {

    let viewModel = MyRecommendViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()

        viewLayout()
        bindViewModel()
    }

    var modelGroupArray = [[LifeModel]]()

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.zero
        view.removeEmptyDataSet()
        return view
    }()

    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }

    // MARK: - Priviate
    func bindViewModel() {

        customTableView.register(RecommendNoDataCell.self, forCellReuseIdentifier: RecommendNoDataType.order.rawValue)
        customTableView.register(cellWithClass: MyRecommendCell.self)

        customTableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.recommendSelectSeatListNet(2)
        }

        //下拉刷新
        customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.recommendUserGoodsNet(true)
        }

        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case .refresh(let result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                }

            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        //相关商品
        viewModel.recommendListVariable.asDriver().drive(onNext: { [weak self](modelArray) in

            guard let self = self else { return }

            guard let modelArray = modelArray else { return  }
            self.modelGroupArray.removeAll()
            //模拟数据
//            let model = modelArray.last
//            modelArray.append(model!)

            var tempArray = [LifeModel]()
            for (index, model) in modelArray.enumerated() {
                if index % 3 == 0 {
                    tempArray = [LifeModel]()
                }

                tempArray.append(model)
                //当最后一个或3的倍数
                if index % 3 == 2 || index == modelArray.count - 1 {
                    self.modelGroupArray.append(tempArray)
                }
            }

            UIView.performWithoutAnimation {
                self.customTableView.reloadData()
            }

        }).disposed(by: rx.disposeBag)

    }

}

extension MyRecommendVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {

        if viewModel.recommendListVariable.value == nil {
            return 0
        }

        if modelGroupArray.count > 0 {
            return 2
        }
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {

        if section == 0 {
            return 1
        } else {
            return modelGroupArray.count
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {

        if indexPath.section == 0 {

            guard let cell = tableView.dequeueReusableCell(withIdentifier: RecommendNoDataType.order.rawValue,
                                                           for: indexPath) as? RecommendNoDataCell else { return RecommendNoDataCell() }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: MyRecommendCell.self)
            cell.groupArray = modelGroupArray[indexPath.row]
            return cell
        }

    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 1 {
            return 36.0 + 24.0
        }
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 1 {
            return MyRecommendHandle.sectionheaderView()
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
    }

}
