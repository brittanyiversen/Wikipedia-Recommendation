package org.example;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.io.IOException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

//-----------------------------------------------------------//

public class WikiPage {
    private final String url;
    private final String title;
    private final Main.HTCount freq;
    private final int totalTerms;

    private static final Set<String> STOP = new HashSet<>();
    static {
        String[] s = ("a an the and or but if then else when at by for in of on to from as is are was were be been being " +
                "that this these those it its into with about after before between during over under again further once do does did doing " +
                "can could should would may might must will just not no nor so too very than such also both same other some any each few more most own " +
                "s t re ll d m ve y").split("\\s+");
        for (String w : s) STOP.add(w);
    }

    // strip and keep lowercase and spaces
    private static final Pattern NON_ALPHA = Pattern.compile("[^a-z ]+");

    public WikiPage(String url) throws IOException {
        this.url = url;

        // grab the page html with jsoup
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (class project)")
                .timeout(20_000)
                .get();

        // page title
        this.title = Optional.ofNullable(doc.title()).orElse(url);

        // use main article body
        Element content = doc.selectFirst("#mw-content-text");
        String text = (content != null ? content.text() : doc.body().text()); // use body if it doesnt work

        // drop citation markers
        text = text.replaceAll("\\[\\d+\\]", " ");
        // lowercase + remove anything not a-z or space
        text = NON_ALPHA.matcher(text.toLowerCase()).replaceAll(" ");

        // split on whitespace into tokens
        String[] tokens = text.trim().split("\\s+");

        // build frequency table with HT
        Main.HTCount table = new Main.HTCount();
        int total = 0;

        //create HT + ignore very short words
        for (String w : tokens) {
            if (w.length() < 3) continue;      // too short
            if (STOP.contains(w)) continue;
            table.addOne(w);                    // count this token
            total++;                            // track total tokens kept
        }

        this.freq = table;
        this.totalTerms = total;
    }

    //gets
    public String getUrl() { return url; }
    public String getTitle() { return title; }
    public Main.HTCount getFrequencies() { return freq; }
    public int getTotalTerms() { return totalTerms; }

    public double tf(String token) {
        if (totalTerms == 0) return 0.0;
        int c = freq.getCount(token);
        return c == 0 ? 0.0 : (double) c / totalTerms;
    }

    @Override public String toString() { return title; }
}
