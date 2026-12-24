import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*; // 布局管理器 awt 类
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.awt.event.MouseAdapter; // 2026-12-23 新增双击任意单元格显示相关图书全部信息的功能
import java.awt.event.MouseEvent; // 2026-12-23 新增双击任意单元格显示相关图书全部信息的功能

/*
* author: HZQ /Information and Computing Science HUSE
* Student ID: 202404020140
* Date: 2026-12-20
* Description: 图书信息管理系统——Java程序设计课程设计(1)
* Open Source Project ：https://github.com/hzq060726/CourseDesign
* 该项目已在 GitHub 上开源，可访问上述网站进行下载。若无法访问，请使用 VPN 工具。
*/

/*
* 功能：
* 1. 创建并显示界面
* 2. 接收按钮点击等操作，然后调用 BookManager 完成数据读取、修改和保存
*/
public class Main extends JFrame {
    private final BookManager manager = new BookManager("data.txt");


    /**
     * 表格的数据模型：保存表头和所有数据行
     * 在这里使用 “匿名内部类” 的写法：在 new DefaultTableModel(...) 后面直接写一对花括号
     * 再重写它的 isCellEditable 方法，来表示表格中的单元格不能在显示出的界面上直接编辑
     * 修改图书信息必须通过“修改”按钮，这样程序才能统一检查输入内容
     */
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"书籍编号", "书名", "作者", "出版社", "出版日期", "类别", "价格", "简介"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // 表示所有单元格都只读
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField searchFiled = new JTextField(12); // 查询输入框
    // 排序字段下拉框，下拉框的选项必须和 Book.comparator 方法能识别的字段名一致，否则将按照ID（default: c = BY_ID;）进行排序
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{"书籍编号", "书名", "作者", "出版社", "出版日期", "类别", "价格"});
    private final JCheckBox ascBox = new JCheckBox("升序", true); //true -> 默认勾选


    // 从文件加载图书数据，并刷新表格显示
    private void loadAndRefresh() {
        try {
            manager.load();
            refreshTable(manager.getBooks());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "加载失败：" + ex.getMessage());
        }
    }

    //把当前内存中的图书保存到文件，并刷新表格显示
    private void saveAndRefresh() {
        try {
            manager.save();
            refreshTable(manager.getBooks());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
        }
    }

    // 根据传入的图书列表重新显示表格
    private void refreshTable(List<Book> list) {
        model.setRowCount(0); // setRowCount(0) 会清空表格中的所有行，但不改变表头
        for (Book b : list) {
            model.addRow(new Object[]{
                    b.getId(),
                    b.getBookTitle(),
                    b.getAuthor(),
                    b.getPublishingHouse(),
                    b.getPublishingDate() == null ? "" : b.getPublishingDate().toString(),// 如果日期或价格是 null，用空字符串显示
                    b.getCategory(),
                    b.getPrice() == null ? "" : b.getPrice(),
                    b.getIntro()
            });
        }
    }

    //添加图书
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
        // getSelectedRow 返回被鼠标选中行的下标，没有选中任何行时返回 -1
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一行！");
            return;
        }
        int id = ((Number) model.getValueAt(row, 0)).intValue();
        Book old = manager.findById(id); // 根据编号从管理器中找到原来的 Book 对象，用来填充 修改对话框
        if (old == null) return;

        Book b = showBookDialog(old);
        if (b != null) {
            manager.upDateBook(b);
            saveAndRefresh();
        }
    }

    // 删除书籍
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

    // 显示 “添加/修改图书” 对话框，并返回用户填写好的 Book 对象
    private Book showBookDialog(Book old) {
        // old 表示要修改的图书；若为 null 表示添加新图书

        // 创建各个输入框
        // 若是添加新书（old == null），输入框初始为空
        // 若是修改图书，就把旧数据一并附着，方便用户修改
        JTextField idField = new JTextField(old == null ? "" : String.valueOf(old.getId()));
        JTextField titleField = new JTextField(old == null ? "" : old.getBookTitle());
        JTextField authorField = new JTextField(old == null ? "" : old.getAuthor());
        JTextField houseField = new JTextField(old == null ? "" : old.getPublishingHouse());
        JTextField dateField = new JTextField(old == null || old.getPublishingDate() == null
                ? "" : old.getPublishingDate().toString());
        JTextField categoryField = new JTextField(old == null ? "" : old.getCategory());
        JTextField priceField = new JTextField(old == null || old.getPrice() == null
                ? "" : old.getPrice().toString());

        // 考虑到简介可能比较长，所以使用多行文本区域 JTextArea，在此处，参数 3 表示初始显示 3 行，20 表示初始显示 20 列
        JTextArea introArea = new JTextArea(old == null ||
                old.getIntro() == null ? "" : old.getIntro(), 3, 20);
        introArea.setLineWrap(true); // 当文字超过一行时自动换行

        if (old != null) {
            idField.setEditable(false); // 修改时不允许改编号（考虑到 upDateBook 方法是根据ID来定位图书，若修改了编号，可能找不到原书）—— 后续可改进
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        // 网格布局，在 GridLayout() 中，第一个参数 0 表示行数由内容自动决定、第二个参数 2 表示每行放 2 个组件、后面两个 5 表示组件之间水平和垂直方向都留 5 像素的间隔
        // 先加标签，再加对应的输入控件；每两个组件会自动组成一行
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
        // 把多行文本区域放进滚动面板，保证在元素过多的情况下的可读性
        panel.add(new JScrollPane(introArea));

        // 弹出确认对话框；old 为 null 时标题为 “添加图书” ，否则为 “修改图书”
        int result = JOptionPane.showConfirmDialog(this, panel,
                old == null ? "添加图书" : "修改图书",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return null; // 按 取消 按钮 或 关闭对话框 取消本次操作

        // 用户点击确定后，读取输入内容并检查其中的格式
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

    // 双击任意单元格时，显示这一行图书的全部信息 2026-13-12 新增
    private void showBookDetail(int row) {
        // 第 0 列是书籍编号
        int id = ((Number) model.getValueAt(row, 0)).intValue();
        Book b = manager.findById(id);
        if (b == null) {
            JOptionPane.showMessageDialog(this, "未找到该图书信息！");
            return;
        }

        // 上半部分：显示基本字段
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 8, 6));
        infoPanel.add(new JLabel("编号："));
        infoPanel.add(new JLabel(String.valueOf(b.getId())));
        infoPanel.add(new JLabel("书名："));
        infoPanel.add(new JLabel(b.getBookTitle()));
        infoPanel.add(new JLabel("作者："));
        infoPanel.add(new JLabel(b.getAuthor()));
        infoPanel.add(new JLabel("出版社："));
        infoPanel.add(new JLabel(b.getPublishingHouse()));
        infoPanel.add(new JLabel("出版日期："));
        infoPanel.add(new JLabel(
                b.getPublishingDate() == null ? "" : b.getPublishingDate().toString()));
        infoPanel.add(new JLabel("类别："));
        infoPanel.add(new JLabel(b.getCategory()));
        infoPanel.add(new JLabel("价格："));
        infoPanel.add(new JLabel(
                b.getPrice() == null ? "" : b.getPrice().toString()));

        // 简介区域：只读、自动换行、带滚动条
        JTextArea introArea = new JTextArea(
                b.getIntro() == null ? "" : b.getIntro());
        introArea.setEditable(false);
        introArea.setLineWrap(true);
        introArea.setWrapStyleWord(true);
        introArea.setCaretPosition(0);

        JScrollPane introScroll = new JScrollPane(introArea);
        introScroll.setPreferredSize(new Dimension(560, 220));

        JPanel introPanel = new JPanel(new BorderLayout(5, 5));
        introPanel.add(new JLabel("简介："), BorderLayout.NORTH);
        introPanel.add(introScroll, BorderLayout.CENTER);

        // 主内容面板
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(infoPanel, BorderLayout.NORTH);
        content.add(introPanel, BorderLayout.CENTER);

        // 创建二级窗口
        JDialog dialog = new JDialog(this, "图书详情 - " + b.getBookTitle(), true);
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(closeBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setSize(620, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    public Main(){
        // 创建主窗口
        setTitle("图书信息管理系统");
        setSize(1050, 620);
        setLocationRelativeTo(null); // 让窗口在屏幕中间显示
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 点击窗口右上角的关闭按钮时，退出整个程序
        setLayout(new BorderLayout());// 使用边界布局：可按上、下、左、右、中五个区域放置组件

        // 以下均为在顶部、中部、底部创建按钮并附着相应的功能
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


        // 添加监听器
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
        table.addMouseListener(new MouseAdapter() { // 双击任意单元格，打开该行图书的详情窗口 2026-12-23 新增
            @Override
            public void mouseClicked(MouseEvent e) {
                // 只处理鼠标左键双击
                if (e.getClickCount() != 2 || !SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                // 用鼠标坐标判断点击的是哪一行
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    showBookDetail(row);
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> loadAndRefresh());

        bottom.add(addBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        bottom.add(saveBtn);
        bottom.add(loadBtn);
        add(bottom, BorderLayout.SOUTH);


        loadAndRefresh();//直接加载数据文件，填充表格数据




    }

    public static void main(String[] args) {
        new Main().setVisible(true);

    }
}


















