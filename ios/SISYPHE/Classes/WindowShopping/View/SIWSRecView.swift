//
//  SIWSRecView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWSRecView : UIView {
    
    /// 主推商品
    var model: [SIWSRecommendModel]? {
        didSet {
            guard let model = model else { return }
            backgroundColor = .clear
            titleLabel.isHidden = false
            gradientLayer.colors =  [
                UIColor(red: 0.841, green: 0.999, blue: 0.97, alpha: 1).cgColor,
                UIColor(red: 0.96, green: 1, blue: 0.993, alpha: 1).cgColor
            ]
            addData(model)
        }
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_03_500()
        label.textColor = .color_text_icon_black_1
        label.text = "主推商品"
        label.numberOfLines = 1
        label.isHidden = true
        return label
    }()
    
    private lazy var gradientLayer: CAGradientLayer = {
        let layer = CAGradientLayer()
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 1, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: SIWSRecView.size().width, height: SIWSRecView.size().height)
        return layer
    }()
    
    private var itemViews: [SIWSRecViewItemView] = []
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = .radius_m
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        self.frame = CGRect(x: 0, y: 0, width: SIWSRecView.size().width, height: SIWSRecView.size().height)
        self.layer.addSublayer(gradientLayer)
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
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
        var lastView: SIWSRecViewItemView?
        let count = array.count
        for index in 0 ..< min(count, 3) {
            let view = SIWSRecViewItemView()
            view.bookImageView.si.setColorAbsorption(array[index].appImageUrl, array[index].spuType)
            view.nameLabel.text = array[index].title
            view.desLabel.text = array[index].author
            addSubview(view)
            if let lastView = lastView {
                view.snp.makeConstraints { make in
                    make.left.equalTo(SpacingMacro.spacing_s)
                    make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
                    make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                }
            } else {
                view.snp.makeConstraints { make in
                    make.left.equalTo(SpacingMacro.spacing_s)
                    make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
                    make.top.equalTo(titleLabel.snp.bottom).offset(6.sfit)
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

class SIWSRecViewItemView: UIView {
    
    fileprivate lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.backgroundColor = .white
//        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    fileprivate lazy var nameLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_serif_05_600()
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 1
        return label
    }()
    
    fileprivate lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.numberOfLines = 1
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([bookImageView, nameLabel, desLabel])
        bookImageView.snp.makeConstraints { make in
            make.left.bottom.top.equalToSuperview()
            make.width.equalTo(24.sfit)
            make.height.equalTo(SIImageType.book.getHeight(24.sfit))
        }
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.top)
            make.left.equalTo(bookImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview()
        }
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(bookImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
