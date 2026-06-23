package net.chrisrichardson.ftgo.apiagateway.restaurants;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RestaurantDestinations.class)
public class RestaurantConfiguration {

  @Bean
  public RouteLocator restaurantProxyRouting(RouteLocatorBuilder builder, RestaurantDestinations restaurantDestinations) {
    return builder.routes()
            .route(r -> r.path("/restaurants").and().method("GET").uri(restaurantDestinations.getRestaurantServiceUrl()))
            .route(r -> r.path("/restaurants/**").uri(restaurantDestinations.getRestaurantServiceUrl()))
            .build();
  }

}
