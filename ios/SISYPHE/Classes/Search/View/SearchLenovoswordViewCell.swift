//
//  SearchLenovoswordViewCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit


class SearchLenovoswordViewCell: UITableViewCell {

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    // MARK: - Lifecycle
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        self.selectionStyle = .none
        self.backgroundColor = .white

        contentView.addSubview(magnifierButton)
        contentView.addSubview(titleLabel)
        contentView.addSubview(lineView)
        
        magnifierButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(17)
            make.width.height.equalTo(14)
        }
        titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(magnifierButton.snp.right).offset(13)
            maker.right.equalToSuperview().offset(-28)
            maker.top.equalTo(12)
            maker.bottom.equalTo(-12)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
            make.height.equalTo(1)
        }

    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Setter
    func configModel(model: ConnectWord, searchKeyword: String) {
        let searchWord = model.associationalWord
        
        if searchWord.isEmpty == false {
            let attStr = NSMutableAttributedString.init(string: searchWord)
            
            // 1.7.2先用旧版本
            if let rang = searchWord.range(of: searchKeyword) {
                let nsRang = searchWord.si.nsRange(from: rang)
                
                attStr.addAttribute(.foregroundColor, value: UIColor.x046626, range: nsRang)
                attStr.addAttribute(.font, value: UIFont.xMedium(14), range: nsRang)
            }
//            for tagStr in model.associationalTag {
//                if let rang = searchWord.range(of: tagStr) {
//                    let nsRang = searchWord.si.nsRange(from: rang)
//                    attStr.addAttribute(.foregroundColor, value: UIColor.x046626, range: nsRang)
//                }
//            }
            self.titleLabel.attributedText = attStr
        }
    }

    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = .x333333
        maker.font = .xRegular(14)
        maker.numberOfLines = 1
    }
    
    // 放大镜 按钮
    private lazy var magnifierButton = UIButton().then { (maker) in
        maker.contentMode = .scaleAspectFill
        maker.setImage(R.image.search_magnifier(), for: .normal)
        maker.contentHorizontalAlignment = .right
    }
    
    private let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
}
