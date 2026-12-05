import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

class App {

    private static final String COLOR_GREEN = "\033[38;2;80;200;120m";
    private static final String COLOR_ORANGE = "\033[38;2;255;165;0m";
    private static final String COLOR_LIGHT_RED = "\033[38;2;255;128;128m";
    private static final String COLOR_RED = "\033[38;2;255;85;85m";
    private static final String COLOR_DARK_RED = "\033[38;2;153;0;0m";
    private static final String COLOR_RESET = "\033[0m";

    private static final int CONFIG_MAX_LIVES = 9;
    private static final String CONFIG_HANGMAN_FILE = "hangman.txt";
    private static final String CONFIG_DICTIONARY_FILE = "dictionary-de.txt";
    private static final Charset CONFIG_ENCODING = Charset.forName(System.getProperty("stdin.encoding"));

    private static final String PROMPT_ENTER_GUESS = "Please enter a letter or word: ";
    private static final String PROMPT_PLAY_AGAIN = "Enter \"no\" to quit! Enter anything else to continue... ";
    private static final String PROMPT_PRESS_ENTER = "Enter anything to continue... ";
    private static final String MSG_WELCOME = "Welcome to Hangman! Guess the word before you run out of lives!";
    private static final String MSG_CURRENT_STATUS = "Guess the word: %s - You have %s lives left!";
    private static final String MSG_NO_TRIED_LETTERS = "You haven't tried any letters yet.";
    private static final String MSG_TRIED_LETTERS = "You tried following letters: %s";
    private static final String MSG_NO_TRIED_WORDS = "You haven't tried any words yet.";
    private static final String MSG_TRIED_WORDS = "You tried following words: %s";
    private static final String MSG_GAME_OVER = "Game over! The word was: %s";
    private static final String MSG_YOU_WON = "Congratulations! You guessed the word: %s!";
    private static final String MSG_NO_GUESSES_YET = "You need to make a valid guess.";
    private static final String MSG_CORRECT_GUESS = "Your guess \"%s\" was correct!";
    private static final String MSG_WRONG_GUESS = "Your guess \"%s\" was wrong!";
    private static final String MSG_SESSION_STATS = "Session stats: %d games won, %d games lost.";
    private static final String MSG_GOODBYE = "Thank you for playing! Goodbye! Press Enter to exit...";
    private static final String ERROR_GUESS_CANT_BE_EMPTY = "You need to enter a single character or word! Try again: ";
    private static final String ERROR_GUESS_ALREADY_TRIED = "You already tried to guess \"%s\"! Try again: ";
    private static final String ERROR_WORD_GUESS_NOT_CORRECT_LENGTH = "Your guessed word \"%s\" is of incorrect length %d! Try again: ";
    private static final String ERROR_WORD_GUESS_NON_ALPHABETIC = "Your guessed word \"%s\" contains non-alphabetic characters! Try again: ";
    private static final String ERROR_WORD_GUESS_NONSENSICAL = "Your guessed word \"%s\" doesn't match already revealed letters! Try again: ";

    private static Random utilRandom;
    private static Scanner utilScanner;

    private static final ArrayList<String> HANGMAN_FRAMES = new ArrayList<String>();
    private static final ArrayList<String> WORDS_TO_CHOOSE = new ArrayList<String>();
    private static final ArrayList<String> CORRECTLY_GUESSED_LETTERS = new ArrayList<String>();
    private static final ArrayList<String> INCORRECTLY_GUESSED_LETTERS = new ArrayList<String>();
    private static final ArrayList<String> INCORRECTLY_GUESSED_WORDS = new ArrayList<String>();
    private static final ArrayList<String> CURRENT_WORD_GUESS = new ArrayList<String>();

    private static int currentLives;
    private static String wordToGuess;
    private static int lettersLeftToGuess;
    private static String lastValidGuess;
    private static String currentGuess;
    private static int gamesWon = 0;
    private static int gamesLost = 0;

    public static void main(String[] args) throws IOException {

        clearConsole();
        printWelcomeMessage();
        setHangmanFrames();
        setWordsToChoose();
        waitForInput();

        do {

            clearConsole();
            setCurrentWordGuess(getRandomWord());
            setCurrentLives(CONFIG_MAX_LIVES);

            lastValidGuess = null;
            currentGuess = null;
            boolean lastGuessCorrect = false;

            while (isGameOngoing()) {

                do {

                    clearConsole();
                    printCurrentStatus();

                    if (wasAnyGuessMade()) printLastGuessResult(lastGuessCorrect);
                    else printNoGuessesYet();

                    printHangmanFrame();
                    printGuessPrompt();
                    getCurrentGuess();

                    if (isCurrentGuessWord() && isCurrentGuessRepeated()) registerIncorrectWordGuess();

                } 
                while (!isCurrentGuessValid());

                lastGuessCorrect = checkIfGuessIsCorrect();
                lastValidGuess = currentGuess;
                currentGuess = null;
            }

            clearConsole();
            printGameResult(isGameWon());
            printHangmanFrame();
            waitForInput();
            clearConsole();

        } 
        while (askToPlayAgain());

        clearConsole();
        printGoodbyeMessage();
    }

    private static String getRandomWord() throws IOException {

        if (utilRandom == null) utilRandom = new Random();

        CORRECTLY_GUESSED_LETTERS.clear();
        INCORRECTLY_GUESSED_LETTERS.clear();
        INCORRECTLY_GUESSED_WORDS.clear();

        return WORDS_TO_CHOOSE.get(utilRandom.nextInt(WORDS_TO_CHOOSE.size())).trim().toUpperCase();
    }

    private static void registerIncorrectWordGuess() {

        INCORRECTLY_GUESSED_WORDS.remove(currentGuess);
        INCORRECTLY_GUESSED_WORDS.add(currentGuess);
    }

    private static void setCurrentWordGuess(String chosenWord) {

        wordToGuess = chosenWord;
        lettersLeftToGuess = chosenWord.length();

        INCORRECTLY_GUESSED_LETTERS.clear();
        INCORRECTLY_GUESSED_WORDS.clear();
        CURRENT_WORD_GUESS.clear();

        for (var i = 0; i < chosenWord.length(); i++) {

            CURRENT_WORD_GUESS.add("_");
        }
    }

    private static void setCurrentLives(int lives) {

        currentLives = lives;
    }

    private static void setWordsToChoose() throws IOException {

        WORDS_TO_CHOOSE.clear();

        var utilFileReader = new FileReader(CONFIG_DICTIONARY_FILE);

        WORDS_TO_CHOOSE.addAll(
            utilFileReader.readAllLines().stream().skip(10).toList()
        );

        utilFileReader.close();
    }

    private static void setHangmanFrames() throws IOException {

        HANGMAN_FRAMES.clear();

        var utilFileReader = new FileReader(CONFIG_HANGMAN_FILE);

        var content = String.join("\n", utilFileReader.readAllLines());

        HANGMAN_FRAMES.addAll(
            Arrays.asList(content.split("\\R---\\R"))
        );

        utilFileReader.close();
    }

    private static void getCurrentGuess() {

        if (utilScanner == null)
            utilScanner = new Scanner(System.in, CONFIG_ENCODING);

        if (!utilScanner.hasNextLine())
            System.exit(0);

        currentGuess = utilScanner.nextLine().trim().toUpperCase();
    }

    private static boolean askToPlayAgain() {

        if (isGameWon()) gamesWon++;
        else if (isGameLost()) gamesLost++;

        if (utilScanner == null) utilScanner = new Scanner(System.in, CONFIG_ENCODING);

        System.out.printf(PROMPT_PLAY_AGAIN);
        var response = utilScanner.nextLine().trim().toLowerCase();

        return response.equals("y") || response.equals("yes") || response.isEmpty();
    }

    public static void waitForInput() {

        if (utilScanner == null) utilScanner = new Scanner(System.in, CONFIG_ENCODING);

        System.out.printf(PROMPT_PRESS_ENTER);
        utilScanner.nextLine();
    }

    public static void clearConsole() {

        // NOTE: Fancy stuff to clear the console. Looked it up.
        System.out.print("\033[2J\033[3J\033[H");
        System.out.flush();
    }

    private static boolean isCurrentGuessLetter() {

        return currentGuess.length() == 1;
    }

    private static boolean isCurrentGuessWord() {

        return currentGuess.length() > 1;
    }

    private static boolean isCurrentGuessEmpty() {

        return currentGuess.length() == 0;
    }

    private static boolean wasAnyGuessMade() {

        return lastValidGuess != null;
    }

    private static boolean isCurrentGuessRepeated() {

        if (isCurrentGuessLetter()) {

            return CORRECTLY_GUESSED_LETTERS.contains(currentGuess)
                || INCORRECTLY_GUESSED_LETTERS.contains(currentGuess);
        }

        return INCORRECTLY_GUESSED_WORDS.contains(currentGuess);
    }

    private static boolean isCurrentGuessInvalidLength() {

        return isCurrentGuessWord() && currentGuess.length() != wordToGuess.length();
    }

    private static boolean isCurrentGuessNonAlphabetical() {

        return !currentGuess.matches("\\p{L}+");
    }

    private static boolean isCurrentGuessNotMatchingRevealedLetters() {

        if (currentGuess.length() != wordToGuess.length()) return true;

        for (int i = 0; i < CURRENT_WORD_GUESS.size(); i++) {

            String letter = CURRENT_WORD_GUESS.get(i);

            if (!letter.equals("_") && !letter.equals(String.valueOf(currentGuess.charAt(i)))) return true;
        }

        return false;
    }

    private static boolean isCurrentGuessValid() {

        if (isCurrentGuessEmpty()) return false;

        if (isCurrentGuessRepeated()) return false;

        if (isCurrentGuessNonAlphabetical()) return false;

        if (isCurrentGuessWord() && isCurrentGuessInvalidLength()) return false;

        if (isCurrentGuessWord() && isCurrentGuessNotMatchingRevealedLetters()) return false;

        return true;
    }

    private static boolean isGameWon() {

        return lettersLeftToGuess == 0;
    }

    private static boolean isGameLost() {

        return currentLives == 0;
    }

    private static boolean isGameOngoing() {

        return !isGameWon() && !isGameLost();
    }

    private static boolean checkIfWordGuessIsCorrect() {

        if (currentGuess.equals(wordToGuess)) {

            for (var index = 0; index < wordToGuess.length(); index++) {

                CURRENT_WORD_GUESS.set(index, COLOR_GREEN + String.valueOf(wordToGuess.charAt(index)) + COLOR_RESET);
            }

            lettersLeftToGuess = 0;
            return true;
        }

        registerIncorrectWordGuess();
        currentLives--;

        return false;
    }

    private static boolean checkIfLetterGuessIsCorrect() {

        if (CORRECTLY_GUESSED_LETTERS.contains(currentGuess)) return true;

        if (INCORRECTLY_GUESSED_LETTERS.contains(currentGuess)) return false;

        var lettersLeftToGuessInitially = lettersLeftToGuess;

        for (var index = 0; index < wordToGuess.length(); index++) {

            if (wordToGuess.charAt(index) == currentGuess.charAt(0)) {

                CURRENT_WORD_GUESS.set(index, currentGuess);
                lettersLeftToGuess--;
            }
        }

        if (lettersLeftToGuessInitially > lettersLeftToGuess) {

            CORRECTLY_GUESSED_LETTERS.add(currentGuess);
            return true;
        }

        INCORRECTLY_GUESSED_LETTERS.add(currentGuess);
        currentLives--;
        return false;
    }

    private static boolean checkIfGuessIsCorrect() {

        return isCurrentGuessWord() ? checkIfWordGuessIsCorrect() : checkIfLetterGuessIsCorrect();
    }

    private static void printCurrentStatus() {

        var currentWordGuess = String.join(" ", CURRENT_WORD_GUESS.stream()
            .map(letter -> letter.equals("_") ? letter : COLOR_GREEN + letter + COLOR_RESET)
            .toList());

        var currentLivesColor = currentLives > 6 ? COLOR_GREEN : currentLives > 3 ? COLOR_ORANGE : COLOR_RED;
        var currentLivesRep = currentLivesColor + currentLives + COLOR_RESET;

        System.out.println(String.format(MSG_CURRENT_STATUS, currentWordGuess, currentLivesRep));

        if (!INCORRECTLY_GUESSED_LETTERS.isEmpty()) {

            var guessedLetters = String.join(", ", INCORRECTLY_GUESSED_LETTERS);
            System.out.println(String.format(MSG_TRIED_LETTERS, guessedLetters));
        } 
        else {

            System.out.println(MSG_NO_TRIED_LETTERS);
        }

        if (!INCORRECTLY_GUESSED_WORDS.isEmpty()) {

            var guessedWords = String.join(", ", INCORRECTLY_GUESSED_WORDS.stream()
                .skip(Math.max(0, INCORRECTLY_GUESSED_WORDS.size() - 3))
                .toList());

            System.out.println(String.format(MSG_TRIED_WORDS, guessedWords));
        } 
        else {

            System.out.println(MSG_NO_TRIED_WORDS);
        }
    }

    private static void printGuessPrompt() {

        if (currentGuess == null) {

            System.out.printf(PROMPT_ENTER_GUESS);
        } 
        else if (isCurrentGuessEmpty()) {

            System.out.printf(COLOR_RED + ERROR_GUESS_CANT_BE_EMPTY + COLOR_RESET);
        } 
        else if (isCurrentGuessRepeated()) {

            System.out.printf(COLOR_RED + String.format(ERROR_GUESS_ALREADY_TRIED, currentGuess) + COLOR_RESET);
        } 
        else if (isCurrentGuessNonAlphabetical()) {

            System.out.printf(COLOR_RED + String.format(ERROR_WORD_GUESS_NON_ALPHABETIC, currentGuess) + COLOR_RESET);
        } 
        else if (isCurrentGuessWord() && isCurrentGuessInvalidLength()) {

            System.out.printf(
                COLOR_RED 
                + String.format(
                    ERROR_WORD_GUESS_NOT_CORRECT_LENGTH, 
                    currentGuess, 
                    wordToGuess.length()
                )
                + COLOR_RESET
            );
        } 
        else if (isCurrentGuessWord() && isCurrentGuessNotMatchingRevealedLetters()) {

            System.out.printf(COLOR_RED + String.format(ERROR_WORD_GUESS_NONSENSICAL, currentGuess) + COLOR_RESET);
        } 
        else {

            System.out.printf(PROMPT_ENTER_GUESS);
        }
    }

    private static void printNoGuessesYet() {

        System.out.println(MSG_NO_GUESSES_YET);
    }

    private static void printLastGuessResult(boolean isCorrect) {

        var message = isCorrect
                ? COLOR_GREEN + MSG_CORRECT_GUESS + COLOR_RESET
                : COLOR_RED + MSG_WRONG_GUESS + COLOR_RESET;

        System.out.println(String.format(message, lastValidGuess));
    }

    private static void printGameResult(boolean isWin) {

        System.out.println(String.format(MSG_CURRENT_STATUS, String.join(" ", CURRENT_WORD_GUESS), currentLives));

        if (!INCORRECTLY_GUESSED_LETTERS.isEmpty()) {

            var guessedLetters = String.join(", ", INCORRECTLY_GUESSED_LETTERS);
            System.out.println(String.format(MSG_TRIED_LETTERS, guessedLetters));
        } 
        else {

            System.out.println(MSG_NO_TRIED_LETTERS);
        }

        if (!INCORRECTLY_GUESSED_WORDS.isEmpty()) {

            var guessedWords = String.join(", ", INCORRECTLY_GUESSED_WORDS.stream()
                .skip(Math.max(0, INCORRECTLY_GUESSED_WORDS.size() - 3))
                .toList());

            System.out.println(String.format(MSG_TRIED_WORDS, guessedWords));
        } 
        else {

            System.out.println(MSG_NO_TRIED_WORDS);
        }

        if (isWin) System.out.println(String.format(COLOR_GREEN + MSG_YOU_WON + COLOR_RESET, wordToGuess));
        else System.out.println(String.format(COLOR_RED + MSG_GAME_OVER + COLOR_RESET, wordToGuess));
    }

    private static void printWelcomeMessage() {

        System.out.println(MSG_WELCOME);
    }

    private static void printGoodbyeMessage() {

        System.out.println(String.format(MSG_SESSION_STATS, gamesWon, gamesLost));
        
        if (gamesWon >= gamesLost) System.out.println(COLOR_GREEN + HANGMAN_FRAMES.get(11) + COLOR_RESET);
        else System.out.println(COLOR_DARK_RED + HANGMAN_FRAMES.get(10) + COLOR_RESET);
        
        System.out.println(MSG_GOODBYE);

        if (utilScanner != null) utilScanner.nextLine();
    }

    private static void printHangmanFrame() {

        var color = currentLives <= 3 ? COLOR_DARK_RED : currentLives <= 6 ? COLOR_RED : COLOR_LIGHT_RED;

        System.out.println(color + HANGMAN_FRAMES.get(9 - Math.min(currentLives, 9)) + COLOR_RESET);
    }
}
