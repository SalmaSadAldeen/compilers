function add(a, b) {
    let s = a + b;
    return s;
}

const scale = function (value, factor = 2) {
    return value * factor;
};

function* samples(first, ...rest) {
    yield first;
    yield* rest;
}

let result = scale(add(3, 5));
let values = samples(result, 10, 20);
