//
//  InvoiceSearchPopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit
import IQKeyboardManagerSwift

class InvoiceSearchPopView: UIButton {
    var choseResultBlock: ((InvoiceSearchModel) -> Void)?
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault(true)
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.register(cellWithClass: InvoiceSearchCell.self)
    }
    
    var models: [InvoiceSearchModel] = [InvoiceSearchModel]() {
        didSet {
            if models.count <= 0 {
                self.dismiss()
            }
            self.tableView.reloadData()
        }
    }
    
    var searchKey = ""
    
    func show() {
        self.isHidden = false
        IQKeyboardManager.shared.shouldResignOnTouchOutside = false
        IQKeyboardManager.shared.enable = false
    }
    
    func dismiss() {
        self.isHidden = true
        IQKeyboardManager.shared.shouldResignOnTouchOutside = true
        IQKeyboardManager.shared.enable = true
    }
    
    func configSearchData(models:[InvoiceSearchModel] , searchKey: String) {
        self.models = models
        self.searchKey = searchKey
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

extension InvoiceSearchPopView: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.models.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: InvoiceSearchCell.self, for: indexPath)
        let item = self.models[indexPath.row]
        cell.nameLabel.attributedText = item.buyerName.masString(masString: self.searchKey, color: .x046626, font: .xRegular(14))
        cell.codeLabel.text = item.buyerTaxpayerId
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return InvoiceSearchCell.cellHeight
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        self.endEditing(true)
        self.choseResultBlock?(self.models[indexPath.row])
//        self.dismiss()
    }
}


class InvoiceSearchCell: BaseCell {
    static let cellHeight: CGFloat = 49
    
    lazy var nameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x333333)
    }
    
    lazy var codeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x999999)
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        contentView.addSubviews([nameLabel, codeLabel])
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
            make.height.equalTo(20)
        }
        
        codeLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom)
            make.height.equalTo(17)
        }
        
        self.selectionStyle = .default
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
