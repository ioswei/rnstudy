//
//  ChildrenSubRankTypeTitleDataSource.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import JXSegmentedView

class ChildrenSubRankTypeTitleDataSource: JXSegmentedTitleDataSource {
    //MARK: - JXSegmentedViewDataSource
    open override func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(ChildrenSubRankTitleCell.self, forCellWithReuseIdentifier: "cell")
    }
}
