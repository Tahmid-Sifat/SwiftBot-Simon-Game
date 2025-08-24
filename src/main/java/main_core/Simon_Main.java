package main_core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import swiftbot.*;

public class Simon_Main {
    // SwiftBot API instance
    static SwiftBotAPI swiftbot;
    
    // Color definitions
    static final int[] RED = {255, 0, 0};
    static final int[] GREEN = {0, 255, 0};
    static final int[] BLUE = {0, 0, 255};
    static final int[] YELLOW = {255, 255, 0};
    static final int[] OFF = {0, 0, 0};
    
    // Game state variables
    static List<String> sequence = new ArrayList<>();
    static int round = 0;
    static int score = 0;
    static int lives = 3;
    static int level = 1;
    static boolean gameActive = false;
    
    // Button to color mapping (using actual SwiftBot buttons)
    static final Button[] COLOR_BUTTONS = {
        Button.A,    // RED
        Button.B,    // GREEN
        Button.X,    // BLUE
        Button.Y     // YELLOW
    };
    
    // Underlight mapping for colors
    static final Underlight[] COLOR_UNDERLIGHTS = {
        Underlight.FRONT_LEFT,    // RED (Button A)
        Underlight.FRONT_RIGHT,   // GREEN (Button B)
        Underlight.MIDDLE_LEFT,   // BLUE (Button X)
        Underlight.MIDDLE_RIGHT   // YELLOW (Button Y)
    };
    
    // All underlights
    static final Underlight[] ALL_UNDERLIGHTS = {
        Underlight.FRONT_LEFT, Underlight.FRONT_RIGHT,
        Underlight.MIDDLE_LEFT, Underlight.MIDDLE_RIGHT,
        Underlight.BACK_LEFT, Underlight.BACK_RIGHT
    };
    
    public static void main(String[] args) {
        try {
            swiftbot = new SwiftBotAPI();
            swiftbot.disableAllButtons();
            turnOffAllLights();
            
            // Show instructions
            showInstructions();
            
            // Wait for game start
            waitForGameStart();
            
        } catch (Exception e) {
            System.out.println("Error initializing SwiftBot: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static void showInstructions() {
        System.out.println("=== SIMON GAME ===");
        System.out.println("Button assignments:");
        System.out.println("Button A - RED");
        System.out.println("Button B - GREEN");
        System.out.println("Button X - BLUE");
        System.out.println("Button Y - YELLOW");
        System.out.println("BACK_RIGHT - START GAME");
        System.out.println("BACK_LEFT - QUIT GAME");
        System.out.println("===================");
        
        // Briefly light up each button's corresponding underlight
        try {
            swiftbot.setUnderlight(Underlight.FRONT_LEFT, RED);
            swiftbot.setButtonLight(Button.A, true);
            Thread.sleep(800);
            
            swiftbot.setUnderlight(Underlight.FRONT_RIGHT, GREEN);
            swiftbot.setButtonLight(Button.B, true);
            Thread.sleep(800);
            
            swiftbot.setUnderlight(Underlight.MIDDLE_LEFT, BLUE);
            swiftbot.setButtonLight(Button.X, true);
            Thread.sleep(800);
            
            swiftbot.setUnderlight(Underlight.MIDDLE_RIGHT, YELLOW);
            swiftbot.setButtonLight(Button.Y, true);
            Thread.sleep(800);
            
            turnOffAllLights();
            swiftbot.disableButtonLights();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void waitForGameStart() {
        System.out.println("Press any button to start the game");
        
        // Enable all buttons to start the game
        swiftbot.enableButton(Button.A, () -> startGame());
        swiftbot.enableButton(Button.B, () -> startGame());
        swiftbot.enableButton(Button.X, () -> startGame());
        swiftbot.enableButton(Button.Y, () -> startGame());
        swiftbot.enableButton(Button.X, () -> {
            System.out.println("See you champ!");
            System.exit(0);
        });
        
        // Keep the main thread alive while waiting for button press
        try {
            while (!gameActive) {
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void startGame() {
        swiftbot.disableAllButtons();
        gameActive = true;
        System.out.println("Game started! Lives: " + lives);
        
        while (gameActive && lives > 0) {
            playRound();
        }
        
        if (lives <= 0) {
            gameOver();
        }
    }
    
    private static void playRound() {
        round++;
        
        // Add a new random color to the sequence
        String newColor = getRandomColor();
        sequence.add(newColor);
        
        System.out.println("Round " + round + " - Level " + level + " - Score: " + score);
        System.out.println("Watch the sequence...");
        
        // Display the sequence
        for (String color : sequence) {
            lightUpLED(color);
            try {
                Thread.sleep(1000); // Display for 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            turnOffAllLights();
            try {
                Thread.sleep(300); // Brief pause between colors
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Get user input with 5-second timeout
        System.out.println("Your turn! Repeat the sequence within 5 seconds.");
        boolean correct = getUserInput();
        
        if (correct) {
            score += sequence.size();
            System.out.println("Correct! Score: " + score);
            
            // Check if it's time to level up
            checkLevelUp();
            
            // Every 5th round, ask if user wants to quit
            if (round % 5 == 0) {
                askToContinue();
            }
        } else {
            lives--;
            if (lives > 0) {
                System.out.println("Wrong! Lives remaining: " + lives);
                // Flash red lights to indicate mistake
                flashLights(RED, 3);
            }
        }
    }
    
    private static String getRandomColor() {
        Random random = new Random();
        int colorIndex = random.nextInt(4);
        switch (colorIndex) {
            case 0: return "RED";
            case 1: return "GREEN";
            case 2: return "BLUE";
            case 3: return "YELLOW";
            default: return "RED";
        }
    }
    
    private static void lightUpLED(String color) {
        try {
            switch (color) {
                case "RED":
                    swiftbot.setUnderlight(Underlight.FRONT_LEFT, RED);
                    break;
                case "GREEN":
                    swiftbot.setUnderlight(Underlight.FRONT_RIGHT, GREEN);
                    break;
                case "BLUE":
                    swiftbot.setUnderlight(Underlight.MIDDLE_LEFT, BLUE);
                    break;
                case "YELLOW":
                    swiftbot.setUnderlight(Underlight.MIDDLE_RIGHT, YELLOW);
                    break;
            }
        } catch (Exception e) {
            System.out.println("Error lighting up LED: " + e.getMessage());
        }
    }
    
    private static void turnOffAllLights() {
        try {
            for (Underlight light : ALL_UNDERLIGHTS) {
                swiftbot.setUnderlight(light, OFF);
            }
        } catch (Exception e) {
            System.out.println("Error turning off lights: " + e.getMessage());
        }
    }
    
    private static boolean getUserInput() {
        final boolean[] correct = {true};
        final int[] currentIndex = {0};
        final long[] startTime = {System.currentTimeMillis()};
        
        // Create button handlers
        for (int i = 0; i < COLOR_BUTTONS.length; i++) {
            final int buttonIndex = i;
            swiftbot.enableButton(COLOR_BUTTONS[i], () -> {
                if (System.currentTimeMillis() - startTime[0] > 5000) {
                    System.out.println("Time's up!");
                    correct[0] = false;
                    disableColorButtons();
                    return;
                }
                
                String pressedColor = getColorForButton(COLOR_BUTTONS[buttonIndex]);
                lightUpLED(pressedColor);
                
                // Check if it's the correct color in the sequence
                if (currentIndex[0] >= sequence.size() || !pressedColor.equals(sequence.get(currentIndex[0]))) {
                    correct[0] = false;
                }
                
                currentIndex[0]++;
                
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                turnOffAllLights();
                
                // If we've collected all inputs or found an error
                if (currentIndex[0] >= sequence.size() || !correct[0]) {
                    disableColorButtons();
                } else {
                    // Reset timer after correct press
                    startTime[0] = System.currentTimeMillis();
                }
            });
        }
        
        // Wait for user to finish input or timeout
        long timeout = System.currentTimeMillis() + 6000; // 6 seconds total (5s + buffer)
        while (currentIndex[0] < sequence.size() && correct[0] && System.currentTimeMillis() < timeout) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // Check for timeout
            if (System.currentTimeMillis() - startTime[0] > 5000) {
                System.out.println("Time's up!");
                correct[0] = false;
                break;
            }
        }
        
        disableColorButtons();
        return correct[0] && currentIndex[0] >= sequence.size();
    }
    
    private static String getColorForButton(Button button) {
        if (button == Button.A) return "RED";
        if (button == Button.B) return "GREEN";
        if (button == Button.X) return "BLUE";
        if (button == Button.Y) return "YELLOW";
        return "RED";
    }
    
    private static void disableColorButtons() {
        for (Button btn : COLOR_BUTTONS) {
            swiftbot.disableButton(btn);
        }
    }
    
    private static void checkLevelUp() {
        int sequenceLength = sequence.size();
        
        if (level == 1 && sequenceLength >= 3) {
            level = 2;
            System.out.println("Level up! Now at level 2");
            flashLights(GREEN, 3);
        } else if (level == 2 && sequenceLength >= 6) {
            level = 3;
            System.out.println("Level up! Now at level 3");
            flashLights(BLUE, 3);
        } else if (level == 3 && sequenceLength >= 10) {
            level = 4;
            System.out.println("Level up! Now at level 4");
            flashLights(YELLOW, 3);
        }
    }
    
    private static void askToContinue() {
        System.out.println("Would you like to quit the game?");
        System.out.println("Press BACK_LEFT to quit or any other button to continue");
        
        final boolean[] decided = {false};
        
        // Enable back left to quit
        swiftbot.enableButton(Button.X, () -> {
            System.out.println("See you champ!");
            System.out.println("Final Score: " + score + " - Rounds: " + round);
            doVictoryDance();
            System.exit(0);
        });
        
        // Enable other buttons to continue
        swiftbot.enableButton(Button.A, () -> decided[0] = true);
        swiftbot.enableButton(Button.B, () -> decided[0] = true);
        swiftbot.enableButton(Button.X, () -> decided[0] = true);
        swiftbot.enableButton(Button.Y, () -> decided[0] = true);
        
        // Wait for 10 seconds for user decision
        try {
            long startTime = System.currentTimeMillis();
            while (!decided[0] && (System.currentTimeMillis() - startTime < 10000)) {
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // If no decision was made, disable buttons and continue
        swiftbot.disableAllButtons();
        if (!decided[0]) {
            System.out.println("No response, continuing game...");
        } else {
            System.out.println("Continuing game...");
        }
    }
    
    private static void doVictoryDance() {
        try {
            // Calculate speed based on score (max 100%)
            int speed = Math.min(score * 10, 100);
            
            // Flash lights before movement
            flashLights(GREEN, 3);
            
            // V-shape movement (30cm arms)
            // Move forward to create one arm of V
            swiftbot.move(speed, speed, 2000);
            
            // Rotate to create the angle of V
            swiftbot.move(speed, -speed, 1000);
            
            // Move forward to create second arm of V
            swiftbot.move(speed, speed, 2000);
            
            // Rotate back to original position
            swiftbot.move(-speed, speed, 1000);
            
            // Move back to starting point
            swiftbot.move(-speed, -speed, 2000);
            
            // Flash all LEDs randomly
            Random rand = new Random();
            for (int i = 0; i < 10; i++) {
                for (Underlight light : ALL_UNDERLIGHTS) {
                    int[] randomColor = {rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)};
                    swiftbot.setUnderlight(light, randomColor);
                }
                Thread.sleep(200);
            }
            
            turnOffAllLights();
            
        } catch (Exception e) {
            System.out.println("Error during victory dance: " + e.getMessage());
        }
    }
    
    private static void flashLights(int[] color, int times) {
        try {
            for (int i = 0; i < times; i++) {
                swiftbot.fillUnderlights(color);
                Thread.sleep(300);
                turnOffAllLights();
                Thread.sleep(300);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void gameOver() {
        System.out.println("Game Over!");
        System.out.println("Final Score: " + score + " - Rounds: " + round);
        
        // Flash red lights
        flashLights(RED, 5);
        
        System.exit(0);
    }
}