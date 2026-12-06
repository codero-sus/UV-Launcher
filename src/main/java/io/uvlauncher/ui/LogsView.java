package io.uvlauncher.ui;

import io.uvlauncher.core.LogService;
import io.uvlauncher.util.Log;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Logs view: colored log console with search + crash-report analyzer. */
public class LogsView extends BaseView {

    private JTextField searchF;
    private JTextArea console;

    public LogsView(UiHost host) { super(host, "Log Console"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.subtitle("Live launcher & game log with search and crash-report analysis."), BorderLayout.WEST);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.add(Ui.button("Refresh", Icons.icon("refresh", Ui.dim(), 16), e -> host.refreshAll()));
        btns.add(Ui.primary("Analyze Crashes", Icons.icon("info", Color.WHITE, 16), e -> analyze()));
        head.add(btns, BorderLayout.EAST);
        root.add(head);

        searchF = Ui.field("Filter logs…");
        searchF.addActionListener(e -> render());
        root.add(Box.createVerticalStrut(12));
        root.add(searchF);
        root.add(Box.createVerticalStrut(12));

        console = new JTextArea();
        console.setEditable(false);
        console.setOpaque(true);
        console.setBackground(new Color(0x05, 0x08, 0x10));
        console.setForeground(Ui.text());
        console.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        console.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(console);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));
        scroll.getViewport().setBackground(new Color(0x05, 0x08, 0x10));
        root.add(scroll);

        render();
        return root;
    }

    private void render() {
        String q = searchF.getText();
        List<Map<String, Object>> entries = LogService.entries(q);
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> e : entries) {
            sb.append(new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date(((Number) e.get("timestamp")).longValue())))
              .append("  [").append(e.get("source")).append("] ")
              .append(colored(e.get("level").toString(), e.get("message").toString()))
              .append('\n');
        }
        console.setText(sb.toString());
        console.setCaretPosition(0);
    }

    private String colored(String level, String msg) {
        Color c = switch (level) {
            case "error" -> Ui.red();
            case "warn" -> Ui.amber();
            case "debug" -> Ui.faint();
            default -> Ui.accent();
        };
        // Use HTML for colored text in the JTextArea.
        String esc = msg.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><font color='#" + hex(c) + "'>" + esc + "</font></html>";
    }

    private String hex(Color c) {
        return String.format("%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private void analyze() {
        List<String> suggestions = LogService.analyzeRecent();
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif'>");
        sb.append("<b style='font-size:14'>Crash-report suggestions</b><br>");
        if (suggestions.isEmpty()) {
            sb.append("<i>No errors found to analyze.</i>");
        } else {
            for (String s : suggestions) {
                sb.append("<br>• ").append(escape(s));
            }
        }
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(panel, sb.toString(), "Crash Analyzer", JOptionPane.INFORMATION_MESSAGE);
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
