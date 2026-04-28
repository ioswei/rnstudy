// class IntegralProductRequest {
//     private readonly _integralShopCategoryIds: Array<string>;
//     private readonly _orderBy: string;
//     private readonly _pageNum: number;
//     private readonly _pageSize: number;
//     private readonly _queryStockType: string;
//
//     constructor(integralShopCategoryIds: Array<string>, orderBy: string, pageNum: number, pageSize: number, queryStockType: string) {
//         this._integralShopCategoryIds = integralShopCategoryIds;
//         this._orderBy = orderBy;
//         this._pageNum = pageNum;
//         this._pageSize = pageSize;
//         this._queryStockType = queryStockType;
//     }
//
//     get integralShopCategoryIds(): Array<string> {
//         return this._integralShopCategoryIds;
//     }
//
//     get orderBy(): string {
//         return this._orderBy;
//     }
//
//     get pageNum(): number {
//         return this._pageNum;
//     }
//
//     get pageSize(): number {
//         return this._pageSize;
//     }
//
//     get queryStockType(): string {
//         return this._queryStockType;
//     }
// }

type IntegralProductRequest = {
    integralShopCategoryIds: Array<string>;
    orderBy: string;
    pageNum: number;
    pageSize: number;
    queryStockType: string;
}

export default IntegralProductRequest;
