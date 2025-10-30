package com.ossbrowser;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * @author
 * @Date 2025-10-22 09:35
 */
public class MainFrame extends JFrame {

    private String currentPath;
    private String bucket;
    private OSSService ossService;

    private JTable fileTable;
    private FileTableModel tableModel;
    private JButton refreshButton;
    private JButton uploadButton;
    private JButton downloadButton;
    private JButton deleteButton;
    private boolean isSearchMode = false;
    private String currentSearchText = "";
    private JButton searchButton;
    private JButton clearSearchButton;
    private JTextField searchField;
    private JLabel pathLabel;

    public MainFrame(String accessKey, String secretKey, String endpoint, String zone, String bucket, String path) {
        this.currentPath = path;
        this.bucket = bucket;
        this.ossService = new OSSService(accessKey, secretKey, endpoint, zone, bucket, path);
        initComponents();
        setupLayout();
        setupListeners();
        refreshFileList();
    }

    private void initComponents() {
        setTitle("OSS浏览器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        tableModel = new FileTableModel();
        fileTable = new JTable(tableModel);
        fileTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fileTable.setRowHeight(25);

        refreshButton = new JButton("刷新");
        uploadButton = new JButton("上传");
        downloadButton = new JButton("下载");
        deleteButton = new JButton("删除");

        searchButton = new JButton("搜索");
        clearSearchButton = new JButton("清除搜索");
        searchField = new JTextField(20);
        searchField.setToolTipText("输入文件名进行搜索");

        // 初始状态下清除搜索按钮不可用
        clearSearchButton.setEnabled(false);

        pathLabel = new JLabel("当前路径: /");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 顶部工具栏 - 使用垂直的 BoxLayout 来分层显示
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // 第一行：路径显示和搜索栏
        JPanel firstRowPanel = new JPanel(new BorderLayout());

        // 路径标签放在左边
        firstRowPanel.add(pathLabel, BorderLayout.WEST);

        // 搜索面板放在右边
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("全路径文件名搜索:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);
        firstRowPanel.add(searchPanel, BorderLayout.EAST);

        // 第二行：操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(refreshButton);
        buttonPanel.add(uploadButton);
        buttonPanel.add(downloadButton);
        if (!LoginFrame.PROD_BUCKET.equals(this.bucket)) {
            buttonPanel.add(deleteButton);
        }

        // 添加分隔线（可选）
        JSeparator separator = new JSeparator();

        // 将各行添加到顶部面板
        topPanel.add(firstRowPanel);
        topPanel.add(separator);
        topPanel.add(buttonPanel);

        add(topPanel, BorderLayout.NORTH);

        // 文件列表
        JScrollPane scrollPane = new JScrollPane(fileTable);
        add(scrollPane, BorderLayout.CENTER);

        // 状态栏
        String statusLabelName = "测试环境-已就绪！";
        if (LoginFrame.PROD_BUCKET.equals(this.bucket)) {
            statusLabelName = "生产环境-已就绪！";
        }
        JLabel statusLabel = new JLabel(statusLabelName);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        // 刷新
        refreshButton.addActionListener(e -> refreshFileList());

        // 上传文件
        uploadButton.addActionListener(e -> uploadFile());

        // 下载文件
        downloadButton.addActionListener(e -> downloadFile());

        // 删除文件
        if (!LoginFrame.PROD_BUCKET.equals(this.bucket)) {
            deleteButton.addActionListener(e -> deleteItem());
        }

        // 表格选择事件
        fileTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });

        // 搜索按钮
        searchButton.addActionListener(e -> performSearch());

        // 清除搜索按钮
        clearSearchButton.addActionListener(e -> clearSearch());

        // 搜索框回车键监听
        searchField.addActionListener(e -> performSearch());
    }

    // 执行搜索
    private void performSearch() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入文件的全路径名", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            List<FileItem> searchResults = ossService.searchFiles(searchText);
            tableModel.setFileItems(searchResults);

            isSearchMode = true;
            currentSearchText = searchText;
            pathLabel.setText("搜索结果: '" + searchText + "' (" + searchResults.size() + " 个结果)");
            clearSearchButton.setEnabled(true);

            // 在搜索模式下禁用某些按钮
            uploadButton.setEnabled(false);

            updateButtonStates();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "搜索失败: " + ex.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 清除搜索
    private void clearSearch() {
        isSearchMode = false;
        currentSearchText = "";
        searchField.setText("");
        clearSearchButton.setEnabled(false);

        // 恢复按钮状态
        uploadButton.setEnabled(true);

        refreshFileList();
    }

    private void refreshFileList() {
        System.out.println("刷新");
        try {
            List<FileItem> files;
            if (isSearchMode && !currentSearchText.isEmpty()) {
                // 在搜索模式下刷新，重新执行搜索
                files = ossService.searchFiles(currentSearchText);
                pathLabel.setText("搜索结果: '" + currentSearchText + "' (" + files.size() + " 个结果)");
            } else {
                files = ossService.listFiles(currentPath, null);
                pathLabel.setText("当前路径: " + currentPath);
            }

            tableModel.setFileItems(files);
            updateButtonStates();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "刷新文件列表失败: " + ex.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void uploadFile() {
        if (isSearchMode) {
            JOptionPane.showMessageDialog(this, "请不要在搜索模式下进行上传操作", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files) {
                // TODO: 实现文件上传逻辑
                String key = currentPath.isEmpty() ? file.getName() : currentPath + file.getName();
                boolean success = ossService.uploadFile(file, key);
                if (success) {
                    JOptionPane.showMessageDialog(this, "文件上传成功: " + file.getName());
                } else {
                    JOptionPane.showMessageDialog(this, "文件上传失败: " + file.getName(),
                            "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
            refreshFileList();
        }
    }

    private void downloadFile() {
        int row = fileTable.getSelectedRow();
        if (row == -1) return;

        FileItem item = tableModel.getFileItem(row);
        if (item.isDirectory()) {
            JOptionPane.showMessageDialog(this, "请选择文件进行下载", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File(item.getName()));
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File localFile = fileChooser.getSelectedFile();
            // TODO: 实现文件下载逻辑
            boolean success = ossService.downloadFile(item.getPath() + item.getName(), localFile);
            if (success) {
                JOptionPane.showMessageDialog(this, "文件下载成功: " + item.getName());
            } else {
                JOptionPane.showMessageDialog(this, "文件下载失败: " + item.getName(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteItem() {
        int row = fileTable.getSelectedRow();
        if (row == -1) return;

        FileItem item = tableModel.getFileItem(row);
        String type = item.isDirectory() ? "文件夹" : "文件";

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除" + type + " '" + item.getName() + "' 吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            // TODO: 实现删除逻辑
            boolean success;
            if (item.isDirectory()) {
                success = false;
            } else {
                if (!item.getPath().endsWith("/")) {
                    success = ossService.deleteFile(item.getPath() + "/" + item.getName());
                } else {
                    success = ossService.deleteFile(item.getPath() + item.getName());
                }
            }

            if (success) {
                JOptionPane.showMessageDialog(this, type + "删除成功: " + item.getName());
                refreshFileList();
            } else {
                JOptionPane.showMessageDialog(this, type + "删除失败: " + item.getName(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateButtonStates() {
        int row = fileTable.getSelectedRow();
        boolean hasSelection = (row != -1);

        downloadButton.setEnabled(hasSelection);
        if (!LoginFrame.PROD_BUCKET.equals(this.bucket)) {
            deleteButton.setEnabled(hasSelection);
        }

        if (hasSelection) {
            FileItem item = tableModel.getFileItem(row);
            // 在搜索模式下，只能下载文件，不能进入文件夹
            downloadButton.setEnabled(!item.isDirectory() || isSearchMode);
        }

        // 搜索模式下禁用某些操作
        if (isSearchMode) {
            uploadButton.setEnabled(false);
        } else {
            uploadButton.setEnabled(true);
        }
    }
}
