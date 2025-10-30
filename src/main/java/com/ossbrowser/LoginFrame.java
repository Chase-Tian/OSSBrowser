package com.ossbrowser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * @author
 * @Date 2025-10-22 09:35
 */
public class LoginFrame extends JFrame {
    public static final String TEST_BUCKET = "test";
    public static final String PROD_BUCKET = "prod";

    private JTextField accessKeyField;
    private JPasswordField secretKeyField;
    private JTextField endpointField;
    private JTextField zoneField;
    private JTextField bucketField;
    private JComboBox<String> pathField;
    private JButton loginButton;

    public LoginFrame() {
        initComponents();
        setupLayout();
        setupListeners();
    }

    private void initComponents() {
        setTitle("OSS浏览器 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        accessKeyField = new JTextField(20);
        secretKeyField = new JPasswordField(20);
        endpointField = new JTextField(20);
        zoneField = new JTextField(20);
        bucketField = new JTextField(20);

        String[] paths = new String[]{""};
        pathField = new JComboBox<>(paths);
        loginButton = new JButton("登录");

        // 设置默认值用于测试
        endpointField.setText("");
        zoneField.setText("");
        bucketField.setText(TEST_BUCKET);
        accessKeyField.setText("");
        secretKeyField.setText("");
    }

    private void setupLayout() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Access Key:"), gbc);
        gbc.gridx = 1;
        add(accessKeyField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Secret Key:"), gbc);
        gbc.gridx = 1;
        add(secretKeyField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Endpoint:"), gbc);
        gbc.gridx = 1;
        add(endpointField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Zone:"), gbc);
        gbc.gridx = 1;
        add(zoneField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Bucket:"), gbc);
        gbc.gridx = 1;
        add(bucketField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        add(new JLabel("Path:"), gbc);
        gbc.gridx = 1;
        add(pathField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(loginButton, gbc);
    }

    private void setupListeners() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
    }

    private void login() {
        String accessKey = accessKeyField.getText().trim();
        String secretKey = new String(secretKeyField.getPassword()).trim();
        String endpoint = endpointField.getText().trim();
        String zone = zoneField.getText().trim();
        String bucket = bucketField.getText().trim();
        Object selectedItem = pathField.getSelectedItem();

        if (accessKey.isEmpty() || secretKey.isEmpty() || endpoint.isEmpty() ||
                zone.isEmpty() || bucket.isEmpty() || null == selectedItem) {
            JOptionPane.showMessageDialog(this, "请填写所有字段", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 验证登录信息
            if (validateLogin(accessKey, secretKey, endpoint, zone, bucket, selectedItem.toString().trim())) {
                dispose(); // 关闭登录窗口
                new MainFrame(accessKey, secretKey, endpoint, zone, bucket, selectedItem.toString().trim()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "登录失败，请检查凭据", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "登录异常: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateLogin(String accessKey, String secretKey, String endpoint,
                                  String zone, String bucket, String path) {
        // TODO: 实现青云OSS登录验证逻辑
        // 这里需要调用青云OSS的API验证凭据是否有效
        // 暂时返回true用于测试
        return true;
    }
}
