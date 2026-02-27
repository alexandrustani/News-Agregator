package src.ArticlesParser;

import src.ArticleJson.Article;
import src.MyThread;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static src.ArticlesDatabase.Database.*;

/**
 * The class that organizes the articles on categories, languages and takes the keywords.
 */
public final class Organiser {
    private Organiser() {
        throw new AssertionError("not instantiable");
    }

    /**
     * The function were use the given thread ID to extract informations
     *      from a given chunk of articles from the main list.
     * @param thread - given thread that takes it's needed informations.
     */
    public static void organise(final MyThread thread) {
        List<Article> articleList = new ArrayList<>(articles.values());

        articleList.sort(Comparator.comparing(Article::getUuid));

        int totalArticles = articleList.size();
        int partStart = (int) (thread.ID * (double) totalArticles / thread.P);
        int partEnd = (int) Math.min(((thread.ID + 1) * (double) totalArticles / thread.P), totalArticles);

        for (int i = partStart; i < partEnd; i++) {
            Article art = articleList.get(i);
            String uuid = art.getUuid();

            Set<String> distinctCats = new HashSet<>(art.getCategories());

            for (String cat : distinctCats)
                if (categoriesToGet.contains(cat))
                    categories.compute(cat, (k, list) -> {
                        if (list == null)
                            list = new ArrayList<>();

                        list.add(uuid);
                        return list;
                    });

            String lang = art.getLanguage();
            if (languagesToGet.contains(lang))
                languages.compute(lang, (k, list) -> {
                    if (list == null)
                        list = new ArrayList<>();

                    list.add(uuid);
                    return list;
                });

            if (lang != null && lang.equals("english")) {
                String text = art.getText();

                if (text == null)
                    continue;

                String[] tokens = text.split("\\s+");
                List<String> wordsProcessedInThisArticle = new ArrayList<>();

                for (String word : tokens) {
                    String cleanWord = word.toLowerCase().replaceAll("[^a-z]", "");

                    if (cleanWord.isEmpty())
                        continue;

                    if (englishLinkingWords.contains(cleanWord))
                        continue;

                    if (wordsProcessedInThisArticle.contains(cleanWord))
                        continue;

                    wordsProcessedInThisArticle.add(cleanWord);

                    keywords.compute(cleanWord, (k, v) -> {
                        if (v == null)
                            v = new AtomicInteger(0);

                        v.incrementAndGet();
                        return v;
                    });
                }
            }
        }
    }
}