package com.ossbrowser;

import java.util.Date;

/**
 * @author
 * @Date 2025-10-22 09:35
 */
public class FileItem {
    private String name;
    private String path;
    private long size;
    private Date lastModified;
    private boolean isDirectory;

    public FileItem(String name, String path, long size, Date lastModified, boolean isDirectory) {
        this.name = name;
        this.path = path;
        this.size = size;
        this.lastModified = lastModified;
        this.isDirectory = isDirectory;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public long getSize() {
        return size;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }

    public void setDirectory(boolean directory) {
        isDirectory = directory;
    }
}
