//
//  ZCTitleView.h
//  SobotKit
//
//  Created by 张新耀 on 2019/9/2.
//  Copyright © 2019 zhichi. All rights reserved.
//

#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface ZCTitleView : UIView

/// 设置导航栏标题
/// @param title 标题文本
- (void)setTitle:(NSString *)title image:(NSString *)imageUrl;

@end

NS_ASSUME_NONNULL_END
