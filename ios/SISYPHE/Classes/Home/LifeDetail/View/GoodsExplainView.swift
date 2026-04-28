//
//  GoodsExplainView.swift
//  SISYPHE
//
//  Created by awl on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  商品保障文案

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit


class GoodsExplainView: QModalView {

    lazy var tableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kSobotGoodsValue
        tableView.empty_verticalOffset = -32
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: GoodsExplainCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var modelArray = [LifeGuardModel]() {
        didSet {
            self.tableView.si.reloadDataWithStyle()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backViewHeight = 390.fit
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.font = .xRegular(14)
        self.titleLabel.textColor = .black
        self.titleLabel.text = "保障"
        self.closeButton.isHidden = true
        self.backView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.lineView.snp.bottom)
        }
    }

}


extension GoodsExplainView: UITableViewDataSource, UITableViewDelegate {

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.modelArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: GoodsExplainCell.self)
        let model = self.modelArray[indexPath.row]
        cell.model = model
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }

}
