import BasicResponse from './BasicResponse.ts';
import PageEntity from './PageEntity.ts';

class IntegralProductResponse extends BasicResponse<PageEntity<IntegralProductEntity>> {
}

class IntegralProductEntity {
    private readonly _desc: string;
    private readonly _integralShopCategoryId: number;
    private readonly _integralShopCategoryName: string;
    private readonly _isCouponProduct: boolean;
    private readonly _productCode: string;
    private readonly _productDetailImages: Array<string>;
    private readonly _productImgList: Array<string>;
    private readonly _productName: string;
    /**
     * SKU, PRODUCT_COMBINATION,可用值:PRODUCT_COMBINATION,SKU
     * @private
     */
    private readonly _productType: string;
    private readonly _detailDTOs: IntegralProductDetailEntity;
    private readonly _stateInfoDTO: IntegralStateInfoEntity;

    constructor(desc: string, integralShopCategoryId: number, integralShopCategoryName: string, isCouponProduct: boolean, productCode: string, productDetailImages: Array<string>, productImgList: Array<string>, productName: string, productType: string, detailDTOs: IntegralProductDetailEntity, stateInfoDTO: IntegralStateInfoEntity) {
        this._desc = desc;
        this._integralShopCategoryId = integralShopCategoryId;
        this._integralShopCategoryName = integralShopCategoryName;
        this._isCouponProduct = isCouponProduct;
        this._productCode = productCode;
        this._productDetailImages = productDetailImages;
        this._productImgList = productImgList;
        this._productName = productName;
        this._productType = productType;
        this._detailDTOs = detailDTOs;
        this._stateInfoDTO = stateInfoDTO;
    }

    get desc(): string {
        return this._desc;
    }

    get integralShopCategoryId(): number {
        return this._integralShopCategoryId;
    }

    get integralShopCategoryName(): string {
        return this._integralShopCategoryName;
    }

    get isCouponProduct(): boolean {
        return this._isCouponProduct;
    }

    get productCode(): string {
        return this._productCode;
    }

    get productDetailImages(): Array<string> {
        return this._productDetailImages;
    }

    get productImgList(): Array<string> {
        return this._productImgList;
    }

    get productName(): string {
        return this._productName;
    }

    get productType(): string {
        return this._productType;
    }

    get detailDTOs(): IntegralProductDetailEntity {
        return this._detailDTOs;
    }

    get stateInfoDTO(): IntegralStateInfoEntity {
        return this._stateInfoDTO;
    }
}

class IntegralProductDetailEntity {

    private readonly _description: string;
    private readonly _imgUrl: string;
    private readonly _skuCode: string;
    private readonly _spuCode: string;

    constructor(description: string, imgUrl: string, skuCode: string, spuCode: string) {
        this._description = description;
        this._imgUrl = imgUrl;
        this._skuCode = skuCode;
        this._spuCode = spuCode;
    }

    get description(): string {
        return this._description;
    }

    get imgUrl(): string {
        return this._imgUrl;
    }

    get skuCode(): string {
        return this._skuCode;
    }

    get spuCode(): string {
        return this._spuCode;
    }
}

class IntegralStateInfoEntity {
    /**
     * 是否限制
     * @private
     */
    private readonly _isLimit: boolean;
    private readonly _isSellOut: boolean;
    private readonly _limitDateType: string;
    private readonly _limitDateValue: number;
    private readonly _needValue: number;
    private readonly _ruleId: number;
    private readonly _shelfStatus: string;
    private readonly _userLeftAmount: number;
    private readonly _userTotal: number;

    constructor(isLimit: boolean, isSellOut: boolean, limitDateType: string, limitDateValue: number, needValue: number, ruleId: number, shelfStatus: string, userLeftAmount: number, userTotal: number) {
        this._isLimit = isLimit;
        this._isSellOut = isSellOut;
        this._limitDateType = limitDateType;
        this._limitDateValue = limitDateValue;
        this._needValue = needValue;
        this._ruleId = ruleId;
        this._shelfStatus = shelfStatus;
        this._userLeftAmount = userLeftAmount;
        this._userTotal = userTotal;
    }

    get isLimit(): boolean {
        return this._isLimit;
    }

    get isSellOut(): boolean {
        return this._isSellOut;
    }

    get limitDateType(): string {
        return this._limitDateType;
    }

    get limitDateValue(): number {
        return this._limitDateValue;
    }

    get needValue(): number {
        return this._needValue;
    }

    get ruleId(): number {
        return this._ruleId;
    }

    get shelfStatus(): string {
        return this._shelfStatus;
    }

    get userLeftAmount(): number {
        return this._userLeftAmount;
    }

    get userTotal(): number {
        return this._userTotal;
    }
}

export default IntegralProductResponse;
