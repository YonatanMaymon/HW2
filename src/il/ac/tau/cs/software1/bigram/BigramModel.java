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

    //////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    //////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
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
     * 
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

    //////////////////////////////////////
    // Questions 1 - 5: implement these
    //////////////////////////////////////

    /*
     * takes a file name and returns the vocabulary
     * of that file: an array of all the different legal words in it, in their
     * normalized form
     * 
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];
        int head = 0;
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            String[] words = line.trim().split("\\s+");
            for (String word : words) {
                String token = normalizeWord(word);
                boolean isValidToken = token != null && head < MAX_VOCABULARY_SIZE;
                if (isValidToken && findIndex(vocabulary, token) == ELEMENT_NOT_FOUND)
                    vocabulary[head++] = token;
            }
        }
        bufferedReader.close();
        return Arrays.copyOf(vocabulary, head);
    }

    /*
     * takes a file name and a vocabulary, and returns a
     * two-dimensional array with the bigram counts of the file
     * 
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line;
        int n = vocabulary.length;
        int[][] countsArray = new int[n][n];
        while ((line = bufferedReader.readLine()) != null) {
            String[] words = line.trim().split("\\s+");

            int currentTokenIndex = ELEMENT_NOT_FOUND;
            for (String word : words) {
                String token = normalizeWord(word);
                int nextTokenIndex = findIndex(vocabulary, token);
                if (nextTokenIndex != ELEMENT_NOT_FOUND && currentTokenIndex != ELEMENT_NOT_FOUND) {
                    countsArray[currentTokenIndex][nextTokenIndex]++;
                }
                currentTokenIndex = nextTokenIndex;

            }

        }
        bufferedReader.close();
        return countsArray;
    }

    /*
     * takes a file name without a suffix, and saves the model into
     * two text files: the vocabulary into fileName.voc, and the counts into
     * fileName.counts
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        String vocText = vocToString();
        writeToFile(fileName + VOC_FILE_SUFFIX, vocText);
        String countsText = countsToString();
        writeToFile(fileName + COUNTS_FILE_SUFFIX, countsText);
    }

    private String countsToString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts.length; j++) {
                if (mBigramCounts[i][j] != 0)
                    sb.append(i + "," + j + ":" + mBigramCounts[i][j] + System.lineSeparator());
            }

        }
        return sb.toString();
    }

    private String vocToString() {
        StringBuilder sb = new StringBuilder(mVocabulary.length
                + " words" + System.lineSeparator());
        for (int i = 0; i < mVocabulary.length; i++) {
            sb.append(i + "," + mVocabulary[i] + System.lineSeparator());
        }
        return sb.toString();
    }

    private void writeToFile(String fileName, String text) throws IOException {
        File file = new File(fileName);
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file));
        bufferedWriter.write(text);
        bufferedWriter.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        int n = fileToVoc(fileName + VOC_FILE_SUFFIX);
        fileToCounts(fileName + COUNTS_FILE_SUFFIX, n);
    }

    private int fileToVoc(String fileName) throws IOException {
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line = bufferedReader.readLine();
        int n = Integer.parseInt(line.split(" ")[0]);
        mVocabulary = new String[n];
        for (int i = 0; i < n; i++) {
            line = bufferedReader.readLine();
            mVocabulary[i] = line.split(",", 2)[1];
        }
        bufferedReader.close();
        return n;
    }

    private void fileToCounts(String fileName, int n) throws IOException {
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line;
        mBigramCounts = new int[n][n];
        while ((line = bufferedReader.readLine()) != null) {
            String[] data = line.split("[,:]");
            int i = Integer.parseInt(data[0]);
            int j = Integer.parseInt(data[1]);
            int counts = Integer.parseInt(data[2]);
            mBigramCounts[i][j] = counts;
        }
        bufferedReader.close();
    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty())
            return true;
        String[] words = sentence.split(" ");
        int thisIndex = ELEMENT_NOT_FOUND;
        for (String word : words) {
            int nextIndex = findIndex(mVocabulary, word);
            if (nextIndex == ELEMENT_NOT_FOUND)
                return false;
            if (thisIndex != ELEMENT_NOT_FOUND && mBigramCounts[thisIndex][nextIndex] == 0) {
                return false;
            }
            thisIndex = nextIndex;
        }
        return true;
    }

    //////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    //////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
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
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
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
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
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
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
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
