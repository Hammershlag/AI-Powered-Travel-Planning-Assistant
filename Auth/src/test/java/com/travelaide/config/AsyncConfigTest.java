package com.travelaide.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = AsyncConfig.class)
class AsyncConfigTest {

  @Autowired private AsyncConfig asyncConfig;

  @Autowired
  @Qualifier("auditExecutor")
  private Executor auditExecutor;

  @Test
  void testDefaultAsyncExecutorConfiguration() {
    Executor executor = asyncConfig.getAsyncExecutor();

    assertThat(executor).isInstanceOf(ThreadPoolTaskExecutor.class);

    ThreadPoolTaskExecutor taskExecutor = (ThreadPoolTaskExecutor) executor;

    assertThat(taskExecutor.getCorePoolSize()).isEqualTo(5);
    assertThat(taskExecutor.getMaxPoolSize()).isEqualTo(10);
    assertThat(taskExecutor.getThreadNamePrefix()).isEqualTo("async-");

    ThreadPoolExecutor threadPoolExecutor = taskExecutor.getThreadPoolExecutor();
    assertThat(
            threadPoolExecutor.getQueue().remainingCapacity()
                + threadPoolExecutor.getQueue().size())
        .isEqualTo(200);

    assertThat(threadPoolExecutor.getRejectedExecutionHandler())
        .isInstanceOf(ThreadPoolExecutor.CallerRunsPolicy.class);
  }

  @Test
  void testAuditExecutorConfiguration() {
    assertThat(auditExecutor).isInstanceOf(ThreadPoolTaskExecutor.class);

    ThreadPoolTaskExecutor taskExecutor = (ThreadPoolTaskExecutor) auditExecutor;

    assertThat(taskExecutor.getCorePoolSize()).isEqualTo(2);
    assertThat(taskExecutor.getMaxPoolSize()).isEqualTo(5);
    assertThat(taskExecutor.getThreadNamePrefix()).isEqualTo("audit-");

    ThreadPoolExecutor threadPoolExecutor = taskExecutor.getThreadPoolExecutor();
    assertThat(
            threadPoolExecutor.getQueue().remainingCapacity()
                + threadPoolExecutor.getQueue().size())
        .isEqualTo(100);
  }

  @SneakyThrows
  @Test
  void testDefaultExecutorThreadNaming() {
    ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) asyncConfig.getAsyncExecutor();

    executor
        .submit(
            () -> {
              String threadName = Thread.currentThread().getName();
              assertThat(threadName).startsWith("async-");
            })
        .get();
  }

  @SneakyThrows
  @Test
  void testAuditExecutorThreadNaming() {
    ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) auditExecutor;

    executor
        .submit(
            () -> {
              String threadName = Thread.currentThread().getName();
              assertThat(threadName).startsWith("audit-");
            })
        .get();
  }

  @Test
  void testExecutorsAreInitialized() {
    ThreadPoolTaskExecutor defaultExecutor =
        (ThreadPoolTaskExecutor) asyncConfig.getAsyncExecutor();
    assertThat(defaultExecutor.getThreadPoolExecutor()).isNotNull();
    assertThat(defaultExecutor.getThreadPoolExecutor().isShutdown()).isFalse();

    ThreadPoolTaskExecutor auditTaskExecutor = (ThreadPoolTaskExecutor) auditExecutor;
    assertThat(auditTaskExecutor.getThreadPoolExecutor()).isNotNull();
    assertThat(auditTaskExecutor.getThreadPoolExecutor().isShutdown()).isFalse();
  }

  @Test
  void testBothExecutorsAreDifferentInstances() {
    Executor defaultExecutor = asyncConfig.getAsyncExecutor();

    assertThat(defaultExecutor).isNotSameAs(auditExecutor);
  }
}
