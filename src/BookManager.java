import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

/*
 * 图书管理类：负责管理内存中的全部图书，负责管理 data.txt 文件
 * 它主要完成两类工作：
 * 1. 对图书集合进行增、删、改、查、排序；
 * 2. 把图书列表保存到文本文件，或从文本文件恢复图书列表。
*/

public class BookManager {
    private final List<Book> books = new ArrayList<>(); // 用来保存全部图书的列表。
    private final Path filePath; // 数据文件的路径。构造 BookManager 时传入文件名，再保存到这个字段。

    // Paths.get 把普通字符串转换成 Path 对象。
    // 若 filename 是相对路径，它会相对于程序运行时的工作目录来查找文件。
    public BookManager(String filename) {
        this.filePath = Paths.get(filename);
    }

    public List<Book> getBooks() {
        return books;
    }

    /**
     * 从文件中读取全部图书数据，并覆盖当前内存中的图书列表。
     *
     * 文件不存在时不会报错，只会让列表保持为空。
     * 文件中的每一行代表一本书，字段之间用 | 分隔。
     *
     * @throws IOException 读取文件失败时抛出，例如文件被占用或没有读取权限
     */

    public void load() throws IOException{
        books.clear(); // 先清空当前内存中的旧数据，准备重新加载文件中的数据。
        if (!Files.exists(filePath)) {
            return; // 如果文件还不存在，就当作没有数据，直接结束方法。
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        for (String line : lines) {
            if(line.trim().isEmpty()) continue; // 若一行只有空白字符时，说明是空行，直接跳过。

            // 每一行的内容可能格式不对，这里使用 try-catch语句块 单独保护。
            // 这样当某一行解析失败时，不会让整个程序退出，只会跳过这一行。
            try {
                // split 按竖线拆分字符串。
                // "\\|" 是正则表达式中的竖线，因为 | 在正则中有特殊含义，故必须转义。
                // 第二个参数 -1 表示保留末尾的空字符串，例如最后一项为空时也能保留。
                String[] p = line.split("\\|", -1);

                // 一行的前 7 项必须存在，分别为：编号、书名、作者、出版社、日期、类别、价格。
                // 第 8 项简介可以没有，所以这里只要求总长度不得小于 7。
                if (p.length < 7) continue;

                int id = Integer.parseInt(p[0].trim());// 函数 trim() 去掉字符串两端的空格。
                String title = p[1];
                String author = p[2];
                String house = p[3];
                LocalDate date = p[4].isEmpty() ? null : LocalDate.parse(p[4]);
                String category = p[5];
                Double price = p[6].isEmpty() ? null : Double.parseDouble(p[6]);
                // 简介是最后一个字段，里面本身可能含有竖线 | ,这时 split 会把一个简介拆成多个元素，所以把第 7 个元素及其后面的内容
                // 用 | 重新拼起来。Arrays.copyOfRange(p, 7, p.length) 取出从下标 7 到末尾的元素。
                String intro = p.length > 7 ? String.join("|", Arrays.copyOfRange(p, 7, p.length)) : "";
                intro = intro.replace("\\n", "\n");

                books.add(new Book(id, title, author, house, date, intro, category, price));
            } catch (Exception e) {
                // 只要有一行有字段有格式错误， System.err 就把错误信息输出到控制台，图形界面不显示此项
                System.err.println("跳过无效行:" + line);
            }
        }
    }

    // 把字符串中的竖线 | 替换成斜杠 /，防止它破坏数据文件的字段分隔。若传入 null，则返回空字符串
    public String safe(String s) {
        if(s == null) return "";
        return s.replace("|","/");
    }

    // 把当前内存中的全部图书保存到文件 data.txt，调用这个方法会覆盖文件原来的全部内容
    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Book b : books) {
            String intro = b.getIntro() == null ? "" : b.getIntro().replace("\r", "").replace("\n","\\n");
            lines.add(String.join("|", String.valueOf(b.getId()),
                    safe(b.getBookTitle()),
                    safe(b.getAuthor()),
                    safe(b.getPublishingHouse()),
                    b.getPublishingDate() == null ? "" : b.getPublishingDate().toString(), // 若某个字段为 null，就用空字符串代替，保证这一行不会出现 "null"，而破坏文件的存储结构
                    safe(b.getCategory()),
                    b.getPrice() == null ? "" : b.getPrice().toString(),// 若某个字段为 null，就用空字符串代替，保证这一行不会出现 "null"，而破坏文件的存储结构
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
    // 判断字符串 s1 中是否包含字符串 s2
    public boolean contains(String s1, String s2) {
        return s1 != null && s1.toLowerCase().contains(s2); // 先判断 s1 是否为 null，避免对 null 调用方法而产生空指针异常
    }

    // 根据关键词查询图书，包含任何与搜索条件相符的字段
    public List<Book> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase(); // 调用 toLowerCase() 方法将关键词字符串转成小写，在一定程度上实现不区分英文大小写的功能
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
