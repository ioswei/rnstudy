//
//  ZCMultitemHorizontaRollCell.m
//  SobotKit
//
//  Created by xuhan on 2019/9/4.
//  Copyright © 2019 zhichi. All rights reserved.
//

#import "ZCMultitemHorizontaRollCell.h"
#import "ZCCardCollectionViewCell.h"
#import "ZCPlatformTools.h"
#import "ZCLibGlobalDefine.h"
#import "ZCUIImageTools.h"
#import "ZCUIColorsDefine.h"
#import "ZCCardCollectionViewFlowLayout.h"

@interface ZCMultitemHorizontaRollCell()<UICollectionViewDataSource,UICollectionViewDelegate,UICollectionViewDelegateFlowLayout,ZCMLEmojiLabelDelegate,ZCCardCollectionViewFlowLayoutDelegate>{
    
}

@property (nonatomic,strong) UICollectionView * collectionView;
@property (nonatomic,strong) ZCCardCollectionViewFlowLayout *layout;


@property (nonatomic,strong)  ZCMLEmojiLabel * titleLabel;

@property (nonatomic,assign) BOOL  isHistoryMsg;

@property (nonatomic,strong)  UIView * bgView;

@property (nonatomic,strong) UIPageControl *pageControl;

@property (nonatomic,assign) ZCMultitemHorizontaRollCellType  cellType;

@property (nonatomic,assign) NSUInteger  collectionViewCellHeight;

@property (nonatomic,assign) NSUInteger  cellContentViewHeight;

@property (nonatomic,assign) NSUInteger  collectionViewCellGap;
@property (nonatomic,assign) NSInteger cellNumOnPageInt;

@property (nonatomic,assign) NSInteger clickFlag;
@end

@implementation ZCMultitemHorizontaRollCell

static const float gap = 15;

-(instancetype)initWithStyle:(UITableViewCellStyle)style reuseIdentifier:(NSString *)reuseIdentifier{
    self=[super initWithStyle:style reuseIdentifier:reuseIdentifier];
    if(self){
        _isHistoryMsg = NO;
        self.contentView.backgroundColor = [ZCUITools zcgetBackgroundColor];

        [self setupView];
    }
    return self;
}

-(void)setupView{
    self.bgView = [[UIView alloc]init];
    if (self.isRight) {
        [self.bgView setBackgroundColor:[ZCUITools zcgetRightChatColor]];
    }else{
        [self.bgView setBackgroundColor:[ZCUITools zcgetLeftChatColor]];
    }
//    self.bgView.backgroundColor = [ZCUITools zcgetLeftChatColor];
    self.bgView.layer.cornerRadius = 10;
    self.bgView.layer.masksToBounds = YES;
    
    self.titleLabel = [[ZCMLEmojiLabel alloc] initWithFrame:CGRectZero];
    self.titleLabel.numberOfLines = 0;
    self.titleLabel.font = ZCUIFontBold14;
    self.titleLabel.delegate = self;
    self.titleLabel.lineBreakMode = NSLineBreakByTruncatingTail;
    self.titleLabel.textColor = UIColorFromThemeColor(ZCTextMainColor);
    self.titleLabel.backgroundColor = [UIColor clearColor];
    self.titleLabel.isNeedAtAndPoundSign = NO;
    self.titleLabel.disableEmoji = NO;
    self.titleLabel.lineSpacing = 3.0f;
    self.titleLabel.verticalAlignment = ZCTTTAttributedLabelVerticalAlignmentCenter;
    
    
    self.layout = [ZCCardCollectionViewFlowLayout new];
    self.layout.itemSize = CGSizeMake(self.maxWidth , self.collectionViewCellHeight);
    self.layout.scrollDirection = UICollectionViewScrollDirectionHorizontal;
    self.layout.minimumLineSpacing = 0;
    self.layout.delegate = self;
    
    // 12的间隙为 item 到 消息
    self.collectionView = [[UICollectionView alloc]initWithFrame:CGRectMake(self.marginWidth, 10, self.maxWidth ,self.cellContentViewHeight) collectionViewLayout:self.layout];
    self.collectionView.backgroundColor = [UIColor clearColor];
    self.collectionView.delegate = self;
    self.collectionView.dataSource = self;
    //        collectionView.scrollsToTop = NO;
    self.collectionView.showsVerticalScrollIndicator = NO;
    self.collectionView.showsHorizontalScrollIndicator = NO;
    self.collectionView.pagingEnabled = YES;
    [self.collectionView registerClass:[ZCCardCollectionViewCell class] forCellWithReuseIdentifier:kZCCardCollectionViewCellID];
    
    self.pageControl = [[UIPageControl alloc]initWithFrame:CGRectMake(self.marginWidth, 0,0, 20)];
    
    self.pageControl.currentPage = 0;
    self.pageControl.currentPageIndicatorTintColor = [ZCUITools zcgetRightChatColor];
    if([ZCUITools getZCThemeStyle] == ZCThemeStyle_Dark){
        self.pageControl.pageIndicatorTintColor = UIColorFromThemeColor(ZCTextPlaceHolderColor);
    }else{
        self.pageControl.pageIndicatorTintColor = UIColorFromThemeColor(ZCBgSystemWhiteLightDarkColor);
    }
    self.pageControl.hidesForSinglePage = YES;
    self.pageControl.userInteractionEnabled = NO;
    
    [self addSubview:self.bgView];
    [self addSubview:self.titleLabel];
    [self addSubview:self.collectionView];
    [self.bgView addSubview:self.pageControl];
    
}

#pragma mark -- 父类的方法
-(CGFloat) InitDataToView:(ZCLibMessage *)model time:(NSString *)showTime{
    
    self.clickFlag = 0;
    
    float cellHeight = [super InitDataToView:model time:showTime];
    self.collectionViewCellHeight = 0;
    self.cellContentViewHeight = 0;
    self.collectionView.hidden = YES;
    self.pageControl.hidden = YES;
    
    [_titleLabel setText:@""];
   
    
    _isHistoryMsg = model.richModel.multiModel.isHistoryMessages;
    // 提示语
    CGFloat height = 0;
    NSString * text = zcLibConvertToString(model.richModel.multiModel.msg);
    
    [ZCHtmlCore filterHtml:text result:^(NSString * _Nonnull text1, NSMutableArray * _Nonnull arr, NSMutableArray * _Nonnull links) {
        if (self.isRight) {
            if (text1 != nil && text1.length > 0) {
                [self titleLabel].attributedText =   [ZCHtmlFilter setHtml:text1 attrs:arr view:[self titleLabel] textColor:[ZCUITools zcgetRightChatTextColor] textFont:ZCUIFontBold14 linkColor:[ZCUITools zcgetChatRightlinkColor]];
            }else{
                [self titleLabel].attributedText =   [[NSAttributedString alloc] initWithString:@""];
            }
            
        }else{
            if (text1 != nil && text1.length > 0) {
                [self titleLabel].attributedText =    [ZCHtmlFilter setHtml:text1 attrs:arr view:[self titleLabel] textColor:[ZCUITools zcgetLeftChatTextColor] textFont:ZCUIFontBold14 linkColor:[ZCUITools zcgetChatLeftLinkColor]];
            }else{
                [self titleLabel].attributedText =   [[NSAttributedString alloc] initWithString:@""];
            }
        }
    }];
    
    float titleMaxWidth = self.maxWidth - gap*3*2;
    
    CGSize size = [self.titleLabel preferredSizeWithMaxWidth:titleMaxWidth];
    CGRect msgF;
    msgF = CGRectMake(gap*2, 20, size.width, size.height);
    self.titleLabel.frame = msgF;
    height = height + size.height +10 + Spaceheight;  //添加完提示语后的cell的高度加间距
    
    //    数据整理
    _listArray = model.richModel.multiModel.interfaceRetList;
    if(_listArray!=nil && _listArray.count > 0){
        //    每页 数目
        _cellNumOnPageInt = 0;
        NSInteger numberOfPages = 0;
        if (_listArray.count <= 3) {
            _cellNumOnPageInt = _listArray.count;
            numberOfPages = 1;
        }else{
            _cellNumOnPageInt = 3;
            if (_listArray.count%3 > 0) {
                numberOfPages = _listArray.count/3 + 1;
            }else {
                numberOfPages = _listArray.count/3;
            }
        }
        
       self.cellType = ZCMultitemHorizontaRollCellType_text;
       if (model.richModel.multiModel.msgType == 0) {
           self.cellType = ZCMultitemHorizontaRollCellType_card;
       }
       else if (model.richModel.multiModel.msgType == 1){
           self.cellType = ZCMultitemHorizontaRollCellType_text;
           
       }
       else if (model.richModel.multiModel.msgType == 2){
           self.cellType = ZCMultitemHorizontaRollCellType_address;
       }
       
       switch (self.cellType) {
           case ZCMultitemHorizontaRollCellType_text:
           {
               self.collectionViewCellHeight = 34;
               self.cellContentViewHeight = self.collectionViewCellHeight*_cellNumOnPageInt + 10*(_cellNumOnPageInt - 1);
               
           }
               break;
           case ZCMultitemHorizontaRollCellType_address:
           {
               self.collectionViewCellHeight = 94;
               self.cellContentViewHeight = self.collectionViewCellHeight*_cellNumOnPageInt + 10*(_cellNumOnPageInt - 1);
               
           }
               break;
           case ZCMultitemHorizontaRollCellType_card:
           {
               self.collectionViewCellHeight = 114;
               self.cellContentViewHeight = self.collectionViewCellHeight*_cellNumOnPageInt + 10*(_cellNumOnPageInt - 1);
           }
               break;
           default:
               break;
       }
           
           
        self.pageControl.numberOfPages = numberOfPages;
        // 设置collectionView 的frame
        CGRect CF = _collectionView.frame;
        CF.origin.y = CGRectGetMaxY(self.titleLabel.frame) + 10;
        CF.size.height = self.cellContentViewHeight;
        CF.size.width  = self.maxWidth;
        [_collectionView setFrame:CF];

        // invalidate之前的layout，这个很关键
        [self.collectionView.collectionViewLayout invalidateLayout];
        // 一定要重新设置，否则尺寸不生效
        self.layout.itemSize = CGSizeMake(self.maxWidth , self.collectionViewCellHeight);
        [self.collectionView reloadData];
        [self.collectionView setNeedsLayout];
        [self.collectionView layoutIfNeeded];
        self.collectionView.hidden = NO;
        self.pageControl.hidden = NO;
        
        self.bgView.frame = CGRectMake(self.marginWidth, 10, self.maxWidth,CGRectGetMaxY(CF) + 30);
        CGRect pageControlRect = self.pageControl.frame;
        pageControlRect.origin.x = 0;
        pageControlRect.origin.y = CGRectGetMaxY(self.bgView.frame) - 30;
        pageControlRect.size.width = self.maxWidth;
        self.pageControl.frame = pageControlRect;
        
        if (numberOfPages == 1) {
            self.bgView.frame = CGRectMake( self.marginWidth, 10, self.maxWidth,CGRectGetMaxY(CF) + 10);
        }
    }else{

        self.bgView.frame = CGRectMake( self.marginWidth, 10,self.maxWidth, height + 10);
    }
    
    
    
   BOOL hasBottomView = [self isAddBottomBgView:self.bgView.frame msgIsOneLine:NO];

    //    NSLog(@"self.pageControl...%f .. %f",self.pageControl.frame.size.width,ScreenWidth);
    if (hasBottomView) {
        return self.cellContentViewHeight +  cellHeight + size.height + 60 + 40;
    }
    else{
        return self.cellContentViewHeight +  cellHeight + size.height + 60;

    }
    
    
}

+(CGFloat)getCellHeight:(ZCLibMessage *)model time:(NSString *)showTime viewWith:(CGFloat)width{
    CGFloat cellHeight = [super getCellHeight:model time:showTime viewWith:width];
    
    //    计算 title 的高度
    static ZCMLEmojiLabel *titleLabel = nil;
    if (!titleLabel) {
        titleLabel = [[ZCMLEmojiLabel alloc] initWithFrame:CGRectZero];
        titleLabel.numberOfLines = 0;
        titleLabel.font = ZCUIFontBold14;
        titleLabel.backgroundColor = [UIColor clearColor];
        titleLabel.lineBreakMode = NSLineBreakByTruncatingTail;
        titleLabel.textColor = [UIColor whiteColor];
        titleLabel.isNeedAtAndPoundSign = YES;
        titleLabel.disableEmoji = NO;
        titleLabel.lineSpacing = 3.0f;
        titleLabel.verticalAlignment = ZCTTTAttributedLabelVerticalAlignmentCenter;
    }
    
    NSString * text = model.richModel.multiModel.msg;
    
    [ZCHtmlCore filterHtml:text result:^(NSString * _Nonnull text1, NSMutableArray * _Nonnull arr, NSMutableArray * _Nonnull links) {
        //        if (self.isRight) {
        if (text1 != nil && text1.length > 0) {
            titleLabel.attributedText =   [ZCHtmlFilter setHtml:text1 attrs:arr view:titleLabel textColor:[ZCUITools zcgetRightChatTextColor] textFont:[ZCUITools zcgetKitChatFont] linkColor:[ZCUITools zcgetChatRightlinkColor]];
        }else{
            titleLabel.attributedText =  [[NSAttributedString alloc] initWithString:@""];
        }
    }];
    
    float titleMaxWidth = width - 90 - gap*3*2;
    
    CGSize size = [titleLabel preferredSizeWithMaxWidth:titleMaxWidth];
    
    //    数据整理
    
    NSArray *temListArray = model.richModel.multiModel.interfaceRetList;
    if(temListArray.count == 0){

        if (model.showTurnUser) {
            cellHeight = cellHeight + 30;
        }
        return cellHeight + size.height + 10 + 40 ;
    }
    
    //    每页 数目
    NSInteger numberOfPages = 0;
    NSInteger cellNumOnPageInt = 0;
    if (temListArray.count <= 3) {
        cellNumOnPageInt = temListArray.count;
        numberOfPages = 1;
    }else{
        cellNumOnPageInt = 3;
        if (temListArray.count%3 > 0) {
            numberOfPages = temListArray.count/3 + 1;
        }
        else {
            numberOfPages = temListArray.count/3;
        }
    }
    
    ZCMultitemHorizontaRollCellType cellType = ZCMultitemHorizontaRollCellType_text;
    
    if (model.richModel.multiModel.msgType == 0) {
        cellType = ZCMultitemHorizontaRollCellType_card;
    }
    else if (model.richModel.multiModel.msgType == 1){
        cellType = ZCMultitemHorizontaRollCellType_text;
        
    }
    else if (model.richModel.multiModel.msgType == 2){
        cellType = ZCMultitemHorizontaRollCellType_address;
        
    }
    
    float collectionViewCellHeight = 0;
    float cellContentViewHeight = 0;
    switch (cellType) {
        case ZCMultitemHorizontaRollCellType_text:
        {
            collectionViewCellHeight = 34;
            cellContentViewHeight = collectionViewCellHeight*cellNumOnPageInt + 10*(cellNumOnPageInt - 1);
        }
            break;
        case ZCMultitemHorizontaRollCellType_address:
        {
            collectionViewCellHeight = 94;
            cellContentViewHeight = collectionViewCellHeight*cellNumOnPageInt + 10*(cellNumOnPageInt - 1);
            
        }
            break;
        case ZCMultitemHorizontaRollCellType_card:
        {
            collectionViewCellHeight = 114;
            cellContentViewHeight = collectionViewCellHeight*cellNumOnPageInt + 10*(cellNumOnPageInt - 1);
        }
            break;
        default:
            break;
    }
    
    
    if (numberOfPages == 1) {
        cellHeight = cellContentViewHeight + cellHeight + size.height + 40;
    }else{
        cellHeight = cellContentViewHeight + cellHeight + size.height + 60;
    }
    
    if (model.showTurnUser) {
        cellHeight = cellHeight + 30;
    }

    
    return  cellHeight + 10;
}

#pragma mark - UICollectionViewDataSource

- (void)collectionView:(UICollectionView *)collectionView layout:(UICollectionViewLayout *)collectionViewLayout cellCenteredAtIndexPath:(NSIndexPath *)indexPath page:(int)page{
    
    self.pageControl.currentPage = page; // 分页控制器当前显示的页数
    
}

- (NSInteger)collectionView:(UICollectionView *)collectionView numberOfItemsInSection:(NSInteger)section{
    return _listArray.count;
}
-(UIEdgeInsets)collectionView:(UICollectionView *)collectionView layout:(UICollectionViewLayout *)collectionViewLayout insetForSectionAtIndex:(NSInteger)section
{
    return UIEdgeInsetsMake(0, 0, 0, 0);//分别为上、左、下、右
}

- ( UICollectionViewCell *)collectionView:(UICollectionView *)collectionView cellForItemAtIndexPath:(NSIndexPath *)indexPath{
    return [collectionView dequeueReusableCellWithReuseIdentifier:kZCCardCollectionViewCellID forIndexPath:indexPath];
}

// 点击发送消息
-(void)collectionView:(UICollectionView *)collectionView didSelectItemAtIndexPath:(NSIndexPath *)indexPath{
    
    //    NSLog(@" 点击水平 item的 事件 %@",indexPath);
    //    NSDictionary * model = _listArray[indexPath.row];
    
    ZCMultiwheelModel *pm = self.tempModel.richModel.multiModel;
    if(pm.interfaceRetList.count == 0){
        return;
    }
    NSDictionary *detail = [pm.interfaceRetList objectAtIndex:indexPath.row];
    
    if (pm.endFlag) {
        // 最后一轮会话，有外链，点击跳转外链
        if (![@"" isEqualToString: zcLibConvertToString(detail[@"anchor"])]) {
            // 点击超链跳转
            if (self.delegate && [self.delegate respondsToSelector:@selector(cellItemLinkClick:type:obj:)]) {
                [self.delegate cellItemLinkClick:nil type:ZCChatCellClickTypeOpenURL obj:zcLibConvertToString(detail[@"anchor"])];
            }
        }
        return;
    }
    
    NSInteger clickFlagInt = [self.tempModel.richModel.multiModel.clickFlag integerValue];
    
    // 历史记录，不允许多次点击，或者允许多次点击，但是当前cid不一样
    if (_isHistoryMsg && (clickFlagInt == 0 || (clickFlagInt>0&&[self getCurConfig].cid != self.tempModel.cid))) {
        return;
    }
    
    
    if (self.clickFlag > 0 && clickFlagInt == 0) {
//        clickFlagInt == 0 只能点击一次 模版一
        return;
    }
    self.clickFlag ++;
    
    
    // 发送点击消息
    NSString * title = zcLibConvertToString(detail[@"title"]);
    NSDictionary * dict = @{@"requestText":[pm getRequestText:detail],
                            @"question":[pm getQuestion:detail],
                            @"questionFlag":@"2",
                            @"title":title,@"ishotguide":@"0"
                            };
    if ([self getCurConfig].isArtificial) {
        dict = @{@"title":title,@"ishotguide":@"0"};
    }
    
    if (self.delegate && [self.delegate respondsToSelector:@selector(cellItemClick:type:obj:)]) {
        [self.delegate cellItemClick:nil type:ZCChatCellClickTypeCollectionSendMsg obj:dict];
    }
}

#pragma mark - UICollectionViewDelegateFlowLayout

- (void)collectionView:(UICollectionView *)collectionView willDisplayCell:(UICollectionViewCell *)cell forItemAtIndexPath:(NSIndexPath *)indexPath {
    if(_listArray.count == 0){
        return;
    }
    NSDictionary * model = _listArray[indexPath.row];
    [(ZCCardCollectionViewCell *)cell configureCellWithPostURL:model WithIsHistory:_isHistoryMsg withType:self.cellType];
}



-(void)resetCellView{
    [super resetCellView];
    //    [self.lblNickName setText:@""];
    
}

-(ZCLibConfig *)getCurConfig{
    return [[ZCPlatformTools sharedInstance] getPlatformInfo].config;
}

- (void)setSelected:(BOOL)selected animated:(BOOL)animated {
    [super setSelected:selected animated:animated];
    
    // Configure the view for the selected state
}


@end
