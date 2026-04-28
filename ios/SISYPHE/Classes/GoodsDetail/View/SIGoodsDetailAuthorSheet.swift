//
//  SIGoodsDetailAuthorSheet.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/10/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import SiSYPHEUrlRoutes

class SIGoodsDetailAuthorSheet: SIActionSheetView {
    
    let navigationBar = SITopNavigationView()
    
    var models = [SIGoodsDetailAuthorModel]()
    
    override func viewLayout() {
        backgroundColor = .clear
        
        let right = UIButton(type: .custom)
        right.setImage(UIImage.kitIcon(.close_regular), for: .normal)

        // 添加右侧按钮
        navigationBar.addRightButton(barButton: right) { [weak self] in
            self?.dismiss()
        }
        
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
    }
    
    ///创建单个cell
    func createSection(name: String, code: String) -> UIView {
        let sectionView = UIView()
        
        let nameLabel = UILabel(text: name)
        nameLabel.textColor = .color_text_icon_black_1
        nameLabel.font = .font_label_03_500()
        
        let iconImgView = UIImageView(image: SIKitIcon(.arrow_right).si.imageWithTintColor(color: .color_text_icon_black_4))
        
        sectionView.addSubviews([nameLabel, iconImgView])
        nameLabel.snp.makeConstraints { make in
            make.top.left.bottom.equalToSuperview()
            make.right.equalToSuperview().offset(16.sfit)
        }
        
        iconImgView.snp.makeConstraints { make in
            make.top.right.bottom.equalToSuperview()
            make.size.equalTo(CGSize(width: 16.sfit, height: 16.sfit))
        }
        
        sectionView.rx.tapGesture().when(.recognized).subscribe(onNext: { _ in
            ///跳转作者详情
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": code])
        }).disposed(by: rx.disposeBag)
        
        return sectionView
    }
    
    ///设置作者列表
    public func setupAuthorModelsList(models: [SIGoodsDetailAuthorModel], _ title: String = "作者") {
        self.models = models
        navigationBar.title = title
        var lastView: UIView?
        models.enumerated().forEach({ index, item in
            let section = createSection(name: item.name, code: item.code)
            contentView.addSubview(section)
            section.snp.makeConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
                make.right.equalToSuperview().inset(SpacingMacro.spacing_xs)
                make.height.equalTo(18.sfit)
                if let last = lastView {
                    make.top.equalTo(last.snp.bottom).offset(SpacingMacro.spacing_m)
                } else {
                    make.top.equalTo(navigationBar.snp.bottom).offset(SpacingMacro.spacing_s)
                }
                
                if index == models.count - 1 {
                    make.bottom.equalToSuperview().offset(-80.sfit)
                }
            }
            lastView = section
        })
    }
    
    /// 弹出页面
    func showWindow() {
        guard let window = QMainWindow else { return }
        window.addSubview(self)
        snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        showAnmation()
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }

}
