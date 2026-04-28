//
//  SIWSBaseListCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class SIWSBaseListCell: BaseCell {

    override var model: Any? {
        didSet {
            guard let model = model as? (SIWSGoodsListModel, String) else { return }
            dataView.model = model
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var dataView: SIWSBaseListView = {
        let view = SIWSBaseListView()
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
        
        containerView.cornerRadius = .radius_m
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubview(dataView)
        dataView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
    }
    
}

extension SIWSBaseListCell: SIWSBaseListViewDelegate {
    func goodsCollection(_ model: SIWSGoodsListModel, _ stationCode: String) {
        self.delegate?.action?(model: model)
    }
}
