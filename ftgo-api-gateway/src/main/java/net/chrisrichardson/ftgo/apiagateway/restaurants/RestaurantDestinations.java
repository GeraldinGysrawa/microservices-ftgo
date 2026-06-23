package net.chrisrichardson.ftgo.apiagateway.restaurants;

import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.validation.constraints.NotNull;

@ConfigurationProperties(prefix = "restaurant.destinations")
public class RestaurantDestinations {

  @NotNull
  private String restaurantServiceUrl;

  public String getRestaurantServiceUrl() {
    return restaurantServiceUrl;
  }

  public void setRestaurantServiceUrl(String restaurantServiceUrl) {
    this.restaurantServiceUrl = restaurantServiceUrl;
  }
}
