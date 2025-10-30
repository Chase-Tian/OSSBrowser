package com.ossbrowser;

import javax.swing.*;
import java.awt.*;
import java.util.Enumeration;

/**
 * @author
 * @Date 2025-10-22 09:34
 */
public class Main {
    public static void main(String[] args) {
        // 在创建任何 GUI 之前设置系统属性
        setupGlobalFontSettings();

        SwingUtilities.invokeLater(() -> {
            setUIFont();
            new LoginFrame().setVisible(true);
        });
    }

    private static void setupGlobalFontSettings() {
        // 设置系统属性以改善中文显示
        System.setProperty("apple.awt.graphics.UseQuartz", "true");
        System.setProperty("apple.awt.antialiasing", "true");
        System.setProperty("apple.awt.textantialiasing", "true");

        // 在创建任何 Swing 组件之前设置系统属性
        System.setProperty("apple.awt.immediateDraw", "false");
        System.setProperty("apple.awt.graphics.UseQuartz", "false");
    }

    /**
     * 设置全局 UI 字体以支持中文
     */
    private static void setUIFont() {
        try {
            // 获取支持中文的字体
            Font chineseFont = findChineseFont();
            if (chineseFont != null) {
                setUIFont(chineseFont);
            }
        } catch (Exception e) {
            System.err.println("设置全局字体失败: " + e.getMessage());
        }
    }

    /**
     * 查找支持中文的字体
     */
    private static Font findChineseFont() {
        String[] fontNames = {
                "PingFang SC",       // macOS 首选
                "Microsoft YaHei",   // Windows 首选
                "SimSun",            // 宋体
                "STSong",            // macOS
                "Hiragino Sans GB",  // macOS
                "WenQuanYi Micro Hei", // Linux
                "Dialog"             // 默认
        };

        for (String fontName : fontNames) {
            Font font = new Font(fontName, Font.PLAIN, 13);
            if (font.getFamily().equals(fontName)) {
                System.out.println("使用字体: " + fontName);
                return font;
            }
        }
        return null;
    }

    /**
     * 设置所有 UI 组件的字体
     */
    private static void setUIFont(Font font) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof Font) {
                UIManager.put(key, font);
            }
        }
    }
}
