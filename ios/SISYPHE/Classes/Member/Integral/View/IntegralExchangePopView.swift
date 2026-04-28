//
//  IntegralExchangePopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分兑换 - 筛选框


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit
import SiSYPHEUIKit

enum IntegralExchangeSortType {
    case defaultSort, asc, desc /*, haveGoods*/
}

class IntegralExchangePopView: UIView {
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var sortTypeBlock: FunctionParam?
    
    private let dataArr = ["默认排序","所需积分从低到高","所需积分从高到低" /*,"有货优先"*/]
    private var statusArr = [true,false,false/*,false*/]
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isUserInteractionEnabled = true
        backgroundColor = .white
        cornerRadius = SpacingMacro.radius_s
        setUI()
    }
    
    private func setUI() {
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xxs)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
        }
    }
    
    func configData(type: IntegralExchangeSortType) {
        switch type {
        case .defaultSort:
            statusArr = [true,false,false/*,false*/]
        case .asc:
            statusArr = [false,true,false/*,false*/]
        case .desc:
            statusArr = [false,false,true/*,false*/]
//        case .haveGoods:
//            statusArr = [false,false,false,true]
        }
        tableView.reloadData()
    }
    
    
    private lazy var tableView: UITableView = {
        let tableView = UITableView()
        tableView.register(cellWithClass: IntegralExchangePopCell.self)
        tableView.rowHeight = 40.sfit
        tableView.delegate = self
        tableView.dataSource = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        return tableView
    }()
}

extension IntegralExchangePopView: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return dataArr.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IntegralExchangePopCell.self)
        cell.configData(data: dataArr[indexPath.row])
        cell.configStatus(status: statusArr[indexPath.row])
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch indexPath.row {
        case 0:
            sortTypeBlock?(IntegralExchangeSortType.defaultSort)
        case 1:
            sortTypeBlock?(IntegralExchangeSortType.asc)
        case 2:
            sortTypeBlock?(IntegralExchangeSortType.desc)
//        case 3:
//            sortTypeBlock?(IntegralExchangeSortType.haveGoods)
        default:
            break
        }
    }
}
