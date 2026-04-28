//
//  TravelCustomNewBookShelvesCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class TravelCustomNewBookShelvesCell: StoreNewBookShelvesCell {
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        //==============更多按钮在下面
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.contentLbl)
        self.contentLbl.snp.makeConstraints { maker in
            maker.top.equalTo(6)
            maker.height.equalTo(24)
            maker.left.right.equalToSuperview()
        }
        self.contentView.addSubview(self.goodsListView)
        self.goodsListView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(contentLbl.snp.bottom)
            maker.height.equalTo(462.fit+12+26-20)
        }
        
        self.contentView.addSubview(self.pageControl)
        self.contentView.addSubview(self.moreLabelView)
        self.moreLabelView.snp.remakeConstraints { maker in
            maker.top.equalTo(goodsListView.snp.bottom).offset(52-26)
            maker.left.right.bottom.equalToSuperview()
            maker.height.equalTo(24)
        }
        
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(6)
            maker.bottom.equalTo(self.moreLabelView.snp.top).offset(-18)
        }
        //==============结束
        pageControl.setFillColor(UIColor.adapterColor("#E91231"), for: .selected)
        pageControl.setFillColor(UIColor.adapterColor("#F2F2F2"), for: .normal)
        self.toolBarStyle = .travelCustom
        
        
    }
    
}
