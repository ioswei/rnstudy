//
//  CulturalDetailCommentCell.swift
//  SISYPHE
//
//  Created by Link on 2021/12/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import let SiSYPHEBase.kMargin
import UIKit

class CulturalDetailCommentCell: BaseCell {
    var clickCommentBlock: Function?
    
    lazy var tableView: UITableView = {
        let tableView = UITableView(
            frame: CGRect.zero, style: .plain)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.isScrollEnabled = false
        tableView.register(cellWithClass: CulturalCommentCell.self)
        return tableView
    }()
    
    var modelList = LifeCommentModel() {
        didSet {
            self.upContentCons()
            commentCountLabel.text = modelList.totalStr
            self.tableView.reloadData()
        }
    }
    
    lazy var commentContentView: UIView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }
    
    lazy var noCommentView = UIView().then { view in
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 49.5)
        view.addSubview(contentLabel)
        contentLabel.frame = CGRect(x: 16, y: 11.5, width: QWidthScreen - 50, height: 22)
    }
    
    lazy var commentLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold16
        view.textColor = .x333333
        view.text = "评论"
        return view
    }()
    
    lazy var commentCountLabel: UILabel = {
        let view = UILabel()
        view.font = .xSemibold(12)
        view.textColor = .x333333
        view.text = ""
        return view
    }()
    
    lazy var contentLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textAlignment = .justified
        view.textColor = UIColor.x333333
        view.text = "暂无评论，快来分享吧～"
        view.numberOfLines = 5
        return view
    }()
    
    lazy var showAlllabel = UILabel().then {
        $0.text = "查看全部"
        $0.textColor = .xD7A462
        $0.font = .xRegular(12)
    }
    
    lazy var showAllImageView = UIImageView(
        image: R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .xD7A462))
    
    lazy var moreView: UIView = {
        let headerView = UIView()
        headerView.backgroundColor = UIColor.white
        
        headerView.addSubview(showAlllabel)
        headerView.addSubview(showAllImageView)
        
        showAlllabel.snp.makeConstraints { make in
            make.right.equalTo(-32)
            make.top.equalToSuperview()
            make.height.equalTo(20)
            make.centerY.equalToSuperview()
        }
        
        showAllImageView.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(showAlllabel)
        }
        return headerView
    }()
    
    override func mounted() {
        backgroundColor = .adapterColor("#f8f8f8")
    }
    
    override func viewLayout() {
        backgroundColor = .color_background_gray_1
        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true
        
        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        groupView.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(50.5)
            make.left.bottom.right.equalToSuperview()
        }
        
        selectionStyle = .none
        groupView.addSubview(commentContentView)
        commentContentView.addSubview(moreView)
        commentContentView.addSubview(commentLabel)
        commentContentView.addSubview(commentCountLabel)
        
        addCons()
    }
    
    func upContentCons() {
        if modelList.list.count > 0 {
            self.tableView.tableFooterView = nil
        } else {
            self.tableView.tableFooterView = noCommentView
        }
        self.showAlllabel.isHidden = modelList.list.count < 1
        self.showAllImageView.isHidden = modelList.list.count < 1
    }
    
    func addCons() {
        commentContentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(34)
        }
        commentLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        self.commentCountLabel.snp.makeConstraints { make in
            make.left.equalTo(commentLabel.snp.right).offset(4)
            make.top.equalTo(commentLabel).offset(0)
        }
        
        self.moreView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.height.equalTo(32)
            make.centerY.equalTo(self.commentLabel)
        }
    }
}

extension CulturalDetailCommentCell: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.modelList.list.count
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CulturalCommentCell.self)
        cell.commentItem = self.modelList.list[indexPath.row]
        cell.lineView.isHidden = indexPath.row == self.modelList.list.count - 1
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        self.clickCommentBlock?()
    }
}
