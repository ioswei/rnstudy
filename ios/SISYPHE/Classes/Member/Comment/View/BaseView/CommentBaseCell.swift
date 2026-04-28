//
//  CommentBaseCell.swift
//  SISYPHE
//
//  Created by Link on 2021/12/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import class SiSYPHEBase.BaseCell

import UIKit

class CommentBaseCell: UITableViewCell {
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

    lazy var moduleView: CommentModuleView = {
        let view = CommentModuleView()
        return view
    }()

    lazy var highlightedView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
}
