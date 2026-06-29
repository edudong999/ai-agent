package com.yupi.aiagent.constant;

/**
 * 文件路径常量
 *
 * 为什么用 interface 而不是 class？
 *   Java 接口里的字段默认是 public static final 的，正好对应"全局常量"
 *   而且 interface 不能被实例化，纯静态用途，不会被误当成 Bean
 *
 * 为什么 FILE_SAVE_DIR 是常量而不是配置？
 *   这个路径是工具（FileOperationTool、PDFGenerationTool 等）共用的根目录，
 *   写在代码里更直观，调试时一眼能看到文件存哪
 */
public interface FileConstant {

    /**
     * 文件保存根目录
     * user.dir 是 JVM 启动时的当前工作目录（即 mvn spring-boot:run 所在的项目根目录）
     * 最终路径：D:\AI_Projects\yu-ai-agent\ai-agent\tmp
     */
    String FILE_SAVE_DIR = System.getProperty("user.dir") + "/tmp";
}