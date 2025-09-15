package com.bilvantis.rewards.app;

import com.bilvantis.rewards.api.RewardsServiceAutoConfiguration;
import com.bilvantis.rewards.dao.RewardsDaoAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@ComponentScan(basePackages={
        "com.bilvantis.rewards.app.*",
})
@Import({RewardsDaoAutoConfiguration.class, RewardsServiceAutoConfiguration.class})
public class RewardsApplication {

    public static void main(String[] args) {
        SpringApplication.run(RewardsApplication.class, args);
    }

}
