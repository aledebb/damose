package it.sapienza.damose.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;

import org.jxmapviewer.JXMapViewer;

import it.sapienza.damose.database.profile.Auth;
import it.sapienza.damose.database.profile.ProfileImageManager;
import it.sapienza.damose.database.profile.User;
import it.sapienza.damose.mapview.MapFilter;
import it.sapienza.damose.mapview.MapFilter.FilterType;
import it.sapienza.damose.mapview.RealTimeMap;
import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

public class WelcomePage {

    // ---------- LAYOUT FRAME ----------
    JFrame frame = new JFrame("Welcome Page");
    JLayeredPane jlayeredPane = new JLayeredPane();
    RealTimeMap realTimeMap = new RealTimeMap();

    // ---------- PANELS ----------
    JPanel profiloBox;
    RoundedGridPanel profilPanel;
    JPanel searchPanel;
    JPanel upPanel;
    JPanel downPanel;
    JPanel leftPanel;
    JPanel leftTitle;

    // ---------- OVERLAY ----------
    Shape hole;
    OvelayPanel op;
    JPanel overlay;

    // ---------- PROFILE ICON ----------
    CircleIconPanel profilePanel;
    CircleIconPanel profilePanel1;

    // ---------- CREDENZIALI ----------
    HashMap<String, String> credenziali;
    String currentID;
    String currentPassword;
    User currentUser;

    int sidebarWidth = 180;
    boolean sidebarVisible = false;

    // Lista fermate e linee
    List<Stop> tuttefermate;
    List<Route> tuttelinee;

    // ---------- AUTOCOMPLETE ----------
    JTextField editor = new JTextField();
    JPopupMenu popup = new JPopupMenu();
    JList<String> suggestionList = new JList<>();

    // ---------- MAPFILTER INTEGRATION ----------
    MapFilter mapFilter;
    JComboBox<String> filterTypeCombo;
    String[] filterOptions = {"Nome Fermata", "ID Fermata", "Nome Linea", "ID Linea"};
    JTextField minLatField;
    JTextField minLonField;
    JTextField maxLatField;
    JTextField maxLonField;

    // ---------- ICON ----------
    ImageIcon lineee = new ImageIcon(getClass().getResource("/icons/lineegpt.png"));
    ImageIcon profilo = new ImageIcon(getClass().getResource("/icons/profilo.png"));
    Image img = profilo.getImage();
    ImageIcon casetta = new ImageIcon(getClass().getResource("/icons/casettagpt.png"));
    ImageIcon searchIcon = new ImageIcon(getClass().getResource("/icons/lentegpt.png"));
    ImageIcon stellaIcon = new ImageIcon(getClass().getResource("/icons/stellinagpt.png"));
    ImageIcon nowifi = new ImageIcon(getClass().getResource("/icons/nowifi.png"));
    ImageIcon wifi = new ImageIcon(getClass().getResource("/icons/wifi.png"));
    Image currentProfileImage;

    // ---------- FAVORITESPANEL ----------
    FavoritesPanel favoritesPanel;

    // ---------- LABEL ----------
    JLabel userlabel;
    JLabel namelabel;
    JLabel fotolabel;
    JLabel exitlabel;
    JLabel wlabel;
    JLabel casettaLabel;
    JLabel searchLabel;
    JLabel stellaLabel;
    JLabel wifiLabel;

    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    private volatile boolean isMapInitialized = false;

    public WelcomePage(User user, String password, List<Stop> tuttefermate, List<Route> linee) {
        this.tuttefermate = tuttefermate;
        this.tuttelinee = linee;
        this.currentUser = user;
        this.currentPassword = password;
        this.currentID = user != null ? user.getUsername() : "Guest";


        // Imposta l'utente nel favorites manager
        if (currentUser != null) {
            favoritesManager.setCurrentUser(currentUser);
        }
        // Carica foto dal database
        Image profileImageToUse = img;
        if (currentUser != null) {
            String savedPath = ProfileImageManager.loadProfileImage(currentUser);
            if (savedPath != null && new File(savedPath).exists()) {
                try {
                    profileImageToUse = new ImageIcon(savedPath).getImage();
                    currentProfileImage = profileImageToUse;
                    System.out.println("✅ Foto caricata");
                } catch (Exception e) {
                    System.err.println("⚠️ Errore: " + e.getMessage());
                }
            }
        }

        profilePanel = new CircleIconPanel(profileImageToUse);
        profilePanel1 = new CircleIconPanel(profileImageToUse);

        // Imposta la modalità NON-guest per i WaypointContainer
        it.sapienza.damose.mapview.waypoint.WaypointContainer.setGuestMode(false);

        try {
            lineee = new ImageIcon(getClass().getResource("/icons/lineegpt.png"));
            profilo = new ImageIcon(getClass().getResource("/icons/profilo.png"));
            img = profilo.getImage();
            casetta = new ImageIcon(getClass().getResource("/icons/casettagpt.png"));
            searchIcon = new ImageIcon(getClass().getResource("/icons/lentegpt.png"));
            stellaIcon = new ImageIcon(getClass().getResource("/icons/stellinagpt.png"));
            nowifi = new ImageIcon(getClass().getResource("/icons/nowifi.png"));
            wifi = new ImageIcon(getClass().getResource("/icons/wifi.png"));

            // ✅ FIX: Carica foto profilo dal database (se esiste)
            Image loadedProfile = img;  // Default
            if (currentUser != null) {
                String savedPath = it.sapienza.damose.database.profile.ProfileImageManager.loadProfileImage(currentUser);
                if (savedPath != null) {
                    java.io.File photoFile = new java.io.File(savedPath);
                    if (photoFile.exists()) {
                        try {
                            // Carica immagine con cache
                            loadedProfile = new ImageIcon(savedPath).getImage();
                            System.out.println("✅ Foto profilo caricata: " + savedPath);
                        } catch (Exception ex) {
                            System.err.println("⚠️ Errore caricamento foto: " + ex.getMessage());
                        }
                    } else {
                        System.out.println("⚠️ File foto non trovato: " + savedPath);
                    }
                }
            }

            currentProfileImage = loadedProfile;
            img = loadedProfile;  // ✅ Importante: aggiorna anche img

        } catch (Exception e) {
            System.err.println("Errore caricamento icone: " + e.getMessage());
            lineee = new ImageIcon();
            profilo = new ImageIcon();
            casetta = new ImageIcon();
            searchIcon = new ImageIcon();
            stellaIcon = new ImageIcon();
            nowifi = new ImageIcon();
            wifi = new ImageIcon();
            currentProfileImage = img;
        }


        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(700, 700);
        frame.setContentPane(jlayeredPane);
        currentProfileImage = profilo.getImage();

        // Inizializza MapFilter
        mapFilter = new MapFilter(realTimeMap.getMap());

        // ---------- CREAZIONE PANEL ----------
        profiloBox = creaPanelFlow(FlowLayout.CENTER, 0, 15, false, new Dimension(80, 80));
        searchPanel = creaPanelBorder(true, null);
        upPanel = creaPanelBorder(true, null);
        downPanel = creaPanelBorder(true, null);
        leftTitle = creaPanelFlow(FlowLayout.CENTER, 0, 0, true, null);
        leftPanel = creaPanelNull();

        // ---------- ICON PANEL ----------
        profilePanel = new CircleIconPanel(img);
        profilePanel.setPreferredSize(new Dimension(50, 50));
        profilePanel1 = new CircleIconPanel(img);
        profilePanel1.setPreferredSize(new Dimension(70, 70));

        // ---------- LABEL ICON ----------
        wlabel = new JLabel(new ImageIcon(lineee.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH)));
        casettaLabel = new JLabel(new ImageIcon(casetta.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH)));
        searchLabel = new JLabel(new ImageIcon(searchIcon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH)));
        stellaLabel = new JLabel(new ImageIcon(stellaIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));

        // -------- UP PANEL --------
        upPanel.setBackground(new Color(108, 40, 40));
        wlabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        wlabel.setPreferredSize(new Dimension(80, 80));
        profiloBox.add(profilePanel);
        upPanel.add(wlabel, BorderLayout.WEST);
        upPanel.add(profiloBox, BorderLayout.EAST);
        jlayeredPane.add(upPanel, JLayeredPane.DEFAULT_LAYER);

        // -------- PROFILE PANEL --------
        profilPanel = new RoundedGridPanel(30, new Color(172, 166, 166), new Dimension(300, 300));
        GridBagConstraints c = new GridBagConstraints();

        // FOTO
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 5, 0);
        c.anchor = GridBagConstraints.NORTH;
        c.weightx = 1;
        c.weighty = 0;
        profilPanel.add(profilePanel1, c);

        // USERNAME
        c.gridy = 1;
        c.insets = new Insets(0, 0, 50, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        userlabel = new JLabel(currentID, SwingConstants.CENTER);
        userlabel.setFont(new Font("Tahoma", Font.PLAIN, 20));
        userlabel.setForeground(new Color(221, 214, 214));
        profilPanel.add(userlabel, c);

        // CAMBIA USERNAME / PASSWORD
        c.gridy = 2;
        c.insets = new Insets(0, 0, 5, 0);
        namelabel = creaLabelCliccabile("Cambia username o password", new Font("Tahoma", Font.PLAIN, 15),
                new Color(221, 214, 214), new MouseAdapter() {
                    @Override
					public void mouseClicked(MouseEvent e) {
                        apriFinestraCambioCredenziali();
                    }
                });
        profilPanel.add(namelabel, c);

        // CAMBIA FOTO
        c.gridy = 3;
        c.insets = new Insets(5, 0, 5, 0);
        fotolabel = creaLabelCliccabile("Cambia foto profilo", new Font("Tahoma", Font.PLAIN, 15),
                new Color(221, 214, 214), new MouseAdapter() {
                    @Override
					public void mouseClicked(MouseEvent e) {
                        scegliFoto();
                    }
                });
        profilPanel.add(fotolabel, c);

        // ESCI
        c.gridy = 4;
        c.insets = new Insets(5, 0, 20, 0);
        exitlabel = creaLabelCliccabile("Esci", new Font("Tahoma", Font.PLAIN, 15),
                new Color(221, 214, 214), new MouseAdapter() {
                    @Override
					public void mouseClicked(MouseEvent e) {
                        // Pulisce i preferiti al logout
                        favoritesManager.clearFavorites();
                        cleanup();  // ✅ Pulisce risorse
                        new WelcomePageGuest(
                                GTFSStaticFetcher.getStops(),
                                GTFSStaticFetcher.getRoutes()
                        );
                        frame.dispose();
                    }
                });
        profilPanel.add(exitlabel, c);

        profilPanel.setBounds(200, 100, 300, 300);
        profilPanel.setVisible(false);
        jlayeredPane.add(profilPanel, JLayeredPane.POPUP_LAYER);

        // -------- SIDEBAR --------
        if (leftPanel == null) {
            leftPanel = new JPanel(null);  // Crea se non esiste
        }
        leftPanel.setOpaque(true);
        leftPanel.setForeground(new Color(172, 166, 166));
        leftPanel.setBackground(new Color(80, 30, 30));
        leftPanel.setBounds(-sidebarWidth, 0, sidebarWidth, frame.getHeight());

        leftTitle.setBounds(0, 0, sidebarWidth, 50);
        leftTitle.setBackground(new Color(147, 60, 60));
        JLabel titleLabel = new JLabel("Utilities", SwingConstants.CENTER);
        titleLabel.setFont(new Font(null, Font.PLAIN, 25));
        titleLabel.setForeground(Color.black);
        leftTitle.add(titleLabel);
        leftPanel.add(leftTitle);

        JLabel option1 = creaLabelCliccabile("Profilo", new Font(null, Font.PLAIN, 18), new Color(172, 166, 166), new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                profilPanel.setVisible(true);
                op.setVisible(true);
            }
        });
        option1.setBounds(10, 70, 160, 30);
        leftPanel.add(option1);

        JLabel option2 = creaLabelCliccabile("Statistiche", new Font(null, Font.PLAIN, 18), new Color(172, 166, 166), new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                showStatisticsDialog();
            }
        });
        option2.setBounds(10, 110, 160, 30);
        leftPanel.add(option2);

        JLabel option3 = creaLabelCliccabile("Esci", new Font(null, Font.PLAIN, 18), new Color(172, 166, 166), new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                // Pulisce i preferiti al logout
                favoritesManager.clearFavorites();
                cleanup();  // ✅ Pulisce risorse
                new LoginPage();
                frame.dispose();
            }
        });
        option3.setBounds(10, 150, 160, 30);
        leftPanel.add(option3);

        jlayeredPane.add(leftPanel, JLayeredPane.PALETTE_LAYER);

        searchPanel.setBackground(new Color(154, 149, 149));
        searchPanel.setVisible(false);
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));

// PRIMA RIGA: Tipo filtro e campo ricerca
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        firstRow.setOpaque(false);

        filterTypeCombo = new JComboBox<>(filterOptions);
        filterTypeCombo.setPreferredSize(new Dimension(120, 30));
        filterTypeCombo.setBorder(BorderFactory.createEmptyBorder());

        editor.setPreferredSize(new Dimension(200, 30));
        editor.setBorder(BorderFactory.createEmptyBorder());

        firstRow.add(new JLabel("Tipo:"));
        firstRow.add(filterTypeCombo);
        firstRow.add(new JLabel("Cerca:"));
        firstRow.add(editor);

// SECONDA RIGA: Coordinate area geografica
        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        secondRow.setOpaque(false);

// IMPORTANTE: Dichiarare i field come variabili d'istanza (non locali)
// Rimuovere "JTextField" dalle righe seguenti se già dichiarati in cima alla classe
        minLatField = new JTextField(6);
        minLonField = new JTextField(6);
        maxLatField = new JTextField(6);
        maxLonField = new JTextField(6);

        secondRow.add(new JLabel("Area (opz.) - MinLat:"));
        secondRow.add(minLatField);
        secondRow.add(new JLabel("MinLon:"));
        secondRow.add(minLonField);
        secondRow.add(new JLabel("MaxLat:"));
        secondRow.add(maxLatField);
        secondRow.add(new JLabel("MaxLon:"));
        secondRow.add(maxLonField);

// TERZA RIGA - NUOVA: Pulsanti Applica e Reset
        JPanel thirdRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        thirdRow.setOpaque(false);

        JButton applyFilterButton = createStyledButton("Applica Filtro", new Color(80, 30, 30), 140);
        JButton resetFilterButton = createStyledButton("Reset", new Color(80, 30, 30), 100);

// Listener pulsante Applica
        applyFilterButton.addActionListener(e -> {
            String searchText = editor.getText().trim();
            if (!searchText.isEmpty()) {

                applyFilterButton.setEnabled(false); // evita doppio click

                SwingWorker<Void, Void> worker = new SwingWorker<>() {
                    @Override
                    protected Void doInBackground() {
                        applyFilterFromSearch(searchText);
                        return null;
                    }

                    @Override
                    protected void done() {
                        applyFilterButton.setEnabled(true);
                        JOptionPane.showMessageDialog(frame,
                                "Filtro applicato!",
                                "Info",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                };

                worker.execute();
            } else {
                JOptionPane.showMessageDialog(frame,
                        "Inserisci un valore da cercare",
                        "Attenzione",
                        JOptionPane.WARNING_MESSAGE);
            }
        });


        // Listener pulsante Reset
        resetFilterButton.addActionListener(e -> {
            // Pulisce tutti i campi
            editor.setText("");
            minLatField.setText("");
            minLonField.setText("");
            maxLatField.setText("");
            maxLonField.setText("");

            // Rimuove i filtri dalla mappa
            mapFilter.clearFilter();

            JOptionPane.showMessageDialog(frame,
                    "Filtri rimossi",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        thirdRow.add(applyFilterButton);
        thirdRow.add(resetFilterButton);

        searchPanel.add(firstRow);
        searchPanel.add(secondRow);
        searchPanel.add(thirdRow);

        jlayeredPane.add(searchPanel, JLayeredPane.DEFAULT_LAYER);


        // ---------- AUTOCOMPLETE CON MAPFILTER ----------
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        popup.setFocusable(false);
        popup.add(new JScrollPane(suggestionList));
        setupAutocompleteWithFilter();

        // -------- OVERLAY --------
        overlay = creaPanelNull();
        overlay.setOpaque(false);
        overlay.setVisible(false);
        overlay.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                if (sidebarVisible) {
					toggleSidebar();
				}
            }
        });

        hole = new RoundRectangle2D.Float();
        op = new OvelayPanel(hole);
        op.setVisible(false);
        op.setOpaque(false);
        op.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                if (profilPanel.isVisible()) {
                    profilPanel.setVisible(false);
                    op.setVisible(false);
                }
            }
        });
        jlayeredPane.add(op, JLayeredPane.MODAL_LAYER);
        jlayeredPane.add(overlay, JLayeredPane.MODAL_LAYER);

        // ---------- FAVORITES PANEL ----------
        favoritesPanel = new FavoritesPanel();
        favoritesPanel.setBounds(0, 80, 280, frame.getHeight() - 160);
        favoritesPanel.setVisible(false);
        jlayeredPane.add(favoritesPanel, JLayeredPane.PALETTE_LAYER);

        // -------- CLICK PROFILE ICON --------
        profilePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profilePanel.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                profilPanel.setVisible(true);
                op.setVisible(true);
            }
        });

        // -------- DOWN PANEL --------
        downPanel.setBackground(new Color(108, 40, 40));
        JPanel centerIcons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        nowifi = new ImageIcon(
                new ImageIcon(getClass().getResource("/icons/nowifi.png"))
                        .getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)
        );

        wifi = new ImageIcon(
                new ImageIcon(getClass().getResource("/icons/wifi.png"))
                        .getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)
        );
        wifiLabel = new JLabel();
        wifiLabel.setPreferredSize(new Dimension(60, 60));
        wifiLabel.setIcon(RealTimeScheduler.isOnline() ?
            new ImageIcon(wifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)) :
            new ImageIcon(nowifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
        centerIcons.setOpaque(false);
        centerIcons.add(stellaLabel);
        centerIcons.add(casettaLabel);
        centerIcons.add(searchLabel);

        JPanel rightIcons = new JPanel();
        rightIcons.setLayout(new BoxLayout(rightIcons, BoxLayout.Y_AXIS));
        rightIcons.setOpaque(false);
        rightIcons.setPreferredSize(new Dimension(80, 80));
        rightIcons.add(Box.createVerticalGlue());
        wifiLabel = new JLabel(RealTimeScheduler.isOnline() ?
            new ImageIcon(wifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)) :
            new ImageIcon(nowifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
        wifiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightIcons.add(wifiLabel);
        rightIcons.add(Box.createVerticalGlue());

// Add panels
        downPanel.add(centerIcons, BorderLayout.CENTER);
        downPanel.add(rightIcons, BorderLayout.EAST);
        jlayeredPane.add(downPanel, JLayeredPane.DEFAULT_LAYER);
        // -------- ICON LISTENER --------
        casettaLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        casettaLabel.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                searchPanel.setVisible(false);
                favoritesPanel.setVisible(false);
                mapFilter.clearFilter();
            }
        });

        searchLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchLabel.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                searchPanel.setVisible(!searchPanel.isVisible());
                editor.requestFocus();
            }
        });

        stellaLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        stellaLabel.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                favoritesPanel.setVisible(!favoritesPanel.isVisible());
            }
        });

        // -------- RESIZE --------
        jlayeredPane.addComponentListener(new ComponentAdapter() {
            @Override
			public void componentResized(ComponentEvent e) {
                int w = jlayeredPane.getWidth(), h = jlayeredPane.getHeight();
                upPanel.setBounds(0, 0, w, 80);
                profiloBox.setBounds(0, 0, w, 80);
                searchPanel.setBounds(0, 80, w, 120);
                downPanel.setBounds(0, h - 80, w, 80);
                profilPanel.setBounds((w - 300) / 2, (h - 300) / 2, 300, 300);
                realTimeMap.setBounds(0, 80, w, h - 160);
                editor.setPreferredSize(new Dimension(250, 30));
                leftPanel.setBounds(leftPanel.getX(), 0, sidebarWidth, h);
                leftTitle.setBounds(0, 0, sidebarWidth, 50);
                favoritesPanel.setBounds(0, 80, 280, h - 160);

                hole = new RoundRectangle2D.Float(profilPanel.getX(), profilPanel.getY(),
                        profilPanel.getWidth(), profilPanel.getHeight(), 30, 30);
                op.setHole(hole);
                op.setBounds(0, 0, w, h);
                overlay.setBounds(sidebarWidth, 0, w - sidebarWidth, h);

                frame.revalidate();
                frame.repaint();
            }
        });

        //Aggiorna l'icona WiFi automaticamente ogni 5 secondi
        Timer wifiUpdateTimer = new Timer(5000, e -> {
            if (RealTimeScheduler.isOnline()) {
                wifiLabel.setIcon(new ImageIcon(wifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
            } else {
                wifiLabel.setIcon(new ImageIcon(nowifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
            }
        });
        wifiUpdateTimer.start();

        // Imposta l'icona iniziale
        if (RealTimeScheduler.isOnline()) {
            wifiLabel.setIcon(new ImageIcon(wifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
        } else {
            wifiLabel.setIcon(new ImageIcon(nowifi.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
        }


        // -------- SIDEBAR CLICK --------
        wlabel.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                if (sidebarVisible) {
					return;
				}
                overlay.setVisible(true);
                toggleSidebar();
            }
        });

        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cleanup();
            }
        });
        // -------- MAPPA E LISTENER AGGIORNAMENTI --------


        realTimeMap.setOpaque(true);
        jlayeredPane.add(realTimeMap, JLayeredPane.FRAME_CONTENT_LAYER);

        SwingWorker<Void, Void> mapInitWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    System.out.println("Inizializzazione mappa in background...");
                    Thread.sleep(500); // Piccolo delay per stabilizzare l'UI
                    return null;
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void done() {

                JXMapViewer map = realTimeMap.getMap();
                isMapInitialized = true;



            }
        };


        mapInitWorker.execute();
    }

    // ---------------- HELPERS ----------------
    private void apriFinestraCambioCredenziali() {
        boolean valido = false;

        while (!valido) {
            JTextField nuovoUser = new JTextField(currentID);
            JPasswordField nuovaPsw = new JPasswordField();

            Object[] message = {
                    "Nuovo username:", nuovoUser,
                    "Nuova password:", nuovaPsw
            };

            int option = JOptionPane.showConfirmDialog(
                    frame, message, "Cambia credenziali",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                break; // annullato
            }

            String u = nuovoUser.getText().trim();
            String p = String.valueOf(nuovaPsw.getPassword());

            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Campi vuoti");
                continue;
            }

            if (u.length() < 5) {
                JOptionPane.showMessageDialog(frame, "Username minimo 5 caratteri");
                continue;
            }

            // PROBLEMA 3 - FIX: Usa il database per aggiornare le credenziali
            int result = Auth.updateUsr(currentUser.getId(), u, p);

            if (result == 0) {
                // Aggiornamento riuscito nel database
                JOptionPane.showMessageDialog(frame,
                        "Credenziali aggiornate con successo!",
                        "Successo",
                        JOptionPane.INFORMATION_MESSAGE);
                // Aggiorna le variabili locali
                currentID = u;
                currentPassword = p; // opzionale, puoi anche toglierla in futuro
                userlabel.setText(currentID);

                // User è immutabile → ricreo con stesso ID
                currentUser = new User(currentUser.getId(), u);
                favoritesManager.setCurrentUser(currentUser);
                favoritesManager.setCurrentUser(currentUser);

                try {
                    tuttefermate = GTFSStaticFetcher.getStops();
                    tuttelinee = GTFSStaticFetcher.getRoutes();
                    System.out.println("Liste ricaricate: " + tuttefermate.size() + " fermate, " + tuttelinee.size() + " linee");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame,
                            "Attenzione: errore nel ricaricare i dati. La ricerca potrebbe non funzionare correttamente.",
                            "Warning",
                            JOptionPane.WARNING_MESSAGE);
                }

                valido = true;
            } else if (result == -2) {
                JOptionPane.showMessageDialog(frame,
                        "Username già utilizzato da un altro utente",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            } else if (result == -3) {
                JOptionPane.showMessageDialog(frame,
                        "Credenziali attuali non corrette",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            } else {
                JOptionPane.showMessageDialog(frame,
                        "Errore durante l'aggiornamento. Riprova.",
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }
        }
    }

    private void scegliFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleziona foto profilo");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Immagini", "jpg", "jpeg", "png"));
        int result = chooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            String imagePath = file.getAbsolutePath();

            // ✅ FIX: Salva nel database PRIMA di aggiornare UI
            if (currentUser != null) {
                boolean saved = it.sapienza.damose.database.profile.ProfileImageManager.saveProfileImage(currentUser, imagePath);
                if (!saved) {
                    JOptionPane.showMessageDialog(frame,
                            "Errore nel salvataggio della foto profilo",
                            "Errore",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                System.out.println("✅ Foto profilo salvata nel database: " + imagePath);
            }

            // Aggiorna UI
            ImageIcon icon = new ImageIcon(imagePath);
            Image scaled = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            currentProfileImage = scaled;
            profilePanel.setImage(currentProfileImage);
            profilePanel1.setImage(currentProfileImage);
        }
    }


    private JPanel creaPanelFlow(int align, int hgap, int vgap, boolean opaque, Dimension dim) {
        JPanel panel = new JPanel(new FlowLayout(align, hgap, vgap));
        panel.setOpaque(opaque);
        if (dim != null) {
			panel.setPreferredSize(dim);
		}
        return panel;
    }

    private JPanel creaPanelBorder(boolean opaque, Dimension dim) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(opaque);
        if (dim != null) {
			panel.setPreferredSize(dim);
		}
        return panel;
    }

    private JPanel creaPanelNull() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);
        return panel;
    }

    private JLabel creaLabelCliccabile(String text, Font font, Color fg, MouseAdapter listener) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(fg);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(listener);
        label.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseEntered(MouseEvent e) {
                label.setForeground(new Color(108, 40, 40));
            }

            @Override
			public void mouseExited(MouseEvent e) {
                label.setForeground(fg);
            }
        });
        return label;
    }

    private void setupAutocompleteWithFilter() {
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    String s = suggestionList.getSelectedValue();
                    if (s != null) {
                        editor.setText(s);
                        popup.setVisible(false);
                        applyFilterFromSearch(s);
                    }
                }
            }
        });

        editor.addKeyListener(new KeyAdapter() {
            @Override
			public void keyPressed(KeyEvent e) {
                if (popup.isVisible()) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        int index = suggestionList.getSelectedIndex();
                        if (index < suggestionList.getModel().getSize() - 1) {
                            suggestionList.setSelectedIndex(index + 1);
                            suggestionList.ensureIndexIsVisible(index + 1);
                        }
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                        int index = suggestionList.getSelectedIndex();
                        if (index > 0) {
                            suggestionList.setSelectedIndex(index - 1);
                            suggestionList.ensureIndexIsVisible(index - 1);
                        }
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        String s = suggestionList.getSelectedValue();
                        if (s != null) {
                            editor.setText(s);
                            applyFilterFromSearch(s);
                        }
                        popup.setVisible(false);
                        e.consume();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    String text = editor.getText().trim();
                    if (!text.isEmpty()) {
                        applyFilterFromSearch(text);
                    }
                    e.consume();
                }
            }
        });

        editor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
                aggiorna();
            }

            @Override
			public void removeUpdate(javax.swing.event.DocumentEvent e) {
                aggiorna();
            }

            @Override
			public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }

            private void aggiorna() {
                SwingUtilities.invokeLater(() -> {
                    String testo = editor.getText().toLowerCase();
                    if (testo.isEmpty()) {
                        popup.setVisible(false);
                        return;
                    }

                    List<String> filtered = getFilteredSuggestions(testo);

                    if (filtered.isEmpty()) {
                        popup.setVisible(false);
                        return;
                    }

                    suggestionList.setListData(filtered.toArray(new String[0]));
                    suggestionList.setSelectedIndex(0);
                    popup.show(editor, 0, editor.getHeight());
                    popup.setPopupSize(editor.getWidth(), Math.min(150, filtered.size() * 20));
                });
            }
        });
    }

    private List<String> getFilteredSuggestions(String text) {
        String selectedFilter = (String) filterTypeCombo.getSelectedItem();

        if ("Nome Fermata".equals(selectedFilter)) {
            if (tuttefermate == null || tuttefermate.isEmpty()) {
				return List.of();
			}
            return tuttefermate.stream()
                    .map(Stop::getStopName)
                    .filter(v -> v.toLowerCase().contains(text))
                    .distinct()
                    .collect(Collectors.toList());
        } else if ("ID Fermata".equals(selectedFilter)) {
            if (tuttefermate == null || tuttefermate.isEmpty()) {
				return List.of();
			}
            return tuttefermate.stream()
                    .map(Stop::getStopId)
                    .filter(v -> v.toLowerCase().contains(text))
                    .distinct()
                    .collect(Collectors.toList());
        } else if ("Nome Linea".equals(selectedFilter)) {
            if (tuttelinee == null || tuttelinee.isEmpty()) {
				return List.of();
			}
            return tuttelinee.stream()
                    .map(Route::getLongName)
                    .filter(v -> v != null && v.toLowerCase().contains(text))
                    .distinct()
                    .collect(Collectors.toList());
        } else if ("ID Linea".equals(selectedFilter)) {
            if (tuttelinee == null || tuttelinee.isEmpty()) {
				return List.of();
			}
            return tuttelinee.stream()
                    .map(Route::getRouteId)
                    .filter(v -> v.toLowerCase().contains(text))
                    .distinct()
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    private void applyFilterFromSearch(String searchValue) {
        if (searchValue == null || searchValue.trim().isEmpty()) {
			return;
		}

        String selectedFilter = (String) filterTypeCombo.getSelectedItem();
        FilterType filterType;

        switch (selectedFilter) {
            case "Nome Fermata":
                filterType = FilterType.STOP_NAME;
                break;
            case "ID Fermata":
                filterType = FilterType.STOP_ID;
                break;
            case "Nome Linea":
                filterType = FilterType.ROUTE_NAME;
                break;
            case "ID Linea":
                filterType = FilterType.ROUTE_ID;
                break;
            default:
                filterType = FilterType.NOTHING;
        }

        // Controlla se ci sono coordinate geografiche
        Double minLat = parseDouble(minLatField.getText());
        Double minLon = parseDouble(minLonField.getText());
        Double maxLat = parseDouble(maxLatField.getText());
        Double maxLon = parseDouble(maxLonField.getText());

        // Applica il filtro usando MapFilter
        if (minLat != null && minLon != null && maxLat != null && maxLon != null) {
            mapFilter.applyArea(filterType, searchValue.trim(), minLat, minLon, maxLat, maxLon);
        } else {
            mapFilter.applyFilter(filterType, searchValue.trim());
        }
    }

    private Double parseDouble(String text) {
        if (text == null || text.trim().isEmpty()) {
			return null;
		}
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void toggleSidebar() {
        int startX = sidebarVisible ? 0 : -sidebarWidth;
        int endX = sidebarVisible ? -sidebarWidth : 0;
        int step = sidebarVisible ? -5 : 5;
        leftPanel.setLocation(startX, 0);
        overlay.setBounds(sidebarWidth, 0, jlayeredPane.getWidth() - Math.max(leftPanel.getX() + sidebarWidth, 0), jlayeredPane.getHeight());
        overlay.setVisible(true);

        Timer timer = new Timer(10, null);
        timer.addActionListener(ev -> {
            int x = leftPanel.getX() + step;
            if ((step > 0 && x >= endX) || (step < 0 && x <= endX)) {
                leftPanel.setLocation(endX, 0);
                sidebarVisible = !sidebarVisible;
                overlay.setVisible(sidebarVisible);
                ((Timer) ev.getSource()).stop();
            } else {
                leftPanel.setLocation(x, 0);
            }
        });
        timer.start();
    }

    private void cleanup() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }

    public static void main(String[] args) {
        GTFSStaticFetcher.init();
        RealTimeScheduler r = new RealTimeScheduler();
        r.start();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        List<Stop> tuttefermate = GTFSStaticFetcher.getStops();
        List<Route> linee = GTFSStaticFetcher.getRoutes();

        // Crea un utente di test
        User testUser = new User(0, "TestUser");

        // MODIFICA: passa User, password, liste
        new WelcomePage(testUser, "testpass", tuttefermate, linee);
    }
    // ---------- PANEL TIPI ----------
    class RoundedGridPanel extends RoundedPanel {
        public RoundedGridPanel(int radius, Color bg, Dimension dim) {
            super(radius);
            setLayout(new GridBagLayout());
            setBackground(bg);
            if (dim != null) {
				setPreferredSize(dim);
			}
        }
    }

    /**
     * Crea un bottone stilizzato con bordi arrotondati ed effetto hover
     */
    private JButton createStyledButton(String text, Color bgColor, int width) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Sfondo con bordi arrotondati
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Testo
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };

        button.setPreferredSize(new Dimension(width, 35));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    /**
     * Mostra il dialog con le statistiche del servizio
     */
    private void showStatisticsDialog() {
        JDialog statsDialog = new JDialog(frame, "Statistiche del Servizio", false);
        statsDialog.setSize(900, 650);
        statsDialog.setLocationRelativeTo(frame);
        statsDialog.setResizable(true); // Permette di ridimensionare la finestra

        // Pannello principale
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));

        // Header con solo il titolo (senza bottone chiudi)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(80, 30, 30));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel headerTitle = new JLabel("📊 Dashboard Statistiche");
        headerTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        headerTitle.setForeground(Color.WHITE);

        headerPanel.add(headerTitle, BorderLayout.WEST);

        // Pannello statistiche
        Statisticspanel statsPanel = new Statisticspanel();

        // Footer con info
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel footerLabel = new JLabel("Dati aggiornati in tempo reale dal servizio ATAC");
        footerLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        footerLabel.setForeground(Color.GRAY);

        footerPanel.add(footerLabel);

        // Assembla dialog
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        statsDialog.setContentPane(mainPanel);
        statsDialog.setVisible(true);
    }
}
