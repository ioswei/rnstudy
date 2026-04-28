//
//  ActivityGiftBuyViewCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell

import UIKit
enum ActivityCellPageType {
    case buy, cart, nomal
}

enum ActivityGiftBuyCellType {
    case frist, last, fristAndLast, nomal
}

class ActivityGiftBuyViewCell: BaseCell {
    
    var activityGiftCellType: ActivityGiftBuyCellType = .nomal
    var pageType: ActivityCellPageType = .cart {
        didSet {
            if self.pageType == .buy {
                self.contentView.backgroundColor = .xFAFAFA
                self.customView.backgroundColor = .white
                self.customView.snp.remakeConstraints {
                    $0.trailing.equalToSuperview().offset(-16)
                    $0.leading.equalToSuperview().offset(16)
                    $0.top.equalToSuperview()
                    $0.height.equalTo(121+24)
                    $0.bottom.equalTo(-16)
                }
                self.bookView.snp.remakeConstraints {
                    $0.trailing.equalToSuperview().offset(-12)
                    $0.leading.equalTo(41)
                    $0.height.equalTo(121)
                    $0.top.equalTo(12)
                    $0.bottom.equalTo(-12)
                }
                
                self.checkBox.snp.remakeConstraints {
                    $0.leading.equalToSuperview().offset(9)
                    $0.centerY.equalToSuperview()
                    $0.width.height.equalTo(18)
                }
            } else {
                self.customView.backgroundColor = .clear
                self.customView.snp.remakeConstraints {
                    $0.edges.equalToSuperview()
                }
                self.checkBox.snp.remakeConstraints {
                    $0.leading.equalToSuperview().offset(0)
                    $0.centerY.equalToSuperview()
                    $0.width.height.equalTo(18)
                }
                self.checkBox.isHidden = self.pageType == .nomal
                let bookViewFrameX: CGFloat = self.pageType == .cart ? 30.0 : 12.0
                switch self.activityGiftCellType {
                case .nomal:
                    self.bookView.snp.remakeConstraints {
                        $0.trailing.equalToSuperview()
                        $0.leading.equalTo(bookViewFrameX)
                        $0.height.equalTo(121)
                        $0.top.equalTo(16)
                        $0.bottom.equalTo(-8)
                    }
                case .frist:
                    self.bookView.snp.remakeConstraints {
                        $0.trailing.equalToSuperview()
                        $0.leading.equalTo(bookViewFrameX)
                        $0.height.equalTo(121)
                        $0.top.equalTo(0)
                        $0.bottom.equalTo(-8)
                    }
                case .last:
                    self.bookView.snp.remakeConstraints {
                        $0.trailing.equalToSuperview()
                        $0.leading.equalTo(bookViewFrameX)
                        $0.height.equalTo(121)
                        $0.top.equalTo(16)
                        $0.bottom.equalTo(0)
                    }
                case .fristAndLast:
                    self.bookView.snp.remakeConstraints {
                        $0.trailing.equalToSuperview()
                        $0.leading.equalTo(bookViewFrameX)
                        $0.height.equalTo(121)
                        $0.top.bottom.equalTo(0)
                    }
                }
            }
        }
    }
    
    // MARK: - viewLayout
    override func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(self.customView)
        self.customView.addSubview(self.bookView)
        self.customView.addSubview(self.checkBox)
        self.customView.addSubview(self.checkBoxEventView)
        self.makeConstraints()
    }
    
    override func bind() {
        self.checkBoxEventView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return}
            self.delegate?.actionCell?(cell: self, model: nil)
        }).disposed(by: rx.disposeBag)
    }
    
    // MARK: - makeConstraints
    func makeConstraints() {
        self.customView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.bookView.snp.makeConstraints {
            $0.trailing.equalToSuperview()
            $0.leading.equalTo(30)
//            $0.height.equalTo(121)
            $0.top.equalTo(16)
            $0.bottom.equalTo(-8)
        }
        self.checkBox.snp.makeConstraints {
            $0.leading.equalToSuperview().offset(0)
            $0.centerY.equalToSuperview()
            $0.width.height.equalTo(18)
        }
        
        self.checkBoxEventView.snp.makeConstraints { make in
            make.center.equalTo(self.checkBox.snp.center)
            make.height.width.equalTo(36)
        }
    }
    
    // MARK: - - lazy
    lazy var customView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.si.viewRadius(8)
        return view
    }()
    
    lazy var bookView: BookDetailView = {
        let view = BookDetailView()
        view.isActivityGift = true
        view.countView.customToastMessage = true
        return view
    }()
    
    lazy var checkBox = UIImageView().then {
        $0.image = R.image.ic_selected_n()
        $0.highlightedImage = R.image.ic_selected_s()
    }
    
    lazy var checkBoxEventView = UIView()
}
