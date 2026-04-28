//
//  NSData+SiSHexString.h
//  SiSComponents
//
//  Created by SiSYPHE on 15/7/2019.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@interface NSData (SiSHexString)

+ (nullable instancetype)sisDataWithHexString:(NSString *)hexString;

- (NSString *)sisHexString;

@end

NS_ASSUME_NONNULL_END
