/**
 * 请求响应体基类
 */
class BasicResponse<T> {

    private readonly _code: string;
    private readonly _message: string;
    private readonly _data: T;

    constructor(code: string, message: string, data: T) {
        this._code = code;
        this._message = message;
        this._data = data;
    }

    get code(): string {
        return this._code;
    }

    get message(): string {
        return this._message;
    }

    get data(): T {
        return this._data;
    }
}

export default BasicResponse;
