package org.example;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class RecommenderSwing extends javax.swing.JFrame {


    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JLabel jLabelPick;
    private javax.swing.JComboBox<WikiPage> jComboBoxPages;
    private javax.swing.JButton jButtonRecommend;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextAreaOut;

    private final java.util.List<WikiPage> pages = new ArrayList<>();

    private static final class Scored {
        final WikiPage page;
        final double score;
        Scored(WikiPage p, double s) { this.page = p; this.score = s; }
    }

    public RecommenderSwing() throws IOException {
        initComponents();
        loadCorpus();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // ------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        jLabelTitle = new javax.swing.JLabel();
        jLabelPick = new javax.swing.JLabel();
        jComboBoxPages = new javax.swing.JComboBox<>();
        jButtonRecommend = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextAreaOut = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Britt-Wiki Recommender");

        jLabelTitle.setFont(new java.awt.Font("Segoe UI", Font.BOLD, 16));
        jLabelTitle.setText("Britt-Wiki Recommender");

        jLabelPick.setText("Pick a page:");

        jComboBoxPages.setModel(new javax.swing.DefaultComboBoxModel<>());

        jButtonRecommend.setText("Recommend");
        jButtonRecommend.addActionListener(evt -> onRecommend());

        jTextAreaOut.setColumns(20);
        jTextAreaOut.setRows(12);
        jTextAreaOut.setLineWrap(true);
        jTextAreaOut.setWrapStyleWord(true);
        jTextAreaOut.setEditable(false);
        jTextAreaOut.setFont(new java.awt.Font("Consolas", Font.PLAIN, 13));
        jScrollPane1.setViewportView(jTextAreaOut);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);

        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap(12, 12)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jScrollPane1)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(jLabelTitle)
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabelPick)
                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                                .addComponent(jComboBoxPages, 0, 400, Short.MAX_VALUE)
                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                                .addComponent(jButtonRecommend)))
                                                .addGap(12, 12, 12)))
                                .addContainerGap(12, 12))
        );

        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap(12, 12)
                                .addComponent(jLabelTitle)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabelPick)
                                        .addComponent(jComboBoxPages, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButtonRecommend))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                                .addContainerGap(12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }

    // ------------------------------------------------------------------
    // ------------------------------------------------------------------
    private void loadCorpus() throws IOException {
        java.util.List<String> lines = Files.readAllLines(Paths.get("urls.txt"));
        for (String raw : lines) {
            String u = raw.trim();
            if (u.isEmpty() || u.startsWith("#")) continue;
            try {
                WikiPage p = new WikiPage(u);
                pages.add(p);
                jComboBoxPages.addItem(p);
            } catch (IOException ex) {
                System.err.println("Failed: " + u + " (" + ex.getMessage() + ")");
            }
        }
        if (pages.size() < 10) {
            throw new IOException("Need at least 10 pages in urls.txt; found " + pages.size());
        }
    }

    // ------------------------------------------------------------------
    // ------------------------------------------------------------------
    private void onRecommend() {
        jTextAreaOut.setText("");
        WikiPage chosen = (WikiPage) jComboBoxPages.getSelectedItem();
        if (chosen == null) return;

        PriorityQueue<Scored> pq = new PriorityQueue<>(Comparator.comparingDouble(s -> s.score));
        for (WikiPage p : pages) {
            if (p == chosen) continue;
            pq.offer(new Scored(p, overlap(chosen, p)));
            if (pq.size() > 2) pq.poll();
        }

        java.util.List<Scored> res = new ArrayList<>();
        while (!pq.isEmpty()) res.add(pq.poll());
        Collections.reverse(res);

        StringBuilder sb = new StringBuilder();
        sb.append("Chosen:\n  ").append(chosen.getTitle()).append("\n  ").append(chosen.getUrl()).append("\n\n")
                .append("Two similar pages:\n");
        if (res.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            int i = 1;
            for (Scored r : res) {
                sb.append("  ").append(i++).append(") ").append(r.page.getTitle()).append("\n")
                        .append("     ").append(r.page.getUrl()).append("\n");
            }
        }
        jTextAreaOut.setText(sb.toString());
        jTextAreaOut.setCaretPosition(0);
    }

    // ------------------------------------------------------------------
    // ------------------------------------------------------------------
    private static double overlap(WikiPage a, WikiPage b) {
        Set<String> A = new HashSet<>(), B = new HashSet<>();
        a.getFrequencies().forEach(n -> A.add(n.key));
        b.getFrequencies().forEach(n -> B.add(n.key));
        if (A.isEmpty() && B.isEmpty()) return 0.0;

        int shared = 0;
        Set<String> small = A.size() <= B.size() ? A : B;
        Set<String> large = (small == A) ? B : A;
        for (String k : small) if (large.contains(k)) shared++;

        int union = A.size() + B.size() - shared;
        return union == 0 ? 0.0 : (double) shared / union;
    }

    // ------------------------------------------------------------------
    // ------------------------------------------------------------------
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception ignored) {}

        java.awt.EventQueue.invokeLater(() -> {
            try {
                new RecommenderSwing().setVisible(true);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to start: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
