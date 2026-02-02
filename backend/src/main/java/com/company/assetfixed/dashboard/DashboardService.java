package com.company.assetfixed.dashboard;

import com.company.assetfixed.org.DataScopeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
  private static final int DAILY_WINDOW_DAYS = 30;
  private final DataScopeService dataScopeService;

  @PersistenceContext
  private EntityManager entityManager;

  public DashboardService(DataScopeService dataScopeService) {
    this.dataScopeService = dataScopeService;
  }

  @Transactional(readOnly = true)
  public DashboardResponse summary() {
    DataScopeService.DataScope scope = dataScopeService.resolveDepartmentScope();
    if (!scope.unrestricted() && scope.departmentIds().isEmpty()) {
      return DashboardResponse.empty();
    }

    String base = " from Asset a";
    String where = scope.unrestricted() ? "" : " where a.departmentId in :deptIds";

    long total = buildCountQuery("select count(a)" + base + where, scope).getSingleResult();

    Map<String, Long> byType = toMap(
      buildObjectQuery("select a.type, count(a)" + base + where + " group by a.type", scope).getResultList()
    );
    Map<String, Long> byStatus = toMap(
      buildObjectQuery("select a.status, count(a)" + base + where + " group by a.status", scope).getResultList()
    );

    String categoryJpql =
      "select coalesce(a.category, ''), count(a)" + base + where
        + " group by coalesce(a.category, '') order by count(a) desc";
    TypedQuery<Object[]> categoryQuery = entityManager.createQuery(categoryJpql, Object[].class);
    if (!scope.unrestricted()) {
      categoryQuery.setParameter("deptIds", scope.departmentIds());
    }
    categoryQuery.setMaxResults(12);
    List<DashboardResponse.CategoryCount> categories = categoryQuery.getResultList().stream()
      .map(row -> {
        String key = String.valueOf(row[0]);
        if (key == null || key.isBlank()) {
          key = "未分类";
        }
        return new DashboardResponse.CategoryCount(key, ((Number) row[1]).longValue());
      })
      .toList();

    List<DashboardResponse.DailyCount> dailyNew = buildDailyCounts(scope);

    return new DashboardResponse(total, byType, byStatus, categories, dailyNew);
  }

  private List<DashboardResponse.DailyCount> buildDailyCounts(DataScopeService.DataScope scope) {
    LocalDate endDate = LocalDate.now();
    LocalDate startDate = endDate.minusDays(DAILY_WINDOW_DAYS - 1L);
    var startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

    String base = " from Asset a";
    String where = scope.unrestricted()
      ? " where a.createdAt >= :start"
      : " where a.departmentId in :deptIds and a.createdAt >= :start";
    String jpql = "select function('date', a.createdAt), count(a)" + base + where
      + " group by function('date', a.createdAt) order by function('date', a.createdAt)";
    TypedQuery<Object[]> query = entityManager.createQuery(jpql, Object[].class);
    query.setParameter("start", startInstant);
    if (!scope.unrestricted()) {
      query.setParameter("deptIds", scope.departmentIds());
    }
    List<Object[]> rows = query.getResultList();
    Map<LocalDate, Long> countMap = new HashMap<>();
    for (Object[] row : rows) {
      if (row == null || row.length < 2 || row[0] == null) {
        continue;
      }
      LocalDate date;
      Object dateObj = row[0];
      if (dateObj instanceof java.sql.Date sqlDate) {
        date = sqlDate.toLocalDate();
      } else if (dateObj instanceof LocalDate localDate) {
        date = localDate;
      } else {
        date = LocalDate.parse(dateObj.toString());
      }
      countMap.put(date, ((Number) row[1]).longValue());
    }

    List<DashboardResponse.DailyCount> result = new ArrayList<>();
    for (int i = 0; i < DAILY_WINDOW_DAYS; i++) {
      LocalDate date = startDate.plusDays(i);
      long count = countMap.getOrDefault(date, 0L);
      result.add(new DashboardResponse.DailyCount(date.toString(), count));
    }
    return result;
  }

  private TypedQuery<Object[]> buildObjectQuery(String jpql, DataScopeService.DataScope scope) {
    TypedQuery<Object[]> query = entityManager.createQuery(jpql, Object[].class);
    if (!scope.unrestricted()) {
      query.setParameter("deptIds", scope.departmentIds());
    }
    return query;
  }

  private TypedQuery<Long> buildCountQuery(String jpql, DataScopeService.DataScope scope) {
    TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class);
    if (!scope.unrestricted()) {
      query.setParameter("deptIds", scope.departmentIds());
    }
    return query;
  }

  private Map<String, Long> toMap(List<Object[]> rows) {
    Map<String, Long> result = new HashMap<>();
    for (Object[] row : rows) {
      if (row == null || row.length < 2) {
        continue;
      }
      String key = String.valueOf(row[0]);
      long value = ((Number) row[1]).longValue();
      result.put(key, value);
    }
    return result;
  }
}
