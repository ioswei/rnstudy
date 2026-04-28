//
//  GoodsGroupChangeGoodsView.swift
//  SISYPHE
//
//  Created by Link on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

class GoodsGroupChangeGoodsView: UIView {
    private lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "请选择组合内商品", fontColor: .black)
    }

    private lazy var tableView = UITableView(frame: CGRect.zero, style: .plain).then { tableView in
        tableView.showsVerticalScrollIndicator = false
        tableView.backgroundColor = UIColor.white
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.rowHeight = 145
        tableView.register(cellWithClass: GoodsGroupChangeCell.self)
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 4, right: 0)
    }

    private lazy var closeButton = NoHighlightButton().then { button in
        button.setImage(R.image.goods_group_close_btn(), for: .normal)
        button.addTarget(self, action: #selector(dismissView), for: .touchUpInside)
    }

    private lazy var confirmButton = UIButton().then { button in
        button.qk.setProperty(font: .xMedium(14), title: "确定", fontColor: .white)
        button.backgroundColor = .x046626
        button.cornerRadius = 4
        button.addTarget(self, action: #selector(confirmClick), for: .touchUpInside)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        layoutUI()
    }
    
    var groupGoodItem = GroupGoodsListModel() {
        didSet{
            preSelectedGoods = groupGoodItem.currentSKU ?? GroupGoodsListComponentModel()
            self.tableView.reloadData()
        }
    }
    
    var preSelectedGoods = GroupGoodsListComponentModel()

    func layoutUI() {
        addSubviews([titleLabel, tableView, closeButton, confirmButton])
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(16)
            make.height.equalTo(22)
            make.centerX.equalToSuperview()
        }

        closeButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-5)
            make.centerY.equalTo(titleLabel)
            make.size.equalTo(CGSize(width: 37, height: 40))
        }

        tableView.snp.makeConstraints { make in
            make.top.equalTo(50)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(confirmButton.snp.top).offset(-16)
        }

        confirmButton.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(-(5 + QSafeHeightBottom()))
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(44)
        }
    }

    func popView() {
        frame = CGRect(x: 0, y: QHeightScreen, width: QWidthScreen, height: GoodsGroupPopView.contentHight)
        si.roundCorners([.topLeft, .topRight], radius: 12)
        UIView.animate(withDuration: 0.25) {
            self.y = GoodsGroupPopView.contentMinY
        }
    }

    @objc func dismissView() {
        UIView.animate(withDuration: 0.25) {
            self.y = QHeightScreen
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    @objc func confirmClick() {
        groupGoodItem.currentSKU = preSelectedGoods
        dismissView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension GoodsGroupChangeGoodsView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return groupGoodItem.comboGroupDetails.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: GoodsGroupChangeCell.self, for: indexPath)
        let nowItem = groupGoodItem.comboGroupDetails[indexPath.row]
        cell.groupGoodItem = groupGoodItem.comboGroupDetails[indexPath.row]
        
        if nowItem.skuCode == preSelectedGoods.skuCode {
            cell.checkBox.image = R.image.ic_selected_s()
        }else{
            cell.checkBox.image = R.image.ic_selected_n()
        }
        
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let item = groupGoodItem.comboGroupDetails[indexPath.row]
        preSelectedGoods = item
        tableView.reloadData()
    }
}
