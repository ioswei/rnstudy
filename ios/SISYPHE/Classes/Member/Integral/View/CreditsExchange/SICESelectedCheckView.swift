//
//  SICESelectedCheckView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

class SICESelectedCheckView: UIView {
    
    /// 需要修改的数据列表
    var models = [IntegralGoodsModel]()
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.tableFooterView = UIView()
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.register(cellWithClass: SICreditsExchangeCell.self)
    }
    
    //MARK: - init funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.height.equalTo(100)
        }
    }

    //MARK: - 数据
    func setupModels(_ list: [IntegralGoodsModel]) {
        models = list
        
        ///设置目前最新能兑换的数量
        models.forEach({
            
            $0.number = $0.stateInfoDTO?.userLeftAmount ?? 0
        })
        
        tableView.reloadData {
            
        }
        ///计算高度
        let count = list.count > 3 ? 3 : list.count
        let height = count.cgFloat * (80.sfit + SpacingMacro.spacing_s)
        let spacingHeight = SpacingMacro.spacing_s * (count - 1).cgFloat
        tableView.snp.updateConstraints { make in
            make.height.equalTo(height + spacingHeight)
        }
    }
    
}

extension SICESelectedCheckView: UITableViewDelegate, UITableViewDataSource {
   
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return models.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SICreditsExchangeCell.self)
        cell.styleEnum = .check
        cell.checkDialogCSS()
        if let model = models[safe: indexPath.row] {
            cell.setupModel(model)
            ///辅助信息
            cell.modifyDescString(model.tooltipMsg)
        }
        cell.delegate = self
        cell.bottomLine.isHidden = indexPath.row == models.count - 1
        cell.isFirstOne = indexPath.row == 0
        return cell
    }
    
}

//Cell点击事件
extension SICESelectedCheckView: BaseCellDelegate {
    
    
    
}
