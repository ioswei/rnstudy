//
//  SIWSCommodityRngeCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class SIWSCommodityRngeCell: BaseCell {
    
    override var model: Any? {
        didSet {
            guard let model = model as? (SIWSGoodsListModel, String) else { return }
            dataView.model = model
        }
    }
    
    private lazy var dataView: SIWSBaseListView = {
        let view = SIWSBaseListView()
        view.postionType = .black
        view.showWidth = QWidthScreen - SpacingMacro.spacing_s * 2.0
        view.delegate = self
        return view
    }()
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(dataView)
        dataView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_m,
                                            right: SpacingMacro.spacing_s))
        }
    }
    
}

extension SIWSCommodityRngeCell: SIWSBaseListViewDelegate {
    func goodsCollection(_ model: SIWSGoodsListModel, _ stationCode: String) {
        self.delegate?.action?(model: model)
    }
}
