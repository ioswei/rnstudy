//
//  BookDetailTopHeaderSection.swift
//  SISYPHE
//
//  Created by Link on 2023/1/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit

class BookDetailTopHeaderSection: UIView {
    let slicerView = UIView().then { slicerView in
        slicerView.backgroundColor = .xF7F7F7
    }
    
    var isAllDigest = false {
        didSet{
            if isAllDigest {
                slicerView.snp.updateConstraints { make in
                    make.height.equalTo(12)
                }
            }else{
                slicerView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
            }
        }
    }
    
    /// 点击排序
    var sortBlock: ((CommentListNetType) -> Void)?
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: [ReviewExcerptListModel] = [ReviewExcerptListModel]() {
        didSet {
            if model.isEmpty {
                defaultButton.isHidden = true
                newButton.isHidden = true
                lineView.isHidden = true
            }else{
                defaultButton.isHidden = false
                newButton.isHidden = false
                lineView.isHidden = false
            }
        }
    }
    
    /// 设置count
    func setCommentCount(count: Int) {
        defaultButton.isHidden = count == 0
        newButton.isHidden = count == 0
        lineView.isHidden = count == 0
        countLabel.text = " (\(count))"
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        viewLayout()
    }
    
    func viewLayout() {
        addSubview(titleLbl)
        addSubview(countLabel)
        addSubview(defaultButton)
        addSubview(newButton)
        addSubview(slicerView)
        slicerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(0)
        }
        
        titleLbl.snp.remakeConstraints { make in
            make.top.equalTo(slicerView.snp.bottom).offset(12)
            make.left.equalTo(kMargin)
            make.height.equalTo(22)
        }
        
        countLabel.snp.remakeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(0)
            make.height.equalTo(24)
        }
        
        newButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }
        
        defaultButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-50)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }
        
        lineView = UIView().then { lineView in
            lineView.backgroundColor = .adapterColor("#CCCCCC")
        }
        
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(defaultButton.snp.right)
            make.width.equalTo(0.5)
            make.height.equalTo(13)
            make.centerY.equalTo(titleLbl)
        }
    }
    
    /// 点击事件
    @objc func sortButtonClick(button: UIButton) {
        if button == selectedButton {
            return
        }
        selectedButton?.isSelected = false
        button.isSelected = true
        selectedButton = button
        
        if sortBlock != nil {
            sortBlock!(CommentListNetType(rawValue: button.tag) ?? CommentListNetType.normal)
        }
    }
    
    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.text = "书评"
        titleLbl.font = .xSemibold(16)
        return titleLbl
    }()
    
    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.text = " (0)"
        titleLbl.textColor = UIColor.black
        titleLbl.font = .xSemibold(16)
        return titleLbl
    }()
    
    var selectedButton: UIButton?
    
    var lineView: UIView!
    /// 默认按钮
    lazy var defaultButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "默认", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.isSelected = true
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.normal.rawValue
        selectedButton = button
    }
    
    /// 最新按钮
    lazy var newButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "最新", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.new.rawValue
    }
}
