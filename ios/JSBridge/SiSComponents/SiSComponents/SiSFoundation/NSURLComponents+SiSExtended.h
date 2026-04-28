//
//  NSURLComponents+SiSExtended.h
//  SiSComponents
//
//  Created by SiSYPHE on 24/10/2019.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@interface NSURLComponents (SiSExtended)

@property (nullable, copy) NSArray<NSURLQueryItem *> *sisPercentEncodedQueryItems;

@end

NS_ASSUME_NONNULL_END
