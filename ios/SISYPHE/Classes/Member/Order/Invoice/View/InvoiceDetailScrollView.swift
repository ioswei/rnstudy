//
//  InvoiceDetailScrollView.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Kingfisher
class InvoiceDetailScrollView: UIScrollView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var imageUrl = "" {

        didSet {
    //      setupNetContentImageView(image: R.image.winwillQuestionCard()!)
            if let url = URL(string: imageUrl) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case let .success(imageResult):
                       self.setupNetContentImageView(image: imageResult.image)
                    default:
                        break
                    }
                }
            }
        }
    }

    func setupNetContentImageView(image: UIImage) {

        // 2.计算image实际的frame
        let width = UIScreen.main.bounds.width - 26
        let mapHeight = width / image.size.width * image.size.height

        imageView.frame = CGRect(x: 13, y: 0, width: width, height: mapHeight)
        imageView.image = image

        // 5.设置scrollView的contentSize
        self.contentSize = CGSize(width: 0, height: mapHeight)
    }

    func viewLayout() {
        //addSubViews
        self.addSubview(imageView)
    }

    lazy var imageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.clipsToBounds = true
        $0.isUserInteractionEnabled = true
    }

}
