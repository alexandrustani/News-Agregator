package src.ArticlesParser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import src.ArticleJson.Article;
import src.MyThread;

import static src.ArticlesDatabase.Database.articles;
import static src.ArticlesDatabase.Database.articlesToGet;
import static src.ArticlesDatabase.Database.bannedTitles;
import static src.ArticlesDatabase.Database.bannedUuids;
import static src.ArticlesDatabase.Database.duplicates;
import static src.ArticlesDatabase.Database.titleToUuids;

/**
 * The class that handles the Processing of Articles from the given list.
 */
public final class Procceser {
    private Procceser() {
        throw new AssertionError("not instantiable");
    }

    /**
     * The method which reads and converts all the Articles from a JSON file.
     *
     * @param jsonFilePath - the needed path from which we extract the Articles.
     * @throws IOException if a given file doesn't exist.
     */
    public static void loadArticlesStreaming(final String jsonFilePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonFactory factory = mapper.getFactory();

        try (JsonParser parser = factory.createParser(new File(jsonFilePath))) {
            if (parser.nextToken() != JsonToken.START_ARRAY)
                throw new RuntimeException();

            while (parser.nextToken() != JsonToken.END_ARRAY) {
                if (parser.getCurrentToken() == JsonToken.START_OBJECT) {
                    Article currentArticle = mapper.readValue(parser, Article.class);
                    processArticle(currentArticle);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Checks if the article is a duplicate or not.
     *
     * @param article - the given Article to check
     */
    public static void processArticle(final Article article) {
        synchronized (MyThread.LOCK) {
            if (bannedUuids.contains(article.getUuid())
                    || bannedTitles.contains(article.getTitle())) {
                duplicates.incrementAndGet();
                return;
            }

            if (articles.containsKey(article.getUuid())) {
                articles.remove(article.getUuid());
                titleToUuids.remove(article.getTitle());

                duplicates.addAndGet(2);

                bannedUuids.add(article.getUuid());
                bannedTitles.add(article.getTitle());

                return;
            }

            if (titleToUuids.containsKey(article.getTitle())) {
                articles.remove(titleToUuids.get(article.getTitle()));
                titleToUuids.remove(article.getTitle());

                duplicates.addAndGet(2);

                bannedUuids.add(article.getUuid());
                bannedTitles.add(article.getTitle());

                return;
            }

            articles.put(article.getUuid(), article);
            titleToUuids.put(article.getTitle(), article.getUuid());
        }
    }

    /**
     * The main method of this class where each thread loads it's given articles from his chunk.
     *
     * @param articles - the list of Articles paths.
     * @param thread - the given thread.
     */
    public static void processArticles(final List<String> articles, final MyThread thread) {
        int N = articlesToGet.size();
        int start = (int) (thread.ID * (double) N / thread.P);
        int end = (int) Math.min(((thread.ID + 1) * (double) N / thread.P), N);

        for (int i = start; i < end; i++) {
            try {
                loadArticlesStreaming(articles.get(i));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
