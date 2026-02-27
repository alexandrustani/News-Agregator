package src;

import src.ArticlesDatabase.Database;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.stream.Collectors;

import static src.ArticlesDatabase.Database.inputParent;
import static src.ArticlesDatabase.Database.inputs;
import static src.ArticlesDatabase.Database.articlesToGet;
import static src.ArticlesDatabase.Database.languagesToGet;
import static src.ArticlesDatabase.Database.barrier;
import static src.ArticlesDatabase.Database.categoriesToGet;
import static src.ArticlesDatabase.Database.englishLinkingWords;

/**
 * Entry point of the News Aggregator application.
 */
public class Main {
    /**
     * Loads all the information from a File.
     *
     * @param filePath - the path of the file to read.
     * @return a list of processed lines (header removed, trimmed, empty lines filtered).
     * @throws IOException if the file cannot be read.
     */
    public static List<String> loadDataFromFile(final String filePath) throws IOException {
        File file = new File(filePath);
        List<String> allLines = Files.readAllLines(file.toPath());
        inputParent = file.getParentFile();

        return allLines.stream()
                .skip(1)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Loads all the information from a file located inside a given directory.
     *
     * @param filePath - the relative path of the file inside {@code directory}.
     * @param directory - the directory where the file is located.
     * @return a list of processed lines.
     * @throws IOException if the file cannot be read.
     */
    public static List<String> loadDataFromFileWithParentDirect(final String filePath,
                                                                final File directory) throws IOException {
        File file = new File(directory, filePath);
        List<String> allLines = Files.readAllLines(file.toPath());

        return allLines.stream()
                .skip(1)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Load the main files given in the arg line.
     *
     * @param args - the command-line arguments.
     * @throws RuntimeException if the arguments are invalid or files cannot be read.
     */
    public static void loadMainArgs(final String[] args) {
        if (args.length < 3) {
            throw new RuntimeException();
        }

        String articlesFile = args[1];
        String inputFile = args[2];

        articlesToGet = new ArrayList<>();
        inputs = new ArrayList<>();

        try {
            articlesToGet = loadDataFromFile(articlesFile);
            inputs = loadDataFromFile(inputFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts the article paths from relative paths to absolute normalized paths,
     * based on the directory of the article list file.
     *
     * @param articlesFilePath - the path to the file containing the list of article paths.
     */
    public static void resolveAndNormalizeArticlePaths(final String articlesFilePath) {
        if (articlesToGet == null || articlesToGet.isEmpty()) {
            return;
        }

        Path articlesDirectory = Paths.get(articlesFilePath).getParent();
        List<String> resolvedPaths = new ArrayList<>();

        for (String relativePath : articlesToGet) {
            Path fullPath = articlesDirectory.resolve(relativePath).normalize();
            resolvedPaths.add(fullPath.toString());
        }

        articlesToGet = resolvedPaths;
    }

    /**
     * Loads the three types of auxiliary input files.
     *
     * @throws RuntimeException if the required inputs are missing or cannot be read.
     */
    public static void loadInputFiles() {
        if (inputs == null || inputs.size() < 3) {
            throw new RuntimeException();
        }

        try {
            languagesToGet = loadDataFromFileWithParentDirect(inputs.get(0), inputParent);
            categoriesToGet = loadDataFromFileWithParentDirect(inputs.get(1), inputParent);
            englishLinkingWords = loadDataFromFileWithParentDirect(inputs.get(2), inputParent);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Program entry point.
     *
     * @param args - command-line arguments.
     */
    public static void main(final String[] args) {
        Database.init();

        int nrOfThreads = Integer.parseInt(args[0]);
        String articlesFilePath = args[1];

        barrier = new CyclicBarrier(nrOfThreads);

        loadMainArgs(args);
        resolveAndNormalizeArticlePaths(articlesFilePath);
        loadInputFiles();

        Thread[] threads = new Thread[nrOfThreads];
        for (int i = 0; i < nrOfThreads; i++) {
            threads[i] = new Thread(new MyThread(i, nrOfThreads));
            threads[i].start();
        }

        for (int i = 0; i < nrOfThreads; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        Database.clear();
    }
}
