package org.example;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ParseTreeVisualizer {
    private ParseTreeVisualizer() {}

    public static void writeHtmlTree(
            ParseTree tree,
            MiniJSParser parser,
            String sourceName,
            Path outputPath) throws IOException {
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }
        StringBuilder json = new StringBuilder();
        appendNodeJson(tree, parser, json);

        String html = HTML_TEMPLATE
                .replace("__SOURCE_NAME__", escapeHtml(sourceName))
                .replace("__TREE_JSON__", json.toString());

        Files.writeString(outputPath, html, StandardCharsets.UTF_8);
    }

    private static void appendNodeJson(ParseTree node, MiniJSParser parser, StringBuilder sb) {
        String kind;
        String title;
        String detail = "";

        if (node instanceof ErrorNode) {
            kind = "error";
            title = "ERROR";
            detail = node.getText();
        } else if (node instanceof TerminalNode terminal) {
            kind = "token";
            Token token = terminal.getSymbol();
            if (token.getType() == Token.EOF) {
                title = "EOF";
            } else {
                String sym = parser.getVocabulary().getSymbolicName(token.getType());
                title = sym != null ? sym : parser.getVocabulary().getDisplayName(token.getType());
                detail = token.getText();
            }
        } else if (node instanceof ParserRuleContext ctx) {
            String ruleName = parser.getRuleNames()[ctx.getRuleIndex()];
            String label = extractLabel(ctx, ruleName);
            if (label != null) {
                kind = "label";
                title = label;
                detail = ruleName;
            } else {
                kind = "rule";
                title = ruleName;
            }
        } else {
            kind = "rule";
            title = node.getClass().getSimpleName();
        }

        sb.append("{\"kind\":\"").append(kind)
                .append("\",\"title\":\"").append(escapeJson(title))
                .append("\",\"detail\":\"").append(escapeJson(detail))
                .append("\",\"children\":[");
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(',');
            appendNodeJson(node.getChild(i), parser, sb);
        }
        sb.append("]}");
    }

    private static String extractLabel(ParserRuleContext ctx, String ruleName) {
        String simple = ctx.getClass().getSimpleName();
        if (!simple.endsWith("Context")) {
            return null;
        }
        String base = simple.substring(0, simple.length() - "Context".length());
        if (base.isEmpty()) {
            return null;
        }
        String camel = Character.toLowerCase(base.charAt(0)) + base.substring(1);
        return camel.equals(ruleName) ? null : camel;
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String escapeJson(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '<' -> out.append("\\u003c");
                case '>' -> out.append("\\u003e");
                case '&' -> out.append("\\u0026");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }

    private static final String HTML_TEMPLATE = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>MiniJS Parse Tree - __SOURCE_NAME__</title>
              <style>
                :root {
                  --bg: #0f172a;
                  --panel: #1e293b;
                  --border: #334155;
                  --text: #e2e8f0;
                  --muted: #94a3b8;
                  --rule-bg: #1d4ed8;
                  --rule-bd: #60a5fa;
                  --label-bg: #6d28d9;
                  --label-bd: #a78bfa;
                  --token-bg: #047857;
                  --token-bd: #34d399;
                  --error-bg: #b91c1c;
                  --error-bd: #f87171;
                  --line: #64748b;
                }
                * { box-sizing: border-box; }
                body {
                  margin: 0;
                  font-family: ui-sans-serif, system-ui, -apple-system, Segoe UI, Roboto, sans-serif;
                  background: var(--bg);
                  color: var(--text);
                  display: flex;
                  flex-direction: column;
                  height: 100vh;
                }
                header {
                  display: flex;
                  flex-wrap: wrap;
                  gap: 10px;
                  align-items: center;
                  justify-content: space-between;
                  padding: 12px 18px;
                  background: var(--panel);
                  border-bottom: 1px solid var(--border);
                }
                .title { font-weight: 700; font-size: 15px; }
                .subtitle { color: var(--muted); font-size: 13px; margin-left: 8px; }
                .controls { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
                button {
                  background: #334155;
                  color: var(--text);
                  border: 1px solid #475569;
                  border-radius: 6px;
                  padding: 6px 11px;
                  font-size: 12px;
                  cursor: pointer;
                }
                button:hover { background: #475569; }
                .legend { display: flex; gap: 10px; font-size: 12px; color: var(--muted); }
                .dot { display: inline-block; width: 10px; height: 10px; border-radius: 3px; margin-right: 4px; vertical-align: middle; }
                main {
                  flex: 1;
                  overflow: auto;
                  padding: 28px;
                }
                .zoom-wrap {
                  transform-origin: top left;
                  display: inline-block;
                  min-width: 100%;
                }
                .tree { display: flex; justify-content: center; }
                .branch {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  position: relative;
                }
                .node {
                  border-radius: 8px;
                  padding: 6px 10px;
                  font-size: 12px;
                  border: 1px solid transparent;
                  cursor: pointer;
                  user-select: text;
                  text-align: center;
                  white-space: nowrap;
                  box-shadow: 0 2px 6px rgba(0,0,0,0.3);
                  position: relative;
                }
                .node.rule { background: rgba(29,78,216,0.35); border-color: var(--rule-bd); }
                .node.label { background: rgba(109,40,217,0.38); border-color: var(--label-bd); }
                .node.token { background: rgba(4,120,87,0.35); border-color: var(--token-bd); cursor: default; }
                .node.error { background: rgba(185,28,28,0.45); border-color: var(--error-bd); }
                .node-title { font-weight: 600; }
                .node-detail {
                  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
                  font-size: 11px;
                  color: #cbd5e1;
                  margin-top: 2px;
                  max-width: 240px;
                  overflow: hidden;
                  text-overflow: ellipsis;
                }
                .badge {
                  display: inline-block;
                  margin-left: 6px;
                  font-size: 10px;
                  color: #cbd5e1;
                  background: rgba(15,23,42,0.7);
                  padding: 1px 5px;
                  border-radius: 999px;
                }
                .children {
                  display: flex;
                  justify-content: center;
                  align-items: flex-start;
                  gap: 14px;
                  padding-top: 22px;
                  position: relative;
                }
                .children.collapsed { display: none; }
                .children::before {
                  content: "";
                  position: absolute;
                  top: 0;
                  left: 50%;
                  width: 1px;
                  height: 11px;
                  background: var(--line);
                }
                .child-slot {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  position: relative;
                  padding-top: 11px;
                }
                .child-slot::before {
                  content: "";
                  position: absolute;
                  top: 0;
                  left: 50%;
                  width: 1px;
                  height: 11px;
                  background: var(--line);
                }
                .child-slot::after {
                  content: "";
                  position: absolute;
                  top: 0;
                  left: -7px;
                  right: -7px;
                  height: 1px;
                  background: var(--line);
                }
                .child-slot:first-child::after { left: 50%; }
                .child-slot:last-child::after { right: 50%; }
                .child-slot:only-child::after { display: none; }
              </style>
            </head>
            <body>
              <header>
                <div>
                  <span class="title">MiniJS Parse Tree</span>
                  <span class="subtitle">__SOURCE_NAME__</span>
                </div>
                <div class="legend">
                  <span><span class="dot" style="background:var(--rule-bd)"></span>Rule</span>
                  <span><span class="dot" style="background:var(--label-bd)"></span>Alternative Label</span>
                  <span><span class="dot" style="background:var(--token-bd)"></span>Token</span>
                </div>
                <div class="controls">
                  <button onclick="setAllCollapsed(false)">Expand All</button>
                  <button onclick="setAllCollapsed(true)">Collapse Expressions</button>
                  <button onclick="zoomBy(-0.1)">Zoom -</button>
                  <button onclick="zoomReset()">100%</button>
                  <button onclick="zoomBy(0.1)">Zoom +</button>
                </div>
              </header>
              <main>
                <div id="zoomWrap" class="zoom-wrap">
                  <div id="tree" class="tree"></div>
                </div>
              </main>
              <script>
                const TREE_DATA = __TREE_JSON__;
                let zoom = 1;

                function buildBranch(data) {
                  const branch = document.createElement("div");
                  branch.className = "branch";

                  const node = document.createElement("div");
                  node.className = "node " + data.kind;

                  const title = document.createElement("div");
                  title.className = "node-title";
                  title.textContent = data.title;
                  node.appendChild(title);

                  if (data.detail) {
                    const detail = document.createElement("div");
                    detail.className = "node-detail";
                    detail.title = data.detail;
                    detail.textContent = data.detail;
                    node.appendChild(detail);
                  }

                  branch.appendChild(node);

                  if (data.children && data.children.length > 0) {
                    const childrenEl = document.createElement("div");
                    childrenEl.className = "children";
                    childrenEl.dataset.rule = data.title;

                    const countBadge = document.createElement("span");
                    countBadge.className = "badge";
                    countBadge.textContent = data.children.length;
                    title.appendChild(countBadge);

                    for (const child of data.children) {
                      const slot = document.createElement("div");
                      slot.className = "child-slot";
                      slot.appendChild(buildBranch(child));
                      childrenEl.appendChild(slot);
                    }

                    node.addEventListener("click", () => {
                      childrenEl.classList.toggle("collapsed");
                    });
                    branch.appendChild(childrenEl);
                  }

                  return branch;
                }

                function setAllCollapsed(collapse) {
                  document.querySelectorAll(".children").forEach(el => {
                    if (!collapse) {
                      el.classList.remove("collapsed");
                    } else if (el.dataset.rule !== "program" && el.dataset.rule !== "statement") {
                      el.classList.add("collapsed");
                    }
                  });
                }

                function zoomBy(delta) {
                  zoom = Math.max(0.3, Math.min(2.0, +(zoom + delta).toFixed(2)));
                  document.getElementById("zoomWrap").style.transform = `scale(${zoom})`;
                }

                function zoomReset() {
                  zoom = 1;
                  document.getElementById("zoomWrap").style.transform = "scale(1)";
                }

                document.getElementById("tree").appendChild(buildBranch(TREE_DATA));
              </script>
            </body>
            </html>
            """;
}
