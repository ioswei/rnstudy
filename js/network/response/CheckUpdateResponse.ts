import BasicResponse from './BasicResponse.ts';

class CheckUpdateResponse extends BasicResponse<CheckUpdateEntity> {

}

class CheckUpdateEntity {

    private readonly _versionNo: string;
    private readonly _title: string;
    private readonly _versionExplain: string;
    /**
     * 更新平台（1 iOS； 2 Android； 3 All）
     */
    private readonly _platform: number;
    private readonly _downloadUrl: string;
    /**
     * 更新类型（1 提醒更新； 2 不提醒更新； 3 强制更新）
     */
    private readonly _updateStrategy: number;
    private readonly _innerVersionNo: number;

    constructor(versionNo: string, title: string, versionExplain: string, platform: number, downloadUrl: string, updateStrategy: number, innerVersionNo: number) {
        this._versionNo = versionNo;
        this._title = title;
        this._versionExplain = versionExplain;
        this._platform = platform;
        this._downloadUrl = downloadUrl;
        this._updateStrategy = updateStrategy;
        this._innerVersionNo = innerVersionNo;
    }

    get versionNo(): string {
        return this._versionNo;
    }

    get title(): string {
        return this._title;
    }

    get versionExplain(): string {
        return this._versionExplain;
    }

    get platform(): number {
        return this._platform;
    }

    get downloadUrl(): string {
        return this._downloadUrl;
    }

    get updateStrategy(): number {
        return this._updateStrategy;
    }

    get innerVersionNo(): number {
        return this._innerVersionNo;
    }
}

export {CheckUpdateResponse};
