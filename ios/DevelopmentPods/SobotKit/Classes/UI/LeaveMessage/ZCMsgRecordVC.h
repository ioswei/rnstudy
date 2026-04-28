//
//  ZCMsgRecordVC.h
//  SobotKit
//
//  Created by lizhihui on 2019/2/19.
//  Copyright © 2019 zhichi. All rights reserved.
//

#import "ZCUIBaseController.h"
#import "ZCRecordListModel.h"

typedef void(^JumpMsgDetailVCBlock)(ZCRecordListModel* _Nullable model);

NS_ASSUME_NONNULL_BEGIN

/// 留言记录列表
@interface ZCMsgRecordVC : ZCUIBaseController

@property (nonatomic,copy) JumpMsgDetailVCBlock  jumpMsgDetailBlock;
-(void)updataWithHeight:(CGFloat)height;

-(void)loadData;// 刷新数据

@end

NS_ASSUME_NONNULL_END
