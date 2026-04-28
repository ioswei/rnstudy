//
//  AuthorIntroductionCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

import SnapKit


class AuthorDetailBaseTablView: UITableView {
    static var gestureRecognizer: Bool = true
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        return AuthorDetailBaseTablView.gestureRecognizer
    }
}

class AuthorIntroductionCell: BaseCell {
  
    override func viewLayout() {
        self.backgroundColor = .clear
        self.contentView.addSubview(self.authorImageView)
        self.authorImageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.contentView.addSubview(self.customContentView)
        self.customContentView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.customContentView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(NavBarHeight)
            maker.left.right.equalToSuperview()
            maker.bottom.equalToSuperview().offset(-55)
        }

        self.authorImageView.addSubview(self.contentMaskView)
        self.contentMaskView.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
            maker.height.equalTo(88)
        }

        self.contentView.addSubview(self.completeButton)
        self.completeButton.snp.makeConstraints { maker in
            maker.width.equalTo(100)
            maker.height.equalTo(24)
            maker.centerX.equalToSuperview()
            maker.bottom.equalTo(-8)
        }

        self.contentView.addSubview(self.commentButton)
        self.commentButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.width.equalTo(100)
            make.bottom.equalToSuperview()
        }
    }

    override func bind() {
        self.completeButton.rx.tap.throttle(RxTimeInterval.milliseconds(300),
                                            latest: false,
                                            scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
                                                self?.delegate?.action?()
                                            }).disposed(by: self.rx.disposeBag)
        self.commentButton.rx.tap.throttle(RxTimeInterval.milliseconds(300),
                                            latest: false,
                                            scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
                                                self?.delegate?.commentAction?()
                                            }).disposed(by: self.rx.disposeBag)
    }
    override var model: Any? {
        didSet {
            if let viewModel = model as? AuthorViewModel {
                self.authorViewModel = viewModel
                self.completeButton.isHidden = !self.authorViewModel.basicIsExpand
                self.authorImageView.si.loadImagePath(path: self.authorViewModel.authorModel?.imgUrl,
                                                   placeholder: R.image.author_coverImage())
                self.commentNumberLable.text = viewModel.authorModel?.commentNumStr
                self.commentButton.isHidden = false
                self.tableView.reloadData()
            }
        }
    }
    private var authorViewModel: AuthorViewModel = AuthorViewModel()
    var expand: Bool = false {
        didSet {
            self.tableView.isUserInteractionEnabled = self.expand
            if !self.expand && self.tableView.contentOffset.y > 0 {
                self.tableView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
            }
            DispatchQueue.main.asyncAfter(deadline: .now()+0.05) {
                self.tableView.reloadRows(at: [IndexPath.init(row: 2, section: 0)], with: .fade)
            }
            
            if self.expand {
                if let authorModel = self.authorViewModel.authorModel {
                    let params = ["authorCode": authorModel.authorCode, "authorName": authorModel.authorName]
                    Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_unfold.rawValue, properties: params)
                }
            }
        }
    }
    func  updateCompleteButtonStatus(isHidden: Bool) {
        if self.authorViewModel.basicIsExpand {
            self.completeButton.isHidden = isHidden
        }
        self.commentButton.isHidden = isHidden
    }
    // MARK: Properties
    var blackMaskView: UIView!
    lazy var authorImageView: UIImageView = UIImageView().then { imageView in
        imageView.image = R.image.author_coverImage()
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.isUserInteractionEnabled = true

        let blackMaskView = UIView()
        blackMaskView.backgroundColor = .black.withAlphaComponent(0.6)
        imageView.addSubview(blackMaskView)
        blackMaskView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        self.blackMaskView = blackMaskView
    }

    lazy var contentMaskView: UIView = {
        let contentMaskView = UIView()
        contentMaskView.layer.addSublayer(self.contentBottomLayer)
        return contentMaskView
    }()

    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .plain)
        tableView.register(cellWithClass: AuthorDesCell.self)
        tableView.register(cellWithClass: AuthorNameCell.self)
        tableView.register(cellWithClass: AuthorAliasCell.self)
        tableView.register(cellWithClass: AuthorEnglishNameCell.self)
        tableView.register(cellWithClass: AuthorBirthdayCell.self)
        tableView.register(cellWithClass: AuthorNationalityCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .clear
        tableView.isUserInteractionEnabled = false
        tableView.bounces = false

        return tableView
    }()

    lazy var completeButton:  UIButton = {
        let completeButton = UIButton()
        completeButton.setImage(R.image.author_detail_more(), for: .normal)
        return completeButton
    }()

    lazy var commentButton: UIButton = {
        let button = UIButton.init()
        button.isHidden = true
        let imageView = UIImageView()
        imageView.image = R.image.author_comment_icon()
        button.addSubview(imageView)
        button.addSubview(self.commentNumberLable)
        self.commentNumberLable.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.bottom.equalTo(imageView.snp.bottom).offset(3)
        }
        imageView.snp.makeConstraints { make in
            make.bottom.equalTo(-18)
            make.right.equalTo(self.commentNumberLable.snp.left).offset(-5)
        }
        
        return button
    }()
    
    lazy var commentNumberLable: UILabel = {
        let lable = UILabel.init()
        lable.textAlignment = .right
        lable.font = .xRegular(12.fit)
        lable.textColor = .white
        return lable
    }()

    lazy var contentBottomLayer: CAGradientLayer = {
        let bglayer = CAGradientLayer()
        bglayer.colors = [UIColor(red: 0, green: 0, blue: 0, alpha: 0.00).cgColor,
                          UIColor(red: 0, green: 0, blue: 0, alpha: 0.60).cgColor]
        bglayer.locations = [0, 1]
        bglayer.startPoint = CGPoint(x: 0.50, y: 0.00)
        bglayer.endPoint = CGPoint(x: 0.50, y: 1.00)
        bglayer.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 88)
        return bglayer
    }()

    lazy var customContentView: UIView = {
        let contentView = UIView()
        contentView.backgroundColor = .clear
        return contentView
    }()
}

extension AuthorIntroductionCell: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.authorViewModel.basicViewModels.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let viewModel = self.authorViewModel.basicViewModels[indexPath.row]
        let cell = tableView.dequeueReusableCell(withIdentifier: viewModel.cellIdentifier, for: indexPath) as? BaseCell ?? BaseCell()
        cell.model = viewModel.model
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let viewModel = self.authorViewModel.basicViewModels[indexPath.row]
        if indexPath.row == 2 {
            if !self.expand {
                return viewModel.aliasMinRowHight
            } else {
                return viewModel.aliasMaxRowHight
            }
        } else {
            return UITableView.automaticDimension
        }
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.scrollEnabled(enabled: false)
    }
    
    func scrollEnabled(enabled: Bool) {
        if let view = self.superview as? AuthorDetailBaseTablView {
            view.isScrollEnabled = enabled
        }
    }
}




