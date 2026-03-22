package GUI;

import GameLogic.CaptureGoGame;
import GameLogic.Intersection;
import GameLogic.Stone;
import Players.HumanPlayer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CaptureGoGUI {
    private static final int BOARD_SIZE = 7;
    private CaptureGoGame game;
    private JLabel statusLabel;
    private JTextField inputField;
    private JButton submitButton;
    private JPanel boardPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CaptureGoGUI::new);
    }

    public CaptureGoGUI() {
        game = new CaptureGoGame();
        game.setPlayer1(new HumanPlayer("Black", Stone.BLACK));
        game.setPlayer2(new HumanPlayer("White", Stone.WHITE));

        JFrame frame = new JFrame("Capture Go");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        boardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
                drawStones(g);
            }
        };
        boardPanel.setPreferredSize(new Dimension(500, 500));
        boardPanel.setBackground(Color.WHITE);

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputField = new JTextField(5);
        submitButton = new JButton("Submit Move");
        inputPanel.add(new JLabel("Enter Move (0-48):"));
        inputPanel.add(inputField);
        inputPanel.add(submitButton);

        statusLabel = new JLabel(game.getTurn().getName() + "'s turn");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 20));

        frame.add(boardPanel, BorderLayout.CENTER);
        frame.add(inputPanel, BorderLayout.SOUTH);
        frame.add(statusLabel, BorderLayout.NORTH);

        submitButton.addActionListener(new MoveListener());

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private class MoveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int move = Integer.parseInt(inputField.getText().trim());
                Intersection intersection = new Intersection(game.getTurn().getMark(), move);

                if (game.isValidMove(intersection)) {
                    game.doMove(intersection);
                    boardPanel.repaint();

                    if (game.isGameover()) {
                        statusLabel.setText("Game Over! Winner: " + game.getWinner().getName());
                        submitButton.setEnabled(false);
                    } else {
                        statusLabel.setText(game.getTurn().getName() + "'s turn");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid move! Try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            inputField.setText("");
        }
    }

    private void drawGrid(Graphics g) {
        g.setColor(Color.BLACK);

        for (int i = 0; i < BOARD_SIZE; i++) {
            g.drawLine(50 + i * 60, 50, 50 + i * 60, 50 + (BOARD_SIZE - 1) * 60);
        }

        for (int i = 0; i < BOARD_SIZE; i++) {
            g.drawLine(50, 50 + i * 60, 50 + (BOARD_SIZE - 1) * 60, 50 + i * 60);
        }

        int index = 0;
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                int x = 50 + j * 60;
                int y = 50 + i * 60;
                g.drawString(String.valueOf(index), x - 5, y - 5);
                index++;
            }
        }
    }

    private void drawStones(Graphics g) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Stone stone = game.getBoard().getFields()[i][j].getMark();
                if (stone != Stone.EMPTY) {
                    int x = 50 + j * 60;
                    int y = 50 + i * 60;

                    if (stone == Stone.BLACK) {
                        g.setColor(Color.BLACK);
                        g.fillOval(x - 20, y - 20, 40, 40);
                    } else if (stone == Stone.WHITE) {
                        g.setColor(Color.WHITE);
                        g.fillOval(x - 20, y - 20, 40, 40);
                        g.setColor(Color.BLACK);
                        g.drawOval(x - 20, y - 20, 40, 40);
                    }
                }
            }
        }
    }
}
