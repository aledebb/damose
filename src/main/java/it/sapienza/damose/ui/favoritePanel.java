package it.sapienza.damose.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

public class favoritePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private DefaultListModel<String> listModel;
    private JList<String> favoritesList;

    public favoritePanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(250, 0));
        setBackground(new Color(245, 245, 245));

        // Titolo
        JLabel title = new JLabel("⭐ Fermate preferite");
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        add(title, BorderLayout.NORTH);

        // Lista
        listModel = new DefaultListModel<>();
        favoritesList = new JList<>(listModel);
        favoritesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(favoritesList);
        add(scrollPane, BorderLayout.CENTER);
    }

    /** Aggiorna il contenuto del pannello */
    public void refresh(List<String> favorites) {
        listModel.clear();
        for (String f : favorites) {
            listModel.addElement(f);
        }
    }
}
