//
//  CommentSubListCell.swift
//  SISYPHE
//
//  Created by Link on 2021/12/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import class RxSwift.DisposeBag
import UIKit

class CommentSubListCell: UITableViewCell {
    var disposeBag = DisposeBag()
    override func awakeFromNib() {
        super.awakeFromNib()
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.highlightedView.backgroundColor = UIColor.clear
        disposeBag = DisposeBag()
    }

    /// 评论高亮
    func highlightedFlash(completed: (() -> Void)?) {
        self.insertSubview(self.highlightedView, belowSubview: self.moduleView)
        self.highlightedView.snp.makeConstraints { make in
            make.top.bottom.equalTo(self.moduleView)
            make.left.right.equalToSuperview()
        }
        self.highlightedView.backgroundColor = UIColor.adapterColor("#DFA450", 0.2)
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.4) {
            UIView.animate(withDuration: 0.1) { [weak self] in
                guard let self = self else { return }
                self.highlightedView.backgroundColor = UIColor.clear
                self.highlightedView.removeFromSuperview()
                if completed != nil {
                    completed!()
                }
            }
        }
    }

    lazy var moduleView: CommentSubModuleView = {
        let view = CommentSubModuleView()
        return view
    }()

    lazy var highlightedView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        backgroundColor = UIColor.clear
        let longPressGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
//        moduleView.iconViewTap.require(toFail: longPressGes)
        
        let longPressContentGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        moduleView.contentLabel.addGestureRecognizer(longPressContentGes)
//        moduleView.nameLabelTap.require(toFail: longPressGes)
    }

    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {
            moduleView.moreButton.sendActions(for: .touchUpInside)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: (CommentListModel, CommentListType) = (CommentListModel(), .all) {
        didSet {
            if model.1 == .all { // 处理时间规则
                moduleView.timeLbl.text = QDate.timeTransRule(timeStamp: model.0.createTimeLong)
            } else if model.1 == .detail { // 处理成 年月日
                moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: model.0.createTimeLong)
            }
            moduleView.type = model.1
            moduleView.model = model.0
        }
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(moduleView)
        moduleView.snp.makeConstraints { make in
            make.left.equalTo(64)
            make.right.equalTo(-kMargin)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview()
        }
    }
}
