//
//  DigestBookBackManager.swift
//  SISYPHE
//
//  Created by Link on 2023/2/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class DigestBookBackManager: NSObject {
    static let single = DigestBookBackManager()
    
    lazy var redImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.red.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var blueImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.blue.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var yellowImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.yellow.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var purpleImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.purple.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var greenImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.green.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var defaultImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.none.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    lazy var grayImage = UIImage.init(named: "ugc_squ_book_back")?.si.imageWithTintColor(color: UIColor.adapterColor(ColorType.gray.getUGCBookColorString())).resizableImage(withCapInsets: .init(top: 0, left: 150, bottom: 0, right: 20), resizingMode: .stretch)
    
    override init() {
        super.init()
    }
}
