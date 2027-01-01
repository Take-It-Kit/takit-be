/* 
 * Copyright (c) TAKIT 
 */
package com.takit.global.config.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@ConfigurationProperties("cors")
public class CorsProperties {

  private String[] allowedOrigins;
}
