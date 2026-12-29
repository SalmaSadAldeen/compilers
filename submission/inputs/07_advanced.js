import format, {unit as suffix} from "./format.js";
import * as tools from "./tools.js";
const url = import.meta.url;
const feature = import("./feature.js");
const title = format(tools.name, suffix);
export {title as heading, url};
export * from "./extras.js";
export default feature;
