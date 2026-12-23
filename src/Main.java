import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
/*
* author: HZQ
* Student ID: 202404020140
* Date: 2026-12-23
* Description: 图书信息管理系统——Java程序设计课程设计(1)
* Open Source Project
*/
public class Main extends JFrame {
    private final BookManager manager = new BookManager("data.txt");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"书籍编号", "书名", "作者", "出版社", "出版日期", "类别", "价格", "简介"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField searchFiled = new JTextField(12);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{"书籍编号", "书名", "作者", "出版社", "出版日期", "类别", "价格"});
    private final JCheckBox ascBox = new JCheckBox("升序", true);

    private void loadAndRefresh() {
        try {
            manager.load();
            refreshTable(manager.getBooks());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "加载失败：" + ex.getMessage());
        }
    }

    private void saveAndRefresh() {
        try {
            manager.save();
            refreshTable(manager.getBooks());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
        }
    }

    private void refreshTable(List<Book> list) {
        model.setRowCount(0);
        for (Book b : list) {
            model.addRow(new Object[]{
                    b.getId(),
                    b.getBookTitle(),
                    b.getAuthor(),
                    b.getPublishingHouse(),
                    b.getPublishingDate() == null ? "" : b.getPublishingDate().toString(),
                    b.getCategory(),
                    b.getPrice() == null ? "" : b.getPrice(),
                    b.getIntro()
            });
        }
    }

    private void addBook() {
        Book b = showBookDialog(null);
        if (b == null) return;
        if (manager.findById(b.getId()) != null) {
            JOptionPane.showMessageDialog(this, "图书编号已存在！");
            return;
        }
        manager.addBook(b);
        saveAndRefresh();
    }

    private void editBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一行！");
            return;
        }
        int id = ((Number) model.getValueAt(row, 0)).intValue();
        Book old = manager.findById(id);
        if (old == null) return;

        Book b = showBookDialog(old);
        if (b != null) {
            manager.upDateBook(b);
            saveAndRefresh();
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一行！");
            return;
        }
        int id = ((Number) model.getValueAt(row, 0)).intValue();
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定删除编号为 " + id + " 的图书吗？", "确认删除",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteById(id);
            saveAndRefresh();
        }
    }

    private Book showBookDialog(Book old) {
        JTextField idField = new JTextField(old == null ? "" : String.valueOf(old.getId()));
        JTextField titleField = new JTextField(old == null ? "" : old.getBookTitle());
        JTextField authorField = new JTextField(old == null ? "" : old.getAuthor());
        JTextField houseField = new JTextField(old == null ? "" : old.getPublishingHouse());
        JTextField dateField = new JTextField(old == null || old.getPublishingDate() == null
                ? "" : old.getPublishingDate().toString());
        JTextField categoryField = new JTextField(old == null ? "" : old.getCategory());
        JTextField priceField = new JTextField(old == null || old.getPrice() == null
                ? "" : old.getPrice().toString());

        JTextArea introArea = new JTextArea(
                old == null || old.getIntro() == null ? "" : old.getIntro(), 3, 20);
        introArea.setLineWrap(true);

        if (old != null) {
            idField.setEditable(false); // 修改时不允许改编号，避免更新定位失败
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("编号："));
        panel.add(idField);
        panel.add(new JLabel("书名："));
        panel.add(titleField);
        panel.add(new JLabel("作者："));
        panel.add(authorField);
        panel.add(new JLabel("出版社："));
        panel.add(houseField);
        panel.add(new JLabel("出版日期(YYYY-MM-DD)："));
        panel.add(dateField);
        panel.add(new JLabel("类别："));
        panel.add(categoryField);
        panel.add(new JLabel("价格："));
        panel.add(priceField);
        panel.add(new JLabel("简介："));
        panel.add(new JScrollPane(introArea));

        int result = JOptionPane.showConfirmDialog(this, panel,
                old == null ? "添加图书" : "修改图书",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return null;

        try {
            int id = Integer.parseInt(idField.getText().trim());
            String title = titleField.getText().trim();
            if (title.isEmpty()) throw new IllegalArgumentException("书名不能为空");

            LocalDate date = dateField.getText().trim().isEmpty()
                    ? null : LocalDate.parse(dateField.getText().trim());
            Double price = priceField.getText().trim().isEmpty()
                    ? null : Double.parseDouble(priceField.getText().trim());

            return new Book(id, title,
                    authorField.getText().trim(),
                    houseField.getText().trim(),
                    date,
                    introArea.getText(),
                    categoryField.getText().trim(),
                    price);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "输入有误：" + ex.getMessage());
            return null;
        }
    }

    public Main(){
        setTitle("图书信息管理系统");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("查询:"));
        top.add(searchFiled);

        JButton searchBtn = new JButton("查询");
        searchBtn.addActionListener(e -> refreshTable(manager.search(searchFiled.getText())));
        top.add(searchBtn);

        top.add(new JLabel("排序:"));
        top.add(sortBox);
        top.add(ascBox);
        JButton sortBtn = new JButton("排序");
        sortBtn.addActionListener(e -> {
            manager.sort(Book.comparator((String) sortBox.getSelectedItem(), ascBox.isSelected()));
            refreshTable(manager.getBooks());
        });
        top.add(sortBtn);

        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> loadAndRefresh());
        top.add(refreshBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addBtn = new JButton("添加");
        JButton editBtn = new JButton("修改");
        JButton deleteBtn = new JButton("删除");
        JButton saveBtn = new JButton("保存");
        JButton loadBtn = new JButton("加载");

        addBtn.addActionListener(e -> addBook());
        editBtn.addActionListener(e -> editBook());
        deleteBtn.addActionListener(e -> deleteBook());
        saveBtn.addActionListener(e -> {
            try{
                manager.save();
                JOptionPane.showMessageDialog(this, "保存成功！");
            } catch (IOException ex){
                JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
            }
        });

        loadBtn.addActionListener(e -> loadAndRefresh());

        bottom.add(addBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        bottom.add(saveBtn);
        bottom.add(loadBtn);
        add(bottom, BorderLayout.SOUTH);


        loadAndRefresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}


















