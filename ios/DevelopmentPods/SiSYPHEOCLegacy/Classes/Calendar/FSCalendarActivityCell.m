//
//  FSCalendarActivityCell.m
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

#import "FSCalendarActivityCell.h"
@implementation FSCalendarActivityCell
- (void)layoutSubviews{
    [super layoutSubviews];
    self.titleLabel.frame = CGRectMake(self.titleLabel.frame.origin.x, self.titleLabel.frame.origin.y, CGRectGetWidth(self.frame), CGRectGetHeight(self.frame));
    self.titleLabel.textAlignment = NSTextAlignmentCenter;
    self.shapeLayer.frame = CGRectMake((CGRectGetWidth(self.frame)-CGRectGetHeight(self.frame))/2.0, self.shapeLayer.frame.origin.y, CGRectGetHeight(self.frame), CGRectGetHeight(self.frame));
    CGPathRef path = [UIBezierPath bezierPathWithRoundedRect:self.shapeLayer.bounds
                                                cornerRadius:CGRectGetWidth(self.shapeLayer.bounds)*0.5].CGPath;
    self.shapeLayer.path = path;
}
@end
