package ie.atu.sw;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class Menu {

	Scanner keyboard = new Scanner(System.in);

	Words wordEmbeddings = new Words();
	String outPath = "./out.txt";
	String searchTerm = "";

	public void runProgram() {
		int choice = 0;
		displayBanner();

		while (choice != 6) {
			displayMenu();
			choice = keyboard.nextInt();
			//worst case O(n log n) due to case 3 (calculating similarity) 
			//and 5 (iterating over words in embedding)
			runOptions(choice);
		}

		System.out.println();
		System.out.println(ConsoleColour.PURPLE_BOLD + "Program Terminated");
		System.out.println(ConsoleColour.WHITE);
	}

	public void runOptions(int choice) {

		switch (choice) {
		//case 1 - worst case O(n) - n is the number of lines being loaded
		case 1:
			System.out.println("Enter file path and name: ");
			keyboard.nextLine();
			String filePath = keyboard.nextLine();
			
			//O(n) - loop for valid extension
			while(!filePath.endsWith(".txt"))
			{
				System.out.println("File name must contain .txt extension!");
				System.out.println("Enter file path and name: ");
				filePath = keyboard.nextLine();
			}
			try {
				wordEmbeddings.load(filePath);
				System.out.println("Embedding file loaded successfully.");
			} catch (Exception e) {
				System.out.println("Error loading embedding file: " + e.getMessage());
			}
			break;

		case 2:
			//case 2 O(n) - n is number of characters in file path
			//try/catch is O(1) - constant
			System.out.println("Enter file path and name for output: ");
			keyboard.nextLine();
			outPath = keyboard.nextLine();
			//O(n) - loop for valid extension
			while(!outPath.endsWith(".txt"))
			{
				System.out.println("File name must contain .txt extension!");
				System.out.println("Enter file path and name for output: ");
				outPath = keyboard.nextLine();
			}
			try (FileWriter fileWriter = new FileWriter(outPath)) {
				System.out.println("Output file path specified successfully: " + outPath);
			} catch (IOException e) {
				System.out.println("Error specifying output file: " + e.getMessage());
			}
			break;

		case 3:
			 //O(1) - getting input from user
			System.out.println("Enter search word or text: ");
			keyboard.nextLine();
			searchTerm = keyboard.nextLine().toLowerCase();
			

			System.out.println("Searching for word: " + searchTerm);

			//O(n) - Processing search words
			String[] searchWords = searchTerm.split("\\s+");

			//O(1) - opening fileWriter
			try (FileWriter fileWriter = new FileWriter(outPath)) {
				System.out.println("Enter how many results you wish to display: ");
				int userChoice = keyboard.nextInt();
				keyboard.nextLine();

				//O(n) - looping though each searchWord
				for (String word : searchWords) {
					double[] searchWordEmbeddings = wordEmbeddings.getEmbedding(word);
					//O(1) - check if word exists in embedding
					if (searchWordEmbeddings == null) {
						System.out.println("Unable to find word: " + word);
					} else {
						//O(1) - TreeMap to store words
						Map<Double, String> similarWords = new TreeMap<>(Comparator.reverseOrder());

						//O(n) - loop through all words in embedding
						for (String vocabWord : wordEmbeddings.getAllWords()) {
							if (!vocabWord.equalsIgnoreCase(word)) {
								double[] embedding = wordEmbeddings.getEmbedding(vocabWord);
								//O(n log n) - calculate similarity
								double cosineSimilarity = Similarity.cosineSimilarity(searchWordEmbeddings, embedding);
								similarWords.put(cosineSimilarity, vocabWord);
							}
						}

						int count = 0;
						//O(n) - loop through similar words
						for (Double similarityScore : similarWords.keySet()) {
							if (count >= userChoice) {
								break;
							}

							String vocabWord = similarWords.get(similarityScore);
							String output = "Similarity between \"" + word + "\" and \"" + vocabWord + "\" :"
									+ similarityScore;
							//O(1) to print and write results
							System.out.println(output);
							fileWriter.write(output + "\n");
							count++;
						}
					}
				}
				System.out.println("Results written to " + outPath);
			} catch (IOException e) {
				System.out.println("Error " + e.getMessage());
			}

			if (outPath.equals("./out.txt")) {
				System.out.println("Results were written to the default file as no file was specified...");
			}
			break;

		case 4:
			System.out.println("Configure options:");

			//O(1) - reading input from user
			System.out.println("(1) Specify a different output file");
			System.out.println("(2) Return to main menu");
			int configOptChoice = keyboard.nextInt();
			keyboard.nextLine();

			switch (configOptChoice) {
			case 1:
				//O(1) - read user input
				System.out.println("Enter new output file name (must include .txt)");
				String newOutPath = keyboard.nextLine();
				
				//O(n) - loop for valid extension
				while(!newOutPath.endsWith(".txt"))
				{
					System.out.println("File must end with .txt extension");
					System.out.println("Enter new output file name (must include .txt)");
					newOutPath = keyboard.nextLine();
				}
				if (!newOutPath.isEmpty()) {
					if (writeResultsToFile(newOutPath)) {
						outPath = newOutPath;
						System.out.println("Output file " + outPath + " updated.");
					} else {
						System.out.println("Error writing results to file.");
					}

				} else {
					System.out.println("No new file provided. Using original file " + outPath);
				}
				break;

			case 2:
				System.out.println("Returning to menu...");
				break;

			default:
				System.out.println("Invalid...");
				break;
			}
			break;

		case 5:
			System.out.println("Lowest Scoring Results");

			if (searchTerm == null || searchTerm.isEmpty()) {
				System.out.println("Enter a search first...");
				break;
			}

			// retrieve embedding vector for search term
			double[] searchWordEmbeddings = wordEmbeddings.getEmbedding(searchTerm);
			if (searchWordEmbeddings == null) {
				System.out.println("Unable to find " + searchTerm);
				break;
			}

			System.out.println("Searching for word " + searchTerm);

			//O(1) - create TreeMap
			Map<Double, String> lowestWords = new TreeMap<>();
			//O(n) - iterate over words
			for (String word : wordEmbeddings.getAllWords()) {
				if (!word.equals(searchTerm)) {
					double[] embedding = wordEmbeddings.getEmbedding(word);
					double cosineSimilarity = Similarity.cosineSimilarity(searchWordEmbeddings, embedding);
					lowestWords.put(cosineSimilarity, word);
				}
			}

			System.out.println("Enter how many to display");
			int lowestDisplay = keyboard.nextInt();
			keyboard.nextLine();

			//O(1) - open fileWriter
			try (FileWriter fileWriter = new FileWriter(outPath, true)) {
				if (!lowestWords.isEmpty()) {
					System.out.println("Lowest results:");
					int count = 0;
					//O(n log n) - Iterate over TreeMap entries
					for (Map.Entry<Double, String> entry : lowestWords.entrySet()) {
						String result = entry.getValue() + " : " + entry.getKey();
						System.out.println(result);
						fileWriter.write(result + "\n"); // append
						count++;
						if (count >= lowestDisplay) {
							break;
						}
					}
				} else {
					System.out.println("No results found...");
				}
			} catch (IOException e) {
				System.out.println("Error writing to file " + e.getMessage());
			}

			break;

		case 6:
			//O(1) - printing message
			System.out.println("Exiting program...");
			break;

		}
	}

	private boolean writeResultsToFile(String filePath) {
		try (FileWriter fileWriter = new FileWriter(filePath)) {
			return true;
		} catch (IOException e) {
			System.out.println("Error writing to file: " + e.getMessage());
			return false;
		}
	} // O(1)- no loops

	public void displayBanner() {
		System.out.println(ConsoleColour.WHITE);
		System.out.println("************************************************************");
		System.out.println(ConsoleColour.YELLOW_BOLD);
        System.out.println("*          Similarity Search with Word Embeddings          *");
        System.out.println(ConsoleColour.WHITE);
		System.out.println("************************************************************");
	} // O(1) - no loops

	public void displayMenu() {
		System.out.println();
		System.out.println(ConsoleColour.CYAN_BOLD + "(1) " + ConsoleColour.WHITE + "Specify Embedding File");
		System.out.println(ConsoleColour.CYAN_BOLD + "(2) " + ConsoleColour.WHITE + "Specify an Output File (default: ./out.txt)");
		System.out.println(ConsoleColour.CYAN_BOLD + "(3) " + ConsoleColour.WHITE + "Enter a Word or Text");
		System.out.println(ConsoleColour.CYAN_BOLD + "(4) " + ConsoleColour.WHITE + "Configure Options");
		System.out.println(ConsoleColour.CYAN_BOLD + "(5) " + ConsoleColour.WHITE + "Optional Extra - See lowest similarity scores");
		System.out.println(ConsoleColour.CYAN_BOLD + "(6) " + ConsoleColour.WHITE + "Quit");
		System.out.println();

		System.out.print(ConsoleColour.BLACK_BOLD_BRIGHT);
		System.out.print("Select Option [1-6]>");
		System.out.println();
	} // O(1) - no loops
}
