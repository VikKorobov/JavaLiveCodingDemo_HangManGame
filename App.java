import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

class App{

    public static void main(String[] args) throws IOException{

        var fileReader = new FileReader("dictionary-de.txt");
        var random = new Random();
        var scanner = new Scanner(System.in, Charset.forName(System.getProperty("stdin.encoding")));

        var words = fileReader.readAllLines();
        var chosenWord = words.get(random.nextInt(10, words.size())).trim().toUpperCase();
        
        var lives = 9;

        //NOTE: Fancy stuff called REGEX. I Looked it up. It counts the number of unique letters in the chosen word.
        var letters = chosenWord.replaceAll("(?i)(.)(?=.*?\\1)", "").length();
        
        var currentWordGuess = new ArrayList<String>();
        var guessedLetters = new ArrayList<String>();
        var guessedWords = new ArrayList<String>();

        for(var i = 0; i < chosenWord.length(); i++){

            currentWordGuess.add("_");
        }

        var correctGuesses = new ArrayList<String>();

        while(lives > 0 && letters > 0){

            System.out.println("Guess the word: " + String.join(" ", currentWordGuess) + " - You have " + lives + " lives left!");
            
            if(!guessedLetters.isEmpty()) System.out.println("You tried following letters: " + String.join(", ", guessedLetters));

            if(!guessedWords.isEmpty()) System.out.println("You tried following words: " + String.join(", ", guessedWords));
            
            System.out.printf("Please enter a letter or word: ");
            var input = scanner.nextLine().trim().toUpperCase();

            if(input.length() == 0){

                System.out.println("You need to enter a single character or the whole word!");
                continue;
            }

            if(input.length() > 1){

                if(guessedWords.contains(input)){
                    
                    System.out.println("You already tried the word " + input + "!" );
                    continue;
                }
                guessedWords.add(input);

                if(input.equals(chosenWord)){
                    
                    System.out.println("Your guess was correct!");
                    break;
                }
                else{

                    System.out.println("Your guess was wrong!");
                    lives--;
                    continue;
                }
            }

            if(guessedLetters.contains(input)){
                
                System.out.println("You already tried the letter " + input + "!" );
                continue;
            }

            guessedLetters.add(input);

            var isGuessCorrect = false;

            for(var i = 0; i < chosenWord.length(); i++){

                if(input.equals(String.valueOf(chosenWord.charAt(i)))){

                    isGuessCorrect = true;
                    currentWordGuess.set(i, input);
                }
            }

            if(isGuessCorrect){

                System.out.println("Your guess was correct!");
                letters -= 1;
            }
            else{

                System.out.println("Your guess was wrong!");
                lives--;
            }

            System.out.println("-----------------------------------------------------------------------------");
        }

        if(lives > 0) System.out.println("You won! The word was " + chosenWord);
        else System.out.println("You lost! The word was " + chosenWord);

    }  
}