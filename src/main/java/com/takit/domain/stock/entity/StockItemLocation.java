/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.stock.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import com.takit.domain.stock.enums.ItemLocationType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "stock_item_location",
    uniqueConstraints =
        @UniqueConstraint(columnNames = {"stock_id", "item_location_id", "item_location_type"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class StockItemLocation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long stockItemLocationId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "stock_id", nullable = false)
  private Stock stock;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_location_id", nullable = false)
  private ItemLocation itemLocation;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private ItemLocationType itemLocationType;
}
