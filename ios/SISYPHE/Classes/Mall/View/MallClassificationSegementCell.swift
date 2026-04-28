//
//  MallClassificationSegementCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit

/// 分类头部Segement
class MallClassificationSegementCell: MallBaseCell {
    class func getHeight(isOpen: Bool, dataArray: [MallCategoryFloorModel]) -> CGFloat {
        let array = dataArray.filter({ $0.type != .ADVERT })
        if array.count > 0 {
            let height = 4.0
            return height + MallClassificationSegementView.getHeight(isOpen: isOpen, dataArray: array)
        }
        return CGFloat.leastNonzeroMagnitude
    }
    
    var selectedOpenClosure: ((Bool) -> Void)?
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(segementView)
        segementView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 4, right: 0))
        }
        segementView.selectedOpenClosure = { [weak self] isOpen in
            self?.layoutIfNeeded()
            self?.selectedOpenClosure?(isOpen)
        }
    }
    
    lazy var segementView: MallClassificationSegementView = {
        let view = MallClassificationSegementView()
        view.backgroundColor = .white
        return view
    }()
}
