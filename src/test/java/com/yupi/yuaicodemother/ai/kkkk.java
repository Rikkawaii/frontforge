package com.yupi.yuaicodemother.ai;

import com.yupi.yuaicodemother.core.parser.CodeParserExecutor;
import com.yupi.yuaicodemother.core.saver.CodeFileSaverExecutor;
import com.yupi.yuaicodemother.model.enums.CodeGenTypeEnum;
import com.yupi.yuaicodemother.monitor.MonitorContext;
import com.yupi.yuaicodemother.monitor.MonitorContextHolder;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.io.File;
import java.util.concurrent.*;

@SpringBootTest
@Slf4j
public class kkkk {

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorServiceNew;
    private Flux<String> processCodeStream(Flux<String> codeStream, CodeGenTypeEnum codeGenType, Long appId) {
        // 字符串拼接器，用于当流式返回所有的代码之后，再保存代码
        StringBuilder codeBuilder = new StringBuilder();
        return codeStream.doOnNext(chunk -> {
            log.info("接收到代码片段: {}:{}", appId, chunk);
            // 实时收集代码片段
            codeBuilder.append(chunk);
        }).doOnComplete(() -> {
            // 流式返回完成后，保存代码
            try {
                String completeCode = codeBuilder.toString();
                // 使用执行器解析代码
                Object parsedResult = CodeParserExecutor.executeParser(completeCode, codeGenType);
                // 使用执行器保存代码
                File saveDir = CodeFileSaverExecutor.executeSaver(parsedResult, codeGenType, appId);
                log.info("保存成功，目录为：{}", saveDir.getAbsolutePath());
            } catch (Exception e) {
                log.error("保存失败: {}", e.getMessage());
            }
        });
    }

    @Test
    public void kkkkk() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);


        new Thread(() -> { System.out.println("开始代码1");        MonitorContextHolder.setContext(
                MonitorContext.builder()
                        .userId("1")
                        .appId("1")
                        .build()
        );
            Flux<String> codeStreamNew = aiCodeGeneratorServiceNew.generateHtmlCodeStreamNew(1, "创建一个简单的html页面，展示椅子条目");
            processCodeStream(codeStreamNew, CodeGenTypeEnum.HTML, 1L).subscribe();
        }).start();

        Thread.sleep(2000);
        new Thread(() -> { System.out.println("开始代码2");
            MonitorContextHolder.setContext(
                    MonitorContext.builder()
                            .userId("2")
                            .appId("2")
                            .build()
            );
            Flux<String> codeStreamNew = aiCodeGeneratorServiceNew.generateHtmlCodeStreamNew(2, "创建一个简单的html页面，展示鼠标条目");
            processCodeStream(codeStreamNew, CodeGenTypeEnum.HTML, 2L).subscribe();}).start();

        latch.await(10, TimeUnit.MINUTES);

        Thread.sleep(5000);
        System.out.println("测试完成");
    }

}
