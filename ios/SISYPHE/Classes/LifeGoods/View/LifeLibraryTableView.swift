//
//  LifeLibraryTableView.swift
//  SISYPHE
//
//  Created by blank on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class LifeLibraryTableView: UITableView {
    
    /// 这是实现手势穿透的关键代码
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        if otherGestureRecognizer.view is LifeLibrarySubCollectionView {
            return true
        }
        return false
    }
}
