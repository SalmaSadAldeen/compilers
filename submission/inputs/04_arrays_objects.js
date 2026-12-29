const numbers = [2, 4, 6, 8];
const [first, , third, ...tail] = numbers;
const key = "score";
const row = {first, third, [key]: numbers[1]};
const {score: points = 0, ...others} = row;
let copy = {...others, rest: [...tail]};
let count = 0;
for (const name in copy) { count++; }
for (const value of numbers) { count += value; }
with (row) { count += row.score; }
