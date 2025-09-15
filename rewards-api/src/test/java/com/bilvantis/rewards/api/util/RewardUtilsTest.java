package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.model.Frequency;
import com.bilvantis.rewards.dao.data.model.Month;
import com.bilvantis.rewards.dao.data.model.Nominee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.Date;

import static com.bilvantis.rewards.api.util.AwardTestSupport.createAward;
import static com.bilvantis.rewards.api.util.FrequencyTestSupport.createFrequency;
import static com.bilvantis.rewards.api.util.NomineeTestSupport.createNominee;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.ID;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@DisplayName("Rewards utils tests")
public class RewardUtilsTest {

    @InjectMocks
    private RewardsUtils rewardsUtils;

       @Test
       @DisplayName("Test check for monthly award with monthly frequency matching month")
       public void testCheckForMonthlyAwardWithMonthlyFrequencyAndMatchingMonth() {

           //given
            Nominee nominee = createNominee(ID);
            Frequency frequency = createFrequency(ID);
            Award award = createAward(ID);
            Month month = MonthTestSupport.createMonth(1L);
            nominee.setMonth(month);
            frequency.setName("Monthly");
            award.setFrequency(frequency);
            nominee.setAward(award);
            nominee.setCreatedDate(new Date());

            //when and then
            assertTrue(RewardsUtils.checkForMonthlyAward(nominee, MonthTestSupport.createMonthDTO(1L)));
        }

        @Test
        @DisplayName("Test check for monthly award with monthly frequency non matching month")
        public void testCheckForMonthlyAwardWithMonthlyFrequencyAndNonMatchingMonth() {

           //given
            Nominee nominee = createNominee(ID);
            Frequency frequency = createFrequency(ID);
            Award award = createAward(ID);
            Month month = MonthTestSupport.createMonth(1L);
            nominee.setMonth(month);
            frequency.setName("Monthly");
            award.setFrequency(frequency);
            nominee.setAward(award);
            nominee.setCreatedDate(new Date());

            //when and then
            assertFalse(RewardsUtils.checkForMonthlyAward(nominee, MonthTestSupport.createMonthDTO(2L)));
        }

        @Test
        @DisplayName("Test check for monthly award with non monthly frequency")
        void testCheckForMonthlyAwardWithNonMonthlyFrequency() {

           //given
            Nominee nominee = createNominee(ID);
            Frequency frequency = createFrequency(ID);
            Award award = createAward(ID);
            frequency.setName("Quarterly");
            award.setFrequency(frequency);
            nominee.setAward(award);
            nominee.setCreatedDate(new Date());

            //when and then
            assertTrue(RewardsUtils.checkForMonthlyAward(nominee, null));
        }

        @Test
        @DisplayName("Test check for monthly award with null month")
        public void testCheckForMonthlyAwardWithNullMonth() {

           //given
            Nominee nominee = createNominee(ID);
            Frequency frequency = createFrequency(ID);
            Award award = createAward(ID);
            frequency.setName("Monthly");
            Month month = MonthTestSupport.createMonth(1L);
            nominee.setMonth(month);
            award.setFrequency(frequency);
            nominee.setAward(award);
            nominee.setCreatedDate(new Date());

            //when and then
            assertFalse(RewardsUtils.checkForMonthlyAward(nominee, null));
        }
    }