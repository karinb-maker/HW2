package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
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

        for (int i = 0; i < len; i++) {
            bufferedWriter.write(i + "," + mVocabulary[i] + "\r\n");
   
        }
        bufferedWriter.close();
    }

    protected void createCountFile(String fileName) throws IOException{
        
        File fileCount = new File(fileName + COUNTS_FILE_SUFFIX);
        int len = mBigramCounts.length;

        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(fileCount));
        
        for (int i = 0; i < len; i++) {
            // for each row
            for (int k=0; k< len; k++){
                if ( mBigramCounts[i][k]!= 0 ){
                    // there is something
                    
                    bufferedWriter.write(i + "," + k + ":" + mBigramCounts[i][k] + "\r\n");

                }
            }
            
   
        }
        bufferedWriter.close();

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File fileCount = new File(fileName + COUNTS_FILE_SUFFIX);
        File fileVoc = new File(fileName + VOC_FILE_SUFFIX);

        BufferedReader bReaderCount = new BufferedReader(new FileReader(fileCount));
        BufferedReader bReaderVoc = new BufferedReader(new FileReader(fileVoc));
        String line;
        int len=0;
        line = bReaderVoc.readLine();
        if (line!= null){
            String[] arrLine = line.trim().split("\\s+");
            len = Integer.parseInt(arrLine[0]);
        }
        mVocabulary = loadModelVoc(bReaderVoc, len);
        mBigramCounts = loadModelCount(bReaderCount, len);
       
        bReaderVoc.close();
        bReaderCount.close();


    }

    protected String[]  loadModelVoc(BufferedReader br, int len) throws IOException{
        String line;
        String[] voc = new String[len];
        while ((line = br.readLine()) != null) {
          String[] arrLine = line.trim().split(",", 2);
          if (arrLine.length == 2){
            int index = Integer.parseInt(arrLine[0].trim());
            voc[index] = arrLine[1].trim();
          }

        }
        return voc;

    }

        protected int[][]  loadModelCount(BufferedReader br, int len) throws IOException{
        String line;
        int[][] count = new int[len][len];
        while ((line = br.readLine()) != null) {
          String[] arrLine = line.trim().split("[:,\\s]+");
          if (arrLine.length == 3){
            int index1 = Integer.parseInt(arrLine[0]);
            int index2 = Integer.parseInt(arrLine[1]);
            int c = Integer.parseInt(arrLine[2]);
            count[index1][index2] = c;
           
          }

        }
        return count;

    }


    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence == null || sentence == ""){return true;}

        String[] arr = sentence.trim().split("\\s+");
        if (arr.length == 1 && findIndex(mVocabulary, normalizeWord(arr[0])) != ELEMENT_NOT_FOUND){return true;}
        if (arr.length == 1 ){return false;}

        for (int i=0; i< arr.length -1; i++){
            int index1 = findIndex(mVocabulary, normalizeWord(arr[i]));
            int index2 = findIndex(mVocabulary, normalizeWord(arr[i+1]));

            if (index1 ==ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND){
                return false;
            }
            if ( mBigramCounts[index1][index2] == 0){
                return false;

            }

        }
        return true;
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
