import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

class App{

    private static final int CONFIG_MAX_LIVES = 9;
    private static final String CONFIG_DICTIONARY_FILE = "dictionary-de.txt";
    private static final Charset CONFIG_ENCODING = Charset.forName(System.getProperty("stdin.encoding"));

    private static final String PROMPT_ENTER_GUESS = "Please enter a letter or word: ";
    private static final String MSG_CURRENT_STATUS = "Guess the word: %s - You have %d lives left!";
    private static final String MSG_TRIED_LETTERS = "You tried following letters: %s";
    private static final String MSG_TRIED_WORDS = "You tried following words: %s";
    private static final String MSG_GAME_OVER = "Game over! The word was: %s";
    private static final String MSG_YOU_WON = "Congratulations! You guessed the word: %s! You had %d lives left!";
    private static final String MSG_CORRECT_GUESS = "Your guess %s was correct!";
    private static final String MSG_WRONG_GUESS = "Your guess %s was wrong!";
    private static final String ERROR_GUESS_CANT_BE_EMPTY = "You need to enter a single character or word!";
    private static final String ERROR_GUESS_ALREADY_TRIED = "You already tried to guess %s!";

    private static FileReader utilFileReader; 
    private static Random utilRandom;
    private static Scanner utilScanner;

    private static final ArrayList<String> GUESSED_LETTERS = new ArrayList<String>();
    private static final ArrayList<String> GUESSED_WORDS = new ArrayList<String>();
    private static final ArrayList<String> CURRENT_WORD_GUESS = new ArrayList<String>();

    private static int currentLives;
    private static String wordToGuess;
    private static int lettersLeftToGuess;
    private static String currentGuess;

    public static void main(String[] args) throws IOException{

        setCurrentWordGuess(getRandomWord());
        setCurrentLives(CONFIG_MAX_LIVES);

        while(isGameOngoing()){

            clearConsole();
            printCurrentStatus();
            
            printGuessPrompt();
            getCurrentGuess();

            if(isCurrentGuessEmpty() || isCurrentGuessRepeated()){

                clearConsole();
                printGuessError();
                waitForInput();
                continue;
            }

            printGuessResult(checkIfGuessIsCorrect()); 
        }

        clearConsole();
        printGameResult(isGameWon());
    }

    private static String getRandomWord() throws IOException{

        if(utilFileReader == null) utilFileReader = new FileReader(CONFIG_DICTIONARY_FILE);

        if(utilRandom == null) utilRandom = new Random();

        var words = utilFileReader.readAllLines();

        return words.get(utilRandom.nextInt(10, words.size())).trim().toUpperCase();
    }

    private static void setCurrentWordGuess(String chosenWord){

        wordToGuess = chosenWord;
        lettersLeftToGuess = chosenWord.length();

        GUESSED_LETTERS.clear();
        GUESSED_WORDS.clear();
        CURRENT_WORD_GUESS.clear();

        for(var i = 0; i < chosenWord.length(); i++){

            CURRENT_WORD_GUESS.add("_");
        }
    }

    private static void setCurrentLives(int lives){

        currentLives = lives;
    }

    private static void getCurrentGuess(){

        if(utilScanner == null) utilScanner = new Scanner(System.in, CONFIG_ENCODING);
        
        currentGuess = utilScanner.nextLine().trim().toUpperCase();
    }

    public static void waitForInput() {

        if(utilScanner == null) utilScanner = new Scanner(System.in, CONFIG_ENCODING);

        System.out.println("Press Enter to continue...");
        utilScanner.nextLine();
    }

    public static void clearConsole() {

        //NOTE: Fancy stuff to clear the console, may not work on all terminals. Looked it up.
        System.out.print("\033[2J\033[3J\033[H");
        System.out.flush();
    }

    private static boolean isCurrentGuessLetter(){

        return currentGuess.length() == 1;
    }

    private static boolean isCurrentGuessWord(){

        return currentGuess.length() > 1;
    }

    private static boolean isCurrentGuessEmpty(){

        return currentGuess.length() == 0;
    }

    private static boolean isCurrentGuessRepeated(){


        return isCurrentGuessLetter() ? GUESSED_LETTERS.contains(currentGuess) : GUESSED_WORDS.contains(currentGuess);
    }

    private static boolean isGameWon(){

        return lettersLeftToGuess == 0;
    }

    private static boolean isGameLost(){

        return currentLives == 0;
    }

    private static boolean isGameOngoing(){

        return !isGameWon() && !isGameLost();
    }

    private static boolean checkIfWordGuessIsCorrect(){

        if(currentGuess.equals(wordToGuess)){

            for(var index = 0; index < wordToGuess.length(); index++){

                CURRENT_WORD_GUESS.set(index, String.valueOf(wordToGuess.charAt(index)));
            }

            lettersLeftToGuess = 0;
            return true;
        } 

        GUESSED_WORDS.add(currentGuess);
        currentLives--;

        return false;
    }

    private static boolean checkIfLetterGuessIsCorrect(){

        var lettersLeftToGuessInitially = lettersLeftToGuess;

        for(var index = 0; index < wordToGuess.length(); index++){

            if(wordToGuess.charAt(index) == currentGuess.charAt(0)){

                CURRENT_WORD_GUESS.set(index, currentGuess);
                lettersLeftToGuess--;
            }
        }

        if(lettersLeftToGuessInitially > lettersLeftToGuess) return true;

        GUESSED_LETTERS.add(currentGuess);
        currentLives--;
        return false;
    }

    private static boolean checkIfGuessIsCorrect(){

        return isCurrentGuessWord() ? checkIfWordGuessIsCorrect() : checkIfLetterGuessIsCorrect();
    }

    private static void printCurrentStatus(){

        var currentWordGuess = String.join(" ", CURRENT_WORD_GUESS);

        System.out.println(String.format(MSG_CURRENT_STATUS, currentWordGuess, currentLives));
        
        if(!GUESSED_LETTERS.isEmpty()){

            var guessedLetters = String.join(", ", GUESSED_LETTERS);
            System.out.println(String.format(MSG_TRIED_LETTERS, guessedLetters));
        }

        if(!GUESSED_WORDS.isEmpty()){

            var guessedWords = String.join(", ", GUESSED_WORDS);
            System.out.println(String.format(MSG_TRIED_WORDS, guessedWords));
        }
    }

    private static void printGuessPrompt(){
     
        System.out.printf(PROMPT_ENTER_GUESS);
    }

    private static void printGuessError(){

        if(isCurrentGuessEmpty()) System.out.println(ERROR_GUESS_CANT_BE_EMPTY);
        else System.out.println(String.format(ERROR_GUESS_ALREADY_TRIED, currentGuess));
    }

    private static void printGuessResult(boolean isCorrect){

        var message = isCorrect ? MSG_CORRECT_GUESS : MSG_WRONG_GUESS;
        System.out.println(String.format(message, currentGuess));
    }

    private static void printGameResult(boolean isWin){

        

        if(!GUESSED_LETTERS.isEmpty()){
            
            var guessedLetters = String.join(", ", GUESSED_LETTERS);
            System.out.println(String.format(MSG_TRIED_LETTERS, guessedLetters));
        }

        if(!GUESSED_WORDS.isEmpty()){

            var guessedWords = String.join(", ", GUESSED_WORDS);
            System.out.println(String.format(MSG_TRIED_WORDS, guessedWords));
        }

        if(isWin) System.out.println(String.format(MSG_YOU_WON, wordToGuess, currentLives));
        else System.out.println(String.format(MSG_GAME_OVER, wordToGuess));
    }
}