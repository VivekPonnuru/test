package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.data.model.AwardDTO;

import java.util.Date;

import static com.bilvantis.rewards.api.util.FrequencyTestSupport.createFrequency;
import static com.bilvantis.rewards.api.util.FrequencyTestSupport.createFrequencyDTO;

public class AwardTestSupport {

    public static Award createAward(Long id) {
        Award award =new Award();
        award.setId(id);
        award.setName("Best Organization Support - The Atlas");
        award.setDescription("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.");
        award.setCriteria("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.");
        award.setFrequency(createFrequency(id));
        award.setIsActive(true);
        award.setCreatedDate(new Date());
        award.setCreatedBy("SYSTEM");
        award.setUpdatedDate(new Date());
        award.setUpdatedBy("SYSTEM");
        return award;
    }

    public static Award createAwardIsActiveFalse(Long id) {
        Award award =new Award();
        award.setId(id);
        award.setName("Best Organization Support - The Atlas");
        award.setDescription("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.");
        award.setCriteria("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.");
        award.setFrequency(createFrequency(id));
        award.setIsActive(false);
        award.setCreatedDate(new Date());
        award.setCreatedBy("SYSTEM");
        award.setUpdatedDate(new Date());
        award.setUpdatedBy("SYSTEM");
        return award;
    }

    public static AwardDTO createAwardDTO(Long id) {
        AwardDTO award =new AwardDTO();
        award.setId(id);
        award.setName("Best Organization Support - The Atlas");
        award.setDescription("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.");
        award.setCriteria("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.");
        award.setFrequency(createFrequencyDTO(id));
        award.setIsActive(true);
        award.setCreatedDate(new Date());
        award.setCreatedBy("SYSTEM");
        award.setUpdatedDate(new Date());
        award.setUpdatedBy("SYSTEM");
        return award;
    }
}
