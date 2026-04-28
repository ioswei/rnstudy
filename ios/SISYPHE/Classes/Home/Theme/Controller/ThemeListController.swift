//
//  ThemeListController.swift
//  SISYPHE
//
//  Created by Link on 2022/4/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit

class ThemeListController: BaseViewController {
    /// 搜索按钮
    lazy var searchBarButton = SearchBarButton()

    /// 选择结果View
    lazy var selectedThemeButton = SelectedThemeButton()
    
    /// 筛选菜单
    lazy var themeSelectMenu = ThemeSelectMenu()
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        layoutUI()
        bind()
        selectedThemeButton.title = "探索与思考/大事件与大时代/中世纪的文艺欧洲sssss"
    }
    
    func bind() {
        /// 跳转搜索页面
        searchBarButton.rx.tap.subscribe(onNext: { _ in
//            guard let self = self else { return }
            QLink.link(ThemeSearchController())
        }).disposed(by: rx.disposeBag)
        
        selectedThemeButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.selectedThemeButton.isSelected = !self.selectedThemeButton.isSelected
            
        }).disposed(by: rx.disposeBag)
        
    }
    
    func layoutUI() {
        customNavBarView.addSubview(searchBarButton)
        searchBarButton.snp.makeConstraints { make in
            make.left.equalTo(40)
            make.height.equalTo(36)
            make.bottom.equalTo(-4)
            make.right.equalTo(-16)
        }
        
        view.addSubviews([selectedThemeButton,themeSelectMenu])
        selectedThemeButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
            make.height.equalTo(30)
        }
        
        themeSelectMenu.snp.makeConstraints { make in
            make.top.equalTo(selectedThemeButton.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(250)
        }
    }
    
}
