//
//  ZCObjButton.m
//  SobotKit
//
//  Created by zhangxy on 2018/7/31.
//  Copyright © 2018年 zhichi. All rights reserved.
//

#import "ZCObjButton.h"

@implementation ZCObjButton

- (instancetype)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        self.titleLabel.textAlignment = NSTextAlignmentCenter;
    }
    return self;
}

- (void)layoutSubviews {
    [super layoutSubviews];
    CGRect imageFrame = self.imageView.frame;
    imageFrame.origin.y = 0;
    self.imageView.frame = imageFrame;
    CGRect labelFrame = self.titleLabel.frame;
    labelFrame.origin.x = 0;
    labelFrame.size.width = self.frame.size.width;
    labelFrame.origin.y = imageFrame.size.height;
    self.titleLabel.frame = labelFrame;
}

@end
