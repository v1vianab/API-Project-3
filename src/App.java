import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.io.FileOutputStream;
import java.util.Collections;



public class App {
        //method displayChoices
        public static void displayChoices(ArrayList<String> choices) {
            for (int i = 0; i < choices.size(); i++) {
                System.out.println((i + 1) + ". " + choices.get(i));
            }
        }
        //checking users answers
        public static int getChoice(Scanner input, int numberOfChoices) {
            while (true) {
                System.out.println("Choose an answer: ");
                String answer = input.nextLine();
                try {
                    int choice = Integer.parseInt(answer);
                    if (choice >= 1 && choice <= numberOfChoices) {
                        return choice;
                    }
                } catch (NumberFormatException e) {

                }
                System.out.println("Invalid answer. Try again.");
            }
        }
        //method to load users scores and save them to scores.txt
        public static int loadScore(String userName) throws IOException {
            File file = new File("scores.txt");
            int bestScore = 0;
            if (!file.exists()){
                return 0;
            }
            Scanner fileInput = new Scanner(file);
            while (fileInput.hasNextLine()) {
                String line = fileInput.nextLine();
                String[] data = line.split("\\t");
                if (data.length == 2 && data[0].equals(userName)) {
                    int savedScore = Integer.parseInt(data[1]);
                    if (savedScore > bestScore) {
                        bestScore = savedScore;
                    }
                }
            }
            fileInput.close();
            return bestScore;
        }
        //method to save user scores
        public static void saveScore(String userName, int score) throws IOException {
            PrintStream output = new PrintStream(new FileOutputStream("scores.txt", true));
            output.println(userName + "\t" + score);
            output.close();
        }
        public static void main(String[] args) throws IOException, InterruptedException {
            //beginning of quiz
            Scanner input = new Scanner(System.in);
            System.out.println("Hello and Welcome To Math Trivia!!");
            System.out.println("This quiz has 8 questions.");
            System.out.println("If you get one wrong, you get another chance!");
            //ask for username
            System.out.println("To begin, what is your username?\n");
            String userName = input.nextLine();
            System.out.println("Hello, " + userName + "!\n");
            //ask user for prefferred difficulty
            System.out.println("What difficulty would you like?");
            System.out.println("Easy");
            System.out.println("Medium");
            System.out.println("Hard");
            String difficulty = " ";
            while (difficulty.equals(" ")) {
                System.out.println("Pick your diffculty: ");
                String option = input.nextLine().toLowerCase();
                if (option.equals("easy")) {
                    difficulty = "easy";
                } else if (option.equals("medium")) {
                    difficulty = "medium";
                } else if (option.equals("hard")) {
                    difficulty = "hard";
                }
            }
            //request data from trivia db
            String mathTriviaUrl = "https://opentdb.com/api.php?amount=8&category=19&type=multiple&difficulty=" + difficulty;
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(mathTriviaUrl)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                System.out.println("Trivia data recieved: " + response.body());
            } else {
                System.out.println("Data not received: " + response.statusCode());
            }
            //Begin Quiz
            JSONObject json = new JSONObject(response.body());
            JSONArray results = json.getJSONArray("results");
            int score = 0;
            System.out.println("Let's Start!");
            //make a loop to go through 8 questions
            for (int i = 0; i < results.length(); i++) {
                JSONObject questions = results.getJSONObject(i);
                String question = questions.getString("question");
                String correctAnswer = questions.getString("correct_answer");
                System.out.println("Question " + (i + 1) + ":");
                System.out.println(question);
                JSONArray incorrectAnswers = questions.getJSONArray("incorrect_answers");
                ArrayList<String> choices = new ArrayList<>();
                choices.add(correctAnswer);
                for (int j = 0; j < incorrectAnswers.length(); j++){
                    choices.add(incorrectAnswers.getString(j));
                }
                //shuffling answers
                Collections.shuffle(choices);
                //1st attempt
                displayChoices(choices);
                int firstChoice = getChoice(input, choices.size());
                String firstAnswer = choices.get(firstChoice - 1);
                if (firstAnswer.equals(correctAnswer)) {
                    System.out.println("Correct! 10 Points have been added to your score.");
                    score += 10;
                } else {
                    System.out.println("Incorrect! Try again.");
                    choices.remove(firstChoice - 1);
                //2nd attempt 
                    displayChoices(choices);
                    int secondChoice = getChoice(input, choices.size());
                    String secondAnswer = choices.get(secondChoice - 1);
                    if (secondAnswer.equals(correctAnswer)) {
                        System.out.println("Correct! 10 Points have been added to your score.");
                        score += 10;
                    } else {
                        System.out.println("Incorrect again:( Let's move on to the next question.");
                    }
                }
            }
            //end of quiz
            System.out.println("!!!!!You've completed the quiz!!!!!");
            System.out.println("Username: " + userName);
            System.out.println("Final Score: " + score + " / 80");
            //Compare previous scores
            int previousScore = loadScore(userName);
            if (score > previousScore) {
                System.out.println("Congrats! You have a new high score!");
            }
            //update score & userName file
            saveScore(userName, score);
            input.close();
        }
}
