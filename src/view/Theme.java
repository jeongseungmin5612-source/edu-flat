package view;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 공통 색상 / 폰트 / 커스텀 컴포넌트 모음
 */
public final class Theme {

    private Theme() {}

    // ---------- 색상 ----------
    public static final Color PRIMARY = new Color(63, 81, 181);
    public static final Color PRIMARY_DARK = new Color(40, 53, 147);
    public static final Color SECONDARY = new Color(120, 130, 145);
    public static final Color DANGER = new Color(229, 57, 53);
    public static final Color SUCCESS = new Color(67, 160, 71);
    public static final Color WARNING = new Color(251, 140, 0);
    public static final Color BG = new Color(243, 245, 249);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(224, 228, 235);
    public static final Color STRIPE = new Color(249, 250, 252);
    public static final Color TEXT = new Color(33, 37, 41);
    public static final Color TEXT_SUB = new Color(108, 117, 125);

    // ---------- 폰트 ----------
    public static final Font FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    // ---------- 팩토리 ----------
    public static JPanel panel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /** 탭 안쪽 기본 페이지 (배경색 + 여백) */
    public static JPanel page(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT);
        return l;
    }

    public static JButton button(String text, Color color) {
        return new RoundedButton(text, color);
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** 입력 컴포넌트 공통 스타일 */
    public static void style(JComponent c) {
        c.setFont(FONT);
        if (c instanceof JTextField) {
            JTextField tf = (JTextField) c;
            tf.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
            if (!tf.isEditable()) tf.setBackground(new Color(243, 245, 248));
            tf.setPreferredSize(new Dimension(200, 36));
        } else if (c instanceof JComboBox || c instanceof JSpinner) {
            c.setPreferredSize(new Dimension(200, 36));
        } else if (c instanceof JCheckBox) {
            c.setOpaque(false);
        }
    }

    /** 통계 카드 (작은 제목 + 큰 값) */
    public static CardPanel statCard(String title, JLabel value, Color accent) {
        CardPanel card = new CardPanel(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL);
        t.setForeground(TEXT_SUB);
        value.setFont(new Font("SansSerif", Font.BOLD, 18));
        value.setForeground(accent);
        card.add(t, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    /** 표 공통 스타일 (줄무늬, 헤더 색) */
    public static void styleTable(JTable t) {
        t.setFont(FONT);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(236, 239, 244));
        t.setSelectionBackground(new Color(222, 228, 252));
        t.setSelectionForeground(TEXT);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);

        StripedRenderer r = new StripedRenderer();
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Number.class, r);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
                setHorizontalAlignment(CENTER);
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBackground(new Color(236, 239, 247));
                setForeground(TEXT);
                setFont(FONT_BOLD);
                setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
                return this;
            }
        });
    }

    // =========================================================
    // 커스텀 컴포넌트
    // =========================================================

    /** 줄무늬 표 셀 렌더러 (decorate 를 오버라이드하여 열별 꾸미기 가능) */
    public static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(value instanceof Number ? CENTER : LEFT);
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                setForeground(TEXT);
            }
            decorate(value, isSelected);
            return this;
        }

        protected void decorate(Object value, boolean selected) {}
    }

    /** 둥근 모서리 흰색 카드 패널 */
    public static class CardPanel extends JPanel {
        public CardPanel(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 둥근 색상 버튼 (시스템 Look and Feel 과 무관하게 동일하게 보임) */
    private static class RoundedButton extends JButton {
        private final Color base;
        private boolean hover = false;

        RoundedButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(FONT_BOLD);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 18, 8, 18));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (!isEnabled()) c = new Color(190, 195, 205);
            else if (getModel().isPressed()) c = base.darker().darker();
            else if (hover) c = base.darker();
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}