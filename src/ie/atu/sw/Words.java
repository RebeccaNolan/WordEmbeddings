package ie.atu.sw;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Words {

	private Map<String, double[]> wordEmbeddings = new HashMap<>();
	
	public void load(String filePath) throws Exception
	{
		try(var br = new BufferedReader(new FileReader(filePath)))
		{
			String line;
			while((line = br.readLine()) != null)
			{
				String[] parts = line.split(", ");
				String word = parts[0];
				
				double[]embedding = new double[parts.length -1];
				for(int i = 1; i < parts.length; i++)
				{
					embedding[i-1] = Double.parseDouble(parts[i]);
				}
				wordEmbeddings.put(word, embedding);
			}
		} catch (IOException e)
		{
			throw new Exception("Error..."+ e.getMessage());
		}
	} //O(n) - reading from file 
	// O(1) putting words into map
	// O(n) - overall - n is number of lines in file
	
	public void search(String searchWord)
	{
		if(wordEmbeddings.containsKey(searchWord))
		{
			double[] embedding = wordEmbeddings.get(searchWord);
			System.out.println("Embedding vector for \"" + searchWord + "\": " + java.util.Arrays.toString(embedding));
		}
		else
		{
			System.out.println("Word \"" + searchWord + "\" not found in the embeddings.");
		}
	} //O(1) - retrieving embedding vector for word

	public double[] getEmbedding(String searchTerm) 
	{
		return wordEmbeddings.get(searchTerm);
	} //O(1) - retrieving embedding vector for searchTerm

	public Set<String> getAllWords() 
	{
		return wordEmbeddings.keySet();
	} //O(n) - linear - where n is the number of entries in map
}

