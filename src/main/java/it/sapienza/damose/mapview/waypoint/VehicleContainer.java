package it.sapienza.damose.mapview.waypoint;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;

import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.model.realtime.VehicleInfo;

public class VehicleContainer extends DefaultWaypoint implements ButtonContainer {
	private JButton btn;
	private VehicleInfo vehicleInfo;

	public VehicleContainer(VehicleInfo vehicleInfo, GeoPosition coord) {
		super(coord);
		this.vehicleInfo = vehicleInfo;
		initButton();
	}

	@Override
	public JButton getBtn() { return btn; }

	public void setBtn(JButton btn) { this.btn = btn; }

	@Override
	public void initButton() {
		String path;

		switch (vehicleInfo.getType()) {
			case 3:
				path = "/icons/bus.png";
				break;
			case 0:
				path = "/icons/tram.png";
				break;
			case 1:
				path = "/icons/train.png";
				break;
			case 2:
				path = "/icons/train.png";
				break;
			default:
				path = "/icons/bus.png";
		}

		btn = new ClickableVehicle(path);
		btn.addActionListener(e -> showModernPopup());
	}

	private void showModernPopup() {
		JPopupMenu menu = new JPopupMenu();
		menu.setLayout(new BorderLayout());
		menu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(108, 40, 40), 2),
				BorderFactory.createEmptyBorder(5, 5, 5, 5)
		));

		// ========== HEADER ==========
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(245, 240, 235));
		headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

		// Icona veicolo
		String vehicleEmoji = getVehicleEmoji(vehicleInfo.getType());

		JLabel titleLabel = new JLabel(vehicleEmoji + " Linea " + vehicleInfo.getRouteId());
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
		titleLabel.setForeground(new Color(60, 20, 20));

		JLabel typeLabel = new JLabel(getVehicleTypeName(vehicleInfo.getType()));
		typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
		typeLabel.setForeground(Color.GRAY);

		JPanel textPanel = new JPanel();
		textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
		textPanel.setOpaque(false);
		textPanel.add(titleLabel);
		textPanel.add(Box.createVerticalStrut(3));
		textPanel.add(typeLabel);

		headerPanel.add(textPanel, BorderLayout.CENTER);

		// ========== SEPARATORE ==========
		JSeparator separator = new JSeparator();
		separator.setForeground(new Color(200, 200, 200));

		// ========== CONTENT ==========
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

		// Direzione
		JPanel directionPanel = createInfoRow("🎯 Direzione:", vehicleInfo.getHeadSign(), 0);
		contentPanel.add(directionPanel);
		contentPanel.add(Box.createVerticalStrut(6));

		// Fermata corrente
		String stopInfo = vehicleInfo.getStopId() != null ? vehicleInfo.getStopId() : "In transito";
		JPanel stopPanel = createInfoRow("📍 Fermata:", stopInfo, 1);
		contentPanel.add(stopPanel);
		contentPanel.add(Box.createVerticalStrut(6));

		// Stato posti
		String occupancyEmoji = getOccupancyEmoji(vehicleInfo.getStatus().getValue());
		String occupancyText = vehicleInfo.getStatus().getValue();
		JPanel occupancyPanel = createInfoRow(occupancyEmoji + " Posti:", occupancyText, 2);
		contentPanel.add(occupancyPanel);

		// ========== ASSEMBLA ==========
		JPanel mainPanel = new JPanel(new BorderLayout());
		mainPanel.setOpaque(false);
		mainPanel.add(headerPanel, BorderLayout.NORTH);

		JPanel centerPanel = new JPanel(new BorderLayout());
		centerPanel.setOpaque(false);
		centerPanel.add(separator, BorderLayout.NORTH);
		centerPanel.add(contentPanel, BorderLayout.CENTER);
		mainPanel.add(centerPanel, BorderLayout.CENTER);

		menu.add(mainPanel);
		menu.show(btn, btn.getWidth() / 2, btn.getHeight() / 2);
	}

	private JPanel createInfoRow(String label, String value, int index) {
		JPanel panel = new JPanel(new BorderLayout(10, 0));
		panel.setBackground(index % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));

		JLabel labelComponent = new JLabel(label);
		labelComponent.setFont(new Font("SansSerif", Font.BOLD, 12));
		labelComponent.setForeground(new Color(80, 30, 30));

		JLabel valueComponent = new JLabel(value);
		valueComponent.setFont(new Font("SansSerif", Font.PLAIN, 12));
		valueComponent.setForeground(Color.DARK_GRAY);

		panel.add(labelComponent, BorderLayout.WEST);
		panel.add(valueComponent, BorderLayout.EAST);

		return panel;
	}

	private String getVehicleEmoji(int type) {
		switch (type) {
			case 0: return "🚃"; // Tram
			case 1: return "🚆"; // Metro
			case 2: return "🚂"; // Treno
			case 3: return "🚌"; // Bus
			default: return "🚍";
		}
	}

	private String getVehicleTypeName(int type) {
		switch (type) {
			case 0: return "Tram";
			case 1: return "Metropolitana";
			case 2: return "Treno";
			case 3: return "Autobus";
			default: return "Veicolo";
		}
	}

	private String getOccupancyEmoji(String occupancy) {
		if (occupancy == null) {
			return "❓";
		}

		switch (occupancy.toLowerCase()) {
			case "empty":
			case "vuoto":
				return "🟢"; // Verde - vuoto
			case "many_seats_available":
			case "molti_posti":
				return "🟢"; // Verde - molti posti
			case "few_seats_available":
			case "pochi_posti":
				return "🟡"; // Giallo - pochi posti
			case "standing_room_only":
			case "solo_in_piedi":
				return "🟠"; // Arancione - solo in piedi
			case "crushed_standing_room_only":
			case "molto_affollato":
				return "🔴"; // Rosso - molto affollato
			case "full":
			case "pieno":
				return "🔴"; // Rosso - pieno
			default:
				return "❓"; // Sconosciuto
		}
	}
}