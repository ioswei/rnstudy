//
//  QAvatorTableCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit


class QAvatorTableCell: UITableViewCell {

    private lazy var avatarBackground = UIView().then { (view) in
        view.clipsToBounds = false
        let shadowView = UIView()
        shadowView.backgroundColor = .white
        shadowView.si.add(cornerRadius: 20, shadowColor: .x666666, shadowOffset: CGSize(width: 0, height: 10))
        view.addSubview(shadowView)
        shadowView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(40)
            maker.centerX.equalToSuperview()
            maker.bottom.equalToSuperview().offset(-16)
        }
        view.addSubview(self.avatarImageView)
        self.avatarImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        view.addSubview(self.editImageView)
        self.editImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(20)
            maker.right.bottom.equalTo(self.avatarImageView)
        }
    }

    lazy var avatarImageView = UIImageView(image: R.image.pld_avatar_male()).then { (imageView) in
        imageView.backgroundColor = .xFAFAFA
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 48
        imageView.si.addHeaderBorder()
    }

    lazy var editImageView = UIImageView(image: R.image.infoIconEdit())

    var disposeBag = DisposeBag()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    func viewLayout() {
        self.contentView.backgroundColor = .xFAFAFA
        self.contentView.addSubview(self.avatarBackground)
        self.avatarBackground.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(96)
            maker.centerX.equalToSuperview()
            maker.top.equalTo(24)
        }
    }

}
