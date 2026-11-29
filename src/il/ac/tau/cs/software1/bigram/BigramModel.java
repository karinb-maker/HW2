package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { 
       

        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line;
        String[] vocab = new String[MAX_VOCABULARY_SIZE];
        int count =0;

        while ((line = bufferedReader.readLine()) != null) {
          String[] arrLine = line.trim().split("\\s+");

          for (String s : arrLine ){
            s = normalizeWord(s);
            if (s!= null){
                 int index = findIndex(vocab,s);
             if (index == ELEMENT_NOT_FOUND){
                //new word
                count ++;
                vocab[count-1] = s;
                if (count == MAX_VOCABULARY_SIZE){
                     return vocab;}
              
             }
            }
          }

        }
         
         String[] vocabTrim = new String[count];

         for (int i=0; i< count; i++){
            vocabTrim[i] = vocab[i];
         }
        bufferedReader.close();
        return vocabTrim;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int count = vocabulary.length;
        int [][] countArr = new int[count][count];

        File fromFile = new File(fileName);
    
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line;

        while ((line = bufferedReader.readLine()) != null) {
          String[] arrLine = line.trim().split("\\s+");
          for (int s =0; s< arrLine.length-1; s++ ){
            String word1 = normalizeWord(arrLine[s]);
            String word2 = normalizeWord(arrLine[s+1]);
            int index1 = findIndex(vocabulary, word1);
            int index2 = findIndex(vocabulary, word2);
            if (index1 != ELEMENT_NOT_FOUND && index2 != ELEMENT_NOT_FOUND){
                countArr[index1][index2] ++;

            }

          }

        }
        bufferedReader.close();

        return countArr;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        createCountFile(fileName);
        createVocFile(fileName);
       
    }

    protected void createVocFile(String fileName) throws IOException{
        File fileVoc = new File(fileName + VOC_FILE_SUFFIX);
        int len = mVocabulary.length;

        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(fileVoc));
        bufferedWriter.write(len + " words" +"\r\n"  );

        StringBuilder sb = new StringBuilder("i,w");

        for (int i = 0; i < len; i++) {
            // for each word
            sb.replace(0, 1, String.valueOf(i));
            sb.replace(2,sb.length(), mVocabulary[i]);
            bufferedWriter.write(sb+"\r\n"  );
   
        }
        bufferedWriter.close();
    }

     protected void createCountFile(String fileName) throws IOException{
        
    File fileCount = new File(fileName + COUNTS_FILE_SUFFIX);
        int len = mBigramCounts.length;

        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(fileCount));
        
        StringBuilder sb = new StringBuilder("1,2:c");

        for (int i = 0; i < len; i++) {
            // for each row
            for (int k=0; k< len; k++){
                if ( mBigramCounts[i][k]!= 0 ){
                    // there is something
                    
                    sb.replace(0, 1, String.valueOf(i));
                    sb.replace(2, 3, String.valueOf(k));
                    sb.replace(4,sb.length(), String.valueOf(mBigramCounts[i][k]));
                    bufferedWriter.write(sb+"\r\n"  );

                }
            }
            
   
        }
        bufferedWriter.close();

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File vocFile = new File(fileName + VOC_FILE_SUFFIX);
        File countFile = new File(fileName + COUNTS_FILE_SUFFIX);
    
        BufferedReader brVoc = new BufferedReader(new FileReader(vocFile));
        BufferedReader brCount = new BufferedReader(new FileReader(countFile));
        
        String line;
        line = brVoc.readLine();
        String[] arrLine = line.trim().split("\\s+");
        int len=0;
        len = Integer.parseInt(arrLine[0]);
        mVocabulary = loadVoc(brVoc, len);
        mBigramCounts = loadCount(brCount, len);
        System.out.println(Arrays.toString( mVocabulary)); 




    }

    protected int[][] loadCount (BufferedReader brCount,  int len) throws IOException{
        int[][] arr = new int[len][len];
        String line;

        while ((line = brCount.readLine()) != null) {
          String[] arrLine = line.trim().split("\\s+");
          int index1 = Integer.parseInt(arrLine[0]);
          int index2 = Integer.parseInt(arrLine[1]);
          int count = Integer.parseInt(arrLine[2]);
          arr[index1][index2] = count;
        }
        brCount.close();
        return arr;
    }

    protected String[] loadVoc (BufferedReader brVoc,  int count) throws IOException{
        String[] arr = new String[count];
        String line;

        while ((line = brVoc.readLine()) != null) {
          String[] arrLine = line.trim().split("\\s+");
           
          int index =0;
          try {
            index = Integer.parseInt(arrLine[0].trim());
         } catch (NumberFormatException e) {}
          arr[index] = arrLine[1];
          }
      brVoc.close();
      return arr;
    }

    


    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        // TODO: implement
        return false;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
