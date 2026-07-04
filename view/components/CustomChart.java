package view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

public class CustomChart extends JPanel {
    public enum Type { PIE, BAR, LINE }

    private Type type = Type.BAR;
    private Map<String, Double> data = new LinkedHashMap<>();
    private final Color[] PALETTE = {
        new Color(79, 70, 229),   // Indigo
        new Color(16, 185, 129),  // Emerald Green
        new Color(245, 158, 11),  // Amber/Yellow
        new Color(239, 68, 68),   // Rose Red
        new Color(139, 92, 246),  // Purple
        new Color(6, 182, 212),   // Cyan
        new Color(236, 72, 153)   // Pink
    };

    public CustomChart() {
        setPreferredSize(new Dimension(300, 200));
        setBackground(Color.WHITE);
    }

    public void setType(Type type) {
        this.type = type;
        repaint();
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (data == null || data.isEmpty()) {
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            g2.drawString("No data available for display", w / 2 - 80, h / 2);
            return;
        }

        switch (type) {
            case PIE -> paintPieChart(g2, w, h);
            case BAR -> paintBarChart(g2, w, h);
            case LINE -> paintLineChart(g2, w, h);
        }
    }

    private void paintPieChart(Graphics2D g2, int w, int h) {
        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total == 0) total = 1.0;

        int diameter = Math.min(w, h) - 60;
        int x = (w / 2) - (diameter / 2) - 40;
        int y = (h / 2) - (diameter / 2);

        int startAngle = 0;
        int colorIdx = 0;

        List<Map.Entry<String, Double>> entries = new ArrayList<>(data.entrySet());
        for (Map.Entry<String, Double> entry : entries) {
            int arcAngle = (int) Math.round((entry.getValue() / total) * 360);
            
            // Draw sector with palette color
            g2.setColor(PALETTE[colorIdx % PALETTE.length]);
            g2.fillArc(x, y, diameter, diameter, startAngle, arcAngle);

            // Draw thin white border between sectors
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(x, y, diameter, diameter, startAngle, arcAngle);

            startAngle += arcAngle;
            colorIdx++;
        }

        // Draw Legend on the right side
        int legendX = w - 100;
        int legendY = (h / 2) - (entries.size() * 20 / 2);
        colorIdx = 0;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (Map.Entry<String, Double> entry : entries) {
            g2.setColor(PALETTE[colorIdx % PALETTE.length]);
            g2.fillRect(legendX, legendY + (colorIdx * 20) + 4, 10, 10);

            g2.setColor(Color.DARK_GRAY);
            String label = entry.getKey();
            if (label.length() > 10) label = label.substring(0, 8) + "..";
            g2.drawString(label + " (" + String.format("%.0f", entry.getValue()) + ")", legendX + 15, legendY + (colorIdx * 20) + 13);
            colorIdx++;
        }
    }

    private void paintBarChart(Graphics2D g2, int w, int h) {
        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxVal == 0) maxVal = 1.0;

        int margin = 35;
        int chartW = w - 2 * margin;
        int chartH = h - 2 * margin - 10;

        // Draw bottom axis line
        g2.setColor(new Color(230, 230, 230));
        g2.drawLine(margin, h - margin, w - margin, h - margin);

        int barCount = data.size();
        int space = chartW / barCount;
        int barW = Math.max(10, (int) (space * 0.6));

        int i = 0;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int barH = (int) ((entry.getValue() / maxVal) * chartH);
            int barX = margin + (i * space) + (space - barW) / 2;
            int barY = h - margin - barH;

            // Rounded rectangles with clean linear gradients
            Color startColor = PALETTE[i % PALETTE.length];
            Color endColor = new Color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), 120);
            GradientPaint gp = new GradientPaint(barX, barY, startColor, barX, barY + barH, endColor);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Double(barX, barY, barW, barH, 6, 6));

            // Print values above the bars
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.format("%.1f", entry.getValue()), barX + (barW / 2) - 8, barY - 5);

            // Print axis labels under the bars
            String lbl = entry.getKey();
            if (lbl.length() > 6) lbl = lbl.substring(0, 5) + ".";
            g2.drawString(lbl, barX + (barW / 2) - (g2.getFontMetrics().stringWidth(lbl) / 2), h - margin + 15);

            i++;
        }
    }

    private void paintLineChart(Graphics2D g2, int w, int h) {
        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxVal == 0) maxVal = 1.0;

        int margin = 40;
        int chartW = w - 2 * margin;
        int chartH = h - 2 * margin;

        g2.setColor(new Color(235, 235, 235));
        // Draw grid lines
        for (int i = 0; i <= 4; i++) {
            int gy = margin + (chartH * i / 4);
            g2.drawLine(margin, gy, w - margin, gy);
        }

        int pointsCount = data.size();
        int space = pointsCount > 1 ? chartW / (pointsCount - 1) : chartW;

        int[] xPts = new int[pointsCount];
        int[] yPts = new int[pointsCount];

        int i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            xPts[i] = margin + (i * space);
            yPts[i] = h - margin - (int) ((entry.getValue() / maxVal) * chartH);
            i++;
        }

        // Draw dynamic line with gradient underneath
        if (pointsCount > 1) {
            // Draw Gradient fill below the line
            int[] xPoly = new int[pointsCount + 2];
            int[] yPoly = new int[pointsCount + 2];
            System.arraycopy(xPts, 0, xPoly, 0, pointsCount);
            System.arraycopy(yPts, 0, yPoly, 0, pointsCount);
            xPoly[pointsCount] = xPts[pointsCount - 1];
            yPoly[pointsCount] = h - margin;
            xPoly[pointsCount + 1] = xPts[0];
            yPoly[pointsCount + 1] = h - margin;

            Color baseColor = PALETTE[0];
            GradientPaint gp = new GradientPaint(margin, margin, new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 80),
                                                 margin, h - margin, new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0));
            g2.setPaint(gp);
            g2.fillPolygon(xPoly, yPoly, pointsCount + 2);

            // Draw line
            g2.setColor(baseColor);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawPolyline(xPts, yPts, pointsCount);
        }

        // Draw points circles and label keys
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            g2.setColor(PALETTE[0]);
            g2.fillOval(xPts[i] - 4, yPts[i] - 4, 8, 8);
            g2.setColor(Color.WHITE);
            g2.fillOval(xPts[i] - 2, yPts[i] - 2, 4, 4);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.format("%.0f", entry.getValue()), xPts[i] - 8, yPts[i] - 10);

            String lbl = entry.getKey();
            if (lbl.length() > 6) lbl = lbl.substring(0, 5) + ".";
            g2.drawString(lbl, xPts[i] - (g2.getFontMetrics().stringWidth(lbl) / 2), h - margin + 18);
            i++;
        }
    }
}
