package it.sapienza.damose.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import it.sapienza.damose.database.profile.Auth;

public class Registrazione implements ActionListener {

    JFrame frame = new JFrame();
    RoundedPanel panel = new RoundedPanel(30, new Color(108, 40, 40));

    JButton loginButton = new JButton("Registrati");
    JButton resetButton = new JButton("Reset");

    JTextField userID = new JTextField();
    JPasswordField userPassword = new JPasswordField();

    JLabel userLabel = new JLabel("Username");
    JLabel passwordLabel = new JLabel("Password");
    JLabel titolo = new JLabel("Sign-Up");
    JLabel registrati = new JLabel("Hai già un account? Fai l'accesso.");


    Registrazione() {

        frame.getContentPane().setBackground(new Color(175, 111, 111));
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new GridBagLayout());

        panel.setPreferredSize(new Dimension(300, 300));
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // ===== TITOLO =====
        titolo.setFont(new Font("", Font.ITALIC, 30));
        titolo.setForeground(Color.black);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(titolo, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ===== USERNAME =====
        gbc.gridx = 0;
        gbc.gridy = 1;
        userLabel.setForeground(Color.black);
        panel.add(userLabel, gbc);

        gbc.gridx = 1;
        panel.add(userID, gbc);

        // ===== PASSWORD =====
        gbc.gridx = 0;
        gbc.gridy = 2;
        passwordLabel.setForeground(Color.black);
        panel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        panel.add(userPassword, gbc);

        // ===== BOTTONI =====
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(loginButton, gbc);

        gbc.gridx = 1;
        panel.add(resetButton, gbc);

        // ===== LINK LOGIN =====
        registrati.setForeground(Color.black);
        registrati.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        registrati.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                new LoginPage();
                frame.dispose();
            }

            @Override
			public void mouseEntered(MouseEvent e) {
                registrati.setForeground(Color.blue);
            }

            @Override
			public void mouseExited(MouseEvent e) {
                registrati.setForeground(Color.black);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(registrati, gbc);

        // ===== ACTION LISTENER =====
        loginButton.addActionListener(this);
        resetButton.addActionListener(this);

        // ===== ENTER KEY LISTENER =====
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
        };

        userID.addKeyListener(enterKeyListener);
        userPassword.addKeyListener(enterKeyListener);

        // ===== AGGIUNTA PANEL AL FRAME =====
        GridBagConstraints frameGbc = new GridBagConstraints();
        frameGbc.gridx = 0;
        frameGbc.gridy = 0;
        frameGbc.anchor = GridBagConstraints.CENTER;

        frame.add(panel, frameGbc);
        frame.setVisible(true);
    }

    // =========================================================
    // ACTION PER BOTTONI
    // =========================================================
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loginButton) {

            String id = userID.getText();
            String psw = String.valueOf(userPassword.getPassword());

            if (id.isEmpty() || psw.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Compila tutto.");
            }
            else if (id.length() < 5) {
                JOptionPane.showMessageDialog(frame,
                        "L'username deve essere lungo almeno 5 caratteri");
            }
            else {
                int result = Auth.register(id, psw);

                if (result == 0) {
                    JOptionPane.showMessageDialog(frame,
                            "Registrazione completata!");
                    new LoginPage();
                    frame.dispose();
                }
                else if (result == -2) {
                    JOptionPane.showMessageDialog(frame,
                            "Username già utilizzato");
                }
                else {
                    JOptionPane.showMessageDialog(frame,
                            "Errore durante la registrazione");
                }
            }
        }

        if (e.getSource() == resetButton) {
            userID.setText("");
            userPassword.setText("");
        }
    }
}
