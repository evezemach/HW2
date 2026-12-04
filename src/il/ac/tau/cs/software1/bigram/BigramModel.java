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
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File vocFromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(vocFromFile));
        String line;
        int place=0;
        String[] vocArray = new String[MAX_VOCABULARY_SIZE];
        while (((line=bufferedReader.readLine()) != null)&&place < MAX_VOCABULARY_SIZE) {
            String[] tokens = line.trim().split("\\s+");
            for (int i=0 ; i < tokens.length ; i++){
                if(place < MAX_VOCABULARY_SIZE){
                    String word = normalizeWord(tokens[i]);
                    if (word != null){
                        if(findIndex(vocArray, word)==ELEMENT_NOT_FOUND ){
                            vocArray[place]=word;
                            place++;
                        }
                    }
                }
                
            }
        }
        bufferedReader.close();
        if(place<MAX_VOCABULARY_SIZE){
            String[] copy = Arrays.copyOf(vocArray, place);
            return copy;
        }
        return vocArray;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] CountsArray = new int[vocabulary.length][vocabulary.length];
        File file = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
        String line;
        while (((line=bufferedReader.readLine()) != null)){
            String[] tokens = line.trim().split("\\s+");
            for (int i=0 ; i < tokens.length-1 ; i++){
                String word1 = normalizeWord(tokens[i]);
                String word2 = normalizeWord(tokens[i+1]);
                int normal1 = findIndex(vocabulary, word1);
                int normal2 = findIndex(vocabulary, word2);
                if (normal1 != ELEMENT_NOT_FOUND && normal2 != ELEMENT_NOT_FOUND){
                    CountsArray[normal1][normal2]++;

                }
            }
        }
        bufferedReader.close();
        return CountsArray;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        File fileVoc = new File(fileName+VOC_FILE_SUFFIX);
        BufferedWriter bufferedWriterVoc = new BufferedWriter(new FileWriter(fileVoc));
        bufferedWriterVoc.write(mVocabulary.length + " " + "words"+ "\n");
        for (int i=0 ; i < mVocabulary.length ; i++){
            bufferedWriterVoc.write(i + "," + mVocabulary[i]+ "\n");
        }
        bufferedWriterVoc.close();
        File fileCounts = new File(fileName+COUNTS_FILE_SUFFIX);
        BufferedWriter bufferedWriterCount = new BufferedWriter(new FileWriter(fileCounts));
        for (int i=0 ; i < mVocabulary.length ; i++){
            for (int j=0 ; j < mVocabulary.length ; j++){
                if (mBigramCounts[i][j] != 0){
                    bufferedWriterCount.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                }
            }
        }
        bufferedWriterCount.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File fileVoc = new File(fileName+VOC_FILE_SUFFIX);
        BufferedReader bufferedReaderVoc = new BufferedReader(new FileReader(fileVoc));
        String[] line1 = (bufferedReaderVoc.readLine()).split("\\s+");
        int maxVocabulary =Integer.parseInt(line1[0]);
        mVocabulary = new String[maxVocabulary];
        String lineVoc;
        while ((lineVoc=bufferedReaderVoc.readLine()) != null){
            String[] lineArray = lineVoc.split("," , 2);
            mVocabulary[Integer.parseInt(lineArray[0])] = lineArray[1];
        }
        bufferedReaderVoc.close();
        File fileCount = new File(fileName+COUNTS_FILE_SUFFIX);
        BufferedReader bufferedReaderCount = new BufferedReader(new FileReader(fileCount));
        mBigramCounts = new int[mVocabulary.length][mVocabulary.length];
        String lineCount;
        while ((lineCount=bufferedReaderCount.readLine()) != null){
            String[] lineCountTimes = lineCount.split(":");
            String[] lineCountRowandColumn = lineCountTimes[0].split(",");
            mBigramCounts[Integer.parseInt(lineCountRowandColumn[0])][Integer.parseInt(lineCountRowandColumn[1])]=Integer.parseInt(lineCountTimes[1]);
        }
        bufferedReaderCount.close();
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.equals("")){
            return true;
        }
        String[] sentenceArray = sentence.split(" ");
        if (sentenceArray.length == 1){
            if (findIndex(mVocabulary,sentenceArray[0])!=ELEMENT_NOT_FOUND){
                return true;
            }
            return false;
        }
        for (int i=0 ; i < sentenceArray.length -1 ; i++){
            int word1idx = findIndex(mVocabulary,sentenceArray[i]);
            int word2idx = findIndex(mVocabulary,sentenceArray[i+1]);
            if (word1idx==ELEMENT_NOT_FOUND || word2idx ==ELEMENT_NOT_FOUND){
                return false;
            }
            if (mBigramCounts[word1idx][word2idx]==0){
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
