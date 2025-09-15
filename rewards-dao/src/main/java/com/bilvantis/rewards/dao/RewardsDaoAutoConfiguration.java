package com.bilvantis.rewards.dao;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories
@EntityScan("com.bilvantis.rewards.dao.data.model")
public class RewardsDaoAutoConfiguration {

}
