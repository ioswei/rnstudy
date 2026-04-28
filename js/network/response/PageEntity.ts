class PageEntity<T> {

    private readonly _total: number;

    private readonly _hasNextPage: boolean;

    private readonly _records: Array<T>;

    constructor(total: number, hasNextPage: boolean, records: Array<T>) {
        this._total = total;
        this._hasNextPage = hasNextPage;
        this._records = records;
    }

    get total(): number {
        return this._total;
    }

    get hasNextPage(): boolean {
        return this._hasNextPage;
    }

    get records(): Array<T> {
        return this._records;
    }
}

export default PageEntity;
