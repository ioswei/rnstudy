//
//  SIWSExclusiveView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/3.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWSExclusiveView: UIView {
    
    /// 独家推荐
    var model: [SIWSRecommendModel]? {
        didSet {
            guard let model = model else { return }
            backgroundColor = .clear
            gradientLayer.colors =  [
                UIColor(red: 1, green: 0.974, blue: 0.84, alpha: 1).cgColor,
                UIColor(red: 1, green: 0.994, blue: 0.96, alpha: 1).cgColor
            ]
            titleLabel.isHidden = false
            addData(model)
        }
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_03_500()
        label.text = "独家专享"
        label.numberOfLines = 1
        label.isHidden = true
        return label
    }()
    
    private lazy var gradientLayer: CAGradientLayer = {
        let layer = CAGradientLayer()
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 1, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: SIWSExclusiveView.size().width, height: SIWSExclusiveView.size().height)
        return layer
    }()
    
    private var itemViews: [SIWSExclusiveItemView] = []
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = .radius_m
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        self.frame = CGRect(x: 0, y: 0, width: SIWSRecView.size().width, height: SIWSRecView.size().height)
        self.layer.addSublayer(gradientLayer)
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
            make.left.top.equalTo(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func addData(_ array: [SIWSRecommendModel]) {
        itemViews.forEach { view in
            view.removeFromSuperview()
        }
        itemViews.removeAll()
        if array.count == 0 {
            return
        }
        var lastView: SIWSExclusiveItemView?
        let count = array.count
        for index in 0 ..< min(count, 3) {
            let view = SIWSExclusiveItemView()
//            let view = SIImageView(imageType: .book)
//            view.clipsToBounds = true
            view.bookImageView.backgroundColor = .white
            view.bookImageView.si.setColorAbsorption(array[index].appImageUrl, array[index].spuType)
            insertSubview(view, at: 1)
            if index == 0 {
                view.snp.makeConstraints { make in
                    make.top.equalTo(titleLabel.snp.bottom).offset(11.sfit)
                    make.width.equalTo(80.sfit)
                    make.height.equalTo(SIImageType.book.getHeight(80.sfit))
                    make.centerX.equalToSuperview()
                }
                view.si.addShadow(shadowType: .shadow_s_onwhite, cornerRadius: 0)
            } else if index == 1 {
                view.snp.makeConstraints { make in
                    make.left.equalTo(SpacingMacro.spacing_s)
                    make.width.equalTo(60.sfit)
                    make.height.equalTo(SIImageType.book.getHeight(60.sfit))
                    if let lastView = lastView {
                        make.bottom.equalTo(lastView.snp.bottom)
                    }
                }
            } else if index == 2 {
                view.snp.makeConstraints { make in
                    make.right.equalTo(-SpacingMacro.spacing_s)
                    make.width.equalTo(60.sfit)
                    make.height.equalTo(SIImageType.book.getHeight(60.sfit))
                    if let lastView = lastView {
                        make.bottom.equalTo(lastView.snp.bottom)
                    }
                }
            }
            lastView = view
            itemViews.append(view)
        }
    }
    
    class func size() ->CGSize {
        return CGSize(width: (QWidthScreen - SpacingMacro.spacing_m*2 - SpacingMacro.spacing_s) / 2.0, height: 173.sfit)
    }
}

class SIWSExclusiveItemView: UIView {
    
    fileprivate lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
     }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .red
        addSubviews([bookImageView])
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
