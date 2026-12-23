import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

public class Book implements Comparable<Book>{
    private int id; //书籍编号
    private String bookTitle; //书籍名
    private String author; //书籍作者
    private String publishingHouse; //出版社
    private LocalDate publishingDate; //出版日期
    private String intro; //书籍简介
    private String category; //类别
    private Double price; //价格

    public Book(int id, String bookTitle, String author, String publishingHouse, LocalDate publishingDate, String intro, String category, Double price) {
        this.id = id;
        this.bookTitle = bookTitle;
        this.author = author;
        this.publishingHouse = publishingHouse;
        this.publishingDate = publishingDate;
        this.intro = intro;
        this.category = category;
        this.price = price;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getId(){
        return id;
    }
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    public String getBookTitle() {
        return bookTitle;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public String getAuthor() {
        return author;
    }
    public void setPublishingHouse(String publishingHouse) {
        this.publishingHouse = publishingHouse;
    }
    public String getPublishingHouse() {
        return publishingHouse;
    }
    public void setPublishingDate(LocalDate publishingDate) {
        this.publishingDate = publishingDate;
    }
    public LocalDate getPublishingDate() {
        return publishingDate;
    }
    public void setIntro(String intro) {
        this.intro = intro;
    }
    public String getIntro() {
        return intro;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public String getCategory() {
        return category;
    }
    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }



    @Override
    public int compareTo(Book o) {
        if (o == null)
            return 1;
        return Integer.compare(this.id, o.id);
    }

    public static final Comparator<Book> BY_ID = Comparator.comparingInt(Book::getId);
    public static final Comparator<Book> BY_TITTLE = Comparator.comparing(Book::getBookTitle, Comparator.nullsLast(String::compareTo));
    public static final Comparator<Book> BY_AUTHOR = Comparator.comparing(Book::getAuthor, Comparator.nullsLast(String::compareTo));
    public static final Comparator<Book> BY_PUBLISHING_HOUSE = Comparator.comparing(Book::getPublishingHouse, Comparator.nullsLast(String::compareTo));
    public static final Comparator<Book> BY_DATE = Comparator.comparing(Book::getPublishingDate, Comparator.nullsLast(LocalDate::compareTo));
    public static final Comparator<Book> BY_CATEGORY = Comparator.comparing(Book::getCategory, Comparator.nullsLast(String::compareTo));
    public static final Comparator<Book> BY_PRICE = Comparator.comparing(Book::getPrice, Comparator.nullsLast(Double::compareTo));

    //field 为“编号/书名/作者/出版社/出版日期/类别/价格”
    public static Comparator<Book> comparator(String field, boolean asc) {
        Comparator<Book> c = null;
        switch (field) {
            case "书名": c = BY_TITTLE;break;
            case "作者": c = BY_AUTHOR;break;
            case "出版社": c = BY_PUBLISHING_HOUSE;break;
            case "出版日期": c = BY_DATE;break;
            case "类别": c = BY_CATEGORY;break;
            case "价格": c = BY_PRICE;break;
            case "书籍编号": c = BY_ID; break;
            default: c = BY_ID;
        }
            return asc ? c : Objects.requireNonNull(c).reversed();
    }
    @Override
    public String toString(){
        return id + "|" + bookTitle + "|" + author + "|" + publishingHouse + "|" + publishingDate + "|" + category + "|" + price + "|" + intro;
    }
}
