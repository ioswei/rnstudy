//
//  PhoneAreaCodeView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import UIKit

class PhoneAreaCodeView: UIView {
    /// 是否没有设置当前View的宽度，由于显示异常，所以使用这个参数
    var isNOWidthView = false
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
        label.text = self.areaCode.displayText
        label.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.actionSheet.show(selectedCode: self.areaCode, selectionClosure: { [weak self] resultCode in
                self?.areaCode = resultCode
            })
        }).disposed(by: self.rx.disposeBag)
    }

    private lazy var bottomLine = UIView().then {
        $0.backgroundColor = .xF0F0F0
        $0.isHidden = true
    }

    lazy var rightLine = UIView().then {
        $0.backgroundColor = .xF0F0F0
        $0.isHidden = true
    }

    /// 箭头
    lazy var arrowImgView = UIImageView().then { imageView in
        imageView.image = R.image.login_arrow_down()
        imageView.contentMode = .scaleAspectFit
    }

    var lineColor = UIColor.xF0F0F0 {
        didSet {
            self.bottomLine.backgroundColor = self.lineColor
            self.rightLine.backgroundColor = self.lineColor
        }
    }

    var lineWidth: CGFloat = 1 {
        didSet {
            if self.lineWidth != oldValue {
                self.bottomLine.snp.updateConstraints {
                    $0.height.equalTo(self.lineWidth)
                }
                self.rightLine.snp.updateConstraints {
                    $0.width.equalTo(self.lineWidth)
                }
            }
        }
    }

    private lazy var actionSheet = PhoneAreaCodeActionSheet()

    var areaCode = SiSYPHEAuth.PhoneAreaCode.mainland {
        didSet {
            if self.areaCode != oldValue {
                self.titleLabel.text = self.areaCode.displayText
                if !isNOWidthView {
                    self.snp.updateConstraints {
                        $0.width.equalTo(self.displayWidth())
                    }
                }
                self.codeChangeSubject.onNext(self.areaCode)
            }
        }
    }

    lazy var codeChangeSubject = PublishSubject<SiSYPHEAuth.PhoneAreaCode>()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.addSubview(self.bottomLine)
        self.bottomLine.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(1)
        }

        self.addSubview(self.rightLine)
        self.rightLine.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(10)
            maker.bottom.equalToSuperview().offset(-10)
            maker.width.equalTo(1)
        }

        addSubview(arrowImgView)
        arrowImgView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.size.equalTo(CGSize(width: 12, height: 12))
        }
    }

    func displayWidth() -> CGFloat {
        let width = self.areaCode.displayText.si.widthForComment(font: titleLabel.font ?? .xRegular(12.fit)) + 2
        return width
    }
}
