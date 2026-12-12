import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class PlagiarismChecker {
    public static String readFile(String path) {
        try {
            File myObj = new File(path);
            Scanner myReader = new Scanner(myObj);
            String text = "";
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                text = text + data + " ";
            }
            myReader.close();
            return text;
        } catch (FileNotFoundException e) {
            return null;
        }
    }
    public static void writeFile(String path, String text) {
        try {
            PrintWriter writer = new PrintWriter(new File(path));
            writer.print(text);
            writer.close();
        } catch (FileNotFoundException e) {
            System.out.println("Cannot write file: " + path);
        }
    }
    public static String cleanText(String text) {
        text = text.toLowerCase();
        text = text.replace(".", " ");
        text = text.replace(",", " ");
        text = text.replace("!", " ");
        text = text.replace("?", " ");
        text = text.replace(";", " ");
        text = text.replace(":", " ");
        text = text.replace("\"", " ");
        text = text.replace("'", " ");
        text = text.replace("(", " ");
        text = text.replace(")", " ");
        text = text.replace("\t", " ");
        return text;
    }
    public static boolean isStopWord(String word, String[] stopWords) {
        for (int i = 0; i < stopWords.length; i++) {
            if (stopWords[i].equals(word)) {
                return true;
            }
        }
        return false;
    }
    public static ArrayList<String> getWords(String text, String[] stopWords, boolean useStopWords) {
        String[] parts = cleanText(text).split(" ");
        ArrayList<String> words = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("")) {
                continue;
            }
            if (useStopWords && isStopWord(parts[i], stopWords)) {
                continue;
            }
            words.add(parts[i]);
        }
        return words;
    }
    public static boolean isInList(String item, ArrayList<String> list) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(item)) {
                return true;
            }
        }
        return false;
    }

    public static ArrayList<String> getUniqueWords(ArrayList<String> words) {
        ArrayList<String> unique = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            if (!isInList(words.get(i), unique)) {
                unique.add(words.get(i));
            }
        }
        return unique;
    }
    public static ArrayList<String> makeNGrams(ArrayList<String> words, int n) {
        ArrayList<String> grams = new ArrayList<>();
        for (int i = 0; i + n <= words.size(); i++) {
            String gram = words.get(i);
            for (int j = i + 1; j < i + n; j++) {
                gram = gram + " " + words.get(j);
            }
            if (!isInList(gram, grams)) {
                grams.add(gram);
            }
        }
        return grams;
    }

    public static ArrayList<String> getCommon(ArrayList<String> a, ArrayList<String> b) {
        ArrayList<String> common = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            if (isInList(a.get(i), b)) {
                common.add(a.get(i));
            }
        }
        return common;
    }

    public static double jaccard(int common, int union) {
        if (union == 0) {
            return 0;
        }
        return (double) common / union;
    }

    public static int countWord(String word, ArrayList<String> words) {
        int count = 0;
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).equals(word)) {
                count++;
            }
        }
        return count;
    }

    public static ArrayList<String> findTopKeywords(ArrayList<String> common, ArrayList<String> wordsA,
                                                    ArrayList<String> wordsB, int limit) {
        ArrayList<String> top = new ArrayList<>();
        boolean[] used = new boolean[common.size()];
        for (int round = 0; round < limit && round < common.size(); round++) {
            int bestIndex = -1;
            int bestTotal = -1;
            for (int i = 0; i < common.size(); i++) {
                int total = countWord(common.get(i), wordsA) + countWord(common.get(i), wordsB);
                if (!used[i] && total > bestTotal) {
                    bestTotal = total;
                    bestIndex = i;
                }
            }
            used[bestIndex] = true;
            top.add(common.get(bestIndex));
        }
        return top;
    }

    public static String percent(double fraction) {
        int hundredths = (int) (fraction * 10000 + 0.5);
        int part = hundredths % 100;
        String partText = "" + part;
        if (part < 10) {
            partText = "0" + partText;
        }
        return (hundredths / 100) + "." + partText + "%";
    }

    public static String getVerdict(double fraction) {
        if (fraction > 0.50) {
            return "HIGH SIMILARITY";
        } else if (fraction >= 0.20) {
            return "MODERATE SIMILARITY";
        } else {
            return "LOW SIMILARITY";
        }
    }

    public static String getNote(ArrayList<String> wordsA, ArrayList<String> wordsB) {
        if (wordsA.size() == 0 || wordsB.size() == 0) {
            return "Note: at least one document is empty, so there is nothing to compare.\n";
        } else if (wordsA.size() < 3 || wordsB.size() < 3) {
            return "Note: a document has fewer than 3 words, so 3-grams cannot be made. "
                 + "The verdict uses unique word similarity.\n";
        }
        return "";
    }

    public static String buildPhraseSection(ArrayList<String> matched) {
        String section = "--- MATCHED PHRASES (3-GRAMS) ---\n";
        if (matched.size() == 0) {
            return section + "(no matching phrases)\n";
        }
        for (int i = 0; i < matched.size(); i++) {
            section = section + (i + 1) + ". \"" + matched.get(i) + "\"\n";
        }
        return section;
    }

    public static String buildKeywordSection(ArrayList<String> top, ArrayList<String> wordsA, ArrayList<String> wordsB) {
        String section = "--- SHARED KEYWORDS (TOP FREQUENCY) ---\n";
        if (top.size() == 0) {
            return section + "(no shared keywords)\n";
        }
        for (int i = 0; i < top.size(); i++) {
            section = section + "- " + top.get(i) + " (A: " + countWord(top.get(i), wordsA)
                    + ", B: " + countWord(top.get(i), wordsB) + ")\n";
        }
        return section;
    }

    public static String analyze(String nameA, String textA, String nameB, String textB,
                                 String[] stopWords, boolean useStopWords) {
        ArrayList<String> wordsA = getWords(textA, stopWords, useStopWords);
        ArrayList<String> wordsB = getWords(textB, stopWords, useStopWords);


        ArrayList<String> uniqueA = getUniqueWords(wordsA);
        ArrayList<String> uniqueB = getUniqueWords(wordsB);
        ArrayList<String> commonWords = getCommon(uniqueA, uniqueB);
        int unionWords = uniqueA.size() + uniqueB.size() - commonWords.size();
        double wordSimilarity = jaccard(commonWords.size(), unionWords);


        ArrayList<String> gramsA = makeNGrams(wordsA, 3);
        ArrayList<String> gramsB = makeNGrams(wordsB, 3);
        ArrayList<String> commonGrams = getCommon(gramsA, gramsB);
        int unionGrams = gramsA.size() + gramsB.size() - commonGrams.size();
        double gramSimilarity = jaccard(commonGrams.size(), unionGrams);


        String verdict = getVerdict(gramSimilarity);
        if (wordsA.size() < 3 || wordsB.size() < 3) {
            verdict = getVerdict(wordSimilarity);
        }

        String report = "=== PLAGIARISM & SIMILARITY REPORT ===\n";
        report = report + "Document A: " + nameA + " (" + wordsA.size() + " words)\n";
        report = report + "Document B: " + nameB + " (" + wordsB.size() + " words)\n\n";
        report = report + "--- SIMILARITY METRICS ---\n";
        report = report + "Unique Word Similarity (Jaccard):   " + percent(wordSimilarity)
                + " (" + commonWords.size() + " / " + unionWords + " unique words)\n";
        report = report + "3-Gram Phrase Similarity (Jaccard): " + percent(gramSimilarity)
                + " (" + commonGrams.size() + " / " + unionGrams + " phrases)\n";
        report = report + "Overall Risk Verdict:               " + verdict + "\n";
        report = report + getNote(wordsA, wordsB) + "\n";
        report = report + buildPhraseSection(commonGrams) + "\n";
        report = report + buildKeywordSection(findTopKeywords(commonWords, wordsA, wordsB, 5), wordsA, wordsB);
        return report;
    }


    public static boolean runTest(String folder, String[] stopWords) {
        String textA = readFile(folder + "/doc_a.txt");
        String textB = readFile(folder + "/doc_b.txt");
        boolean useStopWords = new File(folder + "/use_stopwords.txt").exists();

        String report = analyze("doc_a.txt", textA, "doc_b.txt", textB, stopWords, useStopWords);
        writeFile(folder + "/report_output.txt", report);

        String actual = readFile(folder + "/report_output.txt");
        String expected = readFile(folder + "/expected_output.txt");
        boolean passed = actual.equals(expected);
        System.out.println((passed ? "PASS  " : "FAIL  ") + folder);
        return passed;
    }

    public static void runAllTests(String[] stopWords) {
        int passed = 0;
        int total = 0;
        int number = 1;
        while (new File("tests/test" + (number < 10 ? "0" : "") + number + "/doc_a.txt").exists()) {
            total++;
            if (runTest("tests/test" + (number < 10 ? "0" : "") + number, stopWords)) {
                passed++;
            }
            number++;
        }
        System.out.println("\nResult: " + passed + " / " + total + " tests passed");
    }

    public static void main(String[] args) {
        String[] stopWords = {"the", "is", "at", "which", "a", "an", "and", "of", "to"};

        if (args.length >= 1 && args[0].equals("--test")) {
            runAllTests(stopWords);
            return;
        }

        String fileA = "doc_a.txt";
        String fileB = "doc_b.txt";
        String reportFile = "report_output.txt";
        if (args.length >= 3) {
            fileA = args[0];
            fileB = args[1];
            reportFile = args[2];
        }
        boolean useStopWords = args.length >= 4 && args[3].equals("stopwords");

        String textA = readFile(fileA);
        String textB = readFile(fileB);
        if (textA == null || textB == null) {
            System.out.println("Error: input file not found.");
            return;
        }

        String report = analyze(fileA, textA, fileB, textB, stopWords, useStopWords);
        System.out.print(report);
        writeFile(reportFile, report);
    }
}
