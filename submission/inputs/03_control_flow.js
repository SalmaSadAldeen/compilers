let sum = 0;
outer: for (let i = 0; i < 5; i++) {
    if (i === 1) continue;
    if (i === 4) break outer;
    sum += i;
}

while (sum > 3) { sum--; }
do { ++sum; } while (sum < 4);

switch (sum) {
    case 4: sum += 1; break;
    default: sum = 0;
}

try {
    if (sum === 0) throw "empty";
} catch (error) {
    debugger;
} finally {
    sum++, sum--;
}
;
