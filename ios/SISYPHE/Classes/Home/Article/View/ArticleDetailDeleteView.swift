//
//  ThemeDetailDeleteView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ArticleDetailDeleteView: UIView {
    // MARK: - system

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
        viewLayout()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout

    func viewLayout() {
        // addSubViews
        backgroundColor = .clear
        addSubview(mainView)
        mainView.addSubview(label2)
        makeConstraints()
    }

    // MARK: - makeConstraints

    func makeConstraints() {
        mainView.snp.makeConstraints {
            $0.top.equalTo(170)
            $0.width.equalTo(100)
            $0.centerX.equalToSuperview()
            $0.left.right.equalToSuperview()
        }

        label2.snp.makeConstraints {
            $0.leading.equalTo(20)
            $0.right.equalTo(-20)
            $0.top.equalTo(mainView.snp.bottom).offset(25)
        }
    }

    // MARK: - Properties

    // MARK: - - lazy

    lazy var mainView: UIImageView = {
        let view = UIImageView()
        view.image = R.image.no_delete()
        view.contentMode = .scaleAspectFit
        return view
    }()

    lazy var label2: UILabel = {
        let label = UILabel.label(.xRegular(14), textColor: .x7A7A7A, text: "当前文章已删除")
        label.textAlignment = .center
        return label
    }()
}
