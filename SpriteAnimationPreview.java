import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class SpriteAnimationPreview extends JFrame {
private AnimationPanel animationPanel;
private JButton playButton;
private JButton nextFrameButton;
private JLabel frameLabel;
private JSlider speedSlider;
private JCheckBox gridCheckBox;
private JSpinner gridSizeSpinner;

```
private Timer animationTimer;
private int currentFrame = 0;
private int totalFrames = 8;
private boolean isPlaying = false;

private String currentAnimation = "idle";
private String currentDirection = "south";

public SpriteAnimationPreview() {
    setTitle("Sprite Animation Preview");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout(10, 10));
    
    // Set native look and feel
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    // Create animation panel
    animationPanel = new AnimationPanel();
    animationPanel.setPreferredSize(new Dimension(600, 400));
    animationPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
    add(animationPanel, BorderLayout.CENTER);
    
    // Create control panel
    JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
    controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    // Animation controls
    JPanel animationControls = createAnimationControlPanel();
    controlPanel.add(animationControls, BorderLayout.NORTH);
    
    // Direction controls
    JPanel directionPanel = createDirectionPanel();
    controlPanel.add(directionPanel, BorderLayout.CENTER);
    
    // Playback controls
    JPanel playbackPanel = createPlaybackPanel();
    controlPanel.add(playbackPanel, BorderLayout.SOUTH);
    
    add(controlPanel, BorderLayout.EAST);
    
    // Initialize animation timer
    animationTimer = new Timer(100, e -> nextFrame());
    
    pack();
    setLocationRelativeTo(null);
}

private JPanel createAnimationControlPanel() {
    JPanel panel = new JPanel(new GridLayout(6, 1, 5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Animation Type"));
    
    String[] animations = {"Walking", "Running", "Attacking", "Idle", "Taunting", "Death"};
    ButtonGroup group = new ButtonGroup();
    
    for (String anim : animations) {
        JRadioButton rb = new JRadioButton(anim);
        rb.setActionCommand(anim.toLowerCase());
        rb.addActionListener(e -> {
            currentAnimation = e.getActionCommand();
            resetAnimation();
        });
        if (anim.equals("Idle")) rb.setSelected(true);
        group.add(rb);
        panel.add(rb);
    }
    
    return panel;
}

private JPanel createDirectionPanel() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Direction (8-Way)"));
    
    JPanel gridPanel = new JPanel(new GridLayout(3, 3, 5, 5));
    String[][] directions = {
        {"NW", "North", "NE"},
        {"West", "", "East"},
        {"SW", "South", "SE"}
    };
    
    String[][] directionCodes = {
        {"northwest", "north", "northeast"},
        {"west", "", "east"},
        {"southwest", "south", "southeast"}
    };
    
    ButtonGroup group = new ButtonGroup();
    
    for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
            if (directions[i][j].isEmpty()) {
                gridPanel.add(new JLabel());
            } else {
                JRadioButton rb = new JRadioButton(directions[i][j]);
                rb.setActionCommand(directionCodes[i][j]);
                rb.addActionListener(e -> {
                    currentDirection = e.getActionCommand();
                    resetAnimation();
                });
                if (directions[i][j].equals("South")) rb.setSelected(true);
                group.add(rb);
                gridPanel.add(rb);
            }
        }
    }
    
    panel.add(gridPanel, BorderLayout.CENTER);
    return panel;
}

private JPanel createPlaybackPanel() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Playback Controls"));
    
    // Play controls
    JPanel buttonPanel = new JPanel(new FlowLayout());
    playButton = new JButton("Play");
    playButton.addActionListener(e -> togglePlayback());
    
    nextFrameButton = new JButton("Next Frame");
    nextFrameButton.addActionListener(e -> nextFrame());
    
    buttonPanel.add(playButton);
    buttonPanel.add(nextFrameButton);
    
    // Frame indicator
    frameLabel = new JLabel("Frame: 1 / " + totalFrames);
    frameLabel.setHorizontalAlignment(SwingConstants.CENTER);
    
    // Speed control
    JPanel speedPanel = new JPanel(new BorderLayout(5, 5));
    speedPanel.add(new JLabel("Speed:"), BorderLayout.WEST);
    speedSlider = new JSlider(1, 10, 5);
    speedSlider.setMajorTickSpacing(3);
    speedSlider.setMinorTickSpacing(1);
    speedSlider.setPaintTicks(true);
    speedSlider.setPaintLabels(true);
    speedSlider.addChangeListener(e -> updateAnimationSpeed());
    speedPanel.add(speedSlider, BorderLayout.CENTER);
    
    // Grid controls
    JPanel gridPanel = new JPanel(new FlowLayout());
    gridCheckBox = new JCheckBox("Show Grid");
    gridCheckBox.addActionListener(e -> {
        animationPanel.setShowGrid(gridCheckBox.isSelected());
        animationPanel.repaint();
    });
    
    gridSizeSpinner = new JSpinner(new SpinnerNumberModel(32, 8, 128, 8));
    gridSizeSpinner.addChangeListener(e -> {
        animationPanel.setGridSize((Integer) gridSizeSpinner.getValue());
        animationPanel.repaint();
    });
    
    gridPanel.add(gridCheckBox);
    gridPanel.add(new JLabel("Grid Size:"));
    gridPanel.add(gridSizeSpinner);
    
    // Assemble
    JPanel topPanel = new JPanel(new BorderLayout());
    topPanel.add(buttonPanel, BorderLayout.NORTH);
    topPanel.add(frameLabel, BorderLayout.CENTER);
    
    panel.add(topPanel, BorderLayout.NORTH);
    panel.add(speedPanel, BorderLayout.CENTER);
    panel.add(gridPanel, BorderLayout.SOUTH);
    
    return panel;
}

private void togglePlayback() {
    isPlaying = !isPlaying;
    if (isPlaying) {
        playButton.setText("Pause");
        nextFrameButton.setEnabled(false);
        animationTimer.start();
    } else {
        playButton.setText("Play");
        nextFrameButton.setEnabled(true);
        animationTimer.stop();
    }
}

private void nextFrame() {
    currentFrame = (currentFrame + 1) % totalFrames;
    frameLabel.setText("Frame: " + (currentFrame + 1) + " / " + totalFrames);
    animationPanel.setCurrentFrame(currentFrame);
    animationPanel.repaint();
}

private void resetAnimation() {
    currentFrame = 0;
    frameLabel.setText("Frame: 1 / " + totalFrames);
    animationPanel.setCurrentFrame(currentFrame);
    animationPanel.setAnimation(currentAnimation, currentDirection);
    animationPanel.repaint();
}

private void updateAnimationSpeed() {
    int speed = speedSlider.getValue();
    int delay = 200 - (speed * 15); // 185ms to 50ms
    animationTimer.setDelay(delay);
}

class AnimationPanel extends JPanel {
    private int currentFrame = 0;
    private boolean showGrid = false;
    private int gridSize = 32;
    private String animation = "idle";
    private String direction = "south";
    
    public void setCurrentFrame(int frame) {
        this.currentFrame = frame;
    }
    
    public void setShowGrid(boolean show) {
        this.showGrid = show;
    }
    
    public void setGridSize(int size) {
        this.gridSize = size;
    }
    
    public void setAnimation(String animation, String direction) {
        this.animation = animation;
        this.direction = direction;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        g2d.setColor(new Color(240, 240, 240));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw grid if enabled
        if (showGrid) {
            g2d.setColor(new Color(200, 200, 200));
            for (int x = 0; x < getWidth(); x += gridSize) {
                g2d.drawLine(x, 0, x, getHeight());
            }
            for (int y = 0; y < getHeight(); y += gridSize) {
                g2d.drawLine(0, y, getWidth(), y);
            }
        }
        
        // Draw sprite placeholder (center of panel)
        int spriteSize = 64;
        int x = (getWidth() - spriteSize) / 2;
        int y = (getHeight() - spriteSize) / 2;
        
        // Draw sprite based on animation and direction
        drawSprite(g2d, x, y, spriteSize);
        
        // Draw animation info
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String info = animation.toUpperCase() + " - " + direction.toUpperCase();
        g2d.drawString(info, 10, 20);
    }
    
    private void drawSprite(Graphics2D g2d, int x, int y, int size) {
        // Create a simple animated sprite representation
        Color baseColor = getAnimationColor();
        
        // Animate by changing position/rotation slightly based on frame
        double angleOffset = (currentFrame / (double) totalFrames) * Math.PI * 2;
        int wobble = (int) (Math.sin(angleOffset) * 5);
        
        // Body
        g2d.setColor(baseColor);
        g2d.fillOval(x + wobble, y, size, size);
        
        // Head indicator (direction)
        g2d.setColor(baseColor.darker());
        int headSize = size / 3;
        int headX = x + size / 2 - headSize / 2;
        int headY = y - headSize / 2;
        
        // Adjust head position based on direction
        headX += getDirectionOffsetX() * 10;
        headY += getDirectionOffsetY() * 10;
        
        g2d.fillOval(headX + wobble, headY, headSize, headSize);
        
        // Frame indicator dots
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < totalFrames; i++) {
            int dotSize = (i == currentFrame) ? 6 : 3;
            int dotX = x + (size / totalFrames) * i + size / (totalFrames * 2);
            int dotY = y + size / 2;
            g2d.fillOval(dotX - dotSize / 2, dotY - dotSize / 2, dotSize, dotSize);
        }
    }
    
    private Color getAnimationColor() {
        switch (animation) {
            case "walking": return new Color(100, 150, 255);
            case "running": return new Color(255, 150, 100);
            case "attacking": return new Color(255, 100, 100);
            case "idle": return new Color(150, 255, 150);
            case "taunting": return new Color(255, 255, 100);
            case "death": return new Color(128, 128, 128);
            default: return Color.BLUE;
        }
    }
    
    private int getDirectionOffsetX() {
        switch (direction) {
            case "east":
            case "northeast":
            case "southeast":
                return 1;
            case "west":
            case "northwest":
            case "southwest":
                return -1;
            default:
                return 0;
        }
    }
    
    private int getDirectionOffsetY() {
        switch (direction) {
            case "north":
            case "northeast":
            case "northwest":
                return -1;
            case "south":
            case "southeast":
            case "southwest":
                return 1;
            default:
                return 0;
        }
    }
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        SpriteAnimationPreview frame = new SpriteAnimationPreview();
        frame.setVisible(true);
    });
}
```

}
