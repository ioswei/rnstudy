class Salt {

    private readonly _appId: string;
    private readonly _timestamp: string;
    private readonly _nonce: string;
    private readonly _salt: string;

    constructor(appId: string, timestamp: string, nonce: string, salt: string) {
        this._appId = appId;
        this._timestamp = timestamp;
        this._nonce = nonce;
        this._salt = salt;
    }

    get appId(): string {
        return this._appId;
    }

    get timestamp(): string {
        return this._timestamp;
    }

    get nonce(): string {
        return this._nonce;
    }

    get salt(): string {
        return this._salt;
    }
}

export default Salt;
