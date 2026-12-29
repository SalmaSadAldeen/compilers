class Base {
    constructor(start) { this.start = start; }
}
class Counter extends Base {
    #count = 0;
    static { Counter.created = 0; }
    constructor(start) {
        super(start);
        this.#count = start;
        Counter.created++;
    }
    get value() { return this.#count; }
    increment() { return ++this.#count; }
}
const NamedCounter = class extends Counter {};
const counter = new NamedCounter(4);
counter.increment();
