//
//  QCompanyView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit

class QCompanyView: QModalView {
    var resultBlock:FunctionParam?
    var selectedIndex = -1
    var dataList:[[String:Any]]? {
        willSet{
            DispatchQueue.main.async {
                self.customTableView.reloadData()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        customTableView.register(cellWithClass: QTableCell.self)
    }
    
    //MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 445.fit
        self.titleLabel.isHidden = false
        self.lineView.isHidden = false
        self.titleLabel.text = R.string.localizable.expressCompanyNavigationTitle()
        
        backView.addSubview(customTableView)
        customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(lineView.snp.bottom)
            make.left.bottom.right.equalToSuperview()
        }
    }
    
    //MARK: - getter
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorColor = .xBlack(0.08)
        view.si.bottomView()
        view.backgroundColor = .white
        view.dataSource = self
        view.delegate = self
        view.rowHeight = 56.fit
        
        return view
    }()
}

extension QCompanyView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if dataList == nil {
            return 0
        }
        
        return dataList!.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let row = indexPath.row
        
        let cell = tableView.dequeueReusableCell(withIdentifier: String(describing: QTableCell.self)) as! QTableCell
        cell.selectionStyle = .none
        cell.titleLabel.text = dataList![row]["companyName"] as? String 
        cell.titlePostionTop = 20.fit
        if self.selectedIndex == indexPath.row {
            cell.iconView.image = R.image.ic_pop_selected()
        } else {
            cell.iconView.image = nil
        }
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        selectedIndex = indexPath.row
        if resultBlock != nil {
            self.resultBlock?(self.dataList![selectedIndex])
        }
        self.dismiss()
        customTableView.reloadData()
    }
    
}
