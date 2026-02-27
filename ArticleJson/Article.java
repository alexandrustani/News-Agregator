package src.ArticleJson;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * The class for an Article with the needed information.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Article {
    private String uuid;
    private String title;
    private String author;
    private String url;
    private String text;
    private String published;
    private String language;
    private List<String> categories;

    public Article() {
    }

    /**
     * Constructor for an Article.
     *
     * @param uuid - uuid of the Article.
     * @param title - title of the Article.
     * @param author - author of the Article.
     * @param url - url of the Article.
     * @param text - the text from the Article.
     * @param published - published year of the Article
     * @param language - the language of the Article
     * @param categories - the categories of the Article
     */
    public Article(final String uuid, final String title, final String author,
                   final String url, final String text, final String published,
                   final String language, final List<String> categories) {
        this.uuid = uuid;
        this.title = title;
        this.author = author;
        this.url = url;
        this.text = text;
        this.published = published;
        this.language = language;
        this.categories = categories;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(final String uuid) {
        this.uuid = uuid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(final String author) {
        this.author = author;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public String getText() {
        return text;
    }

    public void setText(final String text) {
        this.text = text;
    }

    public String getPublished() {
        return published;
    }

    public void setPublished(final String published) {
        this.published = published;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(final List<String> categories) {
        this.categories = categories;
    }
}