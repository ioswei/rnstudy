//
//  QAfterGoodsListVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol SiSYPHEBase.BaseCellDelegate
import func SiSYPHEBase.QSafeHeightBottom
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class QAfterGoodsListVC: SBaseViewController {
    var orderNo:String!
    var goodsList = [MyOrderGoodsModel]()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.customTitle = "选择商品"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (make) in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        self.view.addSubview(self.footerView)
        self.footerView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(self.footerHeight)
        }
    }
    
    // MARK: - Getter
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: QAfterGoodsListCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.scrollIndicatorInsets = UIEdgeInsets.zero
        tableView.estimatedRowHeight = 500
        tableView.contentInset = UIEdgeInsets(top: 16, left: 0, bottom: self.footerHeight, right: 0)
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        return tableView
    }()
    
    lazy var footerHeight = QSafeHeightBottom() > 0 ? 108.0 : 92.0
    lazy var footerView = UIView().then { view in
        view.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: self.footerHeight)
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.submitButton)
        self.submitButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(44)
            make.top.equalTo(24)
        }
    }
    lazy var submitButton = UIButton().then { button in
        button.setTitle("提 交", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(14)
        button.layer.cornerRadius = 4
        button.backgroundColor = .x046626
        button.addTarget(self, action: #selector(submitAction), for: .touchUpInside)
    }
    
    @objc func submitAction() {
        let selectGoods = self.goodsList.filter({$0.isBatchSalesSelected == true})
        guard selectGoods.count > 0 else {
            return QToast(message: "请选择需售后的商品")
        }
        let repalceVC = MyReplaceVC()
        repalceVC.batchGoodsModels = selectGoods
        repalceVC.orderNo = self.orderNo
        QLink.link(repalceVC)
    }
}

extension QAfterGoodsListVC: UITableViewDataSource,UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.goodsList.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QAfterGoodsListCell.self, for: indexPath)
        cell.delegate = self
        cell.selectionStyle = .none
        cell.config(model: self.goodsList[indexPath.section])
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        
        let goods = self.goodsList[indexPath.section]
        goods.isBatchSalesSelected = !goods.isBatchSalesSelected
        if let cell = tableView.cellForRow(at: indexPath) as? QAfterGoodsListCell {
            cell.selectionButton.isSelected = goods.isBatchSalesSelected
        }

    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 16
    }
}

extension QAfterGoodsListVC: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? QAfterGoodsListCell,
            let selectCount = model as? Int,
            let indexPath = self.tableView.indexPath(for: cell) {
            let goods = self.goodsList[indexPath.section]
            goods.userSelectAmount = selectCount
        }
    }
}
