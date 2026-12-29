const read = async (item) => await item?.load?.();
async function collect(items) {
    let total = 0;
    for await (const item of items) {
        total += (await read(item)) ?? 0;
    }
    return total;
}

function format(parts, value) {
    return parts[0] + value;
}
const label = format`Count: ${3 + 4}`;
