import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

/**
 * 图书实体类：一个 Book 对象就代表一本书。
 *
 * 此类只负责保存一本书的信息，并提供读取、修改这些信息的方法。
 * 真正把图书数据写入文件、从文件读取数据的工作由 BookManager 完成。
 *
 * implements Comparable<Book> 表示 Book 对象可以互相比较，能够按“自然顺序”排序。
 * 本类规定自然顺序为：按图书编号从小到大排序。
 */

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

    //field 为“编号/书名/作者/出版社/出版日期/类别/价格” asc表示为true时表示升序
    public static Comparator<Book> comparator(String field, boolean asc) {
        Comparator<Book> c = null; // c 用来保存最终选中的比较器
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
