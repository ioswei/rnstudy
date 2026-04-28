//
//  UIImage+FixOrientation.h
//  SISYPHE
//
//  Created by 张传海 on 2023/3/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface UIImage (FixOrientation)

+ (UIImage *)fixOrientation:(UIImage *)aImage;

@end

NS_ASSUME_NONNULL_END
