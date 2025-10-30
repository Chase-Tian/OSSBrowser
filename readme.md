# 页面展示
## 登录页面
![img.png](img/img.png)

## 文件列表页面
![img_1.png](img/img_1.png)

## 基本功能
> OSS底层使用的是aws-java-sdk-s3
> 
> 1、列表（oss默认按字母排序，接口默认取1000条数据）
> 
> 2、上传
> 
> 3、下载
> 
> 4、删除
> 
> 5、精确搜索
> 

# 程序安装包打包步骤：

## 0、mvn clean package

## 1、macOS

在mac电脑上执行

```
cd OSSBrowser

jpackage --input target/ --name OSSBrowser --main-jar OSSBrowser-1.0-SNAPSHOT.jar --type dmg --java-options "-Xmx512m"  --icon target/classes/icon.icns

```
## 2、windows

在win电脑上执行

```
cd OSSBrowser

jpackage --input target/ --name OSSBrowser --main-jar OSSBrowser-1.0-SNAPSHOT.jar --type msi --java-options "-Xmx512m" --win-shortcut  --win-menu 

```
