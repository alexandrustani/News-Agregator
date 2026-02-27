package src.ArticlesParser;

import src.ArticleJson.Article;
import src.MyThread;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static src.ArticlesDatabase.Database.articles;
import static src.ArticlesDatabase.Database.categories;
import static src.ArticlesDatabase.Database.categoriesToGet;
import static src.ArticlesDatabase.Database.duplicates;
import static src.ArticlesDatabase.Database.keywords;
import static src.ArticlesDatabase.Database.languages;
import static src.ArticlesDatabase.Database.languagesToGet;

/**
 * The class that creates the output files.
 */
public final class FileCreator {
    private FileCreator() {
        throw new AssertionError("not instantiable");
    }

    /**
     * This method creates all the needed files.
     * @param thread - the thread
     */
    public static void createSpecificFiles(final MyThread thread) {
        if (thread.ID != 0)
            return;

        writeKeywords();
        writeLanguages();
        writeCategories();
        writeReport();
        writeAllArticles();
    }

    /**
     * Method for creating all_articles.txt.
     */
    public static void writeAllArticles() {
        List<Article> allArticles = new ArrayList<>(articles.values());

        allArticles.sort((a1, a2) -> {
            String date1 = a1.getPublished() == null ? "" : a1.getPublished();
            String date2 = a2.getPublished() == null ? "" : a2.getPublished();

            int dateComp = date2.compareTo(date1);

            if (dateComp != 0)
                return dateComp;

            return a1.getUuid().compareTo(a2.getUuid());
        });

        List<String> articlesToWrite = new ArrayList<>();
        for (Article article : allArticles)
            articlesToWrite.add(article.getUuid() + " " + article.getPublished());

        writeToFile("all_articles", articlesToWrite);
    }

    /**
     * Method for creating keywords_count.txt.
     */
    public static void writeKeywords() {
        List<Map.Entry<String, AtomicInteger>> sortedList = new ArrayList<>(keywords.entrySet());

        sortedList.sort((e1, e2) -> {
            int count1 = e1.getValue().get();
            int count2 = e2.getValue().get();

            if (count1 != count2)
                return count2 - count1;

            return e1.getKey().compareTo(e2.getKey());
        });

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("keywords_count.txt"))) {
            for (Map.Entry<String, AtomicInteger> entry : sortedList) {
                writer.write(entry.getKey() + " " + entry.getValue().get());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method for creating all the languages .txt.
     */
    public static void writeLanguages() {
        for (String language : languagesToGet) {
            if (!languages.containsKey(language))
                continue;

            List<String> uuidsForLanguage = languages.get(language);
            Collections.sort(uuidsForLanguage);

            writeToFile(language, uuidsForLanguage);
        }
    }

    /**
     * Method for creating all the categories .txt.
     */
    public static void writeCategories() {
        for (String category : categoriesToGet) {
            if (!categories.containsKey(category))
                continue;

            List<String> uuidsForCategory = categories.get(category);

            Collections.sort(uuidsForCategory);
            writeToFile(category.replace(",", "")
                        .replace(" ", "_"), uuidsForCategory);
        }
    }

    /**
     * Method for creating the reports.txt
     */
    public static void writeReport() {
        List<String> reports = new ArrayList<>();

        reports.add("duplicates_found" + " - " + duplicates.get());
        reports.add("unique_articles" + " - " + articles.size());

        Map<String, Integer> authors = new HashMap<>();

        String newestDate = "";
        String newestUuid = "";
        String newestUrl = "";

        for (Article article : articles.values()) {
            if (article.getAuthor() != null) {
                authors.put(article.getAuthor(), authors.getOrDefault(article.getAuthor(), 0) + 1);
            }

            String currDate = article.getPublished();
            String currUuid = article.getUuid();
            String currUrl = article.getUrl();

            if (currDate == null)
                continue;

            if (newestDate.isEmpty()) {
                newestDate = currDate;
                newestUuid = currUuid;
                newestUrl = currUrl;
            } else if (currDate.compareTo(newestDate) > 0) {
                newestDate = currDate;
                newestUuid = currUuid;
                newestUrl = currUrl;
            } else if (currDate.equals(newestDate)) {
                if (currUuid.compareTo(newestUuid) < 0) {
                    newestDate = currDate;
                    newestUuid = currUuid;
                    newestUrl = currUrl;
                }
            }
        }

        Map.Entry<String, Integer> bestAuthor = authors.entrySet().iterator().next();
        for (Map.Entry<String, Integer> entry : authors.entrySet()) {
            if (bestAuthor == null || entry.getValue() > bestAuthor.getValue()) {
                bestAuthor = entry;
            } else if (entry.getValue().equals(bestAuthor.getValue())) {
                if (entry.getKey().compareTo(bestAuthor.getKey()) < 0) {
                    bestAuthor = entry;
                }
            }
        }

        Map.Entry<String, List<String>> bestCategory = extractTopLangOrCat(categories);
        Map.Entry<String, List<String>> bestLanguage = extractTopLangOrCat(languages);

        Map.Entry<String, AtomicInteger> topKeyword = keywords.entrySet().iterator().next();

        for (Map.Entry<String, AtomicInteger> entry : keywords.entrySet()) {
            if (entry.getValue().get() > topKeyword.getValue().get())
                topKeyword = entry;
            else if (entry.getValue().get() == topKeyword.getValue().get()) {
                if (entry.getKey().compareTo(topKeyword.getKey()) < 0)
                    topKeyword = entry;
            }
        }

        reports.add("best_author" + " - " + bestAuthor.getKey() + " " + bestAuthor.getValue());
        reports.add("top_language" + " - " + bestLanguage.getKey() + " " + bestLanguage.getValue().size());
        reports.add("top_category" + " - " + bestCategory.getKey().replace(",", "")
                .replace(" ", "_")
                + " " + bestCategory.getValue().size());
        reports.add("most_recent_article" + " - " + newestDate + " " + newestUrl);
        reports.add("top_keyword_en" + " - " + topKeyword.getKey() + " " + topKeyword.getValue());

        writeToFile("reports", reports);
    }

    /**
     * Determines the topic (language or category) with the highest number of associated articles.
     *
     * @param topics - a concurrent map where the key represents a topic
     *                  (e.g., language or category) and the value is the list of article UUIDs.
     * @return the map entry containing the top topic along with its associated article list.
     *         The returned entry is a direct reference to the entry inside the map.
     */
    public static Map.Entry<String, List<String>>
    extractTopLangOrCat(final ConcurrentHashMap<String, List<String>> topics) {
        Map.Entry<String, List<String>> bestTopic = topics.entrySet().iterator().next();

        for (Map.Entry<String, List<String>> topic : topics.entrySet()) {
            if (topic.getValue().size() > bestTopic.getValue().size()) {
                bestTopic = topic;

            } else if (topic.getValue().size() == bestTopic.getValue().size()) {
                if (topic.getKey().compareTo(bestTopic.getKey()) < 0) {
                    bestTopic = topic;
                }
            }
        }

        return bestTopic;
    }

    /**
     * Writes the information associated with a topic into a text file.
     *
     * @param topic - the topic name used as the output file name.
     * @param infoForTopic - the list of strings to write.
     */
    public static void writeToFile(final String topic, final List<String> infoForTopic) {
        String fileName = topic + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String info : infoForTopic) {
                writer.write(info);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
