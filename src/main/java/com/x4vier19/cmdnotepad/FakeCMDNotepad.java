/*
 * Ventana principal: actúa como intermediario real hacia cmd.exe
 * (modo consola) o como editor de texto libre (modo edición).
 */
package com.x4vier19.cmdnotepad;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AbstractDocument;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

/**
 *
 * @author xavfe
 */
public class FakeCMDNotepad extends JFrame {

    private JTextArea textArea;
    private CMDManager cmdManager;
    private boolean modoConsola = true;
    private int inicioZonaEditable = 0;

    public FakeCMDNotepad() {
        setTitle("Símbolo del sistema");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setUndecorated(true);

        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setBackground(Color.BLACK);
        barraTitulo.setPreferredSize(new Dimension(100, 32));

        JLabel lblTitulo = new JLabel("   Símbolo del sistema");
        lblTitulo.setForeground(new Color(204, 204, 204));
        barraTitulo.add(lblTitulo, BorderLayout.WEST);

        JButton btnMinimizar = new JButton("—");
        JButton btnCerrar = new JButton("✕");
        for (JButton b : new JButton[]{btnMinimizar, btnCerrar}) {
            b.setBackground(Color.BLACK);
            b.setForeground(new Color(204, 204, 204));
            b.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
            b.setFocusPainted(false);
        }
        btnMinimizar.addActionListener(e -> setState(Frame.ICONIFIED));
        btnCerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botones.setOpaque(false);
        botones.add(btnMinimizar);
        botones.add(btnCerrar);
        barraTitulo.add(botones, BorderLayout.EAST);

        add(barraTitulo, BorderLayout.NORTH);

        Point[] puntoClic = new Point[1];
        barraTitulo.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                puntoClic[0] = e.getPoint();
            }
        });
        barraTitulo.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point actual = getLocation();
                setLocation(actual.x + e.getX() - puntoClic[0].x, actual.y + e.getY() - puntoClic[0].y);
            }
        });

        textArea = new JTextArea();
        textArea.setBackground(Color.BLACK);
        textArea.setForeground(new Color(204, 204, 204));
        textArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        textArea.setCaretColor(Color.WHITE);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(false);
        textArea.setMargin(new Insets(12, 10, 8, 10));

        textArea.setCaret(new BlockCaret());

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JScrollBar barraVertical = scrollPane.getVerticalScrollBar();
        barraVertical.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(60, 60, 60);
                this.trackColor = Color.BLACK;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return botonInvisible();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return botonInvisible();
            }

            private JButton botonInvisible() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
        barraVertical.setBackground(Color.BLACK);

        ((AbstractDocument) textArea.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (!modoConsola || offset >= inicioZonaEditable) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (!modoConsola || offset >= inicioZonaEditable) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                if (!modoConsola || offset >= inicioZonaEditable) {
                    super.remove(fb, offset, length);
                }
            }
        });

        cmdManager = new CMDManager(textArea);
        cmdManager.setOutputListener(() -> inicioZonaEditable = textArea.getDocument().getLength());
        cmdManager.iniciarCMD();

        configurarMenu();

        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!modoConsola) {
                    return;
                }

                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    procesarComandoActual();
                }
            }
        });
    }

    private void procesarComandoActual() {
        try {
            int totalTexto = textArea.getDocument().getLength();
            if (inicioZonaEditable > totalTexto) {
                inicioZonaEditable = totalTexto;
            }
            String comando = textArea.getText(inicioZonaEditable, totalTexto - inicioZonaEditable).trim();

            textArea.append("\n");
            inicioZonaEditable = textArea.getDocument().getLength();

            if (comando.equalsIgnoreCase("cls")) {
                textArea.setText("");
                inicioZonaEditable = 0;
                return;
            }

            cmdManager.enviarComando(comando);
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    private void configurarMenu() {
        Color fondoMenu = Color.BLACK;
        Color textoMenu = new Color(204, 204, 204);

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(fondoMenu);
        menuBar.setBorder(BorderFactory.createEmptyBorder());

        JMenu menuModo = new JMenu("Modo de Operación");
        menuModo.setForeground(textoMenu);
        menuModo.setOpaque(true);
        menuModo.setBackground(fondoMenu);

        ButtonGroup grupo = new ButtonGroup();
        JRadioButtonMenuItem itemConsola = new JRadioButtonMenuItem("Interactuar con CMD Real", true);
        JRadioButtonMenuItem itemEditor = new JRadioButtonMenuItem("Edición Libre (Bloc de Notas)");
        JMenuItem itemReiniciar = new JMenuItem("Reiniciar CMD");

        for (JMenuItem item : new JMenuItem[]{itemConsola, itemEditor, itemReiniciar}) {
            item.setBackground(new Color(30, 30, 30));
            item.setForeground(textoMenu);
        }

        grupo.add(itemConsola);
        grupo.add(itemEditor);

        itemConsola.addActionListener(e -> {
            modoConsola = true;
            inicioZonaEditable = textArea.getDocument().getLength();
            cmdManager.enviarComando("");
        });

        itemEditor.addActionListener(e -> {
            modoConsola = false;
        });

        itemReiniciar.addActionListener(e -> {
            cmdManager.reiniciarCMD();
            inicioZonaEditable = textArea.getDocument().getLength();
        });

        menuModo.add(itemConsola);
        menuModo.add(itemEditor);
        menuModo.addSeparator();
        menuModo.add(itemReiniciar);
        menuBar.add(menuModo);
        setJMenuBar(menuBar);
    }

    @Override
    public void dispose() {
        cmdManager.detenerCMD();
        super.dispose();
    }

    private static class BlockCaret extends DefaultCaret {

        @Override
        public void paint(Graphics g) {
            if (!isVisible()) {
                return;
            }
            JTextArea textArea = (JTextArea) getComponent();
            try {
                Rectangle r = textArea.modelToView(getDot());
                if (r == null) {
                    return;
                }
                g.setColor(textArea.getCaretColor());
                int ancho = Math.max(8, textArea.getFontMetrics(textArea.getFont()).charWidth('m'));
                g.fillRect(r.x, r.y, ancho, r.height);
            } catch (BadLocationException ignored) {
            }
        }

        @Override
        protected synchronized void damage(Rectangle r) {
            if (r == null) {
                return;
            }
            JTextArea textArea = (JTextArea) getComponent();
            int ancho = Math.max(8, textArea.getFontMetrics(textArea.getFont()).charWidth('m'));
            x = r.x;
            y = r.y;
            width = ancho;
            height = r.height;
            repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FakeCMDNotepad().setVisible(true));
    }
}
