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
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import it.sapienza.damose.database.profile.Auth;
import it.sapienza.damose.database.profile.User;
import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

public class LoginPage implements ActionListener
{
    JFrame frame = new JFrame();
    RoundedPanel panel = new RoundedPanel(30,new Color(108, 40, 40));
    JButton loginButton = new JButton("Login");
    JButton resetButton = new JButton("Reset");
    JTextField userID = new JTextField();
    JPasswordField userPassword = new JPasswordField();
    JLabel userLabel = new JLabel("username");
    JLabel passwordLabel = new JLabel("password");
    JLabel titolo = new JLabel("Sign-In");
    JLabel registrati = new JLabel("Non hai un account? Registrati.");
    JLabel guest = new JLabel("Entra come ospite");



    LoginPage()
    {

        panel.setBounds(50,100,300,300);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints bgc = new GridBagConstraints();


        titolo.setFont(new Font("",Font.ITALIC,30));
        titolo.setForeground(Color.black);
        bgc.gridx = 0;
        bgc.gridy = 0;
        bgc.gridwidth = 2;
        bgc.anchor = GridBagConstraints.CENTER;
        bgc.insets = new Insets(0,0,35,0);
        panel.add(titolo,bgc);

        bgc.gridwidth = 1;
        bgc.fill = GridBagConstraints.BOTH;
        bgc.insets = new Insets(10,10,10,10);

        bgc.gridx = 0;
        bgc.gridy = 1;
        panel.add(userLabel,bgc);

        bgc.gridx = 1;
        bgc.gridy = 1;
        panel.add(userID,bgc);

        bgc.gridx = 0;
        bgc.gridy = 2;
        panel.add(passwordLabel,bgc);

        bgc.gridx = 1;
        bgc.gridy = 2;
        userPassword.setBorder(BorderFactory.createEmptyBorder());
        panel.add(userPassword,bgc);

        bgc.gridx = 0;
        bgc.gridy = 3;
        panel.add(loginButton,bgc);

        bgc.gridx = 1;
        bgc.gridy = 3;
        panel.add(resetButton,bgc);

        registrati.setForeground(Color.black);
        registrati.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        registrati.addMouseListener(new MouseAdapter()
        {
            @Override
			public void mouseClicked(MouseEvent e)
            {
                new Registrazione();
                frame.dispose();
            }

            @Override
			public void mouseEntered(MouseEvent e)
            {
                registrati.setForeground(Color.blue);
            }

            @Override
			public void mouseExited(MouseEvent e)
            {
                registrati.setForeground(Color.black);
            }
        });

        bgc.gridx = 0;
        bgc.gridy = 4;
        bgc.gridwidth = 2;
        bgc.anchor = GridBagConstraints.CENTER;
        bgc.fill = GridBagConstraints.NONE;
        panel.add(registrati,bgc);

        guest.setForeground(Color.black);
        guest.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        guest.addMouseListener(new MouseAdapter()
        {
            @Override
			public void mouseClicked(MouseEvent e)
            {
                //Assicurati che le liste non siano null
                List<Stop> stops = GTFSStaticFetcher.getStops();
                List<Route> routes = GTFSStaticFetcher.getRoutes();

                if (stops == null || routes == null) {
                    JOptionPane.showMessageDialog(frame,
                            "Errore nel caricamento dei dati. Riprova.",
                            "Errore",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                new WelcomePageGuest(stops, routes);
                frame.dispose();
            }

            @Override
			public void mouseEntered(MouseEvent e)
            {
                guest.setForeground(Color.blue);
            }

            @Override
			public void mouseExited(MouseEvent e)
            {
                guest.setForeground(Color.black);
            }
        });

        bgc.gridx = 0;
        bgc.gridy = 5;
        bgc.gridwidth = 2;
        bgc.anchor = GridBagConstraints.CENTER;
        bgc.fill = GridBagConstraints.NONE;
        panel.add(guest,bgc);


        panel.setPreferredSize(new Dimension(300,300));
        userLabel.setForeground(Color.black);
        userLabel.setOpaque(false);
        passwordLabel.setOpaque(false);
        passwordLabel.setForeground(Color.black);
        userID.setBorder(BorderFactory.createEmptyBorder());

        loginButton.addActionListener(this);
        loginButton.setFocusable(false);

        resetButton.addActionListener(this);
        resetButton.setFocusable(false);

        //KeyListener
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

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(500,500);
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;

        gbc.anchor = GridBagConstraints.CENTER;

        gbc.fill = GridBagConstraints.NONE;

        frame.add(panel, gbc);
        frame.setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == loginButton) {
            String id = userID.getText();
            String psw = String.valueOf(userPassword.getPassword());

            // PROBLEMA 1 - FIX: Validazione input prima di chiamare login
            if (id == null || id.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Inserisci un username valido",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (psw == null || psw.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Inserisci una password valida",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                User user = Auth.login(id, psw);

                // PROBLEMA 1 - FIX: Gestione credenziali errate
                if (user != null) {
                    favoritesManager.setCurrentUser(user);

                    // FIX PROBLEMA 3: Verifica che le liste non siano null
                    List<Stop> stops = GTFSStaticFetcher.getStops();
                    List<Route> routes = GTFSStaticFetcher.getRoutes();

                    if (stops == null || routes == null) {
                        JOptionPane.showMessageDialog(frame,
                                "Errore nel caricamento dei dati. Riprova.",
                                "Errore",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    System.out.println("DEBUG: Login successful, user = " + user.getUsername());
                    System.out.println("DEBUG: Stops size = " + stops.size());
                    System.out.println("DEBUG: Routes size = " + routes.size());
                    System.out.println("DEBUG: Creating WelcomePage...");
                    SwingUtilities.invokeLater(() -> {
                        try {
                            WelcomePage wp = new WelcomePage(user, psw, stops, routes);
                            // SOLO DOPO che WelcomePage è creato, chiudi LoginPage
                            frame.dispose();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(null,
                                    "Errore durante l'apertura della pagina: " + ex.getMessage(),
                                    "Errore",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    });
                } else {
                    // Credenziali errate
                    JOptionPane.showMessageDialog(frame,
                            "Username o password non corretti",
                            "Errore di accesso",
                            JOptionPane.ERROR_MESSAGE);
                    userPassword.setText(""); // Pulisce solo la password
                    userPassword.requestFocus();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame,
                        "Errore di connessione al database",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        if (e.getSource() == resetButton) {
            userID.setText("");
            userPassword.setText("");
        }
    }

    public static void main(String[] args)
    {
        new LoginPage();
    }
}