//
//  UGCSearchHistoryCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class UGCSearchHistoryCell: UITableViewCell {
    private let contentModule: UIView = UIView()
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold18
        label.textColor = .black
        label.text = "大家都在看"
    }
    
    var model = UGCSearchHistroyModel() {
        didSet{
            words = model.history
        }
    }

    var words = [UGCHistroyViewModel]() {
        didSet {
            if words != oldValue {
                setupWordsUI()
            }
        }
    }
    
    var selectedItemClosure: ((String) -> Void)?
    var foldActionClosure: (() -> Void)?
    
    /// 布局相关UI
    private func setupWordsUI() {
        contentModule.removeSubviews()

        for (index, item) in words.enumerated() {
            let cellView = UGCHistoryButtonCell.init(frame: item.wordFrame)
            cellView.backgroundColor = .adapterColor("#F5F5F5")
            cellView.cornerRadius = item.wordFrame.height*0.5
            cellView.isUserInteractionEnabled = true
            cellView.tag = index
            cellView.update(title: item.history)
            cellView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickCell)))
            contentModule.addSubview(cellView)
        }
        
        if model.isCanOpen {
            let openCloseView = UIView.init(frame: model.actionFrame)
            openCloseView.isUserInteractionEnabled = true
            openCloseView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(openCloseClick)))
            openCloseView.backgroundColor = .adapterColor("#F5F5F5")
            openCloseView.cornerRadius = model.actionFrame.height*0.5
            var imageString = ""
            if model.isOpen {
                imageString = "ugc_search_close"
            } else{
                imageString = "ugc_search_open"
            }
            let imageView = UIImageView.init(image: UIImage.init(named: imageString))
            openCloseView.addSubview(imageView)
            imageView.snp.makeConstraints { make in
                make.center.equalToSuperview()
            }
            contentModule.addSubview(openCloseView)
        }
        
    }
    
    @objc func clickCell(tapGesture: UITapGestureRecognizer) {
        if let tag = tapGesture.view?.tag {
            self.selectedItemClosure?(words[tag].history)
        }
    }
    
    @objc func openCloseClick(tapGesture: UITapGestureRecognizer) {
        foldActionClosure?()
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.addSubviews([contentModule])
        contentModule.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
}

internal class UGCHistoryButtonCell: UIView {
    let titleLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .adapterColor("#7A7A7A")
        label.textAlignment = .center
    }
    
//    let hotIcon = UIImageView(image: R.image.mallSearchItemHot())
//
//    let disclosure = UIImageView(
//        image: EFIconFontSisypheTool.imageArrowRight(color: .x046626, size: 12.fit)
//    )
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.backgroundColor = .clear
        self.addSubviews([self.titleLabel])
//        self.disclosure.snp.makeConstraints { make in
//            make.trailing.equalToSuperview().offset(-8.fit)
//            make.centerY.equalToSuperview()
//            make.width.height.equalTo(12.fit)
//        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-12)
            make.top.bottom.equalToSuperview()
        }
        
//        self.hotIcon.snp.makeConstraints { make in
//            make.size.equalTo(CGSize(width: 22, height: 8).fit)
//            make.top.equalToSuperview().offset(-4.fit)
//            make.right.equalTo(self.disclosure).offset(-2.fit)
//        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func update(title: String) {
        self.titleLabel.text = title
    }

}
