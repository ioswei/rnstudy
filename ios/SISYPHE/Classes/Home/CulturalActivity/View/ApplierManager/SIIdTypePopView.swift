//
//  SIIdTypePopView.swift
//  SISYPHE
//
//  Created by blank on 2025/2/24.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import UIKit

class SIIdTypePopView: UIView {
    var dataArray: [String]? {
        didSet {
            tableView.reloadData()
        }
    }
    
    var selectRowBlock: FunctionParam?
    var dismissBlock: Function?

    private lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: IdTypeCell.self)
    }
    
    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismissGesture))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        alpha = 0
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        tableView.cornerRadius = 2
        tableView.borderColor = .adapterColor("#C1C1C1")
        tableView.borderWidth = 0.5
        tableView.backgroundColor = .white
        addGestureRecognizer(dismissGestureRecognizer)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 弹出View（如果已经显示的情况下就会隐藏）
    func show(toView: UIView, rect: CGRect) {
        if superview != nil {
            dismiss()
            return
        }
        toView.addSubview(self)
        self.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        tableView.snp.remakeConstraints { make in
            make.left.equalTo(rect.origin.x)
            make.top.equalTo(rect.origin.y)
            make.width.equalTo(rect.width)
            make.height.equalTo(rect.height)
        }
        layoutIfNeeded()
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
    
    /// 收起View
    func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.alpha = 0
        } completion: { _ in
            self.dismissBlock?()
            self.removeFromSuperview()
        }
    }
    
    @objc private func dismissGesture() {
        dismiss()
    }
}

extension SIIdTypePopView: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return dataArray?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IdTypeCell.self)
        cell.contentTitleLabel.text = dataArray![indexPath.row]
        if indexPath.row == dataArray!.count - 1 {
            cell.lineView.isHidden = true
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if selectRowBlock != nil {
            selectRowBlock!(indexPath.row)
            dismiss()
        }
    }
}

extension SIIdTypePopView: UIGestureRecognizerDelegate {
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        guard let view = touch.view else { return true }
        if view.isKind(of: UITableView.self) == true || view.isKind(of: UITableViewCell.self) == true || view.superview?.isKind(of: UITableViewCell.self) == true {
            return false
        }
        return true
    }
}
