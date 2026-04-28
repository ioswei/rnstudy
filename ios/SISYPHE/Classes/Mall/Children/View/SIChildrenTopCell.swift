//
//  SIChildrenTopCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import let SiSYPHEBase.NavBarHeight

class SIChildrenTopCell: SIChildrenBaseCell {
    
    /// 当前搜索文字
    public var searchString = ""
    
    override var model: Any? {
        didSet {
            if let model = model as? SIChildrenTopModel {
                bottomBg.image = UIImage(named: "children_top_bottom_bg")?.si.imageWithTintColor(color: .adapterColor(model.backgroundColor))
            }
        }
    }
    
    /// 背景颜色
    override var bgColor: String {
        didSet {                
        }
    }
    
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
        
        contentView.addSubview(searchView)
        searchView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(QSearchView.searchHeight)
            make.top.equalTo(NavBarHeight+SpacingMacro.spacing_xs)
        }
        
        contentView.addSubview(bottomBg)
        bottomBg.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }
    }
    
    override func bind() {
        searchView.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.searchString = string
        }
        
        searchView.searchAction = { [weak self] in
            guard let `self` = self else { return }
            /// 跳转搜索
            self.showSearchView()
        }
        
        searchView.scannerAction = {
            /// 打开扫一扫
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        }
    }
    
    /// 搜索
    private func showSearchView() {
        Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_搜索框"])
        routeToURL(SiSYPHEURLPathMap.routeSearchChildren.rawValue, ["searchShading": searchString, "sourceFrom": "童书馆", "sourceFromRouter": ""], context: searchView.dataArray)
    }
    
    lazy var searchView = QSearchView().then { view in
        view.edges = UIEdgeInsets.zero
        view.bgColor = .clear
        view.isShowCartButton = false
        view.backgroundColor = UIColor.clear
        view.searchBgColor = UIColor.xWhite(0.9)
        view.scannerButton.setImage(UIImage(named: "home_scanner_icon")?.si.imageWithTintColor(color: .color_text_icon_black_2), for: .normal)
    }
    
    private lazy var bottomBg: UIImageView = {
        let imageView = UIImageView(image: UIImage(named: "children_top_bottom_bg")?.si.imageWithTintColor(color: .adapterColor("#D7EF93")))
        return imageView
    }()
}
