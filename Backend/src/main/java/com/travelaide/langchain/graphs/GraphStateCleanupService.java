package com.travelaide.langchain.graphs;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GraphStateCleanupService {
  private final JdbcTemplate jdbcTemplate;

  @Scheduled(cron = "0 0 * * * ?")
  public void purgeOldStates() {
    String sql =
        "DELETE FROM checkpoints WHERE thread_id IN ("
            + "SELECT thread_id FROM checkpoints GROUP BY thread_id "
            + "HAVING MAX(created_at) < NOW() - INTERVAL '1 days')";
    jdbcTemplate.update(sql);
  }
}
