//
//  MyOrderActivity.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Lottie
import SnapKit
import Then


enum MyOrderActivitType {
    case loading, success, fail, unknown
}

class MyOrderActivity: UIView {

    static let share = MyOrderActivity()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#000000", 0.5)
        self.addSubview(backView)
        backView.snp.makeConstraints { (make) in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 202, height: 110))
        }
        backView.addSubview(animationView)
        animationView.snp.makeConstraints { (make) in
            make.top.equalTo(20)
            make.width.height.equalTo(45)
            make.centerX.equalToSuperview()

        }

        backView.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.top.equalTo(25)
            make.width.height.equalTo(30)
            make.centerX.equalToSuperview()
        }

        backView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-23)
            make.centerX.equalToSuperview()
        }


    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func loading(_ target: UIView? = nil, type: MyOrderActivitType = .success, title: String = "", isDismiss: Bool = false) {
        self.dismiss()
        titleLabel.text = title
        if type == .loading {
            animationView.isHidden = false
            imageView.isHidden = true
        } else {
            animationView.isHidden = true
            imageView.isHidden = false

            if type == .success {
                imageView.image = R.image.ic_order_loading_success()
            } else if type == .fail {
                imageView.image = R.image.ic_order_loading_fail()
            } else if type == .unknown {
                imageView.image = R.image.ic_order_loading_unknown()
            }

        }

        DispatchQueue.main.async {

            if type == .loading {
                self.animationView.play()
            }
            if let targetView = target ?? self.si.getCurrentVC()?.view {
                targetView.addSubview(self)
                self.snp.makeConstraints { (maker) in
                    maker.edges.equalToSuperview()
                }
            }
            if isDismiss {
                DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                    self.dismiss()
                }
            }
        }
    }

    func dismiss() {
        DispatchQueue.main.async {
            self.removeFromSuperview()
        }
    }

    var animationView = LottieAnimationView().then { view in
        view.animation = LottieAnimation.named("order_loading")
        view.loopMode = .loop
        view.isHidden = true
    }

    var imageView: UIImageView = UIImageView(image: R.image.ic_add()).then { view in
        view.isHidden = true
    }

    var titleLabel: UILabel = UILabel().then { label in
        label.textColor = UIColor.black
        label.font = .xRegular(12)
        label.textAlignment = .center
    }

    var backView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.white
        view.layer.cornerRadius = 12
        view.layer.masksToBounds = true
        return view
    }()

}
