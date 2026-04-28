//
//  GoodsGroupPopView.swift
//  SISYPHE
//
//  Created by Link on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class GoodsGroupPopView: UIView {
    static let contentHight = QHeightScreen * 650.0/812.0
    static let contentMinY: CGFloat = QHeightScreen-GoodsGroupPopView.contentHight
    private lazy var contentView = UIView().then { view in
        view.frame = CGRect(x: 0, y: QHeightScreen, width: QWidthScreen, height: GoodsGroupPopView.contentHight)
        view.backgroundColor = .white
        view.si.roundCorners([.topLeft, .topRight], radius: 12)
    }
    
    private lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "优惠组合", fontColor: .black)
    }
    
    private lazy var tableView = UITableView(frame: CGRect.zero, style: .plain).then { tableView in
        tableView.showsVerticalScrollIndicator = false
        tableView.backgroundColor = UIColor.white
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: GoodsGroupPopCell.self)
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 4, right: 0)
    }
    
    private lazy var closeButton = NoHighlightButton().then { button in
        button.setImage(R.image.goods_group_close_btn(), for: .normal)
        button.addTarget(self, action: #selector(dismissView), for: .touchUpInside)
    }
    
    private lazy var coverButton = UIButton().then { button in
        button.addTarget(self, action: #selector(dismissView), for: .touchUpInside)
        button.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: GoodsGroupPopView.contentMinY)
    }
    
    private lazy var changeGroupView = GoodsGroupChangeGoodsView()
    var displaySkuCode = ""
    var groupGoodsList: [GroupGoodsModel] = [GroupGoodsModel]() {
        didSet{
            self.tableView.reloadData()
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.0)
        layoutUI()
    }
    
    func layoutUI() {
        addSubview(contentView)
        addSubview(coverButton)
        contentView.addSubviews([titleLabel,tableView,closeButton])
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
            make.top.equalTo(44)
            make.left.right.bottom.equalToSuperview()
        }
    }
    
    func popView() {
        self.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        UIView.animate(withDuration: 0.25) {
            self.backgroundColor = .xBlack(0.5)
            self.contentView.y = GoodsGroupPopView.contentMinY
        }
    }
    
    @objc func dismissView() {
        if self.changeGroupView.superview != nil {
            self.changeGroupView.dismissView()
            self.tableView.reloadData()
            return
        }
        UIView.animate(withDuration: 0.25) {
            self.backgroundColor = .xBlack(0.0)
            self.contentView.y = QHeightScreen
        } completion: { flag in
            self.removeFromSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension GoodsGroupPopView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.groupGoodsList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: GoodsGroupPopCell.self, for: indexPath)
        cell.changeGroupView = self.changeGroupView
        cell.displaySkuCode = self.displaySkuCode
        cell.groupGoodsItem = self.groupGoodsList[indexPath.row]
        cell.dissmissBlock = {[weak self] in
            self?.dismissView()
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let item = self.groupGoodsList[indexPath.row]
        if item.isAllShort {
            return 336 - 22
        }else{
            return 336
        }
    }
}


