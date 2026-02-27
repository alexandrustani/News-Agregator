package src.ArticlesDatabase;

import src.ArticleJson.Article;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The class that contains all the needed variables for each step.
 */
public final class Database {
    private Database() {
        throw new AssertionError("not instantiable");
    }

    public static List<String> articlesToGet;
    public static List<String> inputs;
    public static List<String> englishLinkingWords;
    public static List<String> languagesToGet;
    public static List<String> categoriesToGet;
    public static CyclicBarrier barrier;
    public static File inputParent;
    public static ConcurrentHashMap<String, Article> articles;
    public static ConcurrentHashMap<String, List<String>> categories;
    public static ConcurrentHashMap<String, List<String>> languages;
    public static ConcurrentHashMap<String, String> titleToUuids;
    public static AtomicInteger duplicates;
    public static ConcurrentHashMap<String, AtomicInteger> keywords;
    public static Set<String> bannedUuids;
    public static Set<String> bannedTitles;

    /**
     * Initiate all the variables.
     */
    public static void init() {
        articlesToGet = new ArrayList<>();
        inputs = new ArrayList<>();
        englishLinkingWords = new ArrayList<>();
        languagesToGet = new ArrayList<>();
        categoriesToGet = new ArrayList<>();
        bannedUuids = new HashSet<>();
        bannedTitles = new HashSet<>();
        duplicates = new AtomicInteger(0);
        keywords = new ConcurrentHashMap<>();
        articles = new ConcurrentHashMap<>();
        categories = new ConcurrentHashMap<>();
        languages = new ConcurrentHashMap<>();
        titleToUuids = new ConcurrentHashMap<>();
    }

    /**
     * Clears the information.
     */
    public static void clear() {
        articlesToGet.clear();
        inputs.clear();
        englishLinkingWords.clear();
        languagesToGet.clear();
        categoriesToGet.clear();
        barrier.reset();
        inputParent = null;
        articles.clear();
        categories.clear();
        languages.clear();
        titleToUuids.clear();
        duplicates.set(0);
        keywords.clear();
        bannedUuids.clear();
        bannedTitles.clear();
    }
}
