package com.example;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    private int birdY = 250;
    private int birdVelocity = 0;
    private ArrayList<Rectangle> pipes;
    private int score = 0;
    private boolean gameOver = false;
    private boolean started = false;
    private Timer timer;
    private Random rand;

    public FlappyBird() {
        pipes = new ArrayList<>();
        rand = new Random();
        timer = new Timer(20, this);
        timer.start();
        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.cyan);
        g.fillRect(0, 0, 800, 600);

        if (!started) {
            g.setColor(Color.black);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("Press SPACE to Start", 250, 300);
            return;
        }

        // Draw bird
        g.setColor(Color.yellow);
        g.fillRect(100, birdY, 20, 20);

        // Draw pipes
        g.setColor(Color.green);
        for (Rectangle pipe : pipes) {
            g.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
        }

        // Draw score
        g.setColor(Color.black);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 20);

        if (gameOver) {
            g.setColor(Color.red);
            g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString("Game Over", 250, 300);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press SPACE to Restart", 280, 350);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (!started || gameOver) return;

        birdVelocity += 1; // gravity
        birdY += birdVelocity;

        // Move pipes
        for (int i = 0; i < pipes.size(); i++) {
            Rectangle pipe = pipes.get(i);
            pipe.x -= 5;

            if (pipe.x + pipe.width < 0) {
                pipes.remove(i);
                i--;
                score++;
            }
        }

        // Add new pipes
        if (pipes.isEmpty() || pipes.get(pipes.size() - 1).x < 600) {
            int pipeHeight = rand.nextInt(300) + 100;
            pipes.add(new Rectangle(800, 0, 50, pipeHeight));
            pipes.add(new Rectangle(800, pipeHeight + 150, 50, 600 - pipeHeight - 150));
        }

        // Check collisions
        Rectangle birdRect = new Rectangle(100, birdY, 20, 20);
        for (Rectangle pipe : pipes) {
            if (birdRect.intersects(pipe)) {
                gameOver = true;
            }
        }

        if (birdY > 600 || birdY < 0) {
            gameOver = true;
        }

        repaint();
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!started) {
                started = true;
            } else if (gameOver) {
                // Restart
                birdY = 250;
                birdVelocity = 0;
                pipes.clear();
                score = 0;
                gameOver = false;
            } else {
                birdVelocity = -10; // flap
            }
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird Clone");
        FlappyBird game = new FlappyBird();
        frame.add(game);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}