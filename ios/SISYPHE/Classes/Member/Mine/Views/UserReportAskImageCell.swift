//
//  UserReportAskImageCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit

class UserReportAskImageCell: UITableViewCell {

    var disposeBag = DisposeBag()
    var actionClosure: Function?
    var model: UserReportModel? {
        didSet {
            self.firstDeleteBtn.isHidden = true
            self.twoDeleteBtn.isHidden = true
            self.threeDeleteBtn.isHidden = true

            self.twoImageView.isHidden = true
            self.threeImageView.isHidden = true

            if let images = model?.images {
                if images.count == 1 {
                    self.twoImageView.image = R.image.ic_add()
                    self.twoImageView.isUserInteractionEnabled = true
                    self.twoImageView.isHidden = false
                } else if images.count == 2 {
                    self.threeImageView.image = R.image.ic_add()
                    self.threeImageView.isUserInteractionEnabled = true
                    self.threeImageView.isHidden = false
                } else if images.count == 0 {
                    self.firstImageView.isUserInteractionEnabled = true
                    self.firstImageView.image = R.image.ic_add()
                }
                var index = 0
                for image in images {
                    if index == 0 {
                        self.firstImageView.image = image
                        self.firstImageView.isUserInteractionEnabled = false
                        self.firstDeleteBtn.isHidden = false
                    } else if index == 1 {
                        self.twoImageView.image = image
                        self.twoImageView.isHidden = false
                        self.twoImageView.isUserInteractionEnabled = false
                        self.twoDeleteBtn.isHidden = false
                    } else {
                        self.threeImageView.image = image
                        self.threeImageView.isHidden = false
                        self.threeImageView.isUserInteractionEnabled = false
                        self.threeDeleteBtn.isHidden = false
                    }
                    index += 1
                }
            } else {
                self.firstImageView.isUserInteractionEnabled = true
                self.firstImageView.image = R.image.ic_add()
            }
        }
    }
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
        self.firstImageView.rx.tap().subscribe(onNext: { [weak self] in
            self?.actionClosure?()
        }).disposed(by: rx.disposeBag)

        self.twoImageView.rx.tap().subscribe(onNext: { [weak self] in
            self?.actionClosure?()
        }).disposed(by: rx.disposeBag)

        self.threeImageView.rx.tap().subscribe(onNext: { [weak self] in
            self?.actionClosure?()
        }).disposed(by: rx.disposeBag)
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
        self.backgroundColor = .white
        self.selectionStyle = .none

        self.contentView.addSubview(self.firstImageView)
        self.firstImageView.snp.makeConstraints { (make) in
            make.bottom.equalToSuperview().offset(-16)
            make.top.equalTo(12)
            make.left.equalTo(16)
            make.height.width.equalTo(104)
        }

        self.contentView.addSubview(self.firstDeleteBtn)
        self.firstDeleteBtn.snp.makeConstraints { (make) in
            make.top.equalTo(firstImageView.snp.top).offset(-10)
            make.left.equalTo(firstImageView.snp.right).offset(-10)
            make.height.width.equalTo(20)
        }

        self.contentView.addSubview(self.twoImageView)
        self.twoImageView.snp.makeConstraints { (make) in
            make.centerY.height.width.equalTo(firstImageView)
            make.left.equalTo(firstImageView.snp.right).offset(16)
        }

        self.contentView.addSubview(self.twoDeleteBtn)
        self.twoDeleteBtn.snp.makeConstraints { (make) in
            make.centerY.height.width.equalTo(firstDeleteBtn)
            make.left.equalTo(twoImageView.snp.right).offset(-10)
        }

        self.contentView.addSubview(self.threeImageView)
        self.threeImageView.snp.makeConstraints { (make) in
            make.centerY.height.width.equalTo(firstImageView)
            make.left.equalTo(twoImageView.snp.right).offset(16)
        }

        self.contentView.addSubview(self.threeDeleteBtn)
        self.threeDeleteBtn.snp.makeConstraints { (make) in
            make.centerY.height.width.equalTo(firstDeleteBtn)
            make.left.equalTo(threeImageView.snp.right).offset(-10)
        }
    }

    @objc func deleteBtnAction(button: UIButton) {
        if let imageCount = self.model?.images?.count, button.tag <= imageCount - 1 {
            self.model?.images?.remove(at: button.tag)
            if let tableView = self.superview as? UITableView {
                tableView.reloadData()
            }
        }
    }

    lazy var firstImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.si.viewRadius(4)
        view.image = R.image.ic_add()
        view.isUserInteractionEnabled = true

        return view
    }()

    lazy var twoImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.si.viewRadius(4)
        view.isHidden = true
        view.isUserInteractionEnabled = true

        return view
    }()

    lazy var threeImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.si.viewRadius(4)
        view.isHidden = true
        view.isUserInteractionEnabled = true

        return view
    }()

    lazy var firstDeleteBtn: UIButton = {
        let view = UIButton()
        view.si.viewRadius(4)
        view.tag = 0
        view.setImage(R.image.ic_photo_close(), for: .normal)
        view.isHidden = true
        view.addTarget(self, action: #selector(deleteBtnAction(button:)), for: .touchUpInside)
        return view
    }()

    lazy var twoDeleteBtn: UIButton = {
        let view = UIButton()
        view.si.viewRadius(4)
        view.tag = 1
        view.setImage(R.image.ic_photo_close(), for: .normal)
        view.isHidden = true
        view.addTarget(self, action: #selector(deleteBtnAction(button:)), for: .touchUpInside)
        return view
    }()

    lazy var threeDeleteBtn: UIButton = {
        let view = UIButton()
        view.si.viewRadius(4)
        view.tag = 2
        view.setImage(R.image.ic_photo_close(), for: .normal)
        view.isHidden = true
        view.addTarget(self, action: #selector(deleteBtnAction(button:)), for: .touchUpInside)
        return view
    }()
}
