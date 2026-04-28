//
//  SearchSectionHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen

import UIKit


class SearchSectionHeaderView: UICollectionReusableView {

    var disposeBag = DisposeBag()
    
    static var cellSize: CGSize = CGSize(width: QWidthScreen, height: 56)

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(-16)
            maker.leading.equalToSuperview().offset(16)
        }

        self.addSubview(self.rightButton)
        self.rightButton.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
            maker.height.equalTo(16)
            maker.trailing.equalToSuperview().offset(-16)
        }
        self.rightButton.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        guard let buttonTitle = self.rightButton.title(for: .normal), buttonTitle.count > 0 else {
            self.rightButton.titleEdgeInsets = .zero
            self.rightButton.imageEdgeInsets = .zero
            self.rightButton.snp.remakeConstraints { (maker) in
                maker.centerY.equalTo(self.titleLabel.snp.centerY)
                maker.height.equalTo(20)
                maker.trailing.equalToSuperview().offset(-16)
            }
            return
        }
        self.rightButton.si.imagePosition(at: .right, space: self.paddingSpace)
    }
    var paddingSpace: CGFloat = 0
    func setupRightButton(title: String? = nil, titleColor: UIColor? = .black, image: UIImage? = nil, space: CGFloat = 2) {
        self.rightButton.setTitle(title, for: .normal)
        self.rightButton.setTitleColor(titleColor, for: .normal)
        self.rightButton.setImage(image, for: .normal)
        self.rightButton.contentHorizontalAlignment = .right
        self.rightButton.contentVerticalAlignment = .center
        self.rightButton.si.imagePosition(at: .right, space: space)
        self.paddingSpace = space
    }

    // MARK: Properties
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold16
        label.si.lineHeight(24)
        label.textColor = .black
    }

    lazy var rightButton = UIButton().then { (button) in
        button.titleLabel?.font = .xRegular(12)
        button.contentVerticalAlignment = .center
        button.rx.tap.subscribe(onNext: { (_) in
            self.rightSubject.onNext(button)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var rightSubject = PublishSubject<UIButton>()

}
