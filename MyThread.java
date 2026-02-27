package src;

import src.ArticlesParser.FileCreator;
import src.ArticlesParser.Organiser;
import src.ArticlesParser.Procceser;

import java.util.concurrent.BrokenBarrierException;

import static src.ArticlesDatabase.Database.*;

/**
 * My thread class
 */
public final class MyThread implements Runnable {
    public Integer ID;
    public Integer P;
    public static final String LOCK = "LOCK";

    /**
     * The constructor for MyThread class.
     *
     * @param ID - The ID of my thread
     * @param P - The number of threads
     */
    public MyThread(final Integer ID, final Integer P) {
        this.ID = ID;
        this.P = P;
    }

    /**
     * The main run method where I do all the needed steps.
     */
    @Override
    public void run() {
        Procceser.processArticles(articlesToGet, this);

        try {
            barrier.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }

        Organiser.organise(this);

        try {
            barrier.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }

        FileCreator.createSpecificFiles(this);
    }
}
