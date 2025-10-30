package com.ossbrowser;

import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @author
 * @Date 2025-10-22 09:35
 */
public class FileTableModel extends AbstractTableModel {
    private final String[] columnNames = {"名称", "大小", "路径", "修改时间", "类型"};
    private List<FileItem> fileItems;

    public FileTableModel() {
        this.fileItems = new ArrayList<>();
    }

    public void setFileItems(List<FileItem> fileItems) {
        this.fileItems = fileItems;
        fireTableDataChanged();
    }

    public void addFileItem(FileItem item) {
        fileItems.add(item);
        fireTableRowsInserted(fileItems.size() - 1, fileItems.size() - 1);
    }

    public void removeFileItem(int row) {
        fileItems.remove(row);
        fireTableRowsDeleted(row, row);
    }

    public FileItem getFileItem(int row) {
        return fileItems.get(row);
    }

    @Override
    public int getRowCount() {
        return fileItems.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        FileItem item = fileItems.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return item.getName();
            case 1:
                return item.isDirectory() ? "-" : formatFileSize(item.getSize());
            case 2:
                return item.getPath();
            case 3:
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return sdf.format(item.getLastModified());
            case 4:
                return item.isDirectory() ? "文件夹" : "文件";
            default:
                return null;
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024.0));
        return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
    }
}
