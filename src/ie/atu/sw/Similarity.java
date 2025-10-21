package ie.atu.sw;

public class Similarity {

	public static double cosineSimilarity(double[] vector1, double[] vector2)
	{
		double dotProduct = 0.0;
		for(int i = 0; i < vector1.length; i++)
		{
			dotProduct += vector1[i] * vector2[i];
		}
		
		double magnitude1 = 0.0;
		double magnitude2 = 0.0;
		
		for(int i = 0; i < vector1.length; i++)
		{
			magnitude1 += Math.pow(vector1[i], 2);
			magnitude2 += Math.pow(vector2[i], 2);
		}
		
		magnitude1 = Math.sqrt(magnitude1);
		magnitude2 = Math.sqrt(magnitude2);
		
		double similarity = dotProduct / (magnitude1 * magnitude2);
		return similarity;
	} //O(n) - where n is length of input vectors vector1 and vector2
}
