package ie.atu.sw;

//import java.util.Scanner;

public class Runner {
	public static void main(String[] args) throws Exception {
		
		Menu menu = new Menu();
		menu.runProgram(); //worst case O(n log n) due 
		//to case 3 (calculating similarity) 
		//and 5 (iterating over words in embedding)
	}
}