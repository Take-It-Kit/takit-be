/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.Entity;

import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

class DomainMappingTest {
  @Test
  void buildsAllMappingsWithoutDatabase() {
    var scanner = new ClassPathScanningCandidateComponentProvider(false);
    scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
    try (var registry =
        new StandardServiceRegistryBuilder()
            .applySetting("hibernate.boot.allow_jdbc_metadata_access", false)
            .applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
            .build()) {
      var sources = new MetadataSources(registry);
      scanner
          .findCandidateComponents("com.takit.domain")
          .forEach(bean -> sources.addAnnotatedClassName(bean.getBeanClassName()));
      var metadata =
          sources
              .getMetadataBuilder()
              .applyPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy())
              .build();
      try (var factory = metadata.buildSessionFactory()) {
        assertEquals(21, factory.getMetamodel().getEntities().size());
        assertEquals(
            Set.of(
                "user",
                "store",
                "store_member",
                "store_member_permission",
                "store_invitation",
                "category",
                "image",
                "notice",
                "notice_image",
                "notice_read",
                "notice_required_reader",
                "checklist",
                "checklist_day",
                "checklist_item",
                "checklist_item_log",
                "recipe",
                "task_manual",
                "manual_step",
                "manual_step_image",
                "stock",
                "item_location",
                "stock_item_location"),
            metadata.collectTableMappings().stream()
                .map(table -> table.getName())
                .collect(Collectors.toSet()));
      }
    }
  }
}
