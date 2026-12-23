import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

public class BookManager {
    private final List<Book> books = new ArrayList<>();
    private final Path filePath;

    public BookManager(String filename) {
        this.filePath = Paths.get(filename);
    }

    public List<Book> getBooks() {
        return books;
    }
    public void load() throws IOException{
        books.clear();
        if (!Files.exists(filePath)) {
            return;
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        for (String line : lines) {
            if(line.trim().isEmpty()) continue;
            try {
                String[] p = line.split("\\|", -1);
                if (p.length < 7) continue;

                int id = Integer.parseInt(p[0].trim());
                String title = p[1];
                String author = p[2];
                String house = p[3];
                LocalDate date = p[4].isEmpty() ? null : LocalDate.parse(p[4]);
                String category = p[5];
                Double price = p[6].isEmpty() ? null : Double.parseDouble(p[6]);
                String intro = p.length > 7 ? String.join("|", Arrays.copyOfRange(p, 7, p.length)) : "";
                intro = intro.replace("\\n", "\n");

                books.add(new Book(id, title, author, house, date, intro, category, price));
            } catch (Exception e) {
                System.err.println("跳过无效行:" + line);
            }
        }
    }

    public String safe(String s) {
        if(s == null) return "";
        return s.replace("|","/");
    }

    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Book b : books) {
            String intro = b.getIntro() == null ? "" : b.getIntro().replace("\r", "").replace("\n","\\n");
            lines.add(String.join("|", String.valueOf(b.getId()),
                    safe(b.getBookTitle()),
                    safe(b.getAuthor()),
                    safe(b.getPublishingHouse()),
                    b.getPublishingDate() == null ? "" : b.getPublishingDate().toString(),
                    safe(b.getCategory()),
                    b.getPrice() == null ? "" : b.getPrice().toString(),
                    intro
                    ));
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public Book findById(int id) {
        for(Book b : books)
            if (b.getId() == id) return b;
        return null;
    }

    public void addBook(Book b) {
        books.add(b);
    }
    public boolean upDateBook(Book b) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == b.getId()) {
                books.set(i, b);
                return true;
            }
        }
        return false;
    }
    public boolean deleteById(int id) {
        for (int i = 0; i < books.size();i++) {
            if (books.get(i).getId() == id) {
                books.remove(i);
                return true;
            }
        }
        return false;
    }
    public boolean contains(String s1, String s2) {
        return s1 != null && s1.toLowerCase().contains(s2);
    }
    public List<Book> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        if (k.isEmpty()) return new ArrayList<>(books);

        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (contains(b.getBookTitle(), k) || contains(b.getAuthor(), k) || contains(b.getPublishingHouse(), k) || contains(b.getCategory(), k) || String.valueOf(b.getId()).contains(k))
                result.add(b);
        }
        return result;
    }

    public void sort(Comparator<Book> comparator) {
        Collections.sort(books, comparator);
    }
}
