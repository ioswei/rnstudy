//
//  SSOtherResultViewController.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit

class SSOtherResultViewController: SBaseViewController {

    lazy var markImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.sw_other_err()
    }
    
    lazy var tipLbl = UILabel().then { label in
        label.text = "已为你识别到以下内容"
        label.textColor = .black
        label.font = .xMedium(18)
        label.textAlignment = .center
    }
    
    lazy var urlLbl = UILabel().then { label in
        label.text = ""
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.numberOfLines = 0
    }
    
    lazy var descLbl = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.attributedText = NSAttributedString.init(string: "继续访问该页面，请注意保护你的\n账号和隐私信息哦")
        label.numberOfLines = 2
    }
    
    lazy var continueIntoButton = NoHighlightButton().then { button in
        button.setTitle("继续访问", for: .normal)
        button.setTitleColor(.x999999, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.si.viewRadius(16)
        button.si.boderColor(UIColor(0xC4C4C4), boderWidth: 1)
        button.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            var urlString = self.urlLbl.text ?? ""
            let paramString: String = urlString.components(separatedBy: "http").last ?? ""
            if let url = URL(string: "http\(paramString)") {
                UIApplication.shared.open(url)
            } else {
                if let url = URL(string: "https://m.baidu.com/s?word=\(urlString.urlEncoded)") {
                    UIApplication.shared.open(url)
                }
            }
            
        }).disposed(by: rx.disposeBag)
    }
    
    init(url: String) {
        super.init(nibName: nil, bundle: nil)
        urlLbl.text = url
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "提示"
        view.backgroundColor = .xFAFAFA
        
        view.addSubviews([markImgView,tipLbl,urlLbl,descLbl,continueIntoButton])
        tipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().inset(20)
        }
        
        markImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 122, height: 122))
            make.bottom.equalTo(tipLbl.snp.top).offset(-30)
        }
        
        urlLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24)
            make.right.equalToSuperview().inset(24)
            make.top.equalTo(tipLbl.snp.bottom).offset(12)
        }
        
        descLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24)
            make.right.equalToSuperview().inset(24)
            make.top.equalTo(urlLbl.snp.bottom).offset(12)
        }
        
        continueIntoButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(descLbl.snp.bottom).offset(24)
            make.size.equalTo(CGSize(width: 112, height: 32))
        }
        
    }
    
}
